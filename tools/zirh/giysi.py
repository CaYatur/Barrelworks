"""Zırh olmayan giyilenlerin dokuları: gece gözlüğü, gaz maskesi, kamuflaj, mühimmat yeleği, paraşüt çantası. python3 tools/zirh/giysi.py"""
import json, os
import numpy as np
from PIL import Image

VAR = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/barrelworks')
r = np.random.default_rng(12)


def kaydet(im, *yol):
    yol = os.path.join(VAR, *yol); os.makedirs(os.path.dirname(yol), exist_ok=True); im.save(yol, optimize=True)


def bos(): return np.zeros((32, 64, 4), np.uint8)


def dolgu(a, x0, y0, x1, y1, renk, kumlu=.10, kenar=True):
    """[x0,x1) x [y0,y1) dolgusu: tane, üstte açık, altta koyu kenar."""
    for y in range(y0, y1):
        for x in range(x0, x1):
            k = 1 + (r.random() - .5) * 2 * kumlu
            if kenar: k *= 1.18 if y == y0 else .78 if y == y1 - 1 else 1
            a[y, x] = [*(int(min(255, max(0, c * k))) for c in renk), 255]


def nokta(a, x, y, renk): a[y, x] = [*renk, 255]


SIYAH, METAL, KAYIS, YESIL, CAM = (40, 41, 46), (92, 96, 104), (126, 112, 80), (70, 235, 110), (52, 84, 112)
ZEYTIN, KUMAS, KOYU, PIRINC = (80, 88, 58), (86, 94, 78), (58, 64, 50), (214, 170, 78)

# Gece gözlüğü: başı saran kayış, önde iki tüp
g = bos()
for x0, x1 in ((0, 8), (16, 32)): dolgu(g, x0, 11, x1, 13, KAYIS)
dolgu(g, 8, 10, 16, 14, SIYAH); dolgu(g, 11, 0, 13, 8, KAYIS); dolgu(g, 11, 8, 13, 10, METAL)
for x in (9, 13):
    dolgu(g, x, 11, x + 2, 13, YESIL, .06, False); nokta(g, x, 11, (190, 255, 205))
kaydet(Image.fromarray(g), 'textures/entity/equipment/humanoid/night_goggles.png')

# Gaz maskesi: yüzü kapatan lastik, iki cam, filtre; arkada kayışlar
g = bos()
dolgu(g, 8, 9, 16, 16, (34, 35, 39)); dolgu(g, 5, 10, 8, 16, (34, 35, 39)); dolgu(g, 16, 10, 19, 16, (34, 35, 39)); dolgu(g, 16, 0, 24, 5, (34, 35, 39))
for x in (9, 13): dolgu(g, x, 11, x + 2, 13, CAM, .05, False); nokta(g, x, 11, (150, 186, 210))
dolgu(g, 11, 13, 13, 16, METAL); nokta(g, 11, 15, (18, 18, 20)); nokta(g, 12, 15, (18, 18, 20)); dolgu(g, 5, 13, 8, 16, ZEYTIN); dolgu(g, 16, 13, 19, 16, ZEYTIN)
for y in (11, 14): dolgu(g, 0, y, 5, y + 1, KAYIS, kenar=False); dolgu(g, 19, y, 32, y + 1, KAYIS, kenar=False)
kaydet(Image.fromarray(g), 'textures/entity/equipment/humanoid/gas_mask.png')

# Kamuflaj: yaprak kümeleri. Kapüşonun yüzü açıktır.
def yaprakli(a, x0, y0, x1, y1, seyrek=0.):
    tonlar = ((74, 98, 48), (52, 72, 36), (96, 116, 60), (104, 86, 54), (40, 56, 30))
    for y in range(y0, y1):
        for x in range(x0, x1):
            if r.random() < seyrek: continue
            t = tonlar[r.choice(5, p=(.34, .26, .16, .12, .12))]; k = r.uniform(.86, 1.12)
            a[y, x] = [*(int(c * k) for c in t), 255]

g, b = bos(), bos()
yaprakli(g, 8, 0, 16, 8); yaprakli(g, 0, 8, 8, 16); yaprakli(g, 16, 8, 32, 16); yaprakli(g, 8, 8, 16, 11); yaprakli(g, 8, 11, 9, 16); yaprakli(g, 15, 11, 16, 16)
for x in range(8, 16):                                                   # alından sarkan yapraklar
    if r.random() < .5: yaprakli(g, x, 11, x + 1, 12)
yaprakli(g, 20, 16, 36, 20); yaprakli(g, 16, 20, 40, 32); yaprakli(g, 44, 16, 52, 20); yaprakli(g, 40, 20, 56, 31); yaprakli(g, 40, 31, 56, 32, .4)
yaprakli(b, 16, 26, 40, 32); yaprakli(b, 4, 16, 12, 20); yaprakli(b, 0, 20, 16, 30); yaprakli(b, 0, 30, 16, 32, .4)
kaydet(Image.fromarray(g), 'textures/entity/equipment/humanoid/camo.png'); kaydet(Image.fromarray(b), 'textures/entity/equipment/humanoid_leggings/camo.png')

# Mühimmat yeleği: omuz askısı, göğüste fişeklik, karında üç cep
g = bos()
dolgu(g, 20, 21, 28, 31, KOYU); dolgu(g, 32, 21, 40, 31, KOYU); dolgu(g, 16, 22, 20, 31, KOYU); dolgu(g, 28, 22, 32, 31, KOYU)
for x in (21, 25, 33, 37): dolgu(g, x, 20, x + 2, 22, KUMAS)
for x in (21, 25): dolgu(g, x, 16, x + 2, 20, KUMAS)
for x in range(20, 28): dolgu(g, x, 22, x + 1, 25, PIRINC if x % 2 == 0 else (150, 112, 48), .04)
dolgu(g, 20, 23, 28, 24, KAYIS)
for x in (20, 23, 26): dolgu(g, x, 26, x + 2, 30, KUMAS); nokta(g, x, 27, METAL)
dolgu(g, 17, 26, 19, 30, KUMAS); dolgu(g, 29, 26, 31, 30, KUMAS); dolgu(g, 33, 24, 39, 29, KUMAS); dolgu(g, 16, 30, 40, 31, KAYIS)
kaydet(Image.fromarray(g), 'textures/entity/equipment/humanoid/ammo_vest.png')

# Paraşüt: önde çapraz kayış ve kırmızı kulp, arkada çanta
g = bos()
dolgu(g, 32, 20, 40, 31, (150, 134, 96)); dolgu(g, 33, 22, 39, 27, (118, 104, 74)); dolgu(g, 33, 28, 39, 30, (118, 104, 74)); dolgu(g, 32, 27, 40, 28, ZEYTIN)
for x in (21, 26): dolgu(g, x, 16, x + 1, 32, KAYIS)
dolgu(g, 21, 24, 27, 25, KAYIS); dolgu(g, 23, 24, 25, 26, METAL); dolgu(g, 27, 22, 28, 25, (200, 48, 40)); dolgu(g, 16, 29, 32, 30, KAYIS)
kaydet(Image.fromarray(g), 'textures/entity/equipment/humanoid/parachute.png')

for ad in ('night_goggles', 'gas_mask', 'camo', 'ammo_vest', 'parachute'):
    k = {'humanoid': [{'texture': 'barrelworks:' + ad}]}
    if ad == 'camo': k['humanoid_leggings'] = [{'texture': 'barrelworks:camo'}]
    json.dump({'layers': k}, open(os.path.join(VAR, 'equipment', ad + '.json'), 'w'), indent=2)
print('tamam')
