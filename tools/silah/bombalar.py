"""Bombalar ve nöbetçi taret. uret.py çağırır."""
import json, math
import kit
from kit import Model, MATS
import parcalar

MATS.update({
    'glas': ((92, 128, 74), .04, .05, .30, .12),
    'dglas': ((62, 90, 52), .04, .05, .26, .10),
    'fuel': ((214, 142, 44), .03, .04, .20, .0),
    'rag': ((206, 196, 172), .14, .06, .16, .0),
    'burnt': ((74, 56, 44), .16, .06, .14, .0),
    'ember': ((255, 148, 40), .02, .0, .0, .0),
    'eye': ((255, 64, 40), .0, .0, .0, .0),
})


def sekiz(m, r, y0, y1, mat, x=0., z=0., part='body', **k):
    """Dik duran sekizgen gövde."""
    s = r * .56
    t = r * .82
    m.bx(part, x - r, x + r, y0, y1, z - s, z + s, mat, **k)
    m.bx(part, x - s, x + s, y0 + .002, y1 - .002, z - r, z + r, mat, **k)
    m.bx(part, x - t, x + t, y0 + .004, y1 - .004, z - t, z + t, mat, **k)


def tapa(m, y, uzun):
    """Ateşleme başlığı, emniyet kolu ve pim halkası."""
    sekiz(m, .46, y, y + .55, 'dsteel')
    sekiz(m, .34, y + .55, y + .95, 'steel')
    m.bx('body', -.30, 1.02, y + .95, y + 1.12, -.26, .26, 'alu')
    m.bx('body', .92, 1.10, y - uzun, y + 1.12, -.26, .26, 'alu')
    m.bx('body', 1.04, 1.30, y - uzun - .10, y - uzun + .12, -.26, .26, 'alu')
    # Halka: başlığın öbür yanında asılı
    r = .52; e = .13; cx = -.86; cy = y + .40
    m.bx('body', -.50, -.30, y + .68, y + .80, -.07, .07, 'brass')
    m.bx('body', cx - r, cx + r, cy + r - e, cy + r, -.07, .07, 'brass')
    m.bx('body', cx - r, cx + r, cy - r, cy - r + e, -.07, .07, 'brass')
    m.bx('body', cx - r, cx - r + e, cy - r + e, cy + r - e, -.07, .07, 'brass')
    m.bx('body', cx + r - e, cx + r, cy - r + e, cy + r - e, -.07, .07, 'brass')


def parca():
    m = Model('parca')
    for r, a, b in ((.80, 0, .35), (1.22, .35, .90), (1.46, .90, 2.30), (1.22, 2.30, 2.85), (.80, 2.85, 3.20)):
        sekiz(m, r, a, b, 'olive')
    for y in (1.18, 1.72):
        sekiz(m, 1.475, y, y + .13, 'dolive')
    for i in range(4):
        x = -1.0 + i * .667
        for z in (-1.47, 1.35): m.bx('body', x - .05, x + .05, .95, 2.25, z, z + .12, 'dolive')
        for z in (-1.47, 1.35): m.bx('body', z, z + .12, .95, 2.25, x - .05, x + .05, 'dolive')
    sekiz(m, .92, 2.90, 3.05, 'yellow')
    tapa(m, 3.20, 1.7)
    return m


def flas():
    m = Model('flas')
    sekiz(m, 1.12, 0, .55, 'dsteel')
    sekiz(m, .92, .55, 3.35, 'alu')
    sekiz(m, 1.12, 3.35, 3.85, 'dsteel')
    # Işığın çıktığı delikler
    for y in (.95, 1.75, 2.55):
        for a, b in ((-.30, .30),):
            m.bx('body', a, b, y, y + .46, -.95, .95, 'dark')
            m.bx('body', -.95, .95, y, y + .46, a, b, 'dark')
    sekiz(m, .94, 3.12, 3.28, 'white')
    tapa(m, 3.85, 2.1)
    return m


