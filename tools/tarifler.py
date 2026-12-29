"""Çalışma masası ve fırın tarifleri, tarif kitabı kayıtları, tezgâhın düşmesi: python3 tools/tarifler.py
Tezgâhın kendi tarifleri burada değil, core içindeki Bench sınıfındadır."""
import json, os
K = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../src/main/resources/data')


def yaz(yol, veri):
    yol = os.path.join(K, yol); os.makedirs(os.path.dirname(yol), exist_ok=True)
    with open(yol, 'w') as f: f.write(json.dumps(veri, indent=2, ensure_ascii=False) + '\n')


def tarif(ad, veri, *acan):
    """acan: bu eşyalardan biri ele geçince tarif, kitapta açılır."""
    yaz(f'barrelworks/recipe/{ad}.json', veri)
    kosul = {f'esya{i}': {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': a}]}} for i, a in enumerate(acan)}
    kosul['tarif'] = {'trigger': 'minecraft:recipe_unlocked', 'conditions': {'recipes': [f'barrelworks:{ad}']}}
    yaz(f'barrelworks/advancement/recipes/{ad}.json', {'parent': 'minecraft:recipes/root', 'criteria': kosul, 'requirements': [list(kosul)], 'rewards': {'recipes': [f'barrelworks:{ad}']}})


def cikan(sonuc, adet):
    """Silah masadan da boş çıkar."""
    c = {'id': sonuc, 'count': adet}
    if sonuc.startswith('barrelworks:gun_') and sonuc != 'barrelworks:gun_bench': c['components'] = {'barrelworks:gun_state': {'loaded': 0}}
    return c


def sekilli(ad, sekil, harf, sonuc, adet, *acan, tur='equipment'):
    tarif(ad, {'type': 'minecraft:crafting_shaped', 'category': tur, 'pattern': sekil, 'key': harf, 'result': cikan(sonuc, adet)}, *acan)


def sekilsiz(ad, malzeme, sonuc, adet, *acan, tur='misc'):
    tarif(ad, {'type': 'minecraft:crafting_shapeless', 'category': tur, 'ingredients': malzeme, 'result': {'id': sonuc, 'count': adet}}, *acan)


BAKIR, DEMIR, KALAS, CAKMAK, BARUT = 'minecraft:copper_ingot', 'minecraft:iron_ingot', '#minecraft:planks', 'minecraft:flint', 'minecraft:gunpowder'

sekilli('gun_bench', ['III', 'RCR', 'PPP'], {'I': DEMIR, 'R': 'minecraft:redstone', 'C': 'minecraft:crafting_table', 'P': KALAS}, 'barrelworks:gun_bench', 1, DEMIR, tur='misc')
tarif('steel', {'type': 'minecraft:blasting', 'category': 'misc', 'ingredient': DEMIR, 'result': {'id': 'barrelworks:steel'}, 'experience': 0.7, 'cookingtime': 200}, DEMIR, 'minecraft:blast_furnace')
# Demirden önceki silahlar ve onların mermisi: tezgâh istemez, verimi düşüktür.
sekilli('gun_bt1', ['CCF', ' PC', ' P '], {'C': BAKIR, 'F': CAKMAK, 'P': KALAS}, 'barrelworks:gun_bt1', 1, BAKIR)
sekilli('gun_ct2', ['CCC', 'CCF', 'PPP'], {'C': BAKIR, 'F': CAKMAK, 'P': KALAS}, 'barrelworks:gun_ct2', 1, BAKIR)
sekilsiz('ammo_9mm_by_hand', [BAKIR, BARUT], 'barrelworks:ammo_9mm', 8, 'barrelworks:gun_bt1', BARUT)
sekilsiz('ammo_shell_by_hand', [CAKMAK, 'minecraft:paper', BARUT], 'barrelworks:ammo_shell', 2, 'barrelworks:gun_ct2', BARUT)
sekilli('target_dummy', [' R ', 'SHS', ' P '], {'R': 'minecraft:red_dye', 'S': 'minecraft:stick', 'H': 'minecraft:hay_block', 'P': KALAS}, 'barrelworks:target_dummy', 1, 'minecraft:hay_block', tur='misc')
sekilli('range_board', ['PIP', 'RHR', 'S S'], {'P': KALAS, 'I': 'minecraft:ink_sac', 'R': 'minecraft:redstone', 'H': 'barrelworks:target_dummy', 'S': 'minecraft:stick'}, 'barrelworks:range_board', 1, 'barrelworks:target_dummy', tur='misc')
sekilsiz('bandage', ['#minecraft:wool', 'minecraft:string'], 'barrelworks:bandage', 2, 'minecraft:string')

yaz('barrelworks/loot_table/blocks/gun_bench.json', {
    'type': 'minecraft:block',
    'pools': [{'rolls': 1, 'bonus_rolls': 0, 'condition': {'type': 'minecraft:survives_explosion'},
               'entries': [{'type': 'minecraft:item', 'name': 'barrelworks:gun_bench',
                            'modifier': {'type': 'minecraft:copy_state', 'block': 'barrelworks:gun_bench', 'properties': ['tier']}}]}],
    'random_sequence': 'barrelworks:blocks/gun_bench'})
yaz('barrelworks/loot_table/blocks/range_board.json', {
    'type': 'minecraft:block',
    'pools': [{'rolls': 1, 'bonus_rolls': 0, 'condition': {'type': 'minecraft:survives_explosion'}, 'entries': [{'type': 'minecraft:item', 'name': 'barrelworks:range_board'}]}],
    'random_sequence': 'barrelworks:blocks/range_board'})
yaz('minecraft/tags/block/mineable/axe.json', {'values': ['barrelworks:range_board']})
yaz('barrelworks/loot_table/blocks/sentry_turret.json', {
    'type': 'minecraft:block',
    'pools': [{'rolls': 1, 'bonus_rolls': 0, 'condition': {'type': 'minecraft:survives_explosion'}, 'entries': [{'type': 'minecraft:item', 'name': 'barrelworks:sentry_turret'}]}],
    'random_sequence': 'barrelworks:blocks/sentry_turret'})
yaz('minecraft/tags/block/mineable/pickaxe.json', {'values': ['barrelworks:gun_bench', 'barrelworks:sentry_turret']})


def kac(az, cok): return {'type': 'minecraft:uniform', 'min': az, 'max': cok}


def esya(ad, agirlik, az, cok): return {'type': 'minecraft:item', 'name': 'barrelworks:' + ad, 'weight': agirlik, 'modifier': {'type': 'minecraft:set_count', 'count': kac(az, cok)}}


# Yağmacı karakolunun sandığı: mermi ve parça, hazır silah yok.
yaz('barrelworks/loot_table/chests/pillager_outpost.json', {
    'type': 'minecraft:chest',
    'pools': [{'rolls': kac(2, 4), 'bonus_rolls': 0, 'entries': [
                  esya('ammo_9mm', 24, 8, 20), esya('ammo_556', 16, 6, 16), esya('ammo_762', 16, 6, 14), esya('ammo_shell', 16, 3, 8),
                  esya('ammo_338', 4, 2, 4), esya('casing', 10, 6, 18), esya('bandage', 10, 1, 3)]},
              {'rolls': kac(1, 2), 'bonus_rolls': 0, 'entries': [
                  esya('steel', 10, 1, 4), esya('ballistic_fabric', 5, 1, 3), esya('gun_barrel', 4, 1, 1), esya('gun_action', 4, 1, 1)]}],
    'random_sequence': 'barrelworks:chests/pillager_outpost'})
yaz('barrelworks/loot_modifiers/pillager_outpost.json', {'type': 'barrelworks:gun_loot', 'table': 'barrelworks:chests/pillager_outpost',
    'condition': {'type': 'neoforge:loot_table_id', 'loot_table_id': 'minecraft:chests/pillager_outpost'}})
