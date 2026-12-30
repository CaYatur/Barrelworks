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
yaz('minecraft/tags/block/mineable/axe.json', {'values': ['barrelworks:range_board', 'barrelworks:gun_rack', 'barrelworks:ammo_crate']})
yaz('minecraft/tags/block/mineable/shovel.json', {'values': ['barrelworks:sandbag']})
yaz('barrelworks/loot_table/blocks/sentry_turret.json', {
    'type': 'minecraft:block',
    'pools': [{'rolls': 1, 'bonus_rolls': 0, 'condition': {'type': 'minecraft:survives_explosion'}, 'entries': [{'type': 'minecraft:item', 'name': 'barrelworks:sentry_turret'}]}],
    'random_sequence': 'barrelworks:blocks/sentry_turret'})
yaz('minecraft/tags/block/mineable/pickaxe.json', {'values': ['barrelworks:gun_bench', 'barrelworks:sentry_turret', 'barrelworks:barbed_wire']})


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

# --- Yere konanlar, kırılınca kendisi düşer.
for ad in ('sandbag', 'barbed_wire', 'landmine', 'remote_charge', 'gun_rack', 'ammo_crate'):
    yaz(f'barrelworks/loot_table/blocks/{ad}.json', {
        'type': 'minecraft:block',
        'pools': [{'rolls': 1, 'bonus_rolls': 0, 'condition': {'type': 'minecraft:survives_explosion'}, 'entries': [{'type': 'minecraft:item', 'name': f'barrelworks:{ad}'}]}],
        'random_sequence': f'barrelworks:blocks/{ad}'})

sekilsiz('field_guide', ['minecraft:book', BAKIR], 'barrelworks:field_guide', 1, 'minecraft:book')

# --- Hasar türleri
MERMI = ['barrelworks:bullet', 'barrelworks:bleeding']
PATLAYAN = ['barrelworks:rocket', 'barrelworks:grenade', 'barrelworks:landmine', 'barrelworks:remote_charge']


def hasar(ad, yorgunluk=.1, olcek='when_caused_by_living_non_player'): yaz(f'barrelworks/damage_type/{ad}.json', {'message_id': f'barrelworks.{ad}', 'exhaustion': yorgunluk, 'scaling': olcek})


for ad in ('landmine', 'remote_charge'): hasar(ad)
hasar('barbed_wire', olcek='never')
yaz('minecraft/tags/damage_type/is_explosion.json', {'values': PATLAYAN})
yaz('minecraft/tags/damage_type/no_knockback.json', {'values': MERMI + ['barrelworks:molotov', 'barrelworks:barbed_wire'] + PATLAYAN[1:]})
yaz('minecraft/tags/damage_type/no_impact.json', {'values': MERMI + ['barrelworks:barbed_wire']})

# --- Silahçı köylü: iş yeri silah tezgâhı. Hazır silah satmaz; mermi, parça, bakım ve sağlık eşyası satar.
ZUMRUT = 'minecraft:emerald'


def al(esya_, adet, tecrube, kac_=16): return {'wants': {'id': esya_, 'count': adet}, 'gives': {'id': ZUMRUT}, 'max_uses': kac_, 'reputation_discount': .05, 'xp': tecrube}


def sat(esya_, adet, zumrut, tecrube, kac_=12): return {'wants': {'id': ZUMRUT, 'count': zumrut}, 'gives': {'id': esya_, 'count': adet}, 'max_uses': kac_, 'reputation_discount': .05, 'xp': tecrube}


B = 'barrelworks:'
TAKAS = {
    1: [al('minecraft:gunpowder', 12, 2), al('minecraft:copper_ingot', 14, 2), sat(B + 'ammo_9mm', 16, 1, 1), sat(B + 'ammo_shell', 6, 1, 1)],
    2: [al(DEMIR, 5, 10, 12), sat(B + 'ammo_heavy', 12, 2, 5), sat(B + 'bandage', 3, 1, 5), sat(B + 'steel', 2, 1, 5)],
    3: [al('minecraft:redstone', 16, 20, 12), sat(B + 'ammo_556', 12, 2, 10), sat(B + 'ammo_762', 10, 2, 10), sat(B + 'gun_barrel', 1, 5, 10, 6), sat(B + 'gun_action', 1, 5, 10, 6)],
    4: [al('minecraft:diamond', 1, 30, 12), sat(B + 'repair_kit', 1, 6, 15, 6), sat(B + 'medkit', 1, 7, 15, 6), sat(B + 'ammo_heavy_ap', 8, 3, 15), sat(B + 'ammo_556_ap', 8, 3, 15)],
    5: [sat(B + 'ammo_338', 4, 4, 30, 8), sat(B + 'ammo_40mm', 1, 4, 30, 8), sat(B + 'attach_scope_4x', 1, 14, 30, 3), sat(B + 'frag_grenade', 2, 5, 30, 6)]}
