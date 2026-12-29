"""Mermiler ve hedef kuklası. uret.py çağırır."""
import math
import kit
from kit import Model, MATS

MATS.update({
    'gold': ((255, 203, 74), .0, .0, .0, .0),
    'can': ((86, 98, 58), .06, .08, .30, .30),
    'dcan': ((60, 70, 41), .06, .08, .26, .20),
    'foam': ((196, 158, 110), .05, .05, .22, .0),
    'dfoam': ((150, 114, 74), .05, .05, .20, .0),
    'hot': ((206, 52, 42), .04, .04, .18, .0),
    'blue': ((70, 98, 134), .05, .05, .20, .0),
    'dblue': ((50, 72, 102), .05, .05, .20, .0),
    'glowhead': ((255, 236, 214), .0, .0, .0, .0),
    'glowline': ((255, 176, 40), .0, .0, .0, .0),
})


def fisek(m, x, y, z, boy=2.6, r=.40, yon='z'):
    """Yatan fişek: pirinç kovan, bakır uç; ucu -z yönünde."""
    s = r * .72
    m.bx('body', x - r, x + r, y - s, y + s, z - boy * .16, z + boy * .5, 'brass')
    m.bx('body', x - s, x + s, y - r, y + r, z - boy * .16, z + boy * .5, 'brass')
    m.bx('body', x - r * 1.04, x + r * 1.04, y - r * 1.04, y + r * 1.04, z + boy * .42, z + boy * .5, 'copper')
    m.bx('body', x - s, x + s, y - s, y + s, z - boy * .36, z - boy * .16, 'copper')
    m.bx('body', x - s * .55, x + s * .55, y - s * .55, y + s * .55, z - boy * .5, z - boy * .36, 'copper')


def dik(m, x, z, y, boy=2.3, r=.42):
    """Dik duran fişek, ucu yukarıda."""
    s = r * .72
    m.bx('body', x - r, x + r, y, y + boy * .62, z - s, z + s, 'brass')
    m.bx('body', x - s, x + s, y, y + boy * .62, z - r, z + r, 'brass')
    m.bx('body', x - s, x + s, y + boy * .62, y + boy * .84, z - s, z + s, 'copper')
    m.bx('body', x - s * .55, x + s * .55, y + boy * .84, y + boy, z - s * .55, z + s * .55, 'copper')


def mermi(m, x, z, boy, r, kovan=.62, uc='copper', ucr=.80, boyun=True, govde='brass'):
    """Dik duran mermi. boy ve r kalibreye göre; kovan, kovanın boydaki payı."""
    def sekizgen(r, y0, y1, mat):
        s = r * .70
        m.bx('body', x - r, x + r, y0, y1, z - s, z + s, mat)
        m.bx('body', x - s, x + s, y0, y1, z - r, z + r, mat)
    k = boy * kovan
    # Dip: çıkıntılı tabla, oyuk ve gövde
    sekizgen(r * 1.06, 0, boy * .045, 'copper')
    sekizgen(r * .86, boy * .045, boy * .085, 'dsteel')
    if boyun:
        # Şişe boyunlu tüfek mermisi: gövde, omuz, boyun
        sekizgen(r, boy * .085, k * .80, govde)
        sekizgen(r * .86, k * .80, k * .88, govde)
        sekizgen(r * ucr, k * .88, k, govde)
    else:
        sekizgen(r, boy * .085, k, govde)
    # Çekirdek: sivrilerek biter
    kalan = boy - k
    for i, pay in enumerate((.98, .82, .60, .34) if boyun else (.96, .84, .58)):
        n = 4 if boyun else 3
        sekizgen(r * ucr * pay, k + kalan * i / n, k + kalan * (i + 1) / n, uc)


def fisekler():
    """12 kalibre av fişeği: kırmızı gövde, pirinç dip, katlanmış ağız."""
    m = Model('fisek')
    for x, z in ((-1.15, .55), (1.15, .75), (.05, -1.15)):
        r = 1.0; s = r * .70
        for a, b in ((r, s), (s, r)):
            m.bx('body', x - a, x + a, .12, 1.55, z - b, z + b, 'brass')
            m.bx('body', x - a * .95, x + a * .95, 1.55, 5.3, z - b * .95, z + b * .95, 'red')
            m.bx('body', x - a * .78, x + a * .78, 5.3, 5.55, z - b * .78, z + b * .78, 'hot')
        m.bx('body', x - r * 1.12, x + r * 1.12, 0, .22, z - r * .82, z + r * .82, 'brass')
        m.bx('body', x - r * .82, x + r * .82, 0, .22, z - r * 1.12, z + r * 1.12, 'brass')
        for y in (2.5, 3.2, 3.9, 4.6):
            m.bx('body', x - r * .99, x + r * .99, y, y + .14, z - s * .99, z + s * .99, 'hot')
    return m


