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


def sekilli(ad, sekil, harf, sonuc, adet, *acan, tur='equipment'):
    tarif(ad, {'type': 'minecraft:crafting_shaped', 'category': tur, 'pattern': sekil, 'key': harf, 'result': {'id': sonuc, 'count': adet}}, *acan)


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
sekilsiz('bandage', ['#minecraft:wool', 'minecraft:string'], 'barrelworks:bandage', 2, 'minecraft:string')

yaz('barrelworks/loot_table/blocks/gun_bench.json', {
    'type': 'minecraft:block',
    'pools': [{'rolls': 1, 'bonus_rolls': 0, 'conditions': [{'condition': 'minecraft:survives_explosion'}],
               'entries': [{'type': 'minecraft:item', 'name': 'barrelworks:gun_bench',
                            'functions': [{'function': 'minecraft:copy_state', 'block': 'barrelworks:gun_bench', 'properties': ['tier']}]}]}],
    'random_sequence': 'barrelworks:blocks/gun_bench'})
yaz('minecraft/tags/block/mineable/pickaxe.json', {'values': ['barrelworks:gun_bench']})
