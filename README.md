# Barrelworks

*Türkçe | [English](README.en.md)*

NeoForge 26.3 için gerçekçi silah modu. 11 silah, 7 mermi türü, isabet bölgesine göre hasar, mermiye karşı çalışan zırh ve gerçek siper.

![TK-4 elde, atış alanında iki hedef kuklası](docs/resimler/elde-tk4.png)

Bu sürüm (0.1.0) ilk adımdır: her şey yaratıcı moddan alınır. Tezgâh, tarifler, moda özel zırhlar ve eklenti eşyaları henüz yok, sırası [aşağıda](#sırada).

## Kurulum

1. NeoForge 26.3.0.119 veya üstünü kur.
2. Mod dosyasını `mods` klasörüne koy.
3. Çok oyunculu oyunda dosya hem sunucuda hem her oyuncuda bulunmalıdır.

Silahlar yaratıcı moddaki **Barrelworks** sekmesindedir.

![Yaratıcı moddaki Barrelworks sekmesi: silahlar, mermiler ve hedef kuklası](docs/resimler/esyalar.png)

## Tuşlar

Tuşlar yalnız bu modun silahı eldeyken çalışır, Minecraft'ın tuş ayarlarından değiştirilir.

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

Hasar uzaklaştıkça azalır. Mermi düşer ve yolda zaman geçirir.

![KX-338 dürbününden hedef kuklası](docs/resimler/nisan-kx338.png)

![PG-12 ateş ettiği anda, saçmalar yere vuruyor](docs/resimler/ates-pg12.png)

![KZ-47 şarjörü değişirken](docs/resimler/doldurma-kz47.png)

![Başka bir oyuncunun elinde LT-60](docs/resimler/disaridan-lt60.png)

### Mermi ve zırh

- Miğfer kafayı, göğüslük gövdeyi, pantolon ile bot kol ve bacağı korur.
- Demir yüzde 18, elmas yüzde 30, netherit yüzde 36 korur. Koruma büyüsü seviye başına 2, Mermi Koruması 3 puan ekler, toplam en çok yüzde 80 olur.
- Bir zırh parçası mermiden on saniyede en çok bir kez, yüzde 1 yıpranır.
- Mermi kalkana takılmaz.
- Wither ve Ejderha gibi bosslara mermi hasarının yüzde 35'i işler.
- Mermi envanterde tek tek durur. R yalnız eksik mermiyi alır, silahta kalan boşa gitmez.

### Siper

Mermi ince ve yumuşak bloktan zayıflayarak geçer. Taş, toprak ve metal durdurur, cam kırılır. Bir blok kalınlığın arkasına hasarın geçen payı:

| Mermi | Yaprak, parmaklık | Yün, saman | Ahşap |
|---|---|---|---|
| Av fişeği | %68 | %55 | %9 |
| 9 mm | %72 | %60 | %20 |
| Ağır tabanca | %77 | %67 | %33 |
| 5.56 mm | %83 | %75 | %50 |
| 7.62 mm | %86 | %80 | %60 |
| .338 | %91 | %88 | %75 |

### Eklentiler

Nişangâh ve dürbün, namlu, şarjör ve namlu altı parçaları vardır. Ekran, silahın bütün sayılarını ve eklentinin neyi değiştirdiğini gösterir. Eklenti hasarı değiştirmez.

![TK-4 eklenti ekranı: hasar, öldürme sayısı ve eklentiler](docs/resimler/eklenti-ekrani.png)

![Holografik nişangâh, namlu ve şarjör eklentisi takılı TK-4](docs/resimler/elde-eklentili.png)

### Hedef kuklası

Vurulduğu bölgeyi ve hasarı üstünde yazar. Üstüne zırh giydirilebilir.

![NT-9 kuklanın kafasına 11 hasar verdi](docs/resimler/kukla-90.png)

## Ayarlar

Ayarlar `config/barrelworks-synced.toml` dosyasındadır. Çok oyunculu oyunda sunucudaki dosya geçerlidir.

| Ayar | İş | Baştan |
|---|---|---|
| `damage_multiplier` | Bütün mermi hasarı | 1.0 |
| `boss_damage` | Bosslara işleyen pay | 0.35 |
| `bullets_break_glass` | Mermi cam kırar | açık |
| `bullets_pierce_blocks` | Mermi yaprak, yün ve ahşaptan geçer | açık |
| `rocket_breaks_blocks` | Roket blok kırar | açık |
| `disabled_dimensions` | Silahların çalışmadığı dünyalar | Kule Savaşı arenası |

## Sırada

Bunlar henüz sürümde yok:

- **Tezgâh:** silah, mermi ve parçalar survivalda kaynaklarla yapılır. Zırh delici, dağılan uçlu ve izli mermi, mühimmat kutusu, boş kovan, iki toplama silah.
- **Zırh:** üç seviyeli balistik set, kanama ve bandaj.
- **Eklenti eşyaları:** silah yıpranması ve onarım, siperden destek, nefes tutma, gece ve termal dürbün.
- **Canlılar:** silahlı yağmacılar, ganimet, puanlı atış alanı.
- **Bombalar ve taret.**

## Resimler hakkında

Resimler otomatik denemenin açtığı gerçek oyun penceresinden alındı, üzerlerinde oynanmadı. Görünen oyuncu adları denemenindir.

## Geliştirme

`./gradlew build`, dosya `build/libs` içine çıkar. Kod durumu: [docs/DURUM.md](docs/DURUM.md). Neyin denendiği: [docs/DENEMELER.md](docs/DENEMELER.md).

## Lisans

Copyright (c) 2026 ÇAĞAN TURGUT (CaYatur) — [CaYaDev](https://cayadev.com). Tüm hakları saklıdır. Modu buradan indirip kendi oyununda ve sunucunda kullanabilirsin; başka yere yüklemek veya parçalarını kullanmak yazılı izin ister. Tam metin: [LICENSE](LICENSE).