def uclu(ad, boy, r, **k):
    def yap():
        m = Model(ad)
        a = r * 1.16
        for x, z in ((-a, a * .55), (a, a * .72), (0, -a * 1.05)): mermi(m, x, z, boy, r, **k)
        return m
    return yap


def uzun():
    """.338: iki uzun mermi, siyah uçlu."""
    m = Model('uzun')
    mermi(m, -.95, .35, 9.4, .82, kovan=.66, ucr=.60)
    mermi(m, .95, -.35, 9.4, .82, kovan=.66, ucr=.60)
    return m


CEPHANE = {
    'ammo_9mm': uclu('dokuz', 4.2, .82, kovan=.60, boyun=False, ucr=.90),
    'ammo_heavy': uclu('agir', 4.4, 1.08, kovan=.64, boyun=False, ucr=.92, uc='steel'),
    'ammo_556': uclu('bes', 6.6, .66, kovan=.70, ucr=.62),
    'ammo_762': uclu('yedi', 7.2, .86, kovan=.66, ucr=.66, govde='copper', uc='dsteel'),
    'ammo_shell': fisekler,
    'ammo_338': uzun,
}


# --- Hedef kuklası. Birim 2,5 cm: boy 72 birim = 1,8 blok. Kafa bölgesi 1,34 bloktan, gövde 0,62 bloktan başlar.
KAFA = 1.34 / .025
GOVDE = .62 / .025


def halka(m, part, x, y, z, yon, yaricaplar, renkler, kalin=.35):
    """Piksel piksel hedef dairesi. yon -1 ön, +1 arka."""
    p = 1.0
    R = max(yaricaplar)
    n = int(R)
    for j in range(-n, n):
        i = -n
        while i < n:
            def renk(i):
                d = math.hypot(i + .5, j + .5)
                for r, c in zip(sorted(yaricaplar), renkler):
                    if d <= r: return c
                return None
            c = renk(i)
            if c is None:
                i += 1; continue
            e = i
            while e < n and renk(e) == c: e += 1
            parla = c in ('glowhead', 'glowline')
            m.bx(part, x + i * p, x + e * p, y + j * p, y + (j + 1) * p, z, z + yon * kalin, c, glow=parla)
            i = e


def kukla():
    m = Model('kukla')
    # Taban: ağır lastik ayak, çelik plaka, sarı siyah kenar
    m.b('base', 26, 0, 1.4, -13, 13, 'rubber')
    m.b('base', 22, 1.4, 2.2, -11, 11, 'dsteel')
    for i in range(6):
        m.b('base', 26.4, .3, 1.2, -12.4 + i * 4.4, -12.4 + i * 4.4 + 2.2, 'yellow')
    m.pair('base', 7.5, 9, 2.2, 3.0, 7.5, 9, 'steel')
    m.pair('base', 7.5, 9, 2.2, 3.0, -9, -7.5, 'steel')
    # Bacaklar: mavi, kol bacak bölgesi
    m.pair('limb', .7, 8.6, 2.2, GOVDE - .4, -4.2, 4.2, 'blue')
    m.pair('limb', .5, 8.8, 11.0, 14.2, -4.6, 4.6, 'dblue')
    m.pair('limb', .5, 8.8, 2.2, 5.0, -4.6, 5.4, 'dblue')
    # Bölge sınırı: gece de parlayan ince şerit
    m.b('line', 18.6, GOVDE - .4, GOVDE + .4, -4.8, 4.8, 'glowline', glow=True)
    # Gövde
    m.b('body', 18.4, GOVDE + .4, KAFA - .5, -4.6, 4.6, 'foam')
    m.b('body', 19.2, GOVDE + 1.6, GOVDE + 4.2, -5.0, 5.0, 'dfoam')
    m.b('body', 19.0, KAFA - 6.4, KAFA - 4.2, -4.9, 4.9, 'dfoam')
    # Kollar: yanlarda kısa ve bitişik, isabet kutusunun içinde kalır
    m.pair('body', 9.2, 13.6, KAFA - 15.5, KAFA - .9, -3.8, 3.8, 'foam')
    m.pair('body', 9.4, 13.9, KAFA - 15.9, KAFA - 12.6, -4.1, 4.1, 'dfoam')
    halka(m, 'body', 0, GOVDE + 14.6, -4.6, -1, (2.2, 4.4, 6.6, 8.6), ('hot', 'white', 'hot', 'white'), kalin=.7)
    halka(m, 'body', 0, GOVDE + 14.6, 4.6, 1, (2.2, 4.4, 6.6, 8.6), ('hot', 'white', 'hot', 'white'), kalin=.7)
    halka(m, 'mark', 0, GOVDE + 14.6, -5.3, -1, (1.5,), ('glowhead',), kalin=.2)
    halka(m, 'mark', 0, GOVDE + 14.6, 5.3, 1, (1.5,), ('glowhead',), kalin=.2)
    m.b('line', 19.0, KAFA - .4, KAFA + .4, -4.9, 4.9, 'glowline', glow=True)
    # Boyun ve kafa: kırmızı kask, önde ve arkada beyaz hedef
    m.b('head', 7.5, KAFA + .4, KAFA + 2.4, -3.6, 3.6, 'dfoam')
    m.b('head', 15.2, KAFA + 2.4, 70.4, -7.6, 7.6, 'hot')
    m.b('head', 13.0, 70.4, 71.8, -6.4, 6.4, 'hot')
    m.b('head', 15.9, KAFA + 5.4, KAFA + 6.6, -8.0, 8.0, 'dfoam')
    halka(m, 'head', 0, KAFA + 9.4, -7.6, -1, (2.2, 4.0, 5.6), ('white', 'hot', 'white'), kalin=.8)
    halka(m, 'head', 0, KAFA + 9.4, 7.6, 1, (2.2, 4.0, 5.6), ('white', 'hot', 'white'), kalin=.8)
    halka(m, 'mark', 0, KAFA + 9.4, -8.4, -1, (2.2,), ('glowhead',), kalin=.2)
    halka(m, 'mark', 0, KAFA + 9.4, 8.4, 1, (2.2,), ('glowhead',), kalin=.2)
    return m


