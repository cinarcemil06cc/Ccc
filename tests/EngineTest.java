import com.cemil.sanalbot.*;
import java.util.*;

public class EngineTest {
 public static void main(String[] args) {
  List<Double> increasing = new ArrayList<>();
  for (int i = 1; i <= 80; i++) increasing.add((double) i);
  if (Math.abs(MarketEngine.ema(increasing, 10) - 75.5) > 1e-8) throw new AssertionError("EMA");
  if (Math.abs(MarketEngine.rsi(increasing, 14) - 100) > 1e-8) throw new AssertionError("RSI");

  List<Double> trend = new ArrayList<>();
  double price = 100;
  for (int i = 0; i < 250; i++) {
   int phase = i % 4;
   price += phase < 2 ? 1 : -0.75;
   trend.add(price);
  }
  if (!"LONG".equals(MarketEngine.signal(trend))) throw new AssertionError("confirmed trend signal");
  if (MarketEngine.score(trend, 1.5, 1.0, "LONG", 9, 21) < 5) throw new AssertionError("confluence score");
  List<Double> downtrend = new ArrayList<>();
  price = 100;
  for (int i = 0; i < 250; i++) {
   int phase = i % 4;
   price += phase < 2 ? -1 : 0.75;
   downtrend.add(price);
  }
  if (!"SHORT".equals(MarketEngine.signal(downtrend))) throw new AssertionError("confirmed downtrend signal");
  if (MarketEngine.score(downtrend, 1.5, 1.0, "SHORT", 9, 21) < 5) throw new AssertionError("short confluence score");
  if (!"BEKLE".equals(MarketEngine.signal(increasing))) throw new AssertionError("overbought signal filter");

  DemoEngine d = new DemoEngine();
  if (!d.open("BTCUSDT", "LONG", 100)) throw new AssertionError("open");
  if (d.openCount() != 1) throw new AssertionError("count");
  DemoEngine.Position btc = d.position("BTCUSDT");
  if (Math.abs(btc.qty * btc.entry - DemoEngine.POSITION_NOTIONAL) > 1e-8) throw new AssertionError("300 USDT notional");
  if (Math.abs(btc.margin - 20.0) > 1e-8) throw new AssertionError("20 USDT margin");
  if (!d.update("BTCUSDT", 98.7)) throw new AssertionError("protective stop");
  if (d.openCount() != 0 || d.trades() != 1) throw new AssertionError("stop close");
  if (d.balance() >= 1000) throw new AssertionError("fees/loss not applied");
  if (!d.open("PEPEUSDT", "SHORT", 0.001)) throw new AssertionError("short");

  DemoEngine trailing = new DemoEngine();
  if (!trailing.open("SOLUSDT", "LONG", 100, 0.2)) throw new AssertionError("trailing open");
  if (trailing.update("SOLUSDT", 101.8)) throw new AssertionError("small retracement");
  if (!trailing.update("SOLUSDT", 100.7)) throw new AssertionError("volatility-aware trailing stop");
  if (trailing.openCount() != 0 || trailing.trades() != 1) throw new AssertionError("trailing close");

  DemoEngine reversal = new DemoEngine();
  if (!reversal.open("ETHUSDT", "LONG", 100, 0.5)) throw new AssertionError("reversal open");
  if (reversal.evaluateSignal("ETHUSDT", "SHORT", 4, 1000, 101)) throw new AssertionError("single reversal");
  if (reversal.evaluateSignal("ETHUSDT", "SHORT", 4, 1000, 101)) throw new AssertionError("duplicate candle");
  if (!reversal.evaluateSignal("ETHUSDT", "SHORT", 4, 3601000, 101)) throw new AssertionError("confirmed profitable reversal");
  if (!"TERS-SINYAL".equals(reversal.history().get(0).reason)) throw new AssertionError("reversal reason");

  DemoEngine fees = new DemoEngine();
  fees.open("ADAUSDT", "LONG", 100, 0.5);
  fees.evaluateSignal("ADAUSDT", "SHORT", 4, 1000, 100.005);
  if (fees.evaluateSignal("ADAUSDT", "SHORT", 4, 3601000, 100.005)) throw new AssertionError("fees must be included in reversal profitability");

  DemoEngine lossProtection = new DemoEngine();
  lossProtection.open("XRPUSDT", "LONG", 100, 0.5);
  lossProtection.evaluateSignal("XRPUSDT", "SHORT", 4, 1000, 99);
  if (lossProtection.evaluateSignal("XRPUSDT", "SHORT", 4, 3601000, 99)) throw new AssertionError("reversal must not crystallize a loss");
  if (lossProtection.openCount() != 1) throw new AssertionError("losing position remains protected by stop");
  System.out.println("PASS: indicators, confluence scoring, paper ledger, volatility-aware trailing stop, confirmed reversal exits");
 }
}
