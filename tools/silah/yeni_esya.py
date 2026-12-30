"""0.7.0'ın eşyaları ve blokları. uret.py çağırır. Eşyaların ölçüsü serbesttir; bloklarda 16 birim bir blok, ön yüz -z."""
import json
import numpy as np, math
import kit
from kit import Model, MATS
import parcalar
from bombalar import sekiz

MATS.update({
    'canvas': ((150, 134, 96), .14, .10, .20, .0),
    'dcanvas': ((118, 104, 74), .14, .10, .20, .0),
    'sack': ((172, 150, 106), .16, .16, .24, .0),
    'dsack': ((140, 120, 82), .16, .14, .22, .0),
    'leaf': ((74, 98, 48), .24, .26, .10, .0),
    'dleaf': ((48, 68, 34), .24, .22, .10, .0),
    'twig': ((112, 90, 56), .18, .14, .10, .0),
    'medic': ((176, 44, 40), .07, .06, .20, .0),
    'cross': ((240, 238, 230), .03, .02, .08, .0),
    'lens': ((58, 150, 112), .0, .0, .0, .0),
    'serum': ((255, 190, 66), .0, .0, .0, .0),
    'clear': ((178, 206, 214), .02, .0, .16, .0),
    'orange': ((226, 112, 34), .05, .05, .18, .0),
    'pages': ((228, 218, 192), .05, .02, .10, .0),
    'p_desert': ((196, 160, 104), .05, .04, .18, .0), 'p_forest': ((72, 94, 52), .05, .04, .18, .0), 'p_snow': ((226, 232, 236), .03, .03, .12, .0),
    'p_city': ((120, 134, 150), .05, .04, .18, .0), 'p_ember': ((176, 40, 34), .05, .04, .18, .0), 'p_gold': ((236, 180, 62), .03, .04, .30, .0),
})


def bicak():
    m = Model('bicak')
    # namlu: sırtı testereli, ucu eğimli
    m.b('body', .28, .0, 1.35, -9.0, -.6, 'alu'); m.b('body', .16, -.42, .2, -8.6, -.6, 'chrome')
    m.b('body', .26, .15, 1.05, -9.9, -8.8, 'alu'); m.b('body', .22, .3, .8, -10.6, -9.8, 'alu'); m.b('body', .14, -.1, .4, -9.5, -8.5, 'chrome')
    for i in range(5): m.b('body', .30, 1.3, 1.55, -4.6 + i * .7, -4.25 + i * .7, 'steel')
    m.b('body', .32, .55, .85, -7.6, -1.6, 'steel')
    m.b('body', .9, -1.0, 1.75, -.7, -.2, 'dsteel')
    m.cb('body', .95, -.35, 1.2, -.2, 5.2, 'poly', .2, paint=[('side', .4 + i * .8, -9, .6 + i * .8, 9, .6) for i in range(6)])
    m.b('body', 1.05, -.45, 1.3, 5.1, 5.8, 'dsteel')
    return m


def saglik():
    m = Model('saglik')
    m.b('body', 8.6, 0, 5.8, -2.4, 2.4, 'medic'); m.b('body', 8.8, 5.5, 6.3, -2.6, 2.6, 'dsteel'); m.b('body', 8.8, 0, .5, -2.6, 2.6, 'dsteel')
    m.pair('body', 4.2, 4.5, 0, 6.2, -2.6, 2.6, 'dsteel')
    for z in (-2.62, 2.46): m.b('body', 1.3, 1.1, 4.9, z, z + .16, 'cross'); m.b('body', 3.8, 2.35, 3.65, z - .004, z + .164, 'cross')
    m.b('body', 3.2, 7.1, 7.6, -.4, .4, 'poly'); m.pair('body', 1.2, 1.6, 6.2, 7.3, -.4, .4, 'poly')
    m.pair('body', 2.2, 3.0, 5.1, 6.5, -2.9, -2.4, 'chrome')
    return m


