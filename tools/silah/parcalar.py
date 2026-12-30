"""Tezgâh, parça, eklenti ve kutu eşyaları. uret.py çağırır."""
import json
import numpy as np, math
import kit
from kit import Model, MATS, FACES
from silahlar import attachments
from esyalar import mermi, uclu

MATS.update({
    'aptip': ((58, 168, 92), .04, .04, .18, .0),
    'hptip': ((226, 228, 232), .04, .04, .18, .0),
    'trtip': ((255, 86, 44), .02, .0, .10, .0),
    'fabric': ((86, 94, 78), .16, .06, .16, .0),
    'dfabric': ((66, 73, 60), .16, .06, .16, .0),
    'nether': ((62, 56, 60), .08, .10, .40, .20),
    'lamp': ((255, 226, 168), .0, .0, .0, .0),
    'cloth': ((150, 44, 40), .12, .05, .16, .0),
})


def celik():
    m = Model('celik')
    m.b('body', 7.0, 0, 2.2, -2.2, 2.2, 'alu'); m.b('body', 6.0, 2.2, 2.6, -1.6, 1.6, 'steel')
    m.b('body', 6.2, 2.6, 4.7, -2.0, 2.0, 'alu', rot=('y', 24, (0, 0, 0))); m.b('body', 5.2, 4.7, 5.0, -1.4, 1.4, 'steel', rot=('y', 24, (0, 0, 0)))
    return m


def namlu():
    m = Model('namlu')
    m.cyl('body', .95, -8, 8, 'dsteel'); m.cyl('body', 1.25, 4.6, 8.2, 'steel'); m.cyl('body', 1.1, -8.2, -7.0, 'steel'); m.cyl('body', .5, -8.3, -8.1, 'dark')
    for z in range(-5, 4, 2): m.cyl('body', 1.02, z, z + .5, 'steel')
    return m


def mekanizma():
    m = Model('mekanizma')
    m.b('body', 2.4, 0, 3.2, -4.4, 4.0, 'steel', paint=[('side', -2.6, .8, 1.4, 2.4, (16, 16, 18))])
    m.b('body', 1.6, .9, 2.3, -2.6, 1.4, 'chrome'); m.b('body', .5, -2.4, .2, -.4, .2, 'steel')
    m.b('body', .4, -3.1, -2.8, -1.8, 1.2, 'dsteel'); m.b('body', .4, -3.0, 0, -1.9, -1.6, 'dsteel')
    m.cyl('body', .7, 4.0, 6.4, 'chrome', y=1.8); m.b('body', 1.0, 3.2, 4.0, 2.4, 3.4, 'steel')
    m.bx('body', 1.1, 1.5, 1.2, 2.0, -3.8, -3.0, 'red')
    return m


def kumas():
    m = Model('kumas')
    for i in range(4):
        m.b('body', 8 - i * .25, i * 1.0, i * 1.0 + .85, -4 + i * .15, 4 - i * .1, 'fabric' if i % 2 == 0 else 'dfabric', rot=('y', (-3, 4, -2, 6)[i], (0, 0, 0)))
    for x in (-2.6, 0, 2.6): m.bx('body', x - .15, x + .15, 3.86, 3.98, -3.4, 3.4, 'dfabric', rot=('y', 6, (0, 0, 0)))
    return m


def kovan():
    m = Model('kovan')
    for x, z, a in ((-1.6, .6, 20), (1.5, -.4, -34), (.1, 2.4, 78)):
        r = ('y', a, (x, 0, z))
        m.bx('body', x - .8, x + .8, 0, 1.6, z - 2.4, z + 1.8, 'brass', rot=r); m.bx('body', x - .55, x + .55, .25, 1.35, z - 3.1, z - 2.3, 'brass', rot=r)
        m.bx('body', x - .4, x + .4, .4, 1.2, z - 3.16, z - 3.0, 'dark', rot=r); m.bx('body', x - .9, x + .9, -.05, 1.65, z + 1.8, z + 2.1, 'copper', rot=r)
    return m