def sis():
    m = Model('sis')
    sekiz(m, 1.10, 0, .18, 'dsteel')
    sekiz(m, 1.16, .18, 3.95, 'steel')
    sekiz(m, 1.18, 1.05, 1.75, 'white')
    sekiz(m, 1.18, 2.95, 3.12, 'white')
    sekiz(m, 1.10, 3.95, 4.15, 'dsteel')
    tapa(m, 4.15, 2.3)
    return m


def yakici():
    m = Model('yakici')
    sekiz(m, 1.18, 0, .20, 'dglas')
    sekiz(m, 1.14, .20, 2.05, 'fuel')
    sekiz(m, 1.20, 2.05, 2.85, 'glas')
    sekiz(m, .92, 2.85, 3.20, 'glas')
    sekiz(m, .60, 3.20, 3.55, 'glas')
    sekiz(m, .42, 3.55, 4.75, 'glas')
    sekiz(m, .52, 4.60, 4.82, 'dglas')
    # Etiket
    m.bx('body', -.62, .62, .85, 1.75, -1.17, -1.14, 'rag')
    m.bx('body', -.36, .36, 1.20, 1.42, -1.19, -1.16, 'burnt')
    # Bez fitil: ağızdan çıkıp yana sarkar
    m.bx('body', -.30, .30, 4.82, 5.35, -.26, .26, 'rag')
    m.bx('body', -.10, .74, 5.20, 5.60, -.24, .24, 'rag')
    m.bx('body', .52, .86, 4.55, 5.30, -.22, .22, 'rag')
    m.bx('body', .50, .88, 4.25, 4.60, -.23, .23, 'burnt')
    m.bx('body', .56, .82, 4.10, 4.27, -.16, .16, 'ember', glow=True)
    return m


