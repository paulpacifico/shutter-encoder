# Programas e arquivos de terceiros no pacote do StreamTek Encoder

Os programas da pasta `app/Library` e as LUTs de `app/LUTs` vêm do pacote oficial do Shutter Encoder 20.5 para
Windows (https://www.shutterencoder.com, SHA-256 do zip em `build/build-windows.js`), sem modificação. Cada um continua
sob a licença do próprio autor; o código-fonte de cada um está no endereço indicado.

| Arquivo(s) | Projeto | Licença | Código-fonte |
|---|---|---|---|
| ffmpeg.exe, ffprobe.exe, avcodec/avdevice/avfilter/avformat/avutil/swresample/swscale (*.dll) | FFmpeg (build `--enable-gpl --enable-version3`, sem nonfree) | GPL-3.0 | https://ffmpeg.org/download.html (versão N-126390-g9fc8c785e2) |
| 7za.exe, 7za.dll | 7-Zip | LGPL-2.1 (+ restrição unRAR) | https://www.7-zip.org |
| exiftool.exe | ExifTool (Phil Harvey) | Perl Artistic / GPL | https://exiftool.org |
| MediaInfo.exe | MediaInfo (MediaArea) | BSD-2-Clause | https://mediaarea.net/MediaInfo |
| dcraw_emu.exe, libraw.dll | LibRaw | LGPL-2.1 / CDDL-1.0 | https://www.libraw.org |
| tsMuxeR.exe | tsMuxer | Apache-2.0 | https://github.com/justdan96/tsMuxer |
| dvdauthor.exe | dvdauthor | GPL-2.0 | https://dvdauthor.sourceforge.net |
| cygwin1.dll, cyggcc_s-1.dll, cygiconv-2.dll, cygxml2-2.dll, cygz.dll | Cygwin (runtime do dvdauthor), GCC runtime, libiconv, libxml2, zlib | LGPL-3.0 / GPL-3.0 com exceção de runtime / LGPL / MIT / zlib | https://cygwin.com |
| iconv.dll, zlib1.dll | libiconv, zlib | LGPL-2.1, zlib | https://www.gnu.org/software/libiconv, https://zlib.net |
| bmxtranswrap.exe | bmx (BBC) | BSD-3-Clause | https://github.com/bbc/bmx |
| pdftoppm.exe, pdfinfo.exe | Xpdf command line tools (Glyph & Cog) | GPL-2.0 / GPL-3.0 | https://www.xpdfreader.com/download.html |
| ltcdump.exe | ltc-tools / libltc (Robin Gareus) | GPL-2.0 / LGPL-3.0 | https://github.com/x42/ltc-tools |
| audio_sniffer-x64.dll | screen-capture-recorder (virtual-audio-capturer, Roger Pack) | MIT | https://github.com/rdp/screen-capture-recorder-to-video-windows-free |
| pausep.exe | utilitário de pausar processo usado pelo Shutter Encoder | ver o pacote oficial | https://www.shutterencoder.com |
| LUTs/*.cube | LUTs de conversão LOG → Rec.709 dos fabricantes (Canon, DJI, GoPro, Panasonic, Sony) e genéricas | distribuídas livremente pelos fabricantes | — |
| bluray.meta, dvd.xml | modelos do Shutter Encoder | GPL (Shutter Encoder) | https://github.com/paulpacifico/shutter-encoder |

Java (pasta `runtime`): Eclipse Temurin 25 (OpenJDK), GPL-2.0 com Classpath Exception — https://adoptium.net.

Bibliotecas Java dentro de `app/streamtek-encoder.jar` (de `src/libs`): FlatLaf (Apache-2.0), jsvg (MIT),
JGoodies Common/Forms (BSD), JNativeHook (LGPL-3.0), JSON-java (Public Domain), jsoup (MIT), Apache Commons IO e
Commons Net (Apache-2.0), JavaMail e JavaBeans Activation (CDDL/GPL-2.0 com Classpath Exception), SLF4J (MIT).

Fontes (em `runtime/lib/fonts`): FreeSans (GPL com exceção de fonte), Montserrat (SIL OFL-1.1), Noto Sans SC (SIL OFL-1.1).
A Magneto do Shutter Encoder (fonte comercial) não vai no pacote.

Fica fora do pacote (funções de IA tiradas do fork): Real-ESRGAN-ncnn-vulkan e modelos, Python, Whisper, Demucs,
DeOldify, BackgroundRemover. O yt-dlp não vem no pacote: o programa baixa o oficial na primeira vez que a função
"Baixar vídeo da web" é usada.
