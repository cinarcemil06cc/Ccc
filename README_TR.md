# ÇINAR-06 — çoklu parite demo sürümü

## Özellikler
- Binance USDⓈ-M Futures herkese açık piyasa verileri; API anahtarı gerekmez.
- `exchangeInfo` ile Binance USDⓈ-M'deki tüm aktif USDT marjinli sürekli sözleşmeleri (listelenen meme coinler dahil) evrene alır; her 30 dakikalık tarama döngüsünde bütün evreni dolaşır. Spot piyasadaki, Binance Futures'ta listelenmeyen veya USDT sürekli sözleşmesi olmayan coinler kapsama girmez.
- Sinyalleri yalnızca kapanmış 1 saatlik mumlarla üretir. EMA hızlı/yavaş yönü, fiyat-EMA50 ve EMA50-EMA200 trendi, MACD, RSI, göreli hacim ve ATR birlikte analiz edilir; teyit puanı 0-6 aralığındadır.
- Her tam evren taraması tamamlandığında, en az puan/hacim eşiğini geçen en iyi 5 sembolü sıralar ve listeler. Olağan koşullarda tarama turu yaklaşık 30 dakika sürer.
- 1.000 USDT sanal bakiye, her işlem 300 USDT teminat ve 15x kaldıraç, en fazla 5 eşzamanlı sanal pozisyon.
- 30 günlük sayaç ve sanal bakiye cihazda SharedPreferences ile saklanır.
- İşlemler yalnızca sanaldır; gerçek emir, API anahtarı veya para çekme özelliği yoktur.

## Demo varsayımları
- Her pozisyon 300 USDT teminatla açılır; 15x kaldıraçta nominal büyüklük 4.500 USDT olur.
- Fiyat aleyhe %1,2 giderse koruyucu stop; lehe %2,4 giderse hedef. Kâr %1'e ulaştıktan sonra ATR'ye göre ayarlanan (en az %1, en çok %4) iz süren stop uygulanır.
- Açık pozisyonun ters yönünde yeterli puanlı sinyal iki ayrı kapanmış 1 saatlik mumda doğrulanırsa ve tahmini açılış/kapanış ücretlerinden sonra pozisyon kârdaysa kapatılır. Tek mumluk sinyal veya küçük geri çekilme tek başına kapanış oluşturmaz. Ters sinyal zarardaki pozisyonu erken kapatmaz; sabit koruyucu stop çalışmaya devam eder.
- Açılış/kapanış komisyonu varsayımı işlem nominalinin %0,05'i.
- Fonlama, slipaj, kademeli likidasyon, emir defteri derinliği ve ani fiyat boşlukları tam modellenmez. Sinyaller yatırım tavsiyesi veya kâr vaadi değildir.
- Açık pozisyon fiyatları 15 saniyede bir kontrol edilir. Arka planda ön plan hizmeti ile çalışır.

## Derleme
Android Studio, JDK 17+, Android SDK Platform 35 ve Android Gradle Plugin 8.7.3 gerekir.
`gradle :app:assembleDebug`
Çıktı: `app/build/outputs/apk/debug/app-debug.apk`

GitHub Actions iş akışı `.github/workflows/build-apk.yml` içindedir. `main` veya `master` dalına push edildiğinde debug APK oluşturur ve `CINAR-06-debug-apk` artifact'i olarak yayımlar.

## Test sınırı
Bu çalışma ortamında Android SDK/Gradle yüklü değilse gerçek APK derlemesi ve fiziksel cihaz testi yapılamaz. GitHub Actions başarılı olursa APK artifact olarak indirilebilir. İlk kurulumda internet erişimi gerekir.

## Uygulama kimliği
- Telefonda görünen ad: ÇINAR-06
- Uygulama simgesi yazısı: CNR
- Paket kimliği: `com.cemil.sanalbot`
- Sürüm: 3.3.6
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

## 3.3.3
- Profesyonel koyu terminal arayüzü, portföy özeti ve sabit alt navigasyon eklendi.
- Piyasa akışı için hızlı yön filtreleri, sinyal görünümü ve modern işlem kartları yenilendi.
- Performans ekranına Net K/Z, kazanma ve kâr faktörü KPI kartları ile modern bakiye grafiği ekildi.

## 3.3.4
- Açık işlemler için kalın Net K/Z ve yüzde değişim bilgisi eklenildi.
- İşlem kartlarına LONG/SHORT ve 15x görünümü, giriş-güncel fiyat ve teminat kartları eklendi.
- Stop, hedef, tepe hareket, ATR ve ters-sinyal doğrulama durumları tek kartta sunuldu.

## 3.3.5
- Açık işlemler için kalın Net K/Z görünümü ve modern işlem kartları sunuldu.

## 3.3.6
- Her sanal işlem için 300 USDT teminat ayrılır ve 15x kaldıraç uygulanır.
- Nominal işlem büyüklüğü 300 x 15 = 4.500 USDT olur.
- Mevcut kayıtlı açık işlemler 300 USDT teminat ve 4.500 USDT nominal esasına normalize edilir.

## 3.3.1
- Tüm aktif USDT-M sürekli sözleşmeleri daha geniş gruplar halinde taranır ve puanına göre sıralanır.
- Piyasa listesinde LONG/SHORT/BEKLE yön filtresi ve modern dashboard görünümü.
- Sinyal ayarlarında hızlı/yavaş EMA, RSI aralıkları, minimum teyit puanı ve hacim eşikleri.
- Bir saatlik mumların yalnızca kapanmış değerleriyle analiz.
- Açık pozisyonlarda %0,6 kâr sonrası iz süren stop; %1,2 zarar ve %2,4 hedef otomatik kapanış.
- Arka planda ön plan hizmeti, işlem bildirimleri, başarı yüzdesi paneli.
- Pil ayarını "Kısıtlamasız" yapın; zorla durdurma veya yeniden başlatma sonrası uygulamayı açın.