def kutu():
    m = Model('kutu')
    m.b('body', 5.0, 0, 6.2, -4.6, 4.6, 'olive', paint=[('side', -3.4, 2.0, 3.4, 4.2, (214, 178, 60)), ('side', -3.0, 2.3, 3.0, 3.9, 1.0), ('side', -2.8, 2.9, 2.8, 3.3, (214, 178, 60))])
    m.b('body', 5.4, 6.2, 7.4, -4.9, 4.9, 'dolive'); m.b('body', 1.0, 7.9, 8.3, -2.4, 2.4, 'steel')
    m.b('body', 1.0, 7.3, 8.2, -2.7, -2.3, 'steel'); m.b('body', 1.0, 7.3, 8.2, 2.3, 2.7, 'steel')
    m.b('body', 1.6, 4.6, 6.8, 4.7, 5.1, 'steel'); m.b('body', 5.2, 0, .5, -4.7, 4.7, 'dolive')
    return m


def eklenti(ad):
    def yap():
        m = Model(ad); m.boxes = [q for q in attachments().boxes if q['part'] == ad]
        return m
    return yap


EKLENTILER = ['red_dot', 'holo', 'scope_2x', 'scope_4x', 'scope_8x', 'night_scope', 'thermal_scope', 'suppressor', 'compensator', 'extended', 'quick_draw', 'vertical_grip', 'laser_sight']


def sarjor(hizli):
    def yap():
        m = Model('sarjor')
        p = [('side', z, -20, z + .14, 9, .62) for z in (-1.0, -.2, .6)]
        n = 3 if hizli else 5
        y, z, a = m.chain('body', 1.3, (6, 0), 4, 1.75, n, 5, 2.75, 'steel', p)
        m.chain('body', 1.42, (y + .1, z), a, .6, 1, 0, 3.0, 'poly'); m.b('body', .55, 6, 6.5, -1.1, .8, 'brass')
        if hizli:
            m.chain('body', 1.5, (y - .4, z), a, 1.2, 1, 0, 2.2, 'red'); m.b('body', 1.5, 2.6, 3.4, -1.6, 1.6, 'red')
        return m
    return yap


