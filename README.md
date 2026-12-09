# StreamTek Encoder

Conversor de vídeo, áudio e imagem para Windows (H.264, H.265, ProRes, DNxHR, AV1, cortar sem recodificar,
legendas, loudness, LUTs e mais), oferecido no menu **Ferramentas** do StreamTek Studio.

**O StreamTek Encoder é uma versão modificada do [Shutter Encoder](https://github.com/paulpacifico/shutter-encoder),
de Paul Pacifico**, distribuída sob a mesma licença, a [GNU General Public License](LICENSE.txt). Todo o mérito do
programa é do autor original. Se ele for útil para você, considere
[apoiar o Shutter Encoder](https://www.shutterencoder.com).

## O que muda em relação ao Shutter Encoder
Veja [NOTICE.md](NOTICE.md). Em resumo: nome e ícone próprios, sem a atualização automática e a janela de doação do
original (o StreamTek Studio instala e atualiza este programa) e sem as funções de IA (que baixam modelos de vários GB
ou dependem de apps à parte do autor).

## Compilar (Windows)
```
node build/build-windows.js
```
Baixa sozinho o JDK 25 (Eclipse Temurin) e os programas da pasta `Library` (FFmpeg, MediaInfo, ExifTool etc.,
tirados do pacote oficial do Shutter Encoder, com SHA-256 conferido), compila, monta o Java reduzido (jlink) e o
programa (jpackage). Sai em `dist/streamtek-encoder/` (`streamtek-encoder.exe`) e `dist/streamtek-encoder.zip`.

## Licenças
- Código: GNU GPL (ver [LICENSE.txt](LICENSE.txt) e os cabeçalhos dos arquivos), © Paul Pacifico; modificações © StreamTek.
- Programas de terceiros que vão no pacote: [THIRD-PARTY.md](THIRD-PARTY.md).