def igne():
    m = Model('igne')
    m.cyl('body', .95, -3.6, 3.0, 'clear'); m.cyl('body', .78, -3.0, 2.2, 'serum', item=True); m.cyl('body', 1.12, 2.8, 5.0, 'orange'); m.cyl('body', .5, 5.0, 5.6, 'dsteel')
    m.cyl('body', 1.12, -4.4, -3.4, 'poly'); m.cyl('body', .6, -5.2, -4.4, 'steel'); m.cyl('body', .12, -7.8, -5.2, 'chrome')
    m.bx('body', -.5, .5, .93, 1.02, -2.6, 1.8, 'cross'); m.bx('body', -.34, .34, 1.0, 1.06, -1.0, 1.4, 'orange')
    m.bx('body', .92, 1.3, -.2, .2, 1.2, 4.4, 'steel')
    return m


def gozluk():
    m = Model('gozluk')
    m.b('body', 7.0, -1.4, 1.6, 1.0, 2.0, 'poly'); m.b('body', 2.4, 1.4, 3.6, .8, 1.8, 'dsteel')
    for s in (-1, 1):
        m.cyl('body', 1.42, -3.6, 1.2, 'poly', x=s * 1.75); m.cyl('body', 1.6, -4.2, -3.2, 'dsteel', x=s * 1.75); m.cyl('body', 1.22, -4.26, -4.1, 'glow_green', x=s * 1.75)
        m.cyl('body', 1.5, -1.6, -1.1, 'steel', x=s * 1.75); m.cyl('body', 1.2, 1.2, 2.3, 'rubber', x=s * 1.75)
    m.b('body', 1.0, -.5, .7, -2.6, .8, 'dsteel'); m.b('body', 1.6, .9, 1.7, -1.4, .6, 'poly'); m.bx('body', .3, .6, 1.68, 1.8, -1.0, -.7, 'rdot', glow=True)
    m.pair('body', 3.4, 4.4, -.7, 1.2, 1.4, 6.4, 'canvas'); m.b('body', 8.8, -.7, 1.2, 6.2, 6.8, 'canvas')
    return m


def maske():
    m = Model('maske')
    m.cb('body', 6.6, -2.6, 3.4, -1.0, 2.4, 'rubber', .5); m.cb('body', 4.6, -3.8, -.4, -2.2, 1.4, 'rubber', .5)
    for s in (-1, 1):
        m.cyl('body', 1.42, -1.5, -.8, 'dsteel', x=s * 1.65, y=1.4); m.cyl('body', 1.12, -1.56, -1.4, 'glass', x=s * 1.65, y=1.4)
        m.bx('body', s * 2.1, s * 4.4, -3.6, -1.4, -2.4, .4, 'dolive', rot=('y', s * 24, (s * 2.1, 0, -1)))
        m.bx('body', s * 3.1, s * 4.0, 1.0, 2.0, 1.0, 6.0, 'dcanvas'); m.bx('body', s * 2.6, s * 3.5, -2.2, -1.2, 1.0, 5.6, 'dcanvas')
    m.cyl('body', 1.1, -3.4, -2.0, 'dsteel', y=-2.2); m.cyl('body', .8, -3.46, -3.3, 'dark', y=-2.2)
    for i in range(3): m.b('body', 1.5, -2.9 + i * .6, -2.65 + i * .6, -3.5, -3.4, 'steel')
    m.b('body', 7.4, -2.0, 2.0, 5.6, 6.2, 'dcanvas')
    return m


def durbun():
    m = Model('durbun')
    for s in (-1, 1):
        m.cyl('body', 1.55, -1.6, 2.6, 'dolive', x=s * 2.0); m.cyl('body', 1.95, -4.6, -1.4, 'dolive', x=s * 2.0); m.cyl('body', 2.08, -5.2, -4.4, 'rubber', x=s * 2.0); m.cyl('body', 1.6, -5.26, -5.1, 'lens', x=s * 2.0)
        m.cyl('body', 1.2, 2.6, 4.2, 'rubber', x=s * 2.0); m.cyl('body', .86, 4.16, 4.26, 'glass', x=s * 2.0)
    m.b('body', 2.0, -.7, .8, -2.2, 1.6, 'dsteel'); m.cyl('body', .5, -.6, 2.0, 'steel', y=1.1)
    m.b('body', 1.5, .7, 1.7, -3.6, -1.6, 'poly'); m.bx('body', -.4, .4, .9, 1.5, -3.66, -3.55, 'rglass'); m.bx('body', .2, .5, 1.68, 1.8, -2.4, -2.1, 'rdot', glow=True)
    return m


