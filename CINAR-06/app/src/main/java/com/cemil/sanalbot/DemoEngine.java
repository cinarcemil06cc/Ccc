package com.cemil.sanalbot;
import java.util.*;

/** Paper-only futures ledger. Never sends exchange orders. */
public final class DemoEngine {
 public static final double START_BALANCE=1000,LEVERAGE=10,MARGIN_FRACTION=0.05,STOP_MOVE=0.018,TAKE_MOVE=0.036,FEE_RATE=0.0005;
 public static final long MINIMUM_HOLD_MS=30L*60*1000;
 public static final int MAX_POSITIONS=3;
 public static final class Position {
  public final String symbol,side;public final double entry,qty,margin;public final boolean manual;
   public double peakMove,atrPct;public int oppositeSignalBars;public long lastSignalBarTime,openedAt;
   public Position(String s,String d,double e,double q,double m){this(s,d,e,q,m,0,1.0,0,0,System.currentTimeMillis(),false);}
   public Position(String s,String d,double e,double q,double m,double peak){this(s,d,e,q,m,peak,1.0,0,0,System.currentTimeMillis(),false);}
  public Position(String s,String d,double e,double q,double m,double peak,double atr,int opposite,long barTime){
     this(s,d,e,q,m,peak,atr,opposite,barTime,System.currentTimeMillis(),false);
  }
   public Position(String s,String d,double e,double q,double m,double peak,double atr,int opposite,long barTime,long opened){
     this(s,d,e,q,m,peak,atr,opposite,barTime,opened,false);
   }
   public Position(String s,String d,double e,double q,double m,double peak,double atr,int opposite,long barTime,long opened,boolean isManual){
     symbol=s;side=d;entry=e;qty=q;margin=m;peakMove=peak;atrPct=atr;oppositeSignalBars=opposite;lastSignalBarTime=barTime;openedAt=opened;manual=isManual;
   }
 }
 public static final class ClosedTrade {
  public final String symbol,side,reason;public final double entry,exit,pnl;public final long time;
  public ClosedTrade(String s,String d,double en,double ex,double p,String r,long t){symbol=s;side=d;entry=en;exit=ex;pnl=p;reason=r;time=t;}
 }
 private double balance=START_BALANCE;
 private double marginPerTrade=250;
 private int leverage=10;
 private final LinkedHashMap<String,Position> positions=new LinkedHashMap<>();
 private final ArrayList<ClosedTrade> history=new ArrayList<>(); // newest first
 public double balance(){return balance;}
 public double reservedMargin(){double reserved=0;for(Position p:positions.values())reserved+=p.margin;return reserved;}
 public double availableBalance(){return Math.max(0,balance-reservedMargin());}
 public int trades(){return history.size();}
 public int openCount(){return positions.size();}
 public Collection<Position> positions(){return positions.values();}
 public List<ClosedTrade> history(){return history;}
 public Position position(String s){return positions.get(s);}
 public double unrealized(Position p,double mark){return (mark-p.entry)*p.qty*(p.side.equals("LONG")?1:-1);}
 public double nominal(Position p){return p.qty*p.entry;}
 public double entryFee(Position p){return p.qty*p.entry*FEE_RATE;}
 public double marginPerTrade(){return marginPerTrade;}
 public int leverage(){return leverage;}
 public void setRisk(double margin,int leverage){if(margin>=1&&margin<=1000&&leverage>=1&&leverage<=125){marginPerTrade=margin;this.leverage=leverage;}}
 public boolean open(String s,String side,double price){
  return open(s,side,price,1.0,false);
 }
 public boolean open(String s,String side,double price,double atrPct){
  return open(s,side,price,atrPct,false);
 }
 public boolean open(String s,String side,double price,double atrPct,boolean manual){
  if(s==null||price<=0||Double.isNaN(price)||Double.isInfinite(price)||positions.containsKey(s)||positions.size()>=MAX_POSITIONS)return false;
  if(!("LONG".equals(side)||"SHORT".equals(side)))return false;
  double available=availableBalance();if(available<1)return false;
  double margin=Math.min(marginPerTrade,available);
  double notional=margin*leverage;
  positions.put(s,new Position(s,side,price,notional/price,margin,0,validAtr(atrPct)?atrPct:1.0,0,0,System.currentTimeMillis(),manual));return true;
 }
 public boolean update(String s,double mark){
  return update(s,mark,Double.NaN);
 }
 public boolean update(String s,double mark,double atrPct){
  Position p=positions.get(s);if(p==null||mark<=0)return false;
  if(validAtr(atrPct))p.atrPct=atrPct;
  double move=(mark-p.entry)/p.entry*(p.side.equals("LONG")?1:-1);
  if(move>p.peakMove)p.peakMove=move;
   long positionAge=System.currentTimeMillis()-p.openedAt;
   boolean matured=p.openedAt<=0||positionAge>=MINIMUM_HOLD_MS;
   if(!matured)return false;
  if(move>=TAKE_MOVE){close(p,mark,"HEDEF");return true;}
  if(move<=-STOP_MOVE){close(p,mark,"STOP");return true;}
  double trailDistance=Math.max(0.01,Math.min(0.04,p.atrPct*1.5/100.0));
  if(p.peakMove>=0.01&&move<=p.peakMove-trailDistance){close(p,mark,"IZ-SUREN-STOP");return true;}
  return false;
 }
 public boolean evaluateSignal(String s,String signal,int score,long barTime,double mark){
  Position p=positions.get(s);if(p==null||barTime<=0||barTime<=p.lastSignalBarTime)return false;
  p.lastSignalBarTime=barTime;
  boolean opposite=("LONG".equals(p.side)&&"SHORT".equals(signal))||("SHORT".equals(p.side)&&"LONG".equals(signal));
  if(opposite&&score>=3)p.oppositeSignalBars++;else p.oppositeSignalBars=0;
  double estimatedNet=unrealized(p,mark)-p.qty*mark*FEE_RATE-p.qty*p.entry*FEE_RATE;
  if(p.oppositeSignalBars>=2&&estimatedNet>0){close(p,mark,"TERS-SINYAL");return true;}
  return false;
 }
 private static boolean validAtr(double atrPct){return atrPct>0&&!Double.isNaN(atrPct)&&!Double.isInfinite(atrPct);}
 public void close(Position p,double mark,String reason){
  if(p==null||mark<=0||Double.isNaN(mark)||Double.isInfinite(mark))return;
  if(positions.remove(p.symbol)==null)return;
  double gross=unrealized(p,mark);
  double exitFee=p.qty*mark*FEE_RATE;
  double pnl=gross-entryFee(p)-exitFee;
  balance+=pnl;
  history.add(0,new ClosedTrade(p.symbol,p.side,p.entry,mark,pnl,reason,System.currentTimeMillis()));
  if(history.size()>300)history.remove(history.size()-1);
 }
 public boolean recentlyClosed(String s,long now){for(ClosedTrade t:history)if(t.symbol.equals(s)&&now-t.time<21600000L)return true;return false;}
 /** Counts are returned as total, profitable, losing and break-even closed trades. */
 public int[] tradeCounts(String side){int total=0,wins=0,losses=0,flat=0;for(ClosedTrade t:history){if(side!=null&&!side.equals(t.side))continue;total++;if(t.pnl>0)wins++;else if(t.pnl<0)losses++;else flat++;}return new int[]{total,wins,losses,flat};}
 /** {win rate %, net P/L, profit factor, max drawdown %} over stored history. */
 public double[] stats(){int w=0;double up=0,dn=0,net=0;for(ClosedTrade t:history){net+=t.pnl;if(t.pnl>0){w++;up+=t.pnl;}else dn-=t.pnl;}double eq=START_BALANCE,peak=eq,dd=0;for(double v:curve()){eq=v;peak=Math.max(peak,eq);dd=Math.max(dd,(peak-eq)/peak*100);}return new double[]{history.isEmpty()?0:100.0*w/history.size(),net,dn==0?Double.NaN:up/dn,dd};}
 public List<Double> curve(){List<Double> c=new ArrayList<>();double e=START_BALANCE;c.add(e);for(int i=history.size()-1;i>=0;i--){e+=history.get(i).pnl;c.add(e);}return c;}
 public void restoreBalance(double v){if(v>0&&!Double.isInfinite(v))balance=v;}
 public void restorePosition(Position p){positions.put(p.symbol,p);}
 public void restoreTrade(ClosedTrade t){history.add(t);}
 public void reset(){balance=START_BALANCE;positions.clear();history.clear();}
}
