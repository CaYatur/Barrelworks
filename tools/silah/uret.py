"""Silah modellerini, dokularını ve eşya modellerini üretir: python3 tools/silah/uret.py"""
import glob, os
from silahlar import GUNS, OPTIC, attachments
from kit import Model, BOYA
import json
import esyalar, parcalar

R = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/barrelworks')
GRIPS = {}


def merge(m, att, name):
    """Eşya modeline varsayılan optiği ekler."""
    ox, oy, oz = m.anchor['optic']
    for q in att.boxes:
        if q['part'] != name: continue
        q = dict(q); q['a'] = (q['a'][0] + ox, q['a'][1] + oy, q['a'][2] + oz); q['b'] = (q['b'][0] + ox, q['b'][1] + oy, q['b'][2] + oz)
        if q['rot']:
            ax, d, o = q['rot']; q['rot'] = (ax, d, (o[0] + ox, o[1] + oy, o[2] + oz))
        m.boxes.append(q)


def boyalar(m, yol):
    for b in BOYA: m.bake_paint(b).convert('RGB').quantize(128, dither=0).save(f'{yol}_{b}.png', optimize=True)


def main():
    tex = os.path.join(R, 'textures/block/gun'); mod = os.path.join(R, 'gunmodel')
    os.makedirs(tex, exist_ok=True); os.makedirs(mod, exist_ok=True)
    for f in glob.glob(tex + '/*.png') + glob.glob(mod + '/*.txt'): os.remove(f)
    att = attachments(); att.bake().save(f'{tex}/eklenti.png', optimize=True); att.write_txt(f'{mod}/eklenti.txt')
    for key, fn in GUNS.items():
        m = fn(); m.bake().save(f'{tex}/{key}.png', optimize=True); m.write_txt(f'{mod}/{key}.txt'); boyalar(m, f'{tex}/{key}')
        # eşya modeli: aynı kutular + varsayılan optik, ayrı atlasta
        e = fn(); hide = ['shell']
        if OPTIC[key]: merge(e, attachments(), OPTIC[key]); hide.append('iron')
        e.bake().save(f'{tex}/{key}_esya.png', optimize=True)
        third = .9 if key in ('nt9', 'baron', 'bt1', 'rv44') else .56
        rh = m.anchor['rhand']
        n = e.write_item(os.path.join(R, f'models/item/gun_{key}.json'), f'barrelworks:block/gun/{key}_esya', third=third, grip=rh, hide=hide,
                         gui=11.5 if key in ('nt9', 'baron', 'bt1', 'rv44') else 15.5)
        if key == 'rk7':
            # Roket eşyası da namludaki roketin aynısıdır
            w = Model('roket'); w.boxes = [q for q in fn().boxes if q['part'] == 'rocket']
            w.bake().save(f'{tex}/roket_esya.png', optimize=True)
            lo, hi = w.bounds()
            w.write_item(os.path.join(R, 'models/item/rk7_rocket.json'), 'barrelworks:block/gun/roket_esya', third=.6, grip=tuple((lo + hi) / 2), gui=14.5)
        # Eşyanın boyalı hâlleri: aynı model, başka doku. Atlas silahınkiyle aynıysa doku da aynıdır.
        ek = f'{key}_esya' if OPTIC[key] else key
        if OPTIC[key]: boyalar(e, f'{tex}/{ek}')
        for b in BOYA:
            t = f'barrelworks:block/gun/{ek}_{b}'
            json.dump({'parent': f'barrelworks:item/gun_{key}', 'textures': {'0': t, 'particle': t}}, open(os.path.join(R, f'models/item/gun_{key}_{b}.json'), 'w'))
        json.dump({'model': {'type': 'minecraft:select', 'property': 'minecraft:component', 'component': 'barrelworks:paint',
                             'cases': [{'when': b, 'model': {'type': 'minecraft:model', 'model': f'barrelworks:item/gun_{key}_{b}'}} for b in BOYA],
                             'fallback': {'type': 'minecraft:model', 'model': f'barrelworks:item/gun_{key}'}}}, open(os.path.join(R, f'items/gun_{key}.json'), 'w'), indent=1)
        print(key, len(m.boxes), 'kutu,', n, 'eşya parçası')
    esyalar.yaz(R)
    for d in ('models/block', 'blockstates'): os.makedirs(os.path.join(R, d), exist_ok=True)
    parcalar.yaz(R, esyalar.cephane_konum)


if __name__ == '__main__':
    main()