ESYA_KONUM = {
    'rk7_rocket': {
        'firstperson_righthand': {'rotation': [34, -28, 0], 'translation': [.6, 3.4, 0], 'scale': [.62] * 3},
        'thirdperson_righthand': {'rotation': [-20, 0, 0], 'translation': [0, 3.4, 1.2], 'scale': [.72] * 3},
        'gui': {'rotation': [60, -50, 0], 'translation': [0, 0, 0], 'scale': [1.12] * 3},
        'ground': {'translation': [0, 2, 0], 'scale': [.5] * 3},
        'fixed': {'rotation': [0, 90, 0], 'scale': [1.0] * 3},
    },
    'target_dummy': {
        'firstperson_righthand': {'rotation': [4, 158, 0], 'translation': [.8, 3.4, -.5], 'scale': [.20] * 3},
        'thirdperson_righthand': {'rotation': [75, 135, 0], 'translation': [0, 2.8, 1.8], 'scale': [.19] * 3},
        'gui': {'rotation': [16, 152, 0], 'translation': [0, .1, 0], 'scale': [.315] * 3},
        'ground': {'rotation': [0, 180, 0], 'translation': [0, 2.6, 0], 'scale': [.17] * 3},
        'fixed': {'rotation': [0, 180, 0], 'scale': [.33] * 3},
    },
}


def cephane_konum(gui):
    return {
        'firstperson_righthand': {'rotation': [6, -40, 4], 'translation': [1.2, 3.2, 1.0], 'scale': [round(gui * .42, 3)] * 3},
        'thirdperson_righthand': {'rotation': [70, 0, 0], 'translation': [0, 3.0, 1.4], 'scale': [round(gui * .32, 3)] * 3},
        'gui': {'rotation': [22, 38, 0], 'translation': [0, 0, 0], 'scale': [gui] * 3},
        'ground': {'translation': [0, 2.2, 0], 'scale': [round(gui * .42, 3)] * 3},
        'fixed': {'rotation': [0, 180, 0], 'scale': [gui] * 3},
    }


def yaz(kok):
    isler = [(ad, fn, 9.0) for ad, fn in CEPHANE.items()] + [('target_dummy', kukla, 1.4)]
    for ad, fn, yogunluk in isler:
        eski = kit.D
        kit.D = yogunluk
        m = fn(); m.bake().save(f'{kok}/textures/block/gun/{ad}_esya.png', optimize=True)
        if ad == 'target_dummy':
            m.write_txt(f'{kok}/gunmodel/kukla.txt')
        else:
            lo, hi = m.bounds()
            boy = math.hypot(float(hi[1] - lo[1]) * .93, float(hi[0] - lo[0]) * .5)
            ESYA_KONUM[ad] = cephane_konum(round(min(14.2 / boy, 12.6 / float(hi[0] - lo[0])), 3))
        yol = f'{kok}/models/item/{ad}.json'
        n = m.write_item(yol, f'barrelworks:block/gun/{ad}_esya')
        kit.D = eski
        konum(yol, ad)
        print(ad, len(m.boxes), 'kutu,', n, 'eşya parçası, atlas', m.size)
    konum(f'{kok}/models/item/rk7_rocket.json', 'rk7_rocket')


def konum(yol, ad):
    import json
    d = json.load(open(yol))
    for k, v in ESYA_KONUM[ad].items():
        v = dict(v)
        if v.get('scale') is None:
            v['scale'] = d['display'][k]['scale']
        d['display'][k] = v
    d['display']['firstperson_lefthand'] = d['display']['firstperson_righthand']
    d['display']['thirdperson_lefthand'] = d['display']['thirdperson_righthand']
    json.dump(d, open(yol, 'w'), separators=(',', ':'))
