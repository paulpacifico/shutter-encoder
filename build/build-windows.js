#!/usr/bin/env node
/**
 * Build do StreamTek Encoder para Windows x64 (fork do Shutter Encoder; ver NOTICE.md).
 *
 *   node build/build-windows.js            compila e monta dist/streamtek-encoder/ + dist/streamtek-encoder.zip
 *   node build/build-windows.js --no-zip   só a pasta
 *
 * Tudo automático, com cache em .cache/ (fora do git):
 *   1. JDK 25 (Eclipse Temurin, API da Adoptium; SHA-256 conferido)
 *   2. pacote oficial do Shutter Encoder (SHELL_ZIP; SHA-256 fixo) de onde saem os programas da pasta Library (FFmpeg,
 *      MediaInfo, ExifTool, 7-Zip, tsMuxeR, dvdauthor, bmxtranswrap, LibRaw, Xpdf...) e as LUTs. Fica de fora o que é
 *      das funções de IA (Real-ESRGAN, modelos, Python).
 *   3. javac → jar único (com as bibliotecas de src/libs dentro) → jlink (Java reduzido, com as fontes) → jpackage
 *      app-image (streamtek-encoder.exe + app/ + runtime/)
 *   4. version.txt (de Main.streamtekVersion), LICENSE.txt, NOTICE.md e THIRD-PARTY.md na raiz; zip com o conteúdo na
 *      raiz (o mesmo formato do Playout: o StreamTek Studio extrai em %LOCALAPPDATA%\StreamTek Cloud\streamtek-encoder)
 */
const fs = require('fs')
const path = require('path')
const crypto = require('crypto')
const { execFileSync } = require('child_process')

const ROOT = path.join(__dirname, '..')
const CACHE = path.join(ROOT, '.cache')
const DIST = path.join(ROOT, 'dist')
const APP_NAME = 'streamtek-encoder'
const SYS32 = path.join(process.env.SystemRoot || 'C:\\Windows', 'System32')
const CURL = path.join(SYS32, 'curl.exe')
const TAR = path.join(SYS32, 'tar.exe')

