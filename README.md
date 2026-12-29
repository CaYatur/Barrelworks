# Barrelworks

NeoForge 26.3 için gerçekçi silah modu. 11 silah, 7 mermi türü, isabet bölgesine göre hasar ve mermiye karşı çalışan zırh.

Bu sürüm ilk adımdır: her şey yaratıcı moddan alınır. Tezgâh, tarifler, moda özel zırhlar ve eklenti eşyaları sonraki adımlarda gelir.

## Kurulum

NeoForge 26.3.0.119 veya üstü gerekir. Mod dosyası `mods` klasörüne konur; çok oyunculu oyunda sunucuda ve her oyuncuda bulunmalıdır.

## Tuşlar

Tuşlar yalnız bu modun silahı eldeyken çalışır.

| Tuş | İş |
|---|---|
| Sol tık | Ateş |
| Sağ tık (basılı) | Nişan |
| R | Doldur |
| B | Ateş modu |
| Z | Eklenti ekranı (şimdilik yalnız yaratıcı mod) |
| Y | Silahı incele |

## Silahlar

Yakından, canı tam (10 kalp) oyuncuyu öldüren gövde isabeti:

| Silah | Mermi | Zırhsız | Demir | Elmas | Netherit | Zırhsız kafa |
|---|---|---|---|---|---|---|
| NT-9 | 9 mm | 4 | 5 | 6 | 6 | 2 |
| Baron .50 | Ağır tabanca | 2 | 3 | 3 | 3 | 1 |
| HM-9 | 9 mm | 4 | 5 | 6 | 6 | 2 |
| VX-45 | Ağır tabanca | 5 | 6 | 7 | 7 | 3 |
| TK-4 | 5.56 mm | 3 | 3 | 4 | 4 | 1 |
| KZ-47 | 7.62 mm | 2 | 3 | 3 | 3 | 1 |
| LT-60 | 5.56 mm | 3 | 4 | 4 | 4 | 2 |
| DM-14 | 7.62 mm | 2 | 2 | 3 | 3 | 1 |
| PG-12 | Av fişeği | 1 | 1 | 2 | 2 | 1 |
| KX-338 | .338 | 1 | 1 | 1 | 1 | 1 |
| RK-7 | Roket | merkezde 30 can, 6 blokta biter | | | | |

- Miğfer kafayı, göğüslük gövdeyi, pantolon ile bot kol ve bacağı korur.
- Koruma büyüsü seviye başına 2, Mermi Koruması 3 puan ekler. Koruma en çok yüzde 80 olur.
- Bir zırh parçası mermiden on saniyede en çok bir kez, yüzde 1 yıpranır.
- Bosslara mermi hasarının yüzde 35'i işler.
- Mermi envanterde tek tek durur. R yalnız eksik mermiyi alır, silahta kalan boşa gitmez.
- Mermi kalkana takılmaz, cam kırar, yaprak ve yün gibi ince blokları deler.

## Ayarlar

Sunucu ayarları dünyanın `serverconfig/barrelworks-server.toml` dosyasındadır: genel hasar, boss hasarı, cam kırma, roketin blok kırması ve silahların kapalı olduğu dünyalar. Kule Savaşı'nın arenası baştan kapalı listededir, iki mod birlikte kurulabilir.

## Derleme

`./gradlew build`, dosya `build/libs` içine çıkar. Kod durumu: [docs/DURUM.md](docs/DURUM.md).

Tüm hakları saklıdır.
