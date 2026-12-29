# Plan

30 Aralık 2026'da onaylandı. Sıra:

1. **Ayrı mod:** 11 silah yeni hasarla, 7 mermi türü, hedef kuklası, yaratıcı mod, gerçek siper. (0.1.0)
2. **Tezgâh:** 3 kademeli silah tezgâhı; çelik, namlu, mekanizma, balistik kumaş; silah ve mermi tarifleri; mermi çeşitleri, mühimmat kutusu, boş kovan, iki toplama silah.
3. **Zırh:** 3 seviyeli balistik set. Mermiye karşı yüzde 50, 60 ve 70 korur; yakın dövüşte demir ile netherit arası. Kanama ve bandaj.
4. **Eklentiler:** eklentiler tezgâhta yapılan eşya olur, silah 3.000 atışta yıpranır ve tezgâhta onarılır. Siperden destek, nefes tutma, gece ve termal dürbün.
5. **Canlılar ve ayarlar:** moblara ve bosslara denge, silahlı yağmacılar, ganimet, sunucu ayarları, puanlı atış alanı, Kule Savaşı ile birlikte deneme.
6. **Bombalar ve taret:** parça, sersemletici, sis ve yakıcı bomba; nöbetçi taret.

Adımlar arasında oyun denemesi beklenmez, hepsi sırayla yapılır. Denemeler otomatiktir: [DENEMELER.md](DENEMELER.md).

## Yeni fikirler

30 Aralık 2026'da onu da onaylandı ("bence hepsi yapılabilir"). Sayılar önerilen varsayılandır, sunucu ayarı olabilen ayara bağlanır.

| Fikir | Adım | Varsayılan |
|---|---|---|
| Gerçek siper | 1, bitti | Yaprak 0,35, yün 0,50, ahşap 1,00 güç harcatır; taş durdurur |
| Mermi çeşitleri | 2 | Zırh delici: +35 delme, hasar 0,85. Dağılan uçlu: hasar 1,25, zırh 1,3 kat, delme 0. İzli: yolu görünür |
| Mühimmat kutusu ve boş kovan | 2 | 9 göz, yalnız mermi; 32 kovan 1 bakır |
| Toplama silahlar | 2 | Boru tabanca ve çift namlulu, normal çalışma masasında bakır, kalas ve çakmaktaşı |
| Kanama | 3 | Zırhtan sonra 6 candan çok alan mermi 10 sn kanatır, 2 saniyede 1 can, öldürmez; yün ve ipten bandaj durdurur |
| Siperden destek ve nefes | 4 | Bloğa dayanınca geri tepme yüzde 40, sapma yüzde 50 az; dürbünde koşma tuşu 4 sn tutar |
| Gece ve termal dürbün | 4 | Dakikada 1 kızıltaş; termal, canlıyı dumanın arkasında gösterir, duvarın arkasında göstermez |
| Silahlı yağmacılar | 5 | Dörtte biri, oyuncuya yarım hasar; mermi ve parça düşürür, hazır silah düşürmez |
| Atış alanı | 5 | Hareketli hedefler, 60 sn, puan tahtasında ilk beş |
| Nöbetçi taret | 6 | 5.56 yakar, 24 blokta düşman canlılara ateş eder, baştan oyunculara etmez |

Onaylanmış sayılar `core` içindeki `Gun`, `Ammo`, `BulletArmor`, `Cover` ve `DamageTable` sınıflarındadır.