def taret():
    """Nöbetçi taret. 40 birim bir blok; taban blokun ortasında, namlu -z yönünde. Baş (0, 27, 0) çevresinde döner."""
    m = Model('taret')
    # Taban plakası ve üç ayak
    sekiz(m, 9.5, 0, 1.6, 'dsteel', part='base')
    sekiz(m, 7.6, 1.6, 2.8, 'poly', part='base')
    for x, z in ((-13.5, -13.5), (13.5, -13.5), (-13.5, 13.5), (13.5, 13.5)):
        m.bx('base', x - 3, x + 3, 0, 1.2, z - 3, z + 3, 'rubber')
        m.bx('base', x - 2, x + 2, 1.2, 3.0, z - 2, z + 2, 'steel')
        m.bx('base', min(x, x * .45), max(x, x * .45), 1.4, 3.2, z * .72 - 1.5, z * .72 + 1.5, 'dsteel')
        m.bx('base', x * .72 - 1.5, x * .72 + 1.5, 1.41, 3.21, min(z, z * .45), max(z, z * .45), 'dsteel')
    for i in range(4):
        m.bx('base', -9.55 + i * 5.2, -7.0 + i * 5.2, .3, 1.3, -9.62, -9.4, 'yellow')
        m.bx('base', -9.55 + i * 5.2, -7.0 + i * 5.2, .3, 1.3, 9.4, 9.62, 'yellow')
    sekiz(m, 4.2, 2.8, 16.5, 'steel', part='base')
    sekiz(m, 4.9, 6.0, 7.2, 'dsteel', part='base')
    sekiz(m, 5.6, 14.6, 16.5, 'dsteel', part='base')
    # Dönen çatal
    sekiz(m, 6.2, 16.5, 18.6, 'olive', part='yaw')
    m.bx('yaw', -8.4, 8.4, 18.2, 20.2, -3.4, 3.4, 'olive')
    m.pair('yaw', 6.6, 8.4, 20.2, 29.6, -3.4, 3.4, 'olive')
    m.pair('yaw', 8.4, 9.2, 25.0, 29.0, -2.0, 2.0, 'steel')
    # Cephane kutusu, sağ yanda
    m.bx('yaw', 9.2, 15.4, 18.0, 27.0, -4.2, 5.6, 'dolive')
    m.bx('yaw', 9.0, 15.6, 26.4, 27.8, -4.4, 5.8, 'olive')
    m.bx('yaw', 11.4, 13.4, 27.8, 28.6, -2.0, 3.4, 'dsteel')
    m.bx('yaw', 15.4, 15.6, 21.4, 23.6, -2.6, 4.0, 'yellow')
    # Baş: gövde, namlu, göz
    m.cb('head', 11.6, 23.0, 32.2, -8.0, 9.0, 'olive', c=.9)
    m.b('head', 9.0, 32.2, 33.2, -5.0, 7.0, 'dolive')
    m.b('head', 10.4, 24.2, 31.0, 9.0, 10.8, 'dsteel')
    for i in range(4):
        m.pair('head', 5.75, 5.95, 25.0, 30.6, 1.0 + i * 1.8, 1.9 + i * 1.8, 'dark')
    m.b('head', 5.6, 24.4, 29.4, -10.6, -8.0, 'dsteel')
    m.cyl('head', 1.25, -25.0, -10.6, 'dsteel', y=26.9)
    m.cyl('head', 1.9, -16.0, -10.6, 'steel', y=26.9)
    m.cyl('head', 1.75, -27.6, -24.2, 'poly', y=26.9)
    for z in (-26.9, -25.8):
        m.bx('head', -1.9, 1.9, 26.4, 27.4, z, z + .5, 'dark')
    m.bx('head', -4.9, -1.3, 29.6, 32.6, -9.3, -8.0, 'poly')
    m.bx('head', -4.3, -1.9, 30.1, 32.1, -9.5, -9.2, 'glass')
    m.bx('head', 1.9, 4.5, 30.0, 32.2, -9.2, -8.0, 'poly')
    m.bx('head', 2.4, 4.0, 30.4, 31.8, -9.4, -9.1, 'eye', glow=True)
    # Şerit: kutudan gövdeye
    for i in range(4):
        m.bx('head', 5.8 + i * 1.0, 6.6 + i * 1.0, 27.6 - i * .15, 29.2 - i * .15, -1.2, 1.4, 'brass')
    m.bx('head', 3.2, 3.6, 33.2, 39.0, 5.0, 5.4, 'dark')
    m.bx('head', 3.0, 3.8, 39.0, 39.8, 4.8, 5.6, 'red')
    return m


BOMBALAR = {
    'frag_grenade': (parca, (20, 32, 0), 13.4, 9), 'flashbang': (flas, (20, 32, 0), 14.0, 9),
    'smoke_grenade': (sis, (20, 32, 0), 14.0, 9), 'molotov': (yakici, (20, 32, 0), 14.4, 9),
}


def yaz(kok, esya):
    eski = kit.D
    for ad, (fn, egim, gui, yogun) in BOMBALAR.items():
        kit.D = yogun; m = fn(); esya(ad, m, parcalar.konum(m, egim, gui))
        print(ad, len(m.boxes), 'kutu, atlas', m.size)
    kit.D = 2.2
    m = taret(); m.bake()
    esya('sentry_turret', m, parcalar.konum(m, (22, 142, 0), 15.0))
    m.write_txt(f'{kok}/gunmodel/taret.txt')
    print('taret', len(m.boxes), 'kutu, atlas', m.size)
    kit.D = eski
    json.dump({'textures': {'particle': 'minecraft:block/iron_block'}}, open(f'{kok}/models/block/sentry_turret.json', 'w'), indent=1)
    json.dump({'variants': {'': {'model': 'barrelworks:block/sentry_turret'}}}, open(f'{kok}/blockstates/sentry_turret.json', 'w'), indent=1)