def tezgah(kademe):
    """Ölçü burada blok pikseli: 16 birim bir blok. Ön yüz -z."""
    m = Model(f'tezgah{kademe}')
    tahta = 'wood' if kademe < 3 else 'nether'
    # Ayaklar, alt raf, tabla
    for x in (-7.5, 5.0):
        for z in (-7, 4.5): m.bx('body', x, x + 2.5, 0, 11, z, z + 2.5, 'dsteel' if kademe > 1 else tahta)
    m.bx('body', -7, 7, 2.6, 3.6, -6, 6, tahta); m.bx('body', -8, 8, 11, 13, -8, 8, tahta); m.bx('body', -8, 8, 13, 13.5, -8, 5.5, 'steel' if kademe < 3 else 'dsteel')
    m.bx('body', -7.2, 7.2, 9.2, 11, -6.8, -6.2, 'dsteel')
    # Çekmece ve kulp
    m.bx('body', -4.6, 4.6, 8.0, 10.8, -7.0, -6.6, tahta); m.bx('body', -1.2, 1.2, 9.2, 9.7, -7.5, -7.0, 'brass')
    # Mengene
    m.bx('body', 3.6, 6.8, 13.5, 14.6, -6.6, -3.2, 'dsteel'); m.bx('body', 3.8, 6.6, 14.6, 16.4, -6.4, -5.4, 'steel'); m.bx('body', 3.8, 6.6, 14.6, 16.4, -4.2, -3.2, 'steel')
    m.bx('body', 5.0, 5.4, 15.2, 15.6, -8.4, -6.4, 'chrome'); m.bx('body', 4.2, 6.2, 15.2, 15.6, -8.7, -8.3, 'chrome')
    # Tablada namlu ve bez
    m.bx('body', -6.6, -5.8, 13.5, 14.3, -6.4, 2.4, 'dsteel'); m.bx('body', -4.6, -.6, 13.5, 13.7, -5.4, -1.4, 'cloth', rot=('y', 14, (-2.6, 0, -3.4)))
    m.bx('body', -3.6, -1.6, 13.7, 14.4, -4.4, -2.6, 'steel', rot=('y', -20, (-2.6, 0, -3.4)))
    # Alt raf: kutular
    m.bx('body', -5.8, -1.2, 3.6, 6.8, -4, 3.4, 'olive', paint=[('front', -5.0, 4.4, -2.0, 5.8, (214, 178, 60))]); m.bx('body', 1.0, 5.6, 3.6, 5.8, -3.4, 4, 'dtan')
    if kademe >= 2:
        # Takım panosu
        m.bx('body', -8, 8, 13, 25, 6.6, 8, tahta); m.bx('body', -8, 8, 24.4, 25.4, 6.2, 8, 'dsteel')
        m.bx('body', -6.8, -6.0, 15.4, 22.6, 6.0, 6.6, 'steel'); m.bx('body', -7.4, -5.4, 21.4, 23.2, 5.8, 6.6, 'dsteel')
        m.bx('body', -4.2, -3.6, 15.6, 20.4, 6.0, 6.6, 'chrome'); m.bx('body', -4.5, -3.3, 20.0, 23.0, 5.9, 6.6, 'red')
        m.bx('body', -1.8, 4.6, 20.6, 21.6, 5.9, 6.6, 'dsteel'); m.bx('body', 3.2, 5.6, 19.4, 21.8, 5.9, 6.6, 'rwood'); m.bx('body', 1.0, 1.8, 18.6, 20.8, 5.9, 6.6, 'dsteel')
        m.bx('body', -1.6, 5.2, 15.4, 16.0, 5.2, 6.6, 'steel')
        for x in (-1.2, .2, 1.6, 3.0, 4.2): m.bx('body', x, x + .7, 16.0, 17.6, 5.5, 6.2, 'brass')
        # Torna
        m.bx('body', 1.4, 7.2, 13.5, 15.2, -.6, 3.0, 'dolive'); m.bx('body', 1.4, 3.0, 15.2, 17.2, -.4, 2.8, 'olive'); m.bx('body', 3.0, 6.2, 15.8, 16.6, .8, 1.6, 'chrome'); m.bx('body', 6.2, 7.0, 15.2, 16.9, .4, 2.0, 'steel')
    if kademe >= 3:
        # Lamba ve altın kenar
        m.bx('body', -8.1, 8.1, 11.6, 12.4, -8.2, -7.9, 'gold'); m.bx('body', -8.2, -7.9, 11.6, 12.4, -8, 8, 'gold'); m.bx('body', 7.9, 8.2, 11.6, 12.4, -8, 8, 'gold')
        m.bx('body', -7.6, -7.0, 25.4, 27.6, 6.4, 7.0, 'dsteel'); m.bx('body', -7.6, -7.0, 27.0, 27.6, .4, 7.0, 'dsteel'); m.bx('body', -8.6, -6.0, 26.0, 27.0, -1.6, 1.2, 'dsteel')
        m.bx('body', -8.2, -6.4, 25.7, 26.0, -1.2, .8, 'lamp', glow=True); m.bx('body', 6.2, 7.4, 22.6, 23.8, 6.2, 6.6, 'rdot', glow=True)
    return m


