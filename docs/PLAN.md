# Plan

30 Aralık 2026'da onaylandı. Altı adım da 0.6.0 ile bitti:

1. **Ayrı mod:** 11 silah yeni hasarla, 7 mermi türü, hedef kuklası, yaratıcı mod, gerçek siper.
2. **Tezgâh:** 3 kademeli silah tezgâhı; çelik, namlu, mekanizma, balistik kumaş; silah ve mermi tarifleri; mermi çeşitleri, mühimmat kutusu, boş kovan, iki toplama silah.
3. **Zırh:** 3 seviyeli balistik set. Mermiye karşı yüzde 50, 60 ve 70 korur; yakın dövüşte demir ile netherit arası. Kanama ve bandaj.
4. **Eklentiler:** eklentiler tezgâhta yapılan eşya, silahın ömrü 100 şarjör, onarım. Siperden destek, nefes tutma, gece ve termal dürbün.
5. **Canlılar ve ayarlar:** bosslara denge, silahlı yağmacılar, ganimet, sunucu ayarları, atış poligonu, Kule Savaşı ile birlikte deneme.
6. **Bombalar ve taret:** parça, sersemletici, sis ve molotof; nöbetçi taret.

## On fikir

30 Aralık 2026'da onu da onaylandı ("bence hepsi yapılabilir"), hepsi yapıldı.

| Fikir | Yapılan sayılar | Ayarı |
|---|---|---|
| Gerçek siper | Yaprak 0,35, yün 0,50, ahşap 1,00 güç harcatır; taş durdurur | `bullets_pierce_blocks` |
| Mermi çeşitleri | Zırh delici: +35 delme, hasar 0,85. Dağılan uçlu: hasar 1,25, zırh 1,3 kat, delme 0. İzli: yolu görünür | yok |
| Mühimmat kutusu ve boş kovan | 9 göz, yalnız mermi; 32 kovan 1 bakır | `drop_casings` |
| Toplama silahlar | Boru tabanca BT-1 ve çift namlulu CT-2, normal çalışma masasında bakır, kalas ve çakmak taşı | `disabled_guns` |
| Kanama | Zırhtan sonra 6 candan çok alan mermi 10 sn kanatır, 2 saniyede 1 can, öldürmez; yün ve ipten bandaj durdurur | `bleeding` |
| Siperden destek ve nefes | Dayanınca geri tepme yüzde 40, sapma yüzde 50 az; dürbünde koşma tuşu 4 sn tutar | yok |
| Gece ve termal dürbün | Dakikada 1 kızıltaş; termal, canlıyı sisin arkasında gösterir, duvarın arkasında göstermez | yok |
| Silahlı yağmacılar | Dörtte biri, oyuncuya gövde hasarının yarısı; kafa isabeti fazladan vurmaz; mermi ve parça düşürür | `armed_pillagers`, `pillager_damage` |
| Atış poligonu | Hareketli hedefler, 60 sn, panoda ilk beş | yok |
| Nöbetçi taret | 5.56 yakar, 24 blok, TK-4 hasarının yarısı, baştan oyunculara ateş etmez | `turret_shoots_players`, `turret_damage` |

## 0.7.0 ekleri

30 Aralık 2026'da sahibi listenin tamamını seçti. Sayılar bugünkü tabloya göre ayarlandı: kimse eski silahları gereksiz kılmaz, patlayıcılar baştan blok kırmaz, her eşya sunucudan kapatılabilir.

| Ek | Karar | Ayar |
|---|---|---|
| RV-44, LK-30 | İlk kademe, ağır tabanca mermisi; yavaş ama iki isabet | `disabled_guns` |
| YS-12, FS-45, BL-40 | Son kademe. FS-45 susturucusu çıkmaz, BL-40 22 can ve 5 blok | `disabled_guns`, `grenades_break_blocks` |
| Savaş bıçağı | Arkadan 6 can fazla | `disabled_items` |
| Sağlık çantası, adrenalin | 4 sn'de 10 can; 10 sn hız, 5 sn yenilenme, 30 sn bekleme | `disabled_items` |
| Gece gözlüğü, maske, yelek, kamuflaj, paraşüt | Hepsi zırhın yerini tutar, koruması azdır: rahatlık karşılığında dayanıklılık gider | `disabled_items` |
| Mayın, uzaktan patlayıcı | 20 can 4 blok; 28 can 6 blok. Mayın sahibinde ve takımında tetiklenmez | `mines_and_charges_break_blocks`, `disabled_items` |
| Kum torbası, dikenli tel, raf, sandık | Kum torbası her mermiyi durdurur | `disabled_items` |
| Silahçı köylü | Hazır silah satmaz | yok |
| Gelişimler, rehber, boyalar, JEI | Boya yalnız görünümdür | yok |

Onaylanmış sayılar `core` içindeki `Gun`, `Ammo`, `Round`, `BulletArmor`, `BallisticSet`, `Cover`, `DamageTable`, `Bench`, `Bomb`, `Turret` ve `RangeScore` sınıflarındadır.
