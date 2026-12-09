# StreamTek: gera o ícone (src/resources/icon.png + build/art/icon.ico) e a tela de abertura (src/resources/SplashScreen.png)
# do StreamTek Encoder a partir do símbolo da StreamTek. Rodar: python build/art/make-art.py (precisa do Pillow)
import os
from PIL import Image, ImageDraw, ImageFont, ImageFilter

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..')
ART = os.path.join(ROOT, 'build', 'art')
RES = os.path.join(ROOT, 'src', 'resources')
symbol = Image.open(os.path.join(ART, 'streamtek-simbolo.png')).convert('RGBA')
symbol = symbol.crop(symbol.getchannel('A').point(lambda a: 255 if a > 16 else 0).getbbox())  # sem a margem transparente
font_bold = os.path.join(ROOT, 'fonts', 'Montserrat.ttf')

def gradient(w, h, top, bottom):
    img = Image.new('RGBA', (w, h))
    d = ImageDraw.Draw(img)
    for y in range(h):
        t = y / max(1, h - 1)
        d.line([(0, y), (w, y)], fill=tuple(int(top[i] + (bottom[i] - top[i]) * t) for i in range(3)) + (255,))
    return img

def fit(img, size):
    k = size / max(img.width, img.height)  # aumenta ou diminui (o thumbnail só diminui)
    return img.resize((max(1, round(img.width * k)), max(1, round(img.height * k))), Image.LANCZOS)

# ícone: símbolo num quadrado escuro arredondado
def icon(size=1024):
    base = gradient(size, size, (32, 36, 52), (14, 16, 24))
    mask = Image.new('L', (size, size), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, size - 1, size - 1], radius=int(size * 0.22), fill=255)
    out = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    out.paste(base, (0, 0), mask)
    s = fit(symbol, int(size * 0.66))
    out.alpha_composite(s, ((size - s.width) // 2 + int(size * 0.03), (size - s.height) // 2))
    return out

ic = icon()
ic.resize((256, 256), Image.LANCZOS).save(os.path.join(RES, 'icon.png'))
ic.save(os.path.join(ART, 'icon.ico'), sizes=[(16, 16), (24, 24), (32, 32), (48, 48), (64, 64), (128, 128), (256, 256)])

# tela de abertura 640x368 (o SplashRenderer escreve a versão e o crédito embaixo e desenha a barra de progresso)
W, H = 640, 368
splash = gradient(W, H, (30, 33, 46), (16, 18, 26))
glow = Image.new('RGBA', (W, H), (0, 0, 0, 0))
ImageDraw.Draw(glow).ellipse([W // 2 - 170, 20, W // 2 + 170, 250], fill=(40, 120, 255, 70))
splash.alpha_composite(glow.filter(ImageFilter.GaussianBlur(60)))
mask = Image.new('L', (W, H), 0)
ImageDraw.Draw(mask).rounded_rectangle([0, 0, W - 1, H - 1], radius=16, fill=255)
s = fit(symbol, 110)
splash.alpha_composite(s, ((W - s.width) // 2 + 4, 52))
d = ImageDraw.Draw(splash)
title = ImageFont.truetype(font_bold, 38)
sub = ImageFont.truetype(font_bold, 14)
def center(text, font, y, fill):
    w = d.textlength(text, font=font)
    d.text(((W - w) / 2, y), text, font=font, fill=fill)
center('StreamTek Encoder', title, 192, (245, 247, 252, 255))
center('CONVERT  ·  COMPRESS  ·  EDIT', sub, 244, (90, 200, 255, 255))
final = Image.new('RGBA', (W, H), (0, 0, 0, 0))
final.paste(splash, (0, 0), mask)
final.save(os.path.join(RES, 'SplashScreen.png'))
print('ok')
