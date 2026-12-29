# Durum

Bu dosya, işi başkası devralınca nereden sürdüreceğini bilsin diye tutulur. Her adımda güncellenir.

- Biten: 0.6.0. Planın altı adımı ve on fikir kodlandı ve otomatik denendi, bkz. [PLAN.md](PLAN.md) ve [DENEMELER.md](DENEMELER.md).
- Sırada: sahibinin kendi denemesinden çıkacak düzeltmeler. Elle oynanmadı.
- Kaynak: silahların modeli, sesi, animasyonu, atış motoru, sis ve bomba sesleri Kule Savaşı'ndan alındı. O depoya bağlılık yoktur.

## Çalışma düzeni

- Depo herkese açıktır. Biten iş `main`'de durur; yarım iş `gelistirme` dalında tutulur, denemeleri geçince birleştirilir. Pull request açılmaz.
- Commit, sürüm ve belgelerde ortak yazar veya "ile üretildi" satırı bulunmaz.
- Yeni mekanik önce sahibiyle konuşulur, sonra kodlanır.
- Sürümler taslak olarak hazırlanır (`Sürüm taslağı` iş akışı), yayımlamak sahibinindir.

## Yapı

- `core/`: Minecraft'sız kurallar ve bütün sayılar. `Gun`, `Ammo`, `Round`, `DamageTable`, `BulletArmor`, `BallisticSet`, `Cover`, `GunState`, `AmmoRules`, `FireClock`, `SpreadModel`, `Bench` (tezgâh tarifleri), `Repairs`, `Bleeding`, `Bracing`, `Breath`, `Bomb`, `Turret`, `RangeScore`, `SmokePuffs`.
- `src/main` sunucu: `gun/Guns` oyuncunun silah motoru, `gun/OtherShots` yağmacı ve taretin atışı, `gun/Strike` ortak isabet, `gun/Ballistics` merminin yolu, `gun/ArmorValues` zırhın değeri ve yıpranması, `gun/ArmedPillagers`, `gun/BombEntity`, `gun/Smoke`, `bench/Workbench`, `world/` pano, taret ve ganimet, `effect/ModEffects` kanama.
- `src/main` istemci, `client/`: `GunAnimator` ve `GunViewmodelRenderer` elde görünüm, `GunHud`, `GunFx`, `BenchScreen`, `GunRefitScreen`, `ScopeVision` gece ve termal, `SmokeClouds`, `TurretRenderer`, `RangeBoardRenderer`.
- `src/itest`: gerçek sunucu ve istemciyle denemeler, dağıtılan dosyaya girmez.
- `tools/tarifler.py`: çalışma masası tarifleri, tarif kitabı, ganimet, etiketler. `tools/silah/uret.py`: silah, eşya, bomba, taret ve tezgâh modelleri. `tools/zirh/uret.py`: zırh dokuları. `tools/silah/efekt.py`: ekran ve parıltı dokuları. `tools/silah/ses.py` ve `tools/gen_gun_sounds.py`: sesler.
- `tools/api.sh` ve `api.yml`: oyunun ve NeoForge'un sınıf imzalarını iş akışında yazdırır; Maven'e ulaşamayan makineden çalışırken işe yarar.

README iki dildedir (`README.md`, `README.en.md`) ve birlikte güncellenir. Resimler yalnız istemci denemesinden, dokunulmadan alınır.
