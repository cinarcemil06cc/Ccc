# ÇINAR-06 — çoklu parite demo sürümü

## Özellikler
- Binance USDⓈ-M Futures herkese açık piyasa verileri; API anahtarı gerekmez.
- `exchangeInfo` ile Binance USDⓈ-M'deki aktif USDT marjinli sürekli sözleşmelerin evrenini çıkarır; 24 saatlik quote hacmine göre sırayla tarar. Spot piyasadaki veya Futures'ta bulunmayan coinler kapsama girmez.
- Her tarama turunda 24 sembolü 1 saatlik kapanmış mumlarla analiz eder; yaklaşık 60 saniyede bir tur atar ve sembol evreninde döner.
- Yapılandırılabilir EMA/RSI sinyalleri; EMA50 trendi, MACD, göreli hacim ve ADX trend gücüyle 0-4 puan sıralaması ve hacim filtresi.
- Wilder ADX(14) ile yatay/zayıf trendleri ayırt etme; düz piyasada RSI 50 ve geçersiz mum verisinde güvenli sonuç.
- 1.000 USDT sanal bakiye, 15x varsayımsal kaldıraç, en fazla 5 eşzamanlı sanal pozisyon.
- 30 günlük sayaç ve sanal bakiye cihazda SharedPreferences ile saklanır.
- İşlemler yalnızca sanaldır; gerçek emir, API anahtarı veya para çekme özelliği yoktur.

## Demo varsayımları
- Pozisyon teminatı yaklaşık %5 özsermaye, 15x nominal kaldıraç.
- Fiyat aleyhe %1,2 giderse stop; lehe %2,4 giderse hedef. Pozisyon %0,6 kâra ulaştıktan sonra tepe kârdan %0,4 geri çekilmede iz süren stop uygular.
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
- Sürüm: 3.3.1
- Kurulum paketi dosya adı (yeniden adlandırma): `CINAR-06.apk`

## 3.3.0
- Açık pozisyonlar kaydedilir; geçmiş sırası korunur.
- Sinyaller yalnızca kapanmış mumlardan; kapanan sembolde 1 saat bekleme.
- EMA50, MACD, ATR, hacim teyidi; performans istatistikleri ve bakiye eğrisi.

## 3.3.1
- Tüm aktif USDT-M sürekli sözleşmeleri daha geniş gruplar halinde taranır ve puanına göre sıralanır.
- Piyasa listesinde LONG/SHORT/BEKLE yön filtresi ve modern dashboard görünümü.
- Sinyal ayarlarında hızlı/yavaş EMA, RSI aralıkları, minimum teyit puanı ve hacim eşikleri.
- Bir saatlik mumların yalnızca kapanmış değerleriyle analiz.
- Açık pozisyonlarda %0,6 kâr sonrası iz süren stop; %1,2 zarar ve %2,4 hedef otomatik kapanış.
- Arka planda ön plan hizmeti, işlem bildirimleri, başarı yüzdesi paneli.
- Pil ayarını "Kısıtlamasız" yapın; zorla durdurma veya yeniden başlatma sonrası uygulamayı açın.
