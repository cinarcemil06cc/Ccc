# ÇINAR-06

Android uygulama kaynak kodu `CINAR-06/` dizinindedir. Uygulama herkese açık Binance USDⓈ-M piyasa verilerini analiz eder; işlemler yalnızca cihazda tutulan sanal demo işlemleridir.

## Derleme

JDK 17+, Android SDK Platform 35 ve Gradle 8.9 ile:

```sh
cd CINAR-06
gradle --no-daemon :app:assembleDebug
```

APK: `CINAR-06/app/build/outputs/apk/debug/app-debug.apk`

MarketEngine ve sanal işlem defteri testleri:

```sh
cd CINAR-06
mkdir -p /tmp/cinar06-test
javac -d /tmp/cinar06-test app/src/main/java/com/cemil/sanalbot/MarketEngine.java app/src/main/java/com/cemil/sanalbot/DemoEngine.java tests/EngineTest.java
java -cp /tmp/cinar06-test EngineTest
```

Her `main`, `master` veya `copilot/**` dalı güncellemesinde GitHub Actions testleri çalıştırır, debug APK üretir ve `CINAR-06-debug-apk` adıyla artifact olarak saklar.