for kademe, takaslar in TAKAS.items():
    adlar = []
    for t in takaslar:
        ad = f"gunsmith/{kademe}/{t['wants']['id'].split(':')[1]}_{t['gives']['id'].split(':')[1]}"
        yaz(f'barrelworks/villager_trade/{ad}.json', t); adlar.append('barrelworks:' + ad)
    yaz(f'barrelworks/tags/villager_trade/gunsmith/level_{kademe}.json', {'values': adlar})
    yaz(f'barrelworks/trade_set/gunsmith/level_{kademe}.json', {'amount': 2, 'random_sequence': f'barrelworks:trade_set/gunsmith/level_{kademe}', 'trades': f'#barrelworks:gunsmith/level_{kademe}'})
yaz('minecraft/tags/point_of_interest_type/acquirable_job_site.json', {'values': ['barrelworks:gunsmith']})


# --- Gelişimler: toplama silahtan üçüncü kademeye.
def olan(*esyalar): return {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': list(esyalar) if len(esyalar) > 1 else esyalar[0]}]}}


def gelisim(ad, simge, ust, *yollar, tur='task', hepsi=False, zemin=None):
    """yollar: biri yeter; hepsi=True ise hepsi gerekir."""
    kosul = {f'k{i}': y for i, y in enumerate(yollar)}
    ekran = {'icon': {'id': simge}, 'title': {'translate': f'advancements.barrelworks.{ad}.title'}, 'description': {'translate': f'advancements.barrelworks.{ad}.description'}}
    if tur != 'task': ekran['frame'] = tur
    if zemin: ekran.update({'background': zemin, 'show_toast': False, 'announce_to_chat': False})
    veri = {'criteria': kosul, 'display': ekran, 'requirements': [[k] for k in kosul] if hepsi else [list(kosul)]}
    if ust: veri = {'parent': f'barrelworks:{ust}', **veri}
    yaz(f'barrelworks/advancement/{ad}.json', veri)


g = lambda *a: olan(*[B + x for x in a])
gelisim('root', B + 'gun_bt1', None, g('gun_bt1', 'gun_ct2'), olan(BARUT), zemin='minecraft:gui/advancements/backgrounds/stone')
gelisim('scrap_gun', B + 'gun_ct2', 'root', g('gun_bt1', 'gun_ct2'))
gelisim('bench', B + 'gun_bench', 'root', g('gun_bench'))
gelisim('steel', B + 'steel', 'bench', g('steel'))
gelisim('first_gun', B + 'gun_nt9', 'steel', g('gun_nt9', 'gun_pg12', 'gun_rv44', 'gun_lk30'))
gelisim('tier_two', B + 'gun_tk4', 'first_gun', g('gun_hm9', 'gun_vx45', 'gun_baron', 'gun_tk4', 'gun_kz47'))
gelisim('tier_three', B + 'gun_kx338', 'tier_two', g('gun_dm14', 'gun_kx338', 'gun_lt60', 'gun_ys12', 'gun_fs45', 'gun_bl40', 'gun_rk7'), tur='goal')
gelisim('collector', B + 'gun_lt60', 'tier_three', *[g('gun_' + x) for x in ('nt9', 'baron', 'hm9', 'vx45', 'tk4', 'kz47', 'pg12', 'dm14', 'kx338', 'lt60', 'rk7', 'rv44', 'lk30', 'ys12', 'fs45', 'bl40')], tur='challenge', hepsi=True)
gelisim('attachment', B + 'attach_red_dot', 'first_gun', g(*['attach_' + x for x in ('red_dot', 'holo', 'scope_2x', 'scope_4x', 'scope_8x', 'night_scope', 'thermal_scope', 'suppressor', 'compensator', 'extended', 'quick_draw', 'vertical_grip', 'laser_sight')]))
gelisim('special_rounds', B + 'ammo_556_ap', 'tier_two', g(*[f'ammo_{c}_{r}' for c in ('9mm', 'heavy', '556', '762', '338') for r in ('ap', 'hollow', 'tracer')]))
gelisim('paint', B + 'paint_gold', 'first_gun', g(*['paint_' + x for x in ('desert', 'forest', 'snow', 'city', 'ember', 'gold')]))
gelisim('armor', B + 'ballistic_chestplate_1', 'steel', g('ballistic_helmet_1', 'ballistic_chestplate_1', 'ballistic_leggings_1', 'ballistic_boots_1'))
gelisim('full_armor', B + 'ballistic_chestplate_3', 'armor', *[g(f'ballistic_{x}_3') for x in ('helmet', 'chestplate', 'leggings', 'boots')], tur='goal', hepsi=True)
gelisim('medkit', B + 'medkit', 'bench', g('medkit'))
gelisim('grenades', B + 'frag_grenade', 'bench', g('frag_grenade', 'flashbang', 'smoke_grenade', 'molotov'))
gelisim('defence', B + 'sandbag', 'bench', g('sandbag', 'barbed_wire', 'landmine'))
gelisim('turret', B + 'sentry_turret', 'defence', g('sentry_turret'), tur='goal')
gelisim('charge', B + 'remote_charge', 'defence', g('detonator'))
gelisim('camouflage', B + 'camo_jacket', 'bench', *[g(f'camo_{x}') for x in ('hood', 'jacket', 'trousers')], hepsi=True)
gelisim('parachute', B + 'parachute', 'bench', g('parachute'))
gelisim('goggles', B + 'night_goggles', 'tier_two', g('night_goggles'))