def onarim():
    m = Model('onarim')
    m.b('body', 9.0, 0, 3.8, -2.6, 2.6, 'dolive'); m.b('body', 9.2, 3.5, 4.5, -2.8, 2.8, 'olive'); m.b('body', 9.2, 0, .4, -2.8, 2.8, 'olive')
    m.pair('body', 2.4, 3.2, 2.8, 4.2, -3.0, -2.6, 'steel'); m.b('body', 3.4, 5.2, 5.7, -.4, .4, 'dsteel'); m.pair('body', 1.3, 1.7, 4.4, 5.4, -.4, .4, 'dsteel')
    # kapağa bağlı anahtar ve fırça
    m.b('body', .7, 4.5, 4.9, -2.0, 1.6, 'chrome', rot=('y', 62, (0, 0, 0))); m.bx('body', -3.4, -2.0, 4.5, 4.95, .4, 1.8, 'chrome', rot=('y', 10, (-2.7, 0, 1.1)))
    m.bx('body', 1.6, 3.6, 4.5, 5.1, -1.9, -1.2, 'rwood'); m.bx('body', 3.5, 4.3, 4.5, 5.2, -2.0, -1.1, 'brass')
    m.b('body', 2.6, 1.3, 2.7, -2.66, -2.6, 'yellow')
    return m


def boya(mat):
    def yap():
        m = Model('boya')
        sekiz(m, 1.9, 0, .4, 'steel'); sekiz(m, 1.85, .4, 6.4, 'alu'); sekiz(m, 1.88, 1.5, 5.2, mat); sekiz(m, 1.6, 6.4, 6.8, 'steel'); sekiz(m, 1.0, 6.8, 7.3, 'steel')
        sekiz(m, .7, 7.3, 8.3, 'cross' if mat != 'cross' else 'dsteel'); m.bx('body', -.2, .2, 7.7, 8.0, -.9, -.6, mat)
        m.bx('body', -1.0, 1.0, 2.6, 4.0, -1.92, -1.86, 'cross'); m.bx('body', -.6, .6, 3.0, 3.6, -1.96, -1.9, mat)
        return m
    return yap


def kumanda():
    m = Model('kumanda')
    m.cb('body', 3.0, 0, 7.4, -1.0, 1.0, 'poly', .3); m.b('body', 3.1, 2.4, 2.7, -1.04, 1.04, 'dsteel')
    m.b('body', 1.5, 4.2, 5.7, -1.4, -.9, 'dsteel'); m.b('body', 1.1, 4.4, 5.5, -1.7, -1.3, 'red')
    m.bx('body', -1.0, -.6, 6.4, 6.8, -1.1, -.98, 'glow_green', glow=True); m.bx('body', .5, 1.0, 6.3, 6.9, -1.1, -.98, 'rdot', glow=True)
    m.bx('body', .8, 1.2, 7.3, 11.6, .1, .5, 'dsteel'); m.bx('body', .7, 1.3, 11.4, 11.9, .0, .6, 'red')
    for i in range(3): m.b('body', 2.0, .7 + i * .5, .9 + i * .5, -1.06, -1.0, 'dark')
    return m


