import com.cemil.sanalbot.*;import java.util.*;
public class EngineTest {
 public static void main(String[] args){
  List<Double> p=new ArrayList<>(),accelerating=new ArrayList<>(),h=new ArrayList<>(),l=new ArrayList<>(),flat=new ArrayList<>(),flatHigh=new ArrayList<>(),flatLow=new ArrayList<>();
  for(int i=1;i<=80;i++){p.add((double)i);accelerating.add((double)i*i);h.add(i+1.0);l.add(i-1.0);flat.add(10.0);flatHigh.add(11.0);flatLow.add(9.0);}
  if(Math.abs(MarketEngine.ema(p,10)-75.5)>1e-8)throw new AssertionError("EMA");
  if(Math.abs(MarketEngine.rsi(p,14)-100)>1e-8)throw new AssertionError("rising RSI");
  if(MarketEngine.rsi(flat,14)!=50)throw new AssertionError("flat RSI");
  if(MarketEngine.adx(h,l,p,14)<99)throw new AssertionError("ADX trend strength");
  if(MarketEngine.adx(flatHigh,flatLow,flat,14)>1e-8)throw new AssertionError("ADX flat market");
  if(!(MarketEngine.macdHist(accelerating)>0))throw new AssertionError("MACD histogram");
  if(!Double.isNaN(MarketEngine.atrPct(h,l,p.subList(0,20),14)))throw new AssertionError("mismatched OHLC");
  DemoEngine d=new DemoEngine();if(!d.open("BTCUSDT","LONG",100))throw new AssertionError("open");if(d.openCount()!=1)throw new AssertionError("count");if(!d.update("BTCUSDT",98.7))throw new AssertionError("stop");if(d.openCount()!=0||d.trades()!=1)throw new AssertionError("close");if(d.balance()>=1000)throw new AssertionError("fees/loss not applied");if(!d.open("PEPEUSDT","SHORT",0.001))throw new AssertionError("short");DemoEngine trailing=new DemoEngine();if(!trailing.open("SOLUSDT","LONG",100))throw new AssertionError("trailing open");if(trailing.update("SOLUSDT",101.8))throw new AssertionError("trailing high should remain open");if(!trailing.update("SOLUSDT",101.1))throw new AssertionError("trailing stop should close");if(trailing.openCount()!=0||trailing.trades()!=1)throw new AssertionError("trailing close");
  System.out.println("PASS: EMA, RSI, MACD, ADX, ATR validation, paper ledger, stop, trailing stop, fee accounting");
 }
}
