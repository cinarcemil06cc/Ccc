# ÇINAR-06 — çoklu parite demo sürümü

## Özellikler
- Binance USDⓈ-M Futures herkese açık piyasa verileri; API anahtarı gerekmez.
- `exchangeInfo` ile Binance USDⓈ-M'deki tüm aktif USDT marjinli sürekli sözleşmeleri (listelenen meme coinler dahil) evrene alır; her 30 dakikalık tarama döngüsünde bütün evreni dolaşır. Spot piyasadaki, Binance Futures'ta listelenmeyen veya USDT sürekli sözleşmesi olmayan coinler kapsama girmez.
- 1 saatlik teyidin üzerine 4 saatlik kapanmış mum yönü eklenir; yüksek zaman dilimi trendi, EMA, MACD, RSI ve momentum birlikte doğrulanmadan pozisyon açılmaz.
- Otomatik işlem açılışı yalnızca 6/6 teyit puanı ve 1.5x göreli hacim ile açılır. Aynı sembolde 1 saatlik işlem kapatma bekleme süresi bulunur.
- Eşzamanlı sanal pozisyon sayısı risk yoğunlaşmasını azaltmak için 3 ile sınırlandırılmıştır.
- Varsayılan işlem teminatı 250 USDT ve kaldıraç 10x'tir; Piyasa > Risk ayarından teminat 1–1000 USDT, kaldıraç 1x–125x arasında düzenlenebilir.
- Öne çıkan sinyal kartlarından LONG veya SHORT yönünü seçerek manuel sanal işlem açılabilir; güncel fiyat gerekir. Uygulama gerçek emir göndermez.
- Sinyalleri yalnızca kapanmış 1 saatlik mumlarla üretir. EMA hızlı/yavaş yönü, fiyat-EMA50 ve EMA50-EMA200 trendi, MACD, RSI, göreli hacim ve ATR birlikte analiz edilir; teyit puanı 0-6 aralığındadır.
- Her tam evren taraması tamamlandığında, en az puan/hacim eşiğini geçen en iyi 5 sembolü sıralar ve listeler. Olağan koşullarda tarama turu yaklaşık 30 dakika sürer.
- 1.000 USDT sanal bakiye, 10x varsayımsal kaldıraç, en fazla 3 eşzamanlı sanal pozisyon.
- 30 günlük sayaç ve sanal bakiye cihazda SharedPreferences ile saklanır.
- İşlemler yalnızca sanaldır; gerçek emir, API anahtarı veya para çekme özelliği yoktur.

## Demo varsayımları
- Varsayılan işlem başı teminat 250 USDT, kaldıraç 10x'tir; ikisi uygulama içinden değiştirilebilir. Nominal tutar teminat × kaldıraçtır. Birden fazla açık pozisyon toplam serbest bakiyeyi aşamaz.
- Koruyucu stop (%1,8 aleyhe hareket), hedef (%3,6 lehe hareket) ve kârı koruyan ATR iz süren stop, pozisyon açıldığı andan itibaren her fiyat kontrolünde etkindir; stop-loss'u geciktiren bir bekleme süresi yoktur.
- Açık pozisyonun ters yönünde yeterli puanlı sinyal iki ayrı kapanmış 1 saatlik mumda doğrulanırsa ve tahmini açılış/kapanış ücretlerinden sonra pozisyon kârdaysa kapatılır. Tek mumluk sinyal veya küçük geri çekilme tek başına kapanış oluşturmaz. Ters sinyal zarardaki pozisyonu erken kapatmaz; sabit koruyucu stop çalışmaya devam eder.
- Açılış/kapanış komisyonu varsayımı işlem nominalinin %0,05'i.
- Fonlama, slipaj, kademeli likidasyon, emir defteri derinliği ve ani fiyat boşlukları tam modellenmez. Sinyaller yatırım tavsiyesi veya kâr vaadi değildir.
- Açık pozisyon fiyatları 15 saniyede bir kontrol edilir. Arka planda ön plan hizmeti ile çalışır.

## Derleme
Android Studio, JDK 17+, Android SDK Platform 35 ve Android Gradle Plugin 8.7.3 gerekir.
Yerel debug derlemesi: `gradle :app:assembleDebug`.
Kurulum dosyası: `CINAR-06-v3.3.15.apk`.

GitHub Actions iş akışı `.github/workflows/build-apk.yml` içindedir. `main` veya `master` dalına push edildiğinde debug APK oluşturur ve `CINAR-06-v3.3.15-apk` artifact'i olarak yayımlar. APK'yı artifact ZIP'inden çıkarıp kurun. CI debug anahtarı her derlemede değiştiğinden güncelleme sırasında imza uyuşmazlığı olabilir; bu durumda eski uygulamayı kaldırıp yeni APK'yı kurun.

