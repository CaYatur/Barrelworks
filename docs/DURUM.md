# Durum

Bu dosya, işi başkası devralınca nereden sürdüreceğini bilsin diye tutulur. Her adımda güncellenir.

- Biten: 0.6.0, planın altı adımı ve on fikir. 0.7.0, iki Minecraft sürümü, hata taraması ve yeni eşyalar. Bkz. [PLAN.md](PLAN.md) ve [DENEMELER.md](DENEMELER.md).
- Sırada: sahibinin kendi denemesinden çıkacak düzeltmeler. Elle oynanmadı.
- Kaynak: silahların modeli, sesi, animasyonu, atış motoru, sis ve bomba sesleri Kule Savaşı'ndan alındı. O depoya bağlılık yoktur.

## Çalışma düzeni

- Depo herkese açıktır. Biten iş `main`'de durur; yarım iş `gelistirme` dalında tutulur, denemeleri geçince birleştirilir. Pull request açılmaz.
- Commit, sürüm ve belgelerde ortak yazar veya "ile üretildi" satırı bulunmaz.
- Yeni mekanik önce sahibiyle konuşulur, sonra kodlanır.
- Sürümler taslak olarak hazırlanır (`Sürüm taslağı` iş akışı), yayımlamak sahibinindir.

## İki Minecraft sürümü

Aynı koddan iki dosya çıkar: `Barrelworks-<sürüm>-mc26.3.jar` ve `Barrelworks-<sürüm>-mc26.4.1.jar`. Kule Savaşı 26.3'te olduğu için 26.3 dosyası da sürer.

- `surumler/26.3.properties`, `surumler/26.4.properties`: oyunun ve NeoForge'un sürümü.
- `./gradlew build` 26.3'ü, `./gradlew build -Pmc=26.4` 26.4'ü derler. Denemeler de aynı seçenekle koşar.
- `src/mc26.3`, `src/mc26.4`: yalnız sürüme göre değişen kod. İkisinde de aynı adlı `compat` sınıfları vardır; `src/main` sürümü bilmez, hep onları çağırır.
- `derle.yml` bütün denemeleri iki sürümde de koşar, `taslak.yml` sürüm taslağına iki dosyayı da koyar.

### Bir sonraki Minecraft sürümüne geçmek

1. `surumler/` altına yeni bir dosya aç: `minecraft_version`, `minecraft_version_range`, `neo_version`, `jei_version` (NeoForge sürümleri maven.neoforged.net'te).
2. En yakın sürümün klasörünü kopyala: `src/mc26.4` yeni adla.
3. `derle.yml`'e yeni sürümün işini ekle ve gönder. İlk koşu derleme hatalarını listeler.
4. JEI o sürüme çıktıysa `jei_version`'ı yaz (maven.blamejared.com, `mezz/jei`); çıkmadıysa `client/jei` klasörünü o sürüme gelene kadar ayırmak gerekir.
5. Hatası olan sınıfın yeni hâlini `tools/api.sh` (iş akışı `api.yml`) ile yazdır. Değişen çağrıyı `src/main`'de sürüme göre ayırma: `compat` altındaki sınıfa taşı, her sürümün klasöründe kendi hâlini yaz.
6. Yalnız derlenmesi yetmez: gölgeleyiciler (`assets/barrelworks/shaders`), veri dosyaları ve ses adları ancak oyun açılınca bozulur. İstemci denemelerinin resimlerine de bak; gece ve termal dürbün, sis ve modeller.
7. Desteği bırakılacak eski sürümün `surumler/` dosyasını, `src/mc…` klasörünü ve `derle.yml`'deki işini sil.

26.4'e geçerken değişenler, sonrakinde de ilk bakılacak yerler: blok sesleri, ekran çiziminin imzaları, varlık ve blok çizerlerinin kaydı, sis için çizim hattı, ekranı kaplayan gölgeleyici (artık modun kendi dosyası), blok varlığının ağ paketi.

## Yapı

- `core/`: Minecraft'sız kurallar ve bütün sayılar. `Gun`, `Ammo`, `Round`, `DamageTable`, `BulletArmor`, `BallisticSet`, `Cover`, `GunState`, `AmmoRules`, `FireClock`, `SpreadModel`, `Bench` (tezgâh tarifleri), `Repairs`, `Bleeding`, `Bracing`, `Breath`, `Bomb`, `Turret`, `RangeScore`, `SmokePuffs`.
- `src/main` sunucu: `gun/Guns` oyuncunun silah motoru, `gun/OtherShots` yağmacı ve taretin atışı, `gun/Strike` ortak isabet, `gun/Ballistics` merminin yolu, `gun/ArmorValues` zırhın değeri ve yıpranması, `gun/ArmedPillagers`, `gun/BombEntity`, `gun/Smoke`, `bench/Workbench`, `world/` pano, taret ve ganimet, `effect/ModEffects` kanama.
- `src/main` istemci, `client/`: `GunAnimator` ve `GunViewmodelRenderer` elde görünüm, `GunHud`, `GunFx`, `BenchScreen`, `GunRefitScreen`, `ScopeVision` gece ve termal, `SmokeClouds`, `TurretRenderer`, `RangeBoardRenderer`.
- 0.7.0 ekleri: `gun/Blast` ortak patlama (roket, BL-40, mayın, patlayıcı), `gun/Explosives` mayın ve uzaktan patlayıcının değerleri, `item/Gear` giyilenlerin davranışı, `item/Worn` giyilen eşyanın açık ve pil bilgisi, `item/AmmoBoxItem.menu` kutu, yelek ve sandığın ekranı, `block/` ile `world/` yere konanlar, `world/Gunsmith` köylü, `client/GearView` el dürbünü, gözlük ve kubbe, `client/GuideScreen` rehber, `client/jei` JEI eklentisi (JEI yoksa hiç yüklenmez). Kuralları `core/`: `Paint`, `Backstab`, `Camouflage`, `Canopy`, `Repairs.kit`.
- `src/itest`: gerçek sunucu ve istemciyle denemeler, dağıtılan dosyaya girmez.
- `tools/tarifler.py`: çalışma masası tarifleri, tarif kitabı, ganimet, etiketler. `tools/silah/uret.py`: silah, eşya, bomba, taret ve tezgâh modelleri. `tools/zirh/uret.py`: zırh dokuları, `tools/zirh/koylu.py` silahçının kıyafeti. `tools/silah/efekt.py`: ekran ve parıltı dokuları. `tools/silah/ses.py` ve `tools/gen_gun_sounds.py`: sesler.
- `tools/api.sh` ve `api.yml`: oyunun ve NeoForge'un sınıf imzalarını iş akışında yazdırır; Maven'e ulaşamayan makineden çalışırken işe yarar.

README iki dildedir (`README.md`, `README.en.md`) ve birlikte güncellenir. Resimler yalnız istemci denemesinden, dokunulmadan alınır.