def kirk():
    """40 mm: iki tombul mermi, sarı burun."""
    m = Model('kirk')
    for x, z in ((-1.5, .5), (1.5, -.5)):
        sekiz(m, 1.42, 0, .3, 'copper', x=x, z=z); sekiz(m, 1.32, .3, 2.5, 'brass', x=x, z=z); sekiz(m, 1.38, 2.5, 2.8, 'dsteel', x=x, z=z)
        sekiz(m, 1.24, 2.8, 4.6, 'olive', x=x, z=z); sekiz(m, 1.08, 4.6, 5.3, 'yellow', x=x, z=z); sekiz(m, .76, 5.3, 5.8, 'yellow', x=x, z=z); sekiz(m, .4, 5.8, 6.1, 'yellow', x=x, z=z)
        sekiz(m, 1.26, 3.3, 3.55, 'yellow', x=x, z=z)
    return m


def rehber():
    m = Model('rehber')
    m.b('body', 6.4, 0, .4, -4.4, 4.4, 'dolive'); m.b('body', 6.4, 1.7, 2.1, -4.4, 4.4, 'dolive'); m.bx('body', -3.3, -2.8, 0, 2.1, -4.4, 4.4, 'olive')
    m.bx('body', -2.9, 3.0, .4, 1.7, -4.1, 4.1, 'pages')
    m.bx('body', -1.6, 1.8, 2.08, 2.2, -2.4, -1.7, 'brass'); m.bx('body', -1.2, 1.4, 2.08, 2.2, .4, 2.8, 'steel'); m.bx('body', .9, 1.4, 2.1, 2.25, .1, 3.1, 'dsteel'); m.bx('body', 1.8, 2.4, 1.6, 2.3, -4.7, -3.0, 'medic')
    return m


def parasut_canta():
    m = Model('parasut')
    m.cb('body', 7.0, 0, 9.0, -1.2, 2.6, 'canvas', .5); m.cb('body', 6.0, 1.2, 7.4, 2.5, 3.9, 'dcanvas', .4); m.b('body', 6.4, 8.0, 9.6, -.8, 2.2, 'dcanvas')
    m.pair('body', 1.7, 2.7, -.2, 9.4, -2.2, -1.2, 'dcanvas'); m.b('body', 6.8, 5.6, 6.4, -2.4, -1.9, 'dcanvas'); m.b('body', 1.2, 5.4, 6.6, -2.7, -2.2, 'steel')
    m.bx('body', 3.4, 4.0, 5.0, 7.0, -2.6, -1.8, 'red'); m.bx('body', 3.2, 4.2, 4.2, 5.1, -2.6, -1.8, 'red')
    for y in (2.0, 5.0): m.b('body', 6.1, y, y + .5, 3.85, 4.05, 'dolive')
    return m


def yelek():
    m = Model('yelek')
    m.cb('body', 8.4, 0, 9.4, -1.8, 1.8, 'dfabric', .4); m.pair('body', 1.8, 3.6, 9.2, 11.0, -1.6, 1.6, 'dfabric')
    for i in range(3):
        x = -3.9 + i * 2.7
        m.bx('body', x, x + 2.3, .8, 4.4, -2.9, -1.7, 'fabric'); m.bx('body', x - .06, x + 2.36, 3.7, 4.7, -3.0, -1.7, 'canvas'); m.bx('body', x + .8, x + 1.5, 3.2, 3.8, -3.1, -2.9, 'dsteel')
    for i in range(6): m.bx('body', -3.7 + i * 1.25, -2.9 + i * 1.25, 5.6, 7.9, -2.4, -1.7, 'brass')
    m.b('body', 8.0, 6.3, 7.2, -2.55, -1.7, 'canvas')
    return m