// pacote oficial do Shutter Encoder 20.5 (Windows, zip) — fonte dos binários de terceiros da pasta Library
const SHELL_ZIP = {
  url: 'https://www.shutterencoder.com/sdc_download/493/?key=sy795vosksen2xx1vlfboq2ebknb9w',
  sha256: '7045294174b215d95e4877672d6a68d1d051afa42c0c853ee47ae1bc19fc7313',
  file: 'shutter-encoder-20.5-windows.zip',
  top: 'Shutter Encoder/app/',
}
// o que fica fora do Library (funções de IA tiradas do fork)
const LIBRARY_SKIP = [/^models\//, /^realesrgan-ncnn-vulkan\.exe$/i, /^python\.7z$/i, /^colorize\.py$/i]
// módulos do Java reduzido (os mesmos do pacote oficial)
const JAVA_MODULES = 'java.base,java.datatransfer,java.xml,java.prefs,java.desktop,java.logging,java.security.sasl,jdk.crypto.ec'
const JAVA_OPTIONS = ['-Xmx4G', '-Djavax.accessibility.assistive_technologies', '-Djavax.accessibility.screen_magnifier_present=false']

const fail = m => { console.error(`\n✖ ${m}\n`); process.exit(1) }
const step = m => console.log(`\n▸ ${m}`)
const run = (exe, args, opts = {}) => execFileSync(exe, args, { stdio: 'inherit', ...opts })

function sha256(file) {
  const h = crypto.createHash('sha256')
  const fd = fs.openSync(file, 'r')
  const buf = Buffer.alloc(1 << 20)
  let n
  while((n = fs.readSync(fd, buf, 0, buf.length, null)) > 0) h.update(buf.subarray(0, n))
  fs.closeSync(fd)
  return h.digest('hex')
}

// baixa com o curl do Windows (segue redirecionamento); confere o SHA-256 e reaproveita o que já está no cache
function download(url, file, hash) {
  if(fs.existsSync(file) && (!hash || sha256(file) === hash)) return
  fs.mkdirSync(path.dirname(file), { recursive: true })
  console.log(`  baixando ${path.basename(file)}...`)
  const part = file + '.part'
  run(CURL, ['-fL', '--retry', '3', '-o', part, url])
  if(hash) {
    const got = sha256(part)
    if(got !== hash) { fs.rmSync(part, { force: true }); fail(`SHA-256 diferente em ${path.basename(file)} (${got}).`) }
  }
  fs.renameSync(part, file)
}

function rmrf(p) { fs.rmSync(p, { recursive: true, force: true }) }

function copyDir(src, dst, skip = () => false, rel = '') {
  fs.mkdirSync(dst, { recursive: true })
  for(const e of fs.readdirSync(src, { withFileTypes: true })) {
    const r = rel + e.name + (e.isDirectory() ? '/' : '')
    if(skip(r)) continue
    if(e.isDirectory()) copyDir(path.join(src, e.name), path.join(dst, e.name), skip, r)
    else fs.copyFileSync(path.join(src, e.name), path.join(dst, e.name))
  }
}

function listFiles(dir, ext, out = []) {
  for(const e of fs.readdirSync(dir, { withFileTypes: true })) {
    const p = path.join(dir, e.name)
    if(e.isDirectory()) listFiles(p, ext, out)
    else if(p.endsWith(ext)) out.push(p)
  }
  return out
}

// versão do fork: Main.streamtekVersion (fonte única)
function readVersion() {
  const main = fs.readFileSync(path.join(ROOT, 'src', 'shutterencoder', 'ui', 'main', 'Main.java'), 'utf-8')
  const m = main.match(/streamtekVersion\s*=\s*"(\d+\.\d+\.\d+)"/)
  if(!m) fail('Não achei Main.streamtekVersion no Main.java.')
  return m[1]
}

// 1. JDK 25 Temurin (a API devolve o link e o SHA-256 da última versão 25)
function ensureJdk() {
  step('JDK 25 (Temurin)')
  const api = 'https://api.adoptium.net/v3/assets/latest/25/hotspot?architecture=x64&image_type=jdk&os=windows&vendor=eclipse'
  const dirs = fs.existsSync(CACHE) ? fs.readdirSync(CACHE).filter(d => d.startsWith('jdk-25')) : []
  let jdk = dirs.length ? path.join(CACHE, dirs.sort().pop()) : ''
  if(jdk && fs.existsSync(path.join(jdk, 'bin', 'jpackage.exe'))) { console.log(`  ${path.basename(jdk)} (cache)`); return jdk }
  fs.mkdirSync(CACHE, { recursive: true })
  const info = JSON.parse(execFileSync(CURL, ['-fsSL', api], { encoding: 'utf-8' }))
  const pkg = info && info[0] && info[0].binary && info[0].binary.package
  if(!pkg) fail('A API da Adoptium não devolveu o JDK 25 para Windows.')
  const zip = path.join(CACHE, pkg.name)
  download(pkg.link, zip, pkg.checksum)
  run(TAR, ['-xf', zip, '-C', CACHE])
  fs.rmSync(zip, { force: true })
  jdk = path.join(CACHE, info[0].release_name)
  if(!fs.existsSync(path.join(jdk, 'bin', 'jpackage.exe'))) fail(`JDK extraído sem jpackage (${jdk}).`)
  return jdk
}

// 2. Library e LUTs do pacote oficial
function ensureLibrary() {
  step('Programas de terceiros (Library) do pacote oficial do Shutter Encoder')
  const out = path.join(CACHE, 'shutter-app')
  const stamp = path.join(out, '.sha256')
  if(fs.existsSync(stamp) && fs.readFileSync(stamp, 'utf-8') === SHELL_ZIP.sha256) { console.log('  (cache)'); return out }
  const zip = path.join(CACHE, SHELL_ZIP.file)
  download(SHELL_ZIP.url, zip, SHELL_ZIP.sha256)
  const tmp = path.join(CACHE, 'shutter-extract')
  rmrf(tmp); rmrf(out)
  fs.mkdirSync(tmp, { recursive: true })
  run(TAR, ['-xf', zip, '-C', tmp, `${SHELL_ZIP.top}Library`, `${SHELL_ZIP.top}LUTs`])
  fs.renameSync(path.join(tmp, ...SHELL_ZIP.top.split('/').filter(Boolean)), out)
  rmrf(tmp)
  fs.writeFileSync(stamp, SHELL_ZIP.sha256)
  return out
}

// 3a. javac + jar único
function buildJar(jdk, staging) {
  step('Compilando (javac) e montando o jar')
  const work = path.join(CACHE, 'work')
  const classes = path.join(work, 'classes')
  rmrf(work)
  fs.mkdirSync(classes, { recursive: true })
  const libs = fs.readdirSync(path.join(ROOT, 'src', 'libs')).filter(f => f.endsWith('.jar')).map(f => path.join(ROOT, 'src', 'libs', f))
  const sources = listFiles(path.join(ROOT, 'src', 'shutterencoder'), '.java')
  const argfile = path.join(work, 'sources.txt')
  fs.writeFileSync(argfile, sources.map(s => `"${s.replace(/\\/g, '/')}"`).join('\n'))
  run(path.join(jdk, 'bin', 'javac.exe'), ['-nowarn', '-encoding', 'UTF-8', '--release', '25', '-proc:none',
    '-cp', libs.join(';'), '-d', classes, `@${argfile}`])
  // recursos (ícones, sons) em resources/ dentro do jar, como no original
  copyDir(path.join(ROOT, 'src', 'resources'), path.join(classes, 'resources'))
  // bibliotecas dentro do jar (sem as assinaturas, que deixariam de bater)
  for(const lib of libs) run(TAR, ['-xf', lib, '-C', classes])
  // module-info das bibliotecas faria o jar único virar módulo (o jar recusa); no jar único não serve
  for(const f of listFiles(classes, 'module-info.class')) fs.rmSync(f, { force: true })
  const metaInf = path.join(classes, 'META-INF')
  if(fs.existsSync(metaInf))
    for(const f of fs.readdirSync(metaInf)) if(/\.(SF|RSA|DSA|EC)$/i.test(f) || f === 'MANIFEST.MF') fs.rmSync(path.join(metaInf, f), { force: true })
  fs.mkdirSync(staging, { recursive: true })
  run(path.join(jdk, 'bin', 'jar.exe'), ['--create', '--file', path.join(staging, `${APP_NAME}.jar`),
    '--main-class', 'shutterencoder.ui.main.Main', '-C', classes, '.'])
}

// 3b. Java reduzido com as fontes do programa (o original as põe no lib/fonts do Java)
function buildRuntime(jdk) {
  step('Java reduzido (jlink)')
  const runtime = path.join(CACHE, 'work', 'runtime')
  rmrf(runtime)
  run(path.join(jdk, 'bin', 'jlink.exe'), ['--strip-debug', '--no-header-files', '--no-man-pages',
    '--add-modules', JAVA_MODULES, '--output', runtime])
  copyDir(path.join(ROOT, 'fonts'), path.join(runtime, 'lib', 'fonts'))
  return runtime
}

function main() {
  const args = process.argv.slice(2)
  const zipIt = !args.includes('--no-zip')
  if(process.platform !== 'win32') fail('Este build é só para Windows.')
  const version = readVersion()
  console.log(`StreamTek Encoder ${version}`)

  const jdk = ensureJdk()
  const shutterApp = ensureLibrary()

  // pasta que o jpackage copia para app/: jar + Library + LUTs + Languages
  const staging = path.join(CACHE, 'work', 'input')
  buildJar(jdk, staging)
  step('Library, LUTs e idiomas')
  copyDir(path.join(shutterApp, 'Library'), path.join(staging, 'Library'), r => LIBRARY_SKIP.some(re => re.test(r)))
  copyDir(path.join(shutterApp, 'LUTs'), path.join(staging, 'LUTs'))
  copyDir(path.join(ROOT, 'Languages'), path.join(staging, 'Languages'))
  const runtime = buildRuntime(jdk)

  step('Programa (jpackage app-image)')
  const out = path.join(DIST, APP_NAME)
  rmrf(out)
  fs.mkdirSync(DIST, { recursive: true })
  const pkgArgs = ['--type', 'app-image', '--name', APP_NAME, '--input', staging, '--main-jar', `${APP_NAME}.jar`,
    '--runtime-image', runtime, '--icon', path.join(ROOT, 'build', 'art', 'icon.ico'), '--dest', DIST,
    '--app-version', version, '--vendor', 'StreamTek', '--description', 'StreamTek Encoder',
    '--copyright', 'Shutter Encoder (C) Paul Pacifico; modificações (C) StreamTek. GNU GPL.']
  for(const o of JAVA_OPTIONS) pkgArgs.push('--java-options', o)
  run(path.join(jdk, 'bin', 'jpackage.exe'), pkgArgs)

  for(const f of ['LICENSE.txt', 'NOTICE.md', 'THIRD-PARTY.md']) fs.copyFileSync(path.join(ROOT, f), path.join(out, f))
  fs.writeFileSync(path.join(out, 'version.txt'), version)

  if(zipIt) {
    step('Zip (conteúdo na raiz)')
    const zip = path.join(DIST, `${APP_NAME}.zip`)
    fs.rmSync(zip, { force: true })
    run(TAR, ['-a', '-cf', zip, '-C', out, ...fs.readdirSync(out)])
    console.log(`  ${zip} (${(fs.statSync(zip).size / 1048576).toFixed(1)} MB)`)
  }
  console.log(`\n✔ ${path.join(out, APP_NAME + '.exe')}`)
}

main()
