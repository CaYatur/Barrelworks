"""Silahçı köylünün kıyafeti: deri önlük, fişekli kemer, koruyucu gözlük. python3 tools/zirh/koylu.py
Köylü modelinin dokusu: kafa (0,0) 8x10x8, başlık katmanı (32,0), gövde (16,20) 8x12x6, cübbe (0,38) 8x20x6, kollar (44,22) ve (40,38)."""
import json, os
import numpy as np
from PIL import Image

KOK = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/barrelworks/textures/entity')
rng = np.random.default_rng(7)
im = np.zeros((64, 64, 4), np.uint8)


def boya(x0, y0, x1, y1, renk, oynama=9):
    for y in range(y0, y1):
        for x in range(x0, x1):
            k = rng.integers(-oynama, oynama + 1)
            im[y, x] = [*np.clip(np.array(renk) + k, 0, 255), 255]


DERI, KOYU, KENAR, PIRINC, CELIK = (112, 74, 44), (78, 50, 30), (58, 37, 23), (214, 168, 66), (70, 76, 84)
# Cübbe: yanlar x 0..6 ve 14..20, ön 6..14, arka 20..28; y 44..64
boya(6, 46, 14, 62, DERI)
boya(6, 46, 7, 62, KENAR, 4); boya(13, 46, 14, 62, KENAR, 4); boya(6, 61, 14, 62, KENAR, 4)
boya(7, 44, 8, 46, KOYU, 4); boya(12, 44, 13, 46, KOYU, 4)      # askılar
boya(21, 44, 22, 50, KOYU, 4); boya(26, 44, 27, 50, KOYU, 4)
boya(8, 54, 12, 58, KOYU, 5); boya(8, 54, 12, 55, KENAR, 3)     # cep
# Kemer bütün çevrede, önünde ve yanında fişekler
boya(0, 50, 28, 52, KOYU, 5)
for x in list(range(1, 13, 2)) + list(range(15, 28, 2)):
    im[50, x] = [*PIRINC, 255]; im[51, x] = [168, 124, 44, 255]
boya(9, 50, 11, 52, CELIK, 4)
# Gözlük: başlık katmanında alna kaldırılmış; yan 32..40, ön 40..48, arka 56..64, y 8..18
boya(32, 9, 64, 11, KENAR, 4)
boya(40, 8, 48, 12, KENAR, 4)
for x0 in (41, 45):
    boya(x0, 9, x0 + 2, 11, (124, 196, 214), 8)
im[9, 41] = im[9, 45] = [226, 246, 250, 255]
# Eldivenler: kolların kavuştuğu yer (40,38) 8x4x4
boya(44, 42, 52, 46, KOYU, 6); boya(44, 38, 60, 42, KOYU, 6)
for yer in ('villager', 'zombie_villager'):
    d = f'{KOK}/{yer}/profession'; os.makedirs(d, exist_ok=True)
    Image.fromarray(im).save(f'{d}/gunsmith.png', optimize=True)
