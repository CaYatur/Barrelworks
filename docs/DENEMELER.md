# Denemeler

Neyin, hangi sürümde ve nasıl denendiği. Her adımda güncellenir. Denemeler GitHub Actions'taki `Derle ve dene` iş akışında koşar; son koşunun resimleri, günlükleri ve mod dosyası `deneme-ciktilari` dalındadır.

## Nasıl denenir

| Tür | Ne yapar | Nerede |
|---|---|---|
| Kural testi | Bütün silah, zırh ve siper sayılarını plandaki tablolarla karşılaştırır, Minecraft'sız koşar | `core/src/test` |
| Sunucu denemesi | Gerçek sunucuya gerçek bağlantıyla giren sahte oyuncular ateş eder, vurulur, ölür | `src/itest`, `./gradlew runItestServer` |
| Gerçek sunucu | Dağıtılan dosya boş bir NeoForge sunucusunda açılır | iş akışındaki `sunucu` |
| İstemci denemesi | Oyun penceresi açılır, fare ve tuş olaylarıyla oynanır, resim çekilir | `./gradlew runItestClient` |

Otomatik denemenin söyleyemediği: seslerin nasıl hissettirdiği, silahın elde verdiği his, dövüşün eğlenceli olup olmadığı.

## 0.1.0

Commit `6951cdd`, koşu 52624085342, 30 Aralık 2026. Hepsi geçti.

| Denenen | Sonuç |
|---|---|
| Kural testleri: hasar, mesafe, zırh, siper, yıpranma, doldurma, ateş hızı, adlar | Geçti |
| Sunucu denemesi, 69 denetim | 0 sorun |
| İki oyuncu arasında her silahın öldürme sayısı, zırhsız, demir, elmas, netherit | Plandaki tabloyla aynı |
| 10 mermide zırhın yıpranması | 528 dayanıklılıktan 6 |
| Ejderhaya mermi hasarı | Yüzde 35'i işledi |
| Mermi yaprak, yün ve ahşaptan geçer, taşta durur, cam kırar | Geçti |
| Ölme, yeniden doğma, silahların kapalı olduğu dünya | Geçti |
| Mod tek başına gerçek sunucuda | Açıldı, hata yok |
| İstemci denemesi, 57 denetim, 11 silah: elde, nişanda, ateşte, doldururken, dışarıdan | 0 sorun, eksik doku yok |
| İstemci resimlerine tek tek bakmak | Silahlar, eller, dürbün, ekran ve kukla düzgün |

## Henüz denenmedi

- İki gerçek oyuncunun uzun dövüşü, sunucuyu kapatıp açma ve yeniden girme
- Uzun oturumda bellek ve kare hızı
- Kule Savaşı ile birlikte kurulu oyun
- Kuklanın üstündeki zırh görünmüyor, yalnız hesaba katılıyor
