# ÇINAR-06 — çoklu parite demo sürümü

## Özellikler
- Binance USDⓈ-M Futures herkese açık piyasa verileri; API anahtarı gerekmez.
- `exchangeInfo` ile aktif USDT marjinli sürekli sözleşmelerin evrenini çıkarır; 24 saatlik quote hacmine göre sıralar.
- En yüksek hacimli sözleşmeleri 8'li gruplar halinde, 1 saatlik mumlarla sırayla tarar. Tarama aralığı 60 saniyedir; semboller arasında döner.
- EMA 9/21 ve RSI 14 ile LONG/SHORT/BEKLE sinyali.
- 1.000 USDT sanal bakiye; her yeni işlemde 300 USDT teminat ve 15x varsayımsal kaldıraç (4.500 USDT nominal pozisyon).
- Komisyonlar sonrası net zarar -200 USDT'ye geldiğinde zarar-kes; net kâr +200 USDT'ye ulaştığında kâr koruması etkinleşir. Pozisyon +200 USDT'ye geri inene kadar açık kalır; sabit kâr hedefi yoktur.
- Kullanılabilir teminatı izler; 300 USDT teminat ayrılamıyorsa yeni sanal pozisyon açmaz. Eski sürümden kalan pozisyonlar eski yüzde bazlı stop/hedef davranışını korur.
- Tarama açıkken Binance USDⓈ-M son işlem fiyatlarını yaklaşık 15 saniyede bir yeniler; piyasa listesinde anlık fiyat ve son yenileme aralığındaki değişimi gösterir.
- 30 günlük sayaç ve sanal bakiye cihazda SharedPreferences ile saklanır.
- İşlemler yalnızca sanaldır; gerçek emir, API anahtarı veya para çekme özelliği yoktur.

## Demo varsayımları
- Açılış/kapanış komisyonu varsayımı işlem nominalinin %0,05'i; zarar ve kâr koruma eşikleri bu varsayımsal ücretleri içerir.
- Fiyatlar 15 saniyede bir kontrol edilir. Fiyat boşluğu, gecikme veya kayma nedeniyle zarar-kes seviyesi aşılabilir; 200 USDT mutlak zarar garantisi değildir. Kaldıraçlı işlemlerde teminatın tamamı kaybedilebilir.
- Kâr koruması sabit bir hedef değildir: +200 USDT net kâra ulaşıldığında etkinleşir ve pozisyon daha yüksek kâr potansiyeli için açık kalır. Ters fiyat hareketinde +200 USDT civarındaki koruma eşiğinden kapatılır.
- Fonlama, kademeli likidasyon, emir defteri derinliği ve ani fiyat boşlukları tam modellenmez. Sinyaller yatırım tavsiyesi veya kâr vaadi değildir.
- Açık pozisyon fiyatları 15 saniyede bir kontrol edilir. 60 saniyede yalnızca 8 sembol taranır; evrendeki tüm semboller sırayla dolaşılır. Arka planda ön plan hizmeti ile çalışır.
- Yenilenen alt gezinme çubuğu Piyasa, Pozisyonlar ve Rapor ekranlarını sabit tutar; işlem planı ve kullanılabilir teminat her ekranda görünür.

## Derleme
Android Studio, JDK 17+, Android SDK Platform 35 ve Android Gradle Plugin 8.7.3 gerekir.
`gradle :app:assembleDebug`
Çıktı: `app/build/outputs/apk/debug/app-debug.apk`

GitHub Actions iş akışı `.github/workflows/build-apk.yml` içindedir. `main` veya `master` dalına push edildiğinde debug APK oluşturur ve `CINAR-06-debug-apk` artifact'i olarak yayımlar.

## Test sınırı
Bu çalışma ortamında Android SDK/Gradle yüklü değilse gerçek APK derlemesi ve fiziksel cihaz testi yapılamaz. GitHub Actions başarılı olursa APK artifact olarak indirilebilir. İlk kurulumda internet erişimi gerekir.

## Uygulama kimliği
- Telefonda görünen ad: ÇINAR-06
- Paket kimliği: `com.cemil.sanalbot`
- Sürüm: 3.4.0
- Kurulum paketi dosya adı (yeniden adlandırma): `CINAR-06.apk`

## 3.4.0
- Her işlem için 300 USDT teminatla 15x sanal pozisyon; net -200 USDT zarar kesimi ve +200 USDT'de açık uçlu kâr koruması.
- Sabit alt menü, portföy özeti, kullanılabilir teminat, canlı fiyat/değişim göstergesi ve belirgin sanal işlem uyarısı.
- Eski kaydedilmiş pozisyonlar için önceki risk davranışı korunur.

## 3.3.0
- Açık pozisyonlar kaydedilir; geçmiş sırası korunur.
- Sinyaller yalnızca kapanmış mumlardan; kapanan sembolde 1 saat bekleme.
- EMA50, MACD, ATR, hacim teyidi; performans istatistikleri ve bakiye eğrisi.


## 3.3.0
- Arka planda ön plan hizmeti, işlem bildirimleri, başarı yüzdesi paneli.
- Pil ayarını "Kısıtlamasız" yapın; zorla durdurma veya yeniden başlatma sonrası uygulamayı açın.
