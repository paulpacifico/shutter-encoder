# Aviso de modificação (GPL, seção 5)

StreamTek Encoder é uma versão **modificada** do Shutter Encoder 20.5 (tag `20.5`)
(https://github.com/paulpacifico/shutter-encoder, commit `cbb7d4df3990b4a0cef2b1314de2dd1b25443bf2`),
Copyright (C) Paul Pacifico, sob a GNU General Public License.

Modificado pela StreamTek em dezembro de 2026. Mudanças (marcadas com `//StreamTek:` no código):
- Nome "StreamTek Encoder" na interface e nos idiomas; pastas de dados `StreamTek Encoder` (não mexe nas do Shutter Encoder).
- Ícone e tela de abertura próprios (`build/art/make-art.py`); o crédito ao Shutter Encoder e a Paul Pacifico fica
  na barra de baixo, na tela de abertura e no "Sobre" (`ui/others/About.java`), com o link deste código-fonte.
- Sem a verificação de versão nova do Shutter Encoder (`Update.newVersion` não é chamado) e sem a janela de doação ao
  fechar; o botão "Doar" das Configurações continua levando ao autor original.
- Sem o grupo "Ferramentas de IA" na lista de funções e sem o upscale por IA na resolução.
- Script de build para Windows (`build/build-windows.js`).

Versão distribuída: `Main.streamtekVersion` em `src/shutterencoder/ui/main/Main.java`; cada versão publicada tem a tag
`vX.Y.Z` neste repositório.