def kamuflaj(parca):
    def yap():
        m = Model('kamuflaj')
        import random
        r = random.Random(parca)
        if parca == 'hood':
            m.cb('body', 7.4, 0, 7.4, -3.4, 3.8, 'dleaf', .7); m.b('body', 4.8, .6, 5.4, -3.6, -3.2, 'dark'); alan = ((-3.8, 3.8), (0, 7.6), (-3.8, 4.0))
        elif parca == 'jacket':
            m.cb('body', 7.4, 0, 9.4, -2.0, 2.0, 'dleaf', .5); m.pair('body', 3.6, 6.0, 1.2, 9.2, -1.7, 1.7, 'dleaf'); alan = ((-6, 6), (0, 9.4), (-2.2, 2.2))
        else:
            m.b('body', 6.6, 7.4, 9.6, -1.9, 1.9, 'dcanvas'); m.pair('body', .3, 3.3, 0, 7.6, -1.8, 1.8, 'dleaf'); alan = ((-3.4, 3.4), (0, 7.8), (-2.0, 2.0))
        n = 30
        for i in range(n):
            # yapraklar yüzeylerden taşar
            z = r.choice(alan[2]); x = r.uniform(*alan[0]); y = r.uniform(alan[1][0] + .4, alan[1][1])
            if parca == 'hood' and z < 0 and abs(x) < 2.6 and y < 5.6: continue
            g, h = r.uniform(.8, 1.6), r.uniform(.9, 2.0)
            m.bx('body', x - g / 2, x + g / 2, y - h, y, z - .22, z + .22, r.choice(('leaf', 'leaf', 'dleaf', 'twig')), rot=('z', r.uniform(-28, 28), (x, y, z)))
        return m
    return yap


ESYA = {
    'combat_knife': (bicak, (18, -52, 24), 15.4, 7), 'medkit': (saglik, (20, 32, 0), 13.2, 6), 'adrenaline': (igne, (24, -46, 26), 15.6, 7), 'night_goggles': (gozluk, (18, 212, 0), 13.0, 6),
    'gas_mask': (maske, (12, 208, 0), 13.0, 6), 'binoculars': (durbun, (26, 214, 0), 13.0, 6), 'repair_kit': (onarim, (24, 212, 0), 13.4, 6), 'detonator': (kumanda, (12, 208, 14), 15.0, 7),
    'field_guide': (rehber, (56, 24, 0), 13.6, 6), 'parachute': (parasut_canta, (16, 212, 0), 13.0, 6), 'ammo_vest': (yelek, (14, 206, 0), 13.4, 6),
    'camo_hood': (kamuflaj('hood'), (12, 208, 0), 12.6, 6), 'camo_jacket': (kamuflaj('jacket'), (12, 204, 0), 13.6, 6), 'camo_trousers': (kamuflaj('trousers'), (12, 204, 0), 13.6, 6),
    'paint_remover': (boya('cross'), (18, 206, 0), 14.0, 7),
}
for _b in ('desert', 'forest', 'snow', 'city', 'ember', 'gold'): ESYA['paint_' + _b] = (boya('p_' + _b), (18, 206, 0), 14.0, 7)

# Elde yanı veya yüzü görünsün diye ayrı duruş
ELDE = {'combat_knife': {'rotation': [38, 58, 0], 'translation': [.2, 3.9, 0]}, 'detonator': {'rotation': [8, 158, 4]}}


# --- Bloklar

