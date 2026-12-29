# Denemeler

Neyin, hangi sürümde ve nasıl denendiği. Her adımda güncellenir. Denemeler GitHub Actions'taki `Derle ve dene` iş akışında koşar; son koşunun resimleri, günlükleri ve mod dosyası `deneme-ciktilari-silah`, `-ozellik` ve `-ikisi` dallarındadır.

## Nasıl denenir

| Tür | Ne yapar | Nerede |
|---|---|---|
| Kural testi | Bütün silah, zırh ve siper sayılarını plandaki tablolarla karşılaştırır, Minecraft'sız koşar | `core/src/test` |
| Sunucu denemesi | Gerçek sunucuya gerçek bağlantıyla giren sahte oyuncular ateş eder, vurulur, ölür | `src/itest`, `./gradlew runItestServer -Pitest=silah` (veya `tezgah`, `zirh`, `eklenti`, `dunya`, `bomba`, `hayatta`, `duello`, `uzun`) |
| Gerçek sunucu | Dağıtılan dosya boş bir NeoForge sunucusunda açılır | iş akışındaki `gerçek sunucu` |
| İstemci denemesi | Oyun penceresi açılır, fare ve tuş olaylarıyla oynanır, resim çekilir | `./gradlew runItestClient -Pbolum=silah` (veya `ozellik`, `ikisi`) |

Otomatik denemenin söyleyemediği: seslerin nasıl hissettirdiği, silahın elde verdiği his, dövüşün eğlenceli olup olmadığı.

## 0.6.0

30 Aralık 2026. Hepsi geçti; koşunun günlükleri iş akışında `main` dalının son koşusundadır.

### Sunucuda

| Denenen | Denetim | Sonuç |
|---|---|---|
| Kural testleri: bütün sayılar, 68 tezgâh tarifi, bombalar, taret, puanlama | | 0 sorun |
| Silahlar: 13 silahın öldürme sayısı zırhsız ve altı sette, siper, doldurma, bosslar | 71 | 0 sorun |
| Tezgâh: 68 tarif tek tek üretildi, yükseltme, kırınca kademesi kalır | 33 | 0 sorun |
| Zırh: üç seviye, büyüler, yıpranma, kanama, bandaj, kılıç | 23 | 0 sorun |
| Eklentiler, dürbün pili, siperden destek, nefes, yıpranma, onarım | 21 | 0 sorun |
| Yağmacılar, ganimet, poligon, ayarlar | 19 | 0 sorun |
| Bombalar ve taret | 32 | 0 sorun |
| Survival: boş çantayla başlayan oyuncu üçüncü kademeye çıktı | 22 | 0 sorun |
| Düello: iki oyuncu altı ayrı silah ve setle 72 kez dövüştü | 18 | 0 sorun |
| Bir saatlik oturum: durmadan ateş, bomba, yağmacı ve taret | 5 | 0 sorun |
| Sunucu kapanıp açılır, oyuncu yeniden girer: silah, zırh, tezgâh, taret ve pano yerinde | 7 | 0 sorun |
| Kule Savaşı 0.10.3 ile aynı sunucuda | 7 | 0 sorun |
| Dağıtılan dosya boş sunucuda | | Açıldı, hata yok |

### Gerçek oyun penceresinde

| Denenen | Denetim | Sonuç |
|---|---|---|
| 13 silah: elde, nişanda, ateşte, doldururken, dışarıdan; dürbünler, tezgâh ekranı iki dilde, onarım, zırh üstte | 142 | 0 sorun |
| Bombalar, sis, taret, poligon, yağmacılar | 28 | 0 sorun |
| Kule Savaşı ile birlikte: ortak tuşlar yalnız eldeki silahın ekranını açar | 6 | 0 sorun |
| Resimlere tek tek bakmak | | Modeller, eller, ekranlar ve efektler düzgün, eksik doku yok |

### Ölçülenler

- **Düello:** ortalama süre NT-9 zırhsız 1,5 sn, TK-4 zırhsız 0,7 sn, TK-4 balistik II'ye 1,0 sn, KZ-47 balistik III'e 1,1 sn, PG-12 balistik I'e 1,6 sn, KX-338 balistik III'e 1,8 sn. Her eşleşmede iki taraf da kazandı.
- **Silahlı yağmacı:** duran, zırhsız oyuncuyu NT-9 9,7, HM-9 4,5, PG-12 2,9, KZ-47 3,5 saniyede öldürdü.
- **Parça bombası:** 1, 4 ve 7 blokta 25,7, 20,1 ve 7,2 hasar; 14 blokta ve duvar arkasında 0.
- **Taret:** 12 bloktaki zombiyi 1,5 saniyede, 5 mermiyle öldürdü.
- **Bir saatlik oturum:** 72.000 tick içinde 103.771 atış, 424 bomba, 529 yağmacı. Sunucunun bir adımı ortalama 0,9 ms (sınır 50 ms), en yavaşı 153 ms; bellek baştan sona 290 ile 320 MB arasında kaldı.
- **Survival:** üçüncü kademeye ve KX-338'e kadar 88 ham demir, 47 kömür, 14 elmas, 4 antik kalıntı kazıldı, 28 canavar öldürüldü; yalnız kazma süresi 4,5 dakika.
- **Kare hızı:** ekran kartı olmayan deneme makinesinde boş elle 30, silahla 30, ateş ederken 29 kare. Silah tutmak kareyi düşürmedi; bir buçuk dakika ateşten sonra bellek aynı kaldı (249 MB, 250 MB).

## 0.1.0

Yalnız silahlar vardı. Koşu 52624085342, 30 Aralık 2026: sunucuda 69, istemcide 57 denetim, 0 sorun.

## Henüz elle denenmedi

Bu sürümü henüz hiç kimse eliyle oynamadı. Otomatik denemenin söyleyemedikleri:

- Seslerin, geri tepmenin ve doldurmanın hissi; dövüşün ve tariflerin eğlenceli olup olmadığı
- Gerçek ekran kartında kare hızı: istemci denemesi ekran kartı olmayan bir makinede koşar
- Gerçek ağ gecikmesiyle, birkaç gerçek oyuncuyla dövüş
- Survival denemesinde madenler ve canavarlar oyuncunun yanına konur; onları dünyada arayıp bulmanın ne kadar sürdüğü ölçülmedi
- Başka modlarla (Kule Savaşı dışında) birlikte kurulum