def sigan(m):
    """Alçak bloklar (mayın gibi) elde ve çantada kaybolmasın: her duruş, bloğun görünen boyuna ve ortasına göre ayarlanır."""
    lo, hi = m.bounds(); c = (lo + hi) / 2 - np.array([0, 8, 0]); kose = np.array([[x, y, z] for x in (lo[0], hi[0]) for y in (lo[1], hi[1]) for z in (lo[2], hi[2])]) - (lo + hi) / 2
    def durus(aci, boy, yer, en=2.0):
        x, y, z = [math.radians(t) for t in aci]
        X = np.array([[1, 0, 0], [0, math.cos(x), -math.sin(x)], [0, math.sin(x), math.cos(x)]]); Y = np.array([[math.cos(y), 0, math.sin(y)], [0, 1, 0], [-math.sin(y), 0, math.cos(y)]])
        Z = np.array([[math.cos(z), -math.sin(z), 0], [math.sin(z), math.cos(z), 0], [0, 0, 1]]); R = X @ Y @ Z
        g = kose @ R.T; s = min(en, boy / float((g.max(0) - g.min(0))[:2].max()))
        return {'rotation': list(aci), 'translation': [round(float(t), 3) for t in np.array(yer) - R @ c * s], 'scale': [round(s, 3)] * 3}
    d = {'gui': durus((24, 212, 0), 14.6, (0, 0, 0)), 'ground': durus((0, 0, 0), 5.4, (0, 3, 0), .4), 'fixed': durus((0, 180, 0), 13, (0, 0, 0)),
         'thirdperson_righthand': durus((75, 45, 0), 7.4, (0, 2.5, 0), .45), 'firstperson_righthand': durus((0, 225, 0), 7.6, (0, 1.4, 0), .5)}
    d['thirdperson_lefthand'] = d['thirdperson_righthand']; d['firstperson_lefthand'] = durus((0, 45, 0), 7.6, (0, 1.4, 0), .5)
    return d


def blok_yaz(m, yol, doku, sigdir=False):
    els = []
    for i, q in enumerate(m.boxes):
        tr = lambda p: [round(p[0] + 8, 4), round(p[1], 4), round(p[2] + 8, 4)]
        e = {'from': tr(q['a']), 'to': tr(q['b'])}
        if q['rot']: e['rotation'] = {'origin': tr(q['rot'][2]), 'axis': q['rot'][0], 'angle': round(q['rot'][1], 3)}
        if q['glow']: e['light_emission'] = 15
        e['faces'] = {f: {'uv': [round(t * 16, 4) for t in m.item_uv(i, f)], 'texture': '#0'} for f in FACES}
        els.append(e)
    if sigdir:
        disp = sigan(m)
    else:
        disp = {'gui': {'rotation': [24, 212, 0], 'translation': [0, -1.6, 0], 'scale': [.52] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [.28] * 3},
                'fixed': {'rotation': [0, 180, 0], 'translation': [0, -2, 0], 'scale': [.5] * 3}, 'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [.32] * 3},
                'firstperson_righthand': {'rotation': [0, 225, 0], 'translation': [0, 1, 0], 'scale': [.32] * 3}, 'firstperson_lefthand': {'rotation': [0, 45, 0], 'translation': [0, 1, 0], 'scale': [.32] * 3}}
    json.dump({'textures': {'0': doku, 'particle': doku}, 'display': disp, 'elements': els}, open(yol, 'w'), separators=(',', ':'))


def konum(m, egim=(24, -48, 0), gui=12.6):
    m.bake(); lo, hi = m.bounds(); L = float((hi - lo).max()); k = min(1.0, 46.5 / L); s = round(gui / (L * k), 3)
    return {
        'firstperson_righthand': {'rotation': [6, -40, 4], 'translation': [1.2, 3.2, 1.0], 'scale': [round(s * .45, 3)] * 3},
        'thirdperson_righthand': {'rotation': [70, 0, 0], 'translation': [0, 3.0, 1.4], 'scale': [round(s * .36, 3)] * 3},
        'gui': {'rotation': list(egim), 'translation': [0, 0, 0], 'scale': [s] * 3},
        'ground': {'translation': [0, 2.2, 0], 'scale': [round(s * .5, 3)] * 3},
        'fixed': {'rotation': [0, 90, 0], 'scale': [s] * 3},
    }


ESYALAR = {
    'steel': (celik, (28, -40, 0), 12.4, 5), 'gun_barrel': (namlu, (20, -52, 14), 16.0, 5), 'gun_action': (mekanizma, (16, -58, 0), 13.6, 6),
    'ballistic_fabric': (kumas, (34, -40, 0), 11.6, 5), 'casing': (kovan, (40, -30, 0), 13.0, 7), 'ammo_box': (kutu, (18, -44, 0), 12.4, 6),
    'attach_extended': (sarjor(False), (12, -62, 0), 14.6, 6), 'attach_quick_draw': (sarjor(True), (12, -62, 0), 13.6, 6),
}
for _ad in EKLENTILER:
    if _ad not in ('extended', 'quick_draw'): ESYALAR['attach_' + _ad] = (eklenti(_ad), (16, -56, 0), 13.0, 7)

