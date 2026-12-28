import com.cemil.sanalbot.*;import java.util.*;
public class EngineTest {
 public static void main(String[] args){
  List<Double> p=new ArrayList<>();for(int i=1;i<=80;i++)p.add((double)i);
  if(Math.abs(MarketEngine.ema(p,10)-75.5)>1e-8)throw new AssertionError("EMA");
  if(Math.abs(MarketEngine.rsi(p,14)-100)>1e-8)throw new AssertionError("RSI");

  DemoEngine d=new DemoEngine();if(!d.open("BTCUSDT","LONG",100))throw new AssertionError("open");
  DemoEngine.Position longPosition=d.position("BTCUSDT");
  if(longPosition.margin!=300||Math.abs(longPosition.qty*longPosition.entry-4500)>1e-8)throw new AssertionError("fixed 15x sizing");
  if(Math.abs(d.netPnl(longPosition,d.triggerPrice(longPosition,-200))+200)>1e-8)throw new AssertionError("net loss trigger");
  if(!d.update("BTCUSDT",d.triggerPrice(longPosition,-200)))throw new AssertionError("loss stop");
  if(d.openCount()!=0||d.trades()!=1||Math.abs(d.history().get(0).pnl+200)>1e-8)throw new AssertionError("loss cap accounting");

  DemoEngine profit=new DemoEngine();if(!profit.open("ETHUSDT","LONG",100))throw new AssertionError("profit position");
  DemoEngine.Position winner=profit.position("ETHUSDT");
  if(profit.update("ETHUSDT",profit.triggerPrice(winner,200)))throw new AssertionError("profit target must not close");
  if(!winner.profitLocked||profit.openCount()!=1)throw new AssertionError("profit lock activation");
  if(!profit.update("ETHUSDT",profit.triggerPrice(winner,199)))throw new AssertionError("locked profit close");
  if(profit.history().get(0).pnl<199-1e-8)throw new AssertionError("locked profit accounting");

  DemoEngine capacity=new DemoEngine();
  if(!capacity.open("AUSDT","LONG",1)||!capacity.open("BUSDT","LONG",1)||!capacity.open("CUSDT","LONG",1)||capacity.open("DUSDT","LONG",1))throw new AssertionError("reserved margin");
  DemoEngine legacy=new DemoEngine();legacy.restorePosition(new DemoEngine.Position("OLDUSDT","LONG",100,7.5,50));
  if(!legacy.update("OLDUSDT",98.7))throw new AssertionError("legacy position stop");
  System.out.println("PASS: EMA, RSI, fixed position sizing, net stop, profit lock, reserved margin, legacy positions");
 }
}
