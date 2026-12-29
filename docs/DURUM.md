# Durum

Bu dosya, işi başkası devralınca nereden sürdüreceğini bilsin diye tutulur. Her adımda güncellenir.

- Sürüm: 0.1.0, adım 1 (yaratıcı modda 11 silah, mermiler, hedef kuklası).
- Kaynak: silahların modeli, sesi, animasyonu ve atış motoru Kule Savaşı 0.10.2'den alındı. O depoya bağlılık yoktur.

## Çalışma düzeni

- Kod doğrudan bu depoya gönderilir, sık sık. Pull request açılmaz.
- Commit, sürüm ve belgelerde ortak yazar veya "ile üretildi" satırı bulunmaz.
- Yeni mekanik önce sahibiyle konuşulur, sonra kodlanır. Plan: [PLAN.md](PLAN.md).
- Sürümler taslak olarak hazırlanır (`Sürüm taslağı` iş akışı), yayımlamak sahibinindir.

## Yapı

- `core/`: Minecraft'sız kurallar. `Gun` (bütün silah sayıları), `Ammo`, `DamageTable`, `BulletArmor`, `GunState`, `AmmoRules`, `FireClock`, `SpreadModel`.
- `src/main`: `gun/Guns` sunucudaki silah motoru, `gun/Ballistics` merminin yolu, `gun/ArmorValues` giyilen zırhın değeri ve yıpranması, `client/` görünüm, ekran ve ses.
- `src/itest`: gerçek sunucu ve istemciyle denemeler, dağıtılan dosyaya girmez.
- `tools/silah/uret.py`: silah, mermi ve kukla modellerini üretir. `tools/silah/ses.py` ve `tools/gen_gun_sounds.py`: sesler.

## Denemeler

GitHub Actions `Derle ve dene`: kural testleri ve derleme, sonra sahte oyuncularla sunucu denemesi, mod dosyasının gerçek sunucuda açılması ve ekran görüntülü istemci denemesi.