def cuval(ust):
    """Üst üste iki sıra kum torbası; ust ikinci sıranın kaymasıdır, yan yana ve üst üste dizilince örgü olur."""
    m = Model('cuval')
    for k, y in enumerate((0, 5.33, 10.66)):
        kay = 0 if (k + ust) % 2 == 0 else 4
        x = -8 - (4 if kay else 0)
        while x < 8:
            a, b = max(-8, x + .12), min(8, x + 7.88)
            if b - a > .6:
                mat = 'sack' if (int(x + 20) // 4 + k) % 3 else 'dsack'
                m.bx('body', a, b, y + .10, y + 5.2, -4.6, 4.6, mat); m.bx('body', a + .3, b - .3, y + .5, y + 4.9, -5.2, 5.2, mat)
                m.bx('body', a + .5, b - .5, y, y + 5.34, -3.9, 3.9, mat)
                if b - a > 7: m.bx('body', b - 1.3, b - .9, y + .3, y + 5.0, -5.3, 5.3, 'dcanvas')
            x += 8
    return m


def tel():
    """Dikenli tel: iki ayak arasında helezon."""
    m = Model('tel')
    for x in (-7.2, 7.2):
        for a in (28, -28): m.bx('body', x - .5, x + .5, -.6, 13.4, -.5, .5, 'wood', rot=('x', a, (x, 6.4, 0)))
    n = 5
    for i in range(n):
        x = -6.4 + i * 3.2; R = 5.0; cy = 6.2
        for k in range(8):
            a = math.radians(45 * k + i * 9)
            y, z = cy + math.cos(a) * R, math.sin(a) * R
            m.bx('body', x - .16, x + .16, y - .16, y + .16, z - 2.1, z + 2.1, 'steel', rot=('x', 45 * k + i * 9, (x, y, z)))
            if k % 2 == i % 2:
                m.bx('body', x - .8, x + .8, y - .14, y + .14, z - .14, z + .14, 'alu', rot=('y', 40, (x, y, z))); m.bx('body', x - .14, x + .14, y - .8, y + .8, z - .14, z + .14, 'alu', rot=('z', 35, (x, y, z)))
    for y, z in ((1.6, -3.4), (1.6, 3.4), (10.8, 0)): m.bx('body', -8, 8, y - .14, y + .14, z - .14, z + .14, 'dsteel')
    return m


def mayin():
    m = Model('mayin')
    sekiz(m, 4.6, 0, 1.5, 'dolive'); sekiz(m, 4.2, 1.5, 1.9, 'olive'); sekiz(m, 2.4, 1.9, 2.5, 'dsteel'); sekiz(m, 1.7, 2.5, 2.8, 'poly')
    for a in range(0, 360, 45):
        t = math.radians(a); x, z = math.cos(t) * 3.4, math.sin(t) * 3.4
        m.bx('body', x - .35, x + .35, 1.88, 2.1, z - .35, z + .35, 'dsteel')
    m.bx('body', 4.2, 5.6, .5, 1.1, -.5, .5, 'steel')
    return m


def yuk():
    """Uzaktan patlayıcı. Taban y=0 yapıştığı yüzeydir."""
    m = Model('yuk')
    for x in (-3.0, 0, 3.0): m.bx('body', x - 1.4, x + 1.4, 0, 2.8, -4.4, 4.4, 'canvas')
    for z in (-3.0, 2.4): m.bx('body', -4.6, 4.6, -.02, 3.0, z, z + .9, 'poly')
    m.bx('body', -2.4, 2.4, 2.8, 4.4, -1.6, 1.8, 'dsteel'); m.bx('body', -1.8, .4, 4.3, 4.6, -1.0, 1.0, 'glass'); m.bx('body', 1.0, 1.7, 4.3, 4.8, -.9, -.2, 'rdot', glow=True)
    m.bx('body', 1.6, 2.0, 4.3, 8.2, 1.0, 1.4, 'dsteel'); m.bx('body', -2.8, -2.4, 2.7, 3.3, -3.6, 3.4, 'red'); m.bx('body', 2.5, 2.9, 2.7, 3.3, -3.6, 3.4, 'yellow')
    return m


def raf():
    """Silah rafı: duvara dayanır, üç yatay yuvası vardır. Duvar +z yanında."""
    m = Model('raf')
    m.bx('body', -8, 8, 0, 16, 6.8, 8, 'wood'); m.bx('body', -8, -6.6, 0, 16, 6.0, 7.4, 'rwood'); m.bx('body', 6.6, 8, 0, 16, 6.0, 7.4, 'rwood')
    m.bx('body', -8, 8, 15, 16, 6.0, 7.4, 'rwood'); m.bx('body', -8, 8, 0, 1, 6.0, 7.4, 'rwood')
    for y in (2.2, 7.2, 12.2):
        for x in (-4.6, 4.0):
            m.bx('body', x, x + .8, y - .6, y + .2, 3.4, 7.0, 'dsteel'); m.bx('body', x, x + .8, y + .1, y + 1.3, 3.4, 4.0, 'dsteel'); m.bx('body', x - .1, x + .9, y + .1, y + .4, 4.0, 6.8, 'canvas')
    return m


def sandik():
    """Cephane sandığı: zeytin rengi, ip kulplu, damgalı."""
    m = Model('sandik')
    m.bx('body', -7.2, 7.2, .8, 9.4, -5.2, 5.2, 'dolive', paint=[('front', -4.4, 3.0, 4.4, 6.8, (206, 172, 66)), ('front', -4.0, 3.4, 4.0, 6.4, 1.0), ('front', -3.4, 4.5, 3.4, 5.3, (206, 172, 66))])
    m.bx('body', -7.6, 7.6, 9.4, 12.2, -5.6, 5.6, 'olive'); m.bx('body', -7.3, 7.3, 12.2, 12.6, -5.2, 5.2, 'dolive')
    for x in (-6.0, 5.0): m.bx('body', x, x + 1.0, .6, 12.4, -5.75, 5.75, 'dsteel')
    for z in (-4.6, 3.6): m.bx('body', -7.0, 7.0, 0, .9, z, z + 1.0, 'wood')
    for x in (-3.2, 2.2): m.bx('body', x, x + 1.0, 8.4, 10.6, -6.1, -5.5, 'steel')
    for s in (-1, 1): m.bx('body', s * 7.2, s * 8.0, 6.4, 7.0, -2.0, 2.0, 'canvas'); m.bx('body', s * 7.1, s * 7.6, 6.4, 8.2, -2.4, -1.9, 'steel'); m.bx('body', s * 7.1, s * 7.6, 6.4, 8.2, 1.9, 2.4, 'steel')
    return m


def kubbe(kok):
    """Açık paraşüt: on iki dilimli kubbe ve sekiz ip. 40 birim bir blok, taban omuzda. Eğik yüzler kutudan çıkmadığı için köşeleri burada hesaplanır."""
    m = Model('kubbe')
    for i, mat in enumerate(('canvas', 'dolive', 'pages')): m.bx('canopy', i * 20, i * 20 + 12, 0, 12, 0, 12, mat)
    m.bake().save(f'{kok}/textures/block/gun/kubbe.png', optimize=True)
    doku = [m.uv[(i, 'north')] for i in range(3)]
    yuz = []
    def dort(a, b, c, d, uv):
        p = np.array([a, b, c, d], float); n = np.cross(p[1] - p[0], p[2] - p[0])
        if np.linalg.norm(n) < 1e-6: n = np.cross(p[2] - p[0], p[3] - p[0])
        yuz.append((p, n / np.linalg.norm(n), uv))
    kesit = ((3, 119), (24, 117), (44, 110), (60, 98), (70, 82))
    def nokta(r, y, k): t = math.radians(30 * k - 15); return (math.sin(t) * r, y, math.cos(t) * r)
    for k in range(12):
        u0, v0, u1, v1 = doku[k % 2]
        for i in range(len(kesit) - 1):
            (r0, y0), (r1, y1) = kesit[i], kesit[i + 1]; f0, f1 = i / 4, (i + 1) / 4
            uv = (u0, v0 + (v1 - v0) * f0, u1, v0 + (v1 - v0) * f1)
            a, b, c, d = nokta(r1, y1, k), nokta(r0, y0, k), nokta(r0, y0, k + 1), nokta(r1, y1, k + 1)
            # Dış yüz ve iç yüz; ikisi de kendi tarafından görünür.
            dort(d, c, b, a, uv); dort(a, b, c, d, uv)
    for k in range(8):
        t = math.radians(45 * k + 15); ust = np.array([math.sin(t) * 69, 82.5, math.cos(t) * 69]); alt = np.array([math.sin(t) * 5, 0, math.cos(t) * 5])
        yon = (ust - alt) / np.linalg.norm(ust - alt); yan = np.array([math.cos(t), 0, -math.sin(t)]); dik = np.cross(yon, yan); g = .75
        kose = [yan * g * p + dik * g * q for p, q in ((1, 1), (1, -1), (-1, -1), (-1, 1))]
        for i in range(4):
            p, q = kose[i], kose[(i + 1) % 4]; f = [alt + p, ust + p, ust + q, alt + q]
            if np.dot(np.cross(f[1] - f[0], f[2] - f[0]), p + q) < 0: f = f[::-1]
            dort(*f, doku[2])
    with open(f'{kok}/gunmodel/kubbe.txt', 'w', encoding='utf-8') as fh:
        fh.write('# tools/silah/uret.py üretir, elle değiştirmeyin\np canopy\n')
        for p, n, uv in yuz: fh.write('q %s %s %s\n' % (' '.join('%.4g' % t for t in p.ravel()), ' '.join('%.3g' % t for t in n), ' '.join('%.5g' % t for t in uv)))
    print('kubbe', len(yuz), 'yüz, atlas', m.size)


BLOK = {'sandbag_a': (lambda: cuval(0)), 'sandbag_b': (lambda: cuval(1)), 'barbed_wire': tel, 'landmine': mayin, 'remote_charge': yuk, 'gun_rack': raf, 'ammo_crate': sandik}


def yaz(kok, esya):
    eski = kit.D
    for ad, (fn, egim, gui, yogun) in ESYA.items():
        kit.D = yogun; m = fn(); yer = parcalar.konum(m, egim, gui)
        if ad in ELDE: yer['firstperson_righthand'] = {**yer['firstperson_righthand'], **ELDE[ad]}
        esya(ad, m, yer)
    kit.D = 9; m = kirk(); m.bake()
    from esyalar import cephane_konum
    lo, hi = m.bounds(); esya('ammo_40mm', m, cephane_konum(round(min(14.2 / float(hi[1] - lo[1]), 12.6 / float(hi[0] - lo[0])), 3)))
    kit.D = 4
    for ad, fn in BLOK.items():
        m = fn(); m.bake().save(f'{kok}/textures/block/{ad}.png', optimize=True)
        parcalar.blok_yaz(m, f'{kok}/models/block/{ad}.json', f'barrelworks:block/{ad}', sigdir=True)
        print(ad, len(m.boxes), 'kutu, atlas', m.size)
    kit.D = 2.5
    kubbe(kok)
    kit.D = eski
    yon = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
    y = lambda d: {'y': d} if d else {}
    def durum(ad, v): json.dump({'variants': v}, open(f'{kok}/blockstates/{ad}.json', 'w'), indent=1)
    durum('sandbag', {f'axis={a},odd={"true" if o else "false"}': {'model': f'barrelworks:block/sandbag_{"b" if o else "a"}', **y(90 if a == 'z' else 0)} for a in 'xz' for o in (0, 1)})
    durum('barbed_wire', {f'axis={a}': {'model': 'barrelworks:block/barbed_wire', **y(90 if a == 'z' else 0)} for a in 'xz'})
    durum('landmine', {'': {'model': 'barrelworks:block/landmine'}})
    for ad in ('gun_rack', 'ammo_crate'): durum(ad, {f'facing={k}': {'model': f'barrelworks:block/{ad}', **y(d)} for k, d in yon.items()})
    v = {}
    for k, d in yon.items():
        v[f'face=floor,facing={k}'] = {'model': 'barrelworks:block/remote_charge', **y(d)}
        v[f'face=wall,facing={k}'] = {'model': 'barrelworks:block/remote_charge', 'x': 90, **y(d)}
        v[f'face=ceiling,facing={k}'] = {'model': 'barrelworks:block/remote_charge', 'x': 180, **y((d + 180) % 360)}
    durum('remote_charge', v)
    for ad, model in (('sandbag', 'sandbag_a'), ('barbed_wire', 'barbed_wire'), ('landmine', 'landmine'), ('remote_charge', 'remote_charge'), ('gun_rack', 'gun_rack'), ('ammo_crate', 'ammo_crate')):
        json.dump({'model': {'type': 'minecraft:model', 'model': f'barrelworks:block/{model}'}}, open(f'{kok}/items/{ad}.json', 'w'), indent=1)