CESIT = {'ap': 'aptip', 'hollow': 'hptip', 'tracer': 'trtip'}
KALIP = {
    'ammo_9mm': (4.2, .82, dict(kovan=.60, boyun=False, ucr=.90)), 'ammo_heavy': (4.4, 1.08, dict(kovan=.64, boyun=False, ucr=.92)),
    'ammo_556': (6.6, .66, dict(kovan=.70, ucr=.62)), 'ammo_762': (7.2, .86, dict(kovan=.66, ucr=.66, govde='copper')), 'ammo_338': None,
}


def cesit(ad, uc):
    def yap():
        if KALIP[ad] is None:
            m = Model(ad)
            for x, z in ((-.95, .35), (.95, -.35)): mermi(m, x, z, 9.4, .82, kovan=.66, ucr=.60, uc=uc)
            return m
        boy, r, k = KALIP[ad]
        return uclu(ad, boy, r, uc=uc, **k)()
    return yap


def yaz(kok, cephane_konum):
    tex = f'{kok}/textures/block/gun'
    def esya(ad, m, yer):
        m.bake().save(f'{tex}/{ad}_esya.png', optimize=True)
        yol = f'{kok}/models/item/{ad}.json'
        m.write_item(yol, f'barrelworks:block/gun/{ad}_esya')
        d = json.load(open(yol)); d['display'].update(yer)
        d['display']['firstperson_lefthand'] = d['display']['firstperson_righthand']; d['display']['thirdperson_lefthand'] = d['display']['thirdperson_righthand']
        json.dump(d, open(yol, 'w'), separators=(',', ':'))
        json.dump({'model': {'type': 'minecraft:model', 'model': f'barrelworks:item/{ad}'}}, open(f'{kok}/items/{ad}.json', 'w'), indent=2)
    eski = kit.D
    for ad, (fn, egim, gui, yogun) in ESYALAR.items():
        kit.D = yogun; m = fn(); esya(ad, m, konum(m, egim, gui))
    import bombalar
    bombalar.yaz(kok, esya)
    import yeni_esya
    yeni_esya.yaz(kok, esya)
    kit.D = 9.0
    for ad in KALIP:
        for ek, uc in CESIT.items():
            m = cesit(ad, uc)(); m.bake(); lo, hi = m.bounds()
            boy = math.hypot(float(hi[1] - lo[1]) * .93, float(hi[0] - lo[0]) * .5)
            esya(f'{ad}_{ek}', m, cephane_konum(round(min(14.2 / boy, 12.6 / float(hi[0] - lo[0])), 3)))
    kit.D = 4.0
    for k in (1, 2, 3):
        m = tezgah(k); m.bake().save(f'{kok}/textures/block/gun_bench_{k}.png', optimize=True)
        blok_yaz(m, f'{kok}/models/block/gun_bench_{k}.json', f'barrelworks:block/gun_bench_{k}')
        print('tezgah', k, len(m.boxes), m.size)
    kit.D = eski
    yon = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
    json.dump({'variants': {f'facing={y},tier={k}': {'model': f'barrelworks:block/gun_bench_{k}', **({'y': d} if d else {})} for y, d in yon.items() for k in (1, 2, 3)}},
              open(f'{kok}/blockstates/gun_bench.json', 'w'), indent=1)
    json.dump({'model': {'type': 'minecraft:select', 'property': 'minecraft:block_state', 'block_state_property': 'tier',
                         'cases': [{'when': str(k), 'model': {'type': 'minecraft:model', 'model': f'barrelworks:block/gun_bench_{k}'}} for k in (2, 3)],
                         'fallback': {'type': 'minecraft:model', 'model': 'barrelworks:block/gun_bench_1'}}}, open(f'{kok}/items/gun_bench.json', 'w'), indent=1)
