"""Balistik setin üç seviyesi: giyilen dokular ve eşya resimleri. python3 tools/zirh/uret.py
Temel, Kule Savaşı'nın askeri setidir (bu klasördeki resimler); renk ve her seviyede eklenen plakalar burada çizilir."""
import json, os
from PIL import Image

BURA = os.path.dirname(os.path.abspath(__file__))
VAR = os.path.join(BURA, '../../src/main/resources/assets/barrelworks')
# Kumaş rengi, plaka (açık, orta, koyu), kenar şeridi
SEVIYE = {
    1: ((116, 118, 84), None, None),
    2: ((98, 104, 112), ((176, 184, 192), (142, 150, 160), (92, 98, 108)), None),
    3: ((74, 70, 76), ((128, 118, 124), (92, 84, 90), (52, 46, 52)), (214, 150, 62)),
}


def boya(ad, renk):
    im = Image.open(os.path.join(BURA, ad + '.png')).convert('RGBA')
    kemer = Image.open(os.path.join(BURA, ad + '_kemer.png')).convert('RGBA')
    p = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = p[x, y]
            if a: p[x, y] = tuple(min(255, c * k // 235) for c, k in zip((r, g, b), renk)) + (a,)
    im.alpha_composite(kemer)
    return im


def plaka(im, x0, y0, x1, y1, tonlar, serit=None):
    """Kabartmalı plaka: üst ve sol kenar açık, alt ve sağ kenar koyu."""
    acik, orta, koyu = tonlar
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            renk = koyu if y == y1 or x == x1 else acik if y == y0 or x == x0 else orta
            if serit and y == y0 + 1 and x0 < x < x1: renk = serit
            im.putpixel((x, y), renk + (255,))


def kaydet(im, *yol):
    yol = os.path.join(VAR, *yol); os.makedirs(os.path.dirname(yol), exist_ok=True); im.save(yol)


def json_yaz(veri, *yol):
    yol = os.path.join(VAR, *yol); os.makedirs(os.path.dirname(yol), exist_ok=True)
    with open(yol, 'w') as f: f.write(json.dumps(veri, indent=2) + '\n')


for s, (renk, ton, serit) in SEVIYE.items():
    g, b = boya('govde', renk), boya('bacak', renk)
    esya = {ad: boya(ad, renk) for ad in ('helmet', 'chestplate', 'leggings', 'boots')}
    if s >= 2:
        plaka(g, 21, 21, 26, 26, ton, serit)          # göğüs
        plaka(g, 33, 21, 38, 27, ton)                 # sırt
        for x in (40, 44, 48, 52): plaka(g, x, 20, x + 3, 22, ton)   # omuz
        plaka(g, 9, 8, 14, 9, ton)                    # alın
        plaka(b, 4, 24, 7, 26, ton)                   # diz
        plaka(esya['chestplate'], 5, 5, 10, 9, ton, serit)
        plaka(esya['helmet'], 5, 3, 10, 5, ton)
        for x in (2, 9): plaka(esya['leggings'], x + 1, 8, x + 3, 10, ton)
        for x in (2, 9): plaka(esya['boots'], x + 1, 8, x + 3, 10, ton)
        for x in (0, 4, 8, 12): plaka(g, x, 27, x + 3, 28, ton)      # bot
    if s == 3:
        plaka(g, 20, 27, 27, 29, ton)                 # karın
        for x in (16, 28): plaka(g, x, 22, x + 3, 28, ton)           # yanlar
        for x in (40, 44, 48, 52): plaka(g, x, 23, x + 3, 25, ton)   # kol
        plaka(g, 1, 10, 5, 13, ton); plaka(g, 17, 10, 21, 13, ton)   # kulak
        plaka(g, 9, 1, 14, 6, ton)                    # tepe
        for x in (4, 12): plaka(b, x, 20, x + 3, 23, ton)            # uyluk
        plaka(b, 4, 27, 7, 29, ton)
        plaka(esya['chestplate'], 5, 10, 10, 12, ton)
        plaka(esya['helmet'], 4, 6, 5, 9, ton); plaka(esya['helmet'], 10, 6, 11, 9, ton)
        for x in (2, 9): plaka(esya['leggings'], x + 1, 4, x + 3, 6, ton)
    ad = f'ballistic_{s}'
    kaydet(g, 'textures/entity/equipment/humanoid', ad + '.png')
    kaydet(b, 'textures/entity/equipment/humanoid_leggings', ad + '.png')
    json_yaz({'layers': {'humanoid': [{'texture': 'barrelworks:' + ad}], 'humanoid_leggings': [{'texture': 'barrelworks:' + ad}]}}, 'equipment', ad + '.json')
    for parca, im in esya.items():
        e = f'ballistic_{parca}_{s}'
        kaydet(im, 'textures/item', e + '.png')
        json_yaz({'parent': 'minecraft:item/generated', 'textures': {'layer0': 'barrelworks:item/' + e}}, 'models/item', e + '.json')
        json_yaz({'model': {'type': 'minecraft:model', 'model': 'barrelworks:item/' + e}}, 'items', e + '.json')

# Bandaj: sargı rulosu
im = Image.new('RGBA', (16, 16))
for y in range(4, 13):
    for x in range(3, 12):
        im.putpixel((x, y), ((244, 240, 230) if y < 6 else (226, 220, 206) if y < 11 else (196, 188, 172)) + (255,))
for y in range(5, 12): im.putpixel((11, y), (176, 168, 152, 255)); im.putpixel((3, y), (250, 247, 240, 255))
for x in range(5, 8): im.putpixel((x, 4), (176, 168, 152, 255))
for i, y in enumerate((8, 9, 10)):
    for x in range(12, 14 + (i == 1)): im.putpixel((x, y), (232, 226, 212, 255))
for x, y in ((x, y) for x in range(4, 11) for y in (8, 9)): im.putpixel((x, y), (196, 52, 48, 255))
kaydet(im, 'textures/item/bandage.png')
json_yaz({'parent': 'minecraft:item/generated', 'textures': {'layer0': 'barrelworks:item/bandage'}}, 'models/item/bandage.json')
json_yaz({'model': {'type': 'minecraft:model', 'model': 'barrelworks:item/bandage'}}, 'items/bandage.json')
# Kanama göstergesi
im = Image.new('RGBA', (18, 18))
sekil = {3: (8, 9), 4: (8, 9), 5: (7, 10), 6: (7, 10), 7: (6, 11), 8: (6, 11), 9: (5, 12), 10: (5, 12), 11: (5, 12), 12: (5, 12), 13: (6, 11), 14: (7, 10)}
for y, (a, b) in sekil.items():
    for x in range(a, b + 1): im.putpixel((x, y), (120, 14, 16, 255) if x in (a, b) or y in (3, 14) else (200, 30, 32, 255))
for x, y in ((7, 9), (7, 10), (8, 8)): im.putpixel((x, y), (250, 150, 150, 255))
kaydet(im, 'textures/mob_effect/bleeding.png')
print('tamam')
