# Barrelworks

*[Türkçe](README.md) | English*

A realistic gun mod for NeoForge (Minecraft 26.3 and 26.4.1). 18 guns, a three-tier gun bench for survival, three levels of armour that really stop bullets, cover, grenades, landmines, medical and scouting gear, a gunsmith villager, armed pillagers and a sentry turret.

![TK-4 in hand, two target dummies on the range](docs/resimler/elde-tk4.png)

## Install

1. Install NeoForge for your game version: 26.3.0.119 or newer for Minecraft 26.3, 26.4.1.7-beta or newer for Minecraft 26.4.1.
2. Put the file whose name ends with your game version (`mc26.3` or `mc26.4.1`) into the `mods` folder.
3. In multiplayer the file must be on the server and on every player's computer.

In creative mode everything is in the **Barrelworks** tab. The **Field Guide** (a book and a copper ingot on a crafting table) is a short version of this page inside the game. With [JEI](https://www.curseforge.com/minecraft/mc-mods/jei) installed, every bench recipe shows up there too. The game texts are in Turkish and English and follow the game's language; the pictures below were taken in Turkish.

![The Barrelworks tab in creative mode](docs/resimler/esyalar.png)

## Keys

The gun keys work only while you hold a gun of this mod. All of them can be changed in Minecraft's controls.

| Key | What it does |
|---|---|
| Left click | Fire |
| Right click (hold) | Aim |
| R | Reload |
| X | Switch the kind of round |
| B | Fire mode |
| Z | Attachment screen |
| Y | Inspect the gun |
| Sprint key, while looking through a scope | Hold your breath |
| N | Turn the night-vision goggles you wear on or off |
| H | Open the ammo vest you wear |
| Jump key, while falling | Open the parachute on your back |

## Getting started in survival

1. On a crafting table, make the **BT-1** (pipe pistol) or the **CT-2** (double barrel) from copper, flint and planks. Their rounds are made there too.
2. Once you have iron, make the **Gun Bench**: 3 iron ingots, 2 redstone, 1 crafting table, 3 planks.
3. Smelt iron in a blast furnace to get **steel**. Barrels, actions and guns are made of steel.
4. Upgrade the bench with the button on its screen. The block stays where it is and new recipes open.

![The three tiers of the gun bench side by side](docs/resimler/tezgah-bloklar.png)

| Tier | Cost | Opens |
|---|---|---|
| 1 | the bench itself | NT-9, RV-44, PG-12, LK-30, their rounds, parts, knife, bandage, repair kit, camouflage, paints, sandbags, barbed wire, gun rack, ammo crate, molotov |
| 2 | 8 steel, 4 redstone, 2 diamonds | HM-9, VX-45, Baron .50, TK-4, KZ-47, ballistic sets I and II, most attachments, special rounds, grenades, medkit, adrenaline, binoculars, gas mask, ammo vest, parachute, landmine |
| 3 | 8 steel, 4 blaze rods, 2 netherite scrap | DM-14, KX-338, LT-60, YS-12, FS-45, BL-40, RK-7, ballistic set III, 8x, night and thermal scopes, night-vision goggles, remote charge, sentry turret |

The screen shows what you are missing. A broken bench keeps its tier in the item.

![The bench screen in English](docs/resimler/tezgah-ingilizce.png)

## Guns

Body hits needed to kill a player with full health (10 hearts) at close range. I, II and III are the levels of the ballistic set.

| Gun | Ammo | No armour | Iron | Diamond | Netherite | I | II | III | Head, no armour |
|---|---|---|---|---|---|---|---|---|---|
| BT-1 | 9 mm | 4 | 5 | 5 | 6 | 7 | 9 | 12 | 2 |
| CT-2 | Shotgun shell | 2 | 2 | 2 | 2 | 3 | 3 | 4 | 1 |
| NT-9 | 9 mm | 4 | 5 | 6 | 6 | 8 | 10 | 13 | 2 |
| RV-44 | Heavy pistol | 2 | 3 | 3 | 3 | 4 | 5 | 6 | 1 |
| LK-30 | Heavy pistol | 2 | 2 | 3 | 3 | 3 | 4 | 5 | 1 |
| Baron .50 | Heavy pistol | 2 | 3 | 3 | 3 | 4 | 4 | 5 | 1 |
| HM-9 | 9 mm | 4 | 5 | 6 | 6 | 8 | 10 | 13 | 2 |
| VX-45 | Heavy pistol | 5 | 6 | 7 | 7 | 9 | 10 | 13 | 3 |
| FS-45 | Heavy pistol | 3 | 3 | 4 | 4 | 5 | 6 | 7 | 2 |
| TK-4 | 5.56 mm | 3 | 3 | 4 | 4 | 5 | 6 | 7 | 1 |
| KZ-47 | 7.62 mm | 2 | 3 | 3 | 3 | 4 | 4 | 5 | 1 |
| LT-60 | 5.56 mm | 3 | 4 | 4 | 4 | 5 | 6 | 8 | 2 |
| DM-14 | 7.62 mm | 2 | 2 | 3 | 3 | 3 | 3 | 4 | 1 |
| PG-12 | Shotgun shell | 1 | 1 | 2 | 2 | 2 | 2 | 3 | 1 |
| YS-12 | Shotgun shell | 2 | 2 | 2 | 2 | 3 | 3 | 4 | 1 |
| KX-338 | .338 | 1 | 1 | 1 | 1 | 1 | 2 | 2 | 1 |
| BL-40 | 40 mm grenade | 22 health at the centre, ends at 5 blocks | | | | | | | |
| RK-7 | Rocket | 30 health at the centre, ends at 6 blocks | | | | | | | |

Damage falls with distance. Bullets drop and take time to arrive.

- **RV-44** is a revolver: all six rounds load at once; it takes no magazine or suppressor.
- **LK-30** is a lever-action rifle: it loads round by round, and you can fire in the middle of loading.
- **YS-12** is a semi-automatic shotgun: it hits lighter than the PG-12 and fires two and a half times as fast.
- **FS-45** has its suppressor built in. Its shots cannot be heard beyond 48 blocks.
- **BL-40** lobs a 40 mm grenade. It does not break blocks unless a setting allows it.

![RV-44 in hand](docs/resimler/elde-rv44.png)

![Aiming the LK-30](docs/resimler/nisan-lk30.png)

![BL-40 in hand](docs/resimler/elde-bl40.png)

![A target dummy through the KX-338 scope](docs/resimler/nisan-kx338.png)

![PG-12 at the moment of firing, pellets hitting the ground](docs/resimler/ates-pg12.png)

![KZ-47 during a magazine change](docs/resimler/doldurma-kz47.png)

![LT-60 in another player's hands](docs/resimler/disaridan-lt60.png)

### Rounds

Rounds sit in the inventory one by one. R takes only the missing ones, nothing left in the gun is wasted. The **Ammo Box** holds 9 slots of rounds, the **Ammo Vest** you wear holds 18, and guns also reload from them. Firing drops **empty casings**; 32 of them become 1 copper at the bench.

All rounds except shells, grenades and rockets come in special kinds, switched with X:

| Kind | Difference |
|---|---|
| Armour piercing | Ignores 35 more points of armour and passes cover better; 15 percent less damage |
| Hollow point | 25 percent more damage without armour; weak against armour and cover |
| Tracer | You can see its path |

### Attachments

Attachments are items made at the bench. You fit them on the Z screen, and they return to your inventory when removed. The screen shows every number of the gun and what the attachment changes. Attachments never change damage.

![TK-4 attachment screen: damage, hits to kill and attachments](docs/resimler/eklenti-ekrani.png)

![TK-4 with a holographic sight, muzzle and magazine attachments](docs/resimler/elde-eklentili.png)

The **night scope** lights up the dark. The **thermal scope** draws a bright line around living things, through smoke as well, but never through walls. Both run for one minute on one redstone.

![The range at midnight through the night scope](docs/resimler/gece-durbunu.png)

![The thermal scope shows three monsters behind a cloud of smoke](docs/resimler/termal.png)

### Aim, bracing and wear

- Resting the gun on a block or a corner in front of you cuts recoil by 40 percent and spread by half while aiming.
- Scopes of 4x and more sway a little. Holding your breath with the sprint key stops it for 4 seconds.
- A gun lasts one hundred magazines. After that it jams, and at most 4 steel at the bench makes it as good as new. Armour is repaired on the same screen.
- A **repair kit** gives back a third of a gun's life away from the bench.
- **Paints:** desert, forest, snow, city, ember and gold. Hold the gun in your other hand and right-click with the paint. Paint remover brings the old colour back.

![The repair screen of the bench](docs/resimler/tezgah-onarim.png)

## Armour and wounds

The **ballistic set** has three levels. Each piece protects what it covers: the helmet the head, the vest the body, the leggings and boots the limbs.

| Set | Stops bullets | Against swords | Slows you |
|---|---|---|---|
| Iron / Diamond / Netherite | 18% / 30% / 36% | as in the game | no |
| Ballistic I | 50% | between iron and diamond | no |
| Ballistic II | 60% | diamond | 3% |
| Ballistic III | 70% | netherite | 6% |

- You raise the level at the bench; the piece keeps its enchantments and wear.
- Protection adds 2 points per level, Projectile Protection 3, up to 80 percent in total.
- A piece wears by 1 percent at most once every ten seconds from bullets. A full magazine does not shred it.
- Shields do not stop bullets.
- A hit that takes more than 6 health after armour makes you **bleed** for 10 seconds. It never kills. A **bandage** from wool and string stops it.

![A player wearing ballistic set III](docs/resimler/zirh-3.png)

## Medical items, knife and worn gear

| Item | What it does |
|---|---|
| Bandage | Stops bleeding |
| Medkit | Gives 5 hearts in four seconds and stops bleeding |
| Adrenaline shot | 10 seconds of speed, 5 seconds of regeneration, once every half minute |
| Combat knife | Faster than a sword; 3 extra hearts from behind |
| Binoculars | 7x zoom, shows distance and bearing |
| Night-vision goggles | Light up the dark, 2 minutes per redstone |
| Gas mask | Thins the smoke around you, halves molotov damage |
| Ammo vest | 18 slots of rounds, faster reloads |
| Camouflage suit | All three pieces cut the distance at which monsters notice you to a third. It does not hide you from players |
| Parachute | Opens while you fall and glides where you look |

![The camouflage suit](docs/resimler/kamuflaj.png)

![Gas mask and ammo vest](docs/resimler/maske-yelek.png)

![Midnight through the night-vision goggles](docs/resimler/gozluk.png)

![The binoculars show the distance](docs/resimler/el-durbunu.png)

![An open parachute](docs/resimler/parasut.png)

## Cover

**Sandbags** stop every bullet and can be stacked.


Bullets pass through thin and soft blocks and get weaker. Stone, dirt and metal stop them, glass breaks. Share of the damage left behind one block:

| Ammo | Leaves, bars | Wool, hay | Wood |
|---|---|---|---|
| Shotgun shell | 68% | 55% | 9% |
| 9 mm | 72% | 60% | 20% |
| Heavy pistol | 77% | 67% | 33% |
| 5.56 mm | 83% | 75% | 50% |
| 7.62 mm | 86% | 80% | 60% |
| .338 | 91% | 88% | 75% |

## Grenades

Right-click throws them, sneaking makes the throw short.

| Grenade | What it does |
|---|---|
| Frag | Explodes after 2.5 seconds; kills up close, ends at 8 blocks. Walls protect you, and it does not break blocks by default |
| Flashbang | Whitens the screen of whoever looks at it and stuns monsters within 12 blocks for 4 seconds |
| Smoke | Blocks sight from both sides for 18 seconds. Armed pillagers and turrets cannot see through it either |
| Molotov | Burns for 8 seconds where it breaks, without setting blocks on fire |

![A smoke cloud from outside](docs/resimler/sis.png)

![A molotov burning on the ground](docs/resimler/molotof.png)

## Mines, charges and positions

| Block | What it does |
|---|---|
| Landmine | Arms in 3 seconds and goes off under whoever steps on it: 20 health at the centre, ends at 4 blocks. Safe for its owner and their team. The owner sneaks and right-clicks with an empty hand to take it back; it goes off if a stranger tries to break it |
| Remote charge | Sticks to any surface and goes off from up to 64 blocks with the detonator: 28 health at the centre, ends at 6 blocks |
| Barbed wire | Slows and wounds whoever walks through |
| Gun rack | Shows three guns on the wall. Take them with an empty hand |
| Ammo crate | 27 slots, takes only rounds. Works with hoppers |

Mines and charges do not break blocks unless a setting allows it.

![A sandbag wall with barbed wire behind it](docs/resimler/siper.png)

![A landmine and remote charges](docs/resimler/mayin.png)

![LK-30, a desert-painted YS-12 and KX-338 on the gun rack](docs/resimler/silah-rafi.png)

## Gunsmith and advancements

A gun bench placed in a village turns a jobless villager into a **gunsmith**. They sell rounds, parts, repair kits and medkits for emeralds, and buy gunpowder, copper and iron. They never sell finished guns.

21 advancements lead the way from the pipe pistol to the third tier.

![The gunsmith](docs/resimler/silahci.png)

![The field guide](docs/resimler/rehber.png)

## Pillagers, loot and bosses

- One in four pillagers in outposts, patrols and raids carries a gun: NT-9, HM-9, PG-12 or KZ-47. Their bullets do half of the gun's body damage to players.
- They drop rounds and sometimes a part. They never drop a finished gun.
- Outpost chests hold rounds, bandages and gun parts.
- Bosses such as the Wither, the Dragon and the Warden take 35 percent of bullet damage.

![Four armed pillagers](docs/resimler/yagmacilar.png)

## Sentry turret

Place it and right-click with 5.56 rounds to load it. It shoots monsters within 24 blocks, but not players, animals or monsters that are not angry. A redstone signal silences it. Sneak and right-click with an empty hand to take the rounds back.

![The sentry turret firing at approaching monsters](docs/resimler/taret.png)

## Shooting range and target dummy

Right-click the **range board** and moving targets appear behind it for 60 seconds. A head is worth 25 points, the body 10, a limb 5, and far targets give extra. The best five players stay on the board.

![The range board and the targets behind it](docs/resimler/poligon.png)

The **target dummy** shows where it was hit and the damage. You can dress it in armour.

![NT-9 hit the dummy's head for 11 damage](docs/resimler/kukla-90.png)

## Settings

The settings are in `config/barrelworks-synced.toml`. In multiplayer the server's file counts.

| Setting | What it does | Default |
|---|---|---|
| `damage_multiplier` | All damage | 1.0 |
| `boss_damage` | Share that reaches bosses | 0.35 |
| `bullets_break_glass` | Bullets break glass | on |
| `bullets_pierce_blocks` | Bullets pass through leaves, wool and wood | on |
| `rocket_breaks_blocks` | Rockets break blocks | on |
| `drop_casings` | Empty casings drop | on |
| `gun_wear` | Guns wear out | on |
| `bleeding` | Heavy hits cause bleeding | on |
| `disabled_guns` | Guns that cannot be fired or made | empty |
| `disabled_items` | Other items that cannot be made or used, such as `landmine`, `parachute` | empty |
| `disabled_dimensions` | Worlds where guns do not work | the Kule Savaşı arena |
| `armed_pillagers` | Share of armed pillagers | 0.25 |
| `pillager_damage` | Share of a pillager's bullet | 0.5 |
| `loot` | Chest and pillager loot | on |
| `grenades` | Grenades | on |
| `grenades_break_blocks` | Frag grenades and the BL-40 break blocks | off |
| `mines_and_charges_break_blocks` | Landmines and remote charges break blocks | off |
| `turret_shoots_players` | Turrets also shoot strangers | off |
| `turret_damage` | Share of a turret's bullet | 0.5 |

## Together with Kule Savaşı

It runs in the same game as [Kule Savaşı](https://github.com/CaYatur/KuleSavasi) and does not need it. Shared keys act only for the mod of the gun in your hand. The guns and grenades of this mod do not work in the Kule Savaşı arena.

## About the pictures

The pictures come from the real game window opened by the automated test and were not edited. The player names in them belong to the test.

## Development

`./gradlew build` puts the file into `build/libs`. State of the code: [docs/DURUM.md](docs/DURUM.md). What was tested: [docs/DENEMELER.md](docs/DENEMELER.md). Both are in Turkish.

## License

Copyright (c) 2026 ÇAĞAN TURGUT (CaYatur) — [CaYaDev](https://cayadev.com). All rights reserved. You may download the mod from here and use it in your own game and on your own server; uploading it elsewhere or reusing its parts needs written permission. Full text: [LICENSE](LICENSE).
