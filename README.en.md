# Barrelworks

*[Türkçe](README.md) | English*

A realistic gun mod for NeoForge 26.3: 11 guns, 7 kinds of ammo, damage by hit location, armour that works against bullets, and real cover.

![The TK-4 in hand, two target dummies on the range](docs/resimler/elde-tk4.png)

This version (0.1.0) is the first step: everything comes from creative mode. The gun bench, recipes, the mod's own armour and attachment items are not in yet, see [what comes next](#planned).

The pictures show the game in Turkish. The mod itself is translated into both Turkish and English.

## Install

1. Install NeoForge 26.3.0.119 or newer.
2. Put the mod file in the `mods` folder.
3. In multiplayer the file must be on the server and on every player's computer.

The guns are in the **Barrelworks** creative tab.

![The Barrelworks creative tab: guns, ammo and the target dummy](docs/resimler/esyalar.png)

## Keys

The keys only work while you hold one of the mod's guns. You can change them in Minecraft's key settings.

| Key | Action |
|---|---|
| Left click | Fire |
| Right click (hold) | Aim |
| R | Reload |
| B | Fire mode |
| Z | Attachment screen (creative mode only for now) |
| Y | Inspect the gun |

## Guns

Close-range body hits needed to kill a player at full health (10 hearts):

| Gun | Ammo | No armour | Iron | Diamond | Netherite | Bare head |
|---|---|---|---|---|---|---|
| NT-9 | 9 mm | 4 | 5 | 6 | 6 | 2 |
| Baron .50 | Heavy pistol | 2 | 3 | 3 | 3 | 1 |
| HM-9 | 9 mm | 4 | 5 | 6 | 6 | 2 |
| VX-45 | Heavy pistol | 5 | 6 | 7 | 7 | 3 |
| TK-4 | 5.56 mm | 3 | 3 | 4 | 4 | 1 |
| KZ-47 | 7.62 mm | 2 | 3 | 3 | 3 | 1 |
| LT-60 | 5.56 mm | 3 | 4 | 4 | 4 | 2 |
| DM-14 | 7.62 mm | 2 | 2 | 3 | 3 | 1 |
| PG-12 | Shotgun shell | 1 | 1 | 2 | 2 | 1 |
| KX-338 | .338 | 1 | 1 | 1 | 1 | 1 |
| RK-7 | Rocket | 30 damage at the centre, none past 6 blocks | | | | |

Damage falls with distance. Bullets drop and take time to arrive.

![A target dummy through the KX-338 scope](docs/resimler/nisan-kx338.png)

![The PG-12 as it fires, pellets hitting the ground](docs/resimler/ates-pg12.png)

![Changing the KZ-47 magazine](docs/resimler/doldurma-kz47.png)

![The LT-60 in another player's hands](docs/resimler/disaridan-lt60.png)

### Bullets and armour

- The helmet covers the head, the chestplate the body, leggings and boots the limbs.
- Iron stops 18%, diamond 30% and netherite 36%. Protection adds 2 points a level and Projectile Protection 3, up to 80% in total.
- A piece of armour wears from bullets at most once every ten seconds, by 1%.
- Shields don't stop bullets.
- Bosses such as the Wither and the Ender Dragon take 35% of bullet damage.
- Rounds are single items in your inventory. R takes only the missing ones, so rounds left in the gun are never lost.

### Cover

Bullets go through thin and soft blocks and lose power. Stone, dirt and metal stop them, glass breaks. Share of the damage that gets through one full block:

| Ammo | Leaves, bars | Wool, hay | Wood |
|---|---|---|---|
| Shotgun shell | 68% | 55% | 9% |
| 9 mm | 72% | 60% | 20% |
| Heavy pistol | 77% | 67% | 33% |
| 5.56 mm | 83% | 75% | 50% |
| 7.62 mm | 86% | 80% | 60% |
| .338 | 91% | 88% | 75% |

### Attachments

There are sights and scopes, muzzle devices, magazines and underbarrel parts. The screen lists every number of the gun and what a part changes. Attachments never change damage.

![The TK-4 attachment screen: damage, hits to kill and parts](docs/resimler/eklenti-ekrani.png)

![A TK-4 with a holographic sight, a muzzle device and a magazine fitted](docs/resimler/elde-eklentili.png)

### Target dummy

It shows where it was hit and for how much. You can put armour on it.

![The NT-9 hit the dummy's head for 11 damage](docs/resimler/kukla-90.png)

## Settings

Settings are in `config/barrelworks-synced.toml`. In multiplayer the server's file counts.

| Setting | What it does | Default |
|---|---|---|
| `damage_multiplier` | All bullet damage | 1.0 |
| `boss_damage` | Share that bosses take | 0.35 |
| `bullets_break_glass` | Bullets break glass | on |
| `bullets_pierce_blocks` | Bullets go through leaves, wool and wood | on |
| `rocket_breaks_blocks` | Rockets break blocks | on |
| `disabled_dimensions` | Dimensions where guns don't work | the Kule Savaşı arena |

## Planned

None of this is in the current version:

- **Gun bench:** guns, ammo and parts made from resources in survival. Armour-piercing, hollow-point and tracer rounds, an ammo box, casings, two makeshift guns.
- **Armour:** a ballistic set with three levels, bleeding and bandages.
- **Attachment items:** gun wear and repair, bracing on cover, breath hold, night and thermal scopes.
- **Mobs:** armed pillagers, loot, a shooting range with scores.
- **Grenades and a sentry turret.**

## About the pictures

The pictures come from a real game window opened by the automated tests and are not edited. The player names in them belong to the tests.

## Development

`./gradlew build` writes the mod file to `build/libs`. The notes for developers are in Turkish: [docs/DURUM.md](docs/DURUM.md) for the state of the code, [docs/DENEMELER.md](docs/DENEMELER.md) for what has been tested.

## License

Copyright (c) 2026 ÇAĞAN TURGUT (CaYatur) — [CaYaDev](https://cayadev.com). All rights reserved. You may download the mod from here and use it in your own game and on your own server; uploading it elsewhere or reusing its parts needs written permission. Full text: [LICENSE](LICENSE).