## Test sınırı
Bu çalışma ortamında Android SDK/Gradle yüklü değilse gerçek APK derlemesi ve fiziksel cihaz testi yapılamaz. GitHub Actions başarılı olursa APK artifact olarak indirilebilir. İlk kurulumda internet erişimi gerekir.

## Uygulama kimliği
- Telefonda görünen ad: ÇINAR-06
- Uygulama simgesi yazısı: CNR
- Paket kimliği: `com.cemil.sanalbot`
- Sürüm: 3.3.15
- Kurulum paketi dosya adı (yeniden adlandırma): `CINAR-06.apk`

## 3.3.0
- Açık pozisyonlar kaydedilir; geçmiş sırası korunur.
- Sinyaller yalnızca kapanmış mumlardan; kapanan sembolde 1 saat bekleme.
- EMA50, MACD, ATR, hacim teyidi; performans istatistikleri ve bakiye eğrisi.

## 3.3.2
- Tüm aktif Binance USDT-M sürekli sözleşmelerini yaklaşık 30 dakikada bir analiz eder; tamamlanan taramadan en iyi beş adayı sıralar.
- EMA50/200, MACD, RSI, ATR ve göreli hacim teyitlerini 0-6 puanlı analizde birleştirir.
- ATR'ye göre iz süren stop ve iki farklı kapanmış mumla doğrulanan kârlı ters-sinyal çıkışı ekler.
- Açık pozisyonlarda ters-sinyal doğrulama durumu ve ATR bilgisi kalıcı olarak saklanır.

## 3.3.8
- Piyasa, pozisyon ve performans ekranları profesyonel koyu temalı dashboard olarak yenilendi.
- Portföy özeti, canlı tarama durumu, filtreler, sinyal kartları, performans metrikleri ve işlem geçmişi görsel olarak ayrıştırıldı.

## 3.3.9
- Sanal pozisyon açılış fiyatı kapanmış mum yerine canlı piyasa fiyatıyla eşleşir; pozisyonun ilk kontrolünde mum/fiyat farkı anında stop tetiklemez.
- Pozisyon kartında nominal işlem büyüklüğü, teminat, giriş ve canlı K/Z ayrıntıları gösterilir.
- Giriş ve çıkış komisyonları gerçek P/L, bakiye ve kapalı işlem geçmişinde tutarlı hesaplanır.

## 3.3.11
- İşlem teminatı varsayılanı 250 USDT yapıldı; kaldıraç ve teminat uygulama içinden ayarlanabilir.
- Önerilen paritelerde LONG/SHORT seçimiyle manuel sanal işlem açma eklendi.
- Performans ekranına kârlı, zararlı, başabaş ve yön bazlı işlem adetleri eklendi.

## 3.3.12
- Otomatik işlem açılışları 6/6 teyit, 1.5x göreli hacim ve 1 saatlik momentum kalitesine göre filtrelendi.
- Açılıştan sonraki 30 dakikada erken stop koruması uygulandı.
- Varsayılan kaldıraç 10x'e düşürüldü; koruyucu stop %1,8 ve hedef %3,6 yapıldı.
- Bir sembol kapandıktan sonra tekrar açılma süresi 6 saat yapıldı.

## 3.3.13
- Otomatik açılış hacmi hesaplanmadan yürütme filtresine verilme hatası düzeltilerek pozisyon açılmaması sorunu giderildi.
- Yürütme filtresi düşük hacim, aşırı ATR ve zayıf momentumla birlikte eleniyor.
- Aynı sembol tekrar açılma bekleme süresi 1 saate indirildi.

## 3.3.14
- Kullanıcı talebi doğrultusunda otomatik işlem açılışı tekrar yalnızca 6/6 teyit puanına bağlandı.
- 1.5x göreli hacim, ATR, RSI, EMA, MACD ve momentum koşulları birlikte doğrulanır.

## 3.3.15
- Pozisyon açılışından sonraki 30 dakikalık koruma beklemesi kaldırıldı; sabit stop-loss, hedef ve iz süren stop ilk fiyat kontrolünden itibaren etkin.

## 3.3.1
- Tüm aktif USDT-M sürekli sözleşmeleri daha geniş gruplar halinde taranır ve puanına göre sıralanır.
- Piyasa listesinde LONG/SHORT/BEKLE yön filtresi ve modern dashboard görünümü.
- Sinyal ayarlarında hızlı/yavaş EMA, RSI aralıkları, minimum teyit puanı ve hacim eşikleri.
- Bir saatlik mumların yalnızca kapanmış değerleriyle analiz.
- Açık pozisyonlarda %0,6 kâr sonrası iz süren stop; %1,2 zarar ve %2,4 hedef otomatik kapanış.
- Arka planda ön plan hizmeti, işlem bildirimleri, başarı yüzdesi paneli.
- Pil ayarını "Kısıtlamasız" yapın; zorla durdurma veya yeniden başlatma sonrası uygulamayı açın.
