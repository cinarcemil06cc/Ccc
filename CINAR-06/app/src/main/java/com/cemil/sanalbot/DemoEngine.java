package com.cemil.sanalbot;
import java.util.*;

/** Paper-only futures ledger. Never sends exchange orders. */
public final class DemoEngine {
 public static final double START_BALANCE=1000,LEVERAGE=15,MARGIN_FRACTION=0.05,STOP_MOVE=0.012,TAKE_MOVE=0.024,FEE_RATE=0.0005;
 public static final int MAX_POSITIONS=5;
 public static final class Position {
  public final String symbol,side;public final double entry,qty,margin;
   public double peakMove;
  public Position(String s,String d,double e,double q,double m){symbol=s;side=d;entry=e;qty=q;margin=m;}
  public Position(String s,String d,double e,double q,double m,double peak){symbol=s;side=d;entry=e;qty=q;margin=m;peakMove=peak;}
 }
 public static final class ClosedTrade {
  public final String symbol,side,reason;public final double entry,exit,pnl;public final long time;
  public ClosedTrade(String s,String d,double en,double ex,double p,String r,long t){symbol=s;side=d;entry=en;exit=ex;pnl=p;reason=r;time=t;}
 }
 private double balance=START_BALANCE;
 private final LinkedHashMap<String,Position> positions=new LinkedHashMap<>();
 private final ArrayList<ClosedTrade> history=new ArrayList<>(); // newest first
 public double balance(){return balance;}
 public int trades(){return history.size();}
 public int openCount(){return positions.size();}
 public Collection<Position> positions(){return positions.values();}
 public List<ClosedTrade> history(){return history;}
 public Position position(String s){return positions.get(s);}
 public double unrealized(Position p,double mark){return (mark-p.entry)*p.qty*(p.side.equals("LONG")?1:-1);}
 public boolean open(String s,String side,double price){
  if(s==null||price<=0||positions.containsKey(s)||positions.size()>=MAX_POSITIONS||balance<10)return false;
  if(!("LONG".equals(side)||"SHORT".equals(side)))return false;
  double margin=balance*MARGIN_FRACTION,notional=margin*LEVERAGE;
  balance-=notional*FEE_RATE;
  positions.put(s,new Position(s,side,price,notional/price,margin));return true;
 }
 public boolean update(String s,double mark){
  Position p=positions.get(s);if(p==null||mark<=0)return false;
  double move=(mark-p.entry)/p.entry*(p.side.equals("LONG")?1:-1);
  if(move>p.peakMove)p.peakMove=move;
  if(move>=TAKE_MOVE){close(p,mark,"HEDEF");return true;}
  if(move<=-STOP_MOVE){close(p,mark,"STOP");return true;}
  if(p.peakMove>=0.006&&move<=p.peakMove-0.004){close(p,mark,"IZ-SUREN-STOP");return true;}
  return false;
 }
 public void close(Position p,double mark,String reason){
  if(positions.remove(p.symbol)==null)return;
  double net=unrealized(p,mark)-p.qty*mark*FEE_RATE;balance+=net;
  history.add(0,new ClosedTrade(p.symbol,p.side,p.entry,mark,net-p.qty*p.entry*FEE_RATE,reason,System.currentTimeMillis()));
  if(history.size()>300)history.remove(history.size()-1);
 }
 public boolean recentlyClosed(String s,long now){for(ClosedTrade t:history)if(t.symbol.equals(s)&&now-t.time<3600000L)return true;return false;}
 /** {win rate %, net P/L, profit factor, max drawdown %} over stored history. */
 public double[] stats(){int w=0;double up=0,dn=0,net=0;for(ClosedTrade t:history){net+=t.pnl;if(t.pnl>0){w++;up+=t.pnl;}else dn-=t.pnl;}double eq=START_BALANCE,peak=eq,dd=0;for(double v:curve()){eq=v;peak=Math.max(peak,eq);dd=Math.max(dd,(peak-eq)/peak*100);}return new double[]{history.isEmpty()?0:100.0*w/history.size(),net,dn==0?Double.NaN:up/dn,dd};}
 public List<Double> curve(){List<Double> c=new ArrayList<>();double e=START_BALANCE;c.add(e);for(int i=history.size()-1;i>=0;i--){e+=history.get(i).pnl;c.add(e);}return c;}
 public void restoreBalance(double v){if(v>0&&!Double.isInfinite(v))balance=v;}
 public void restorePosition(Position p){positions.put(p.symbol,p);}
 public void restoreTrade(ClosedTrade t){history.add(t);}
 public void reset(){balance=START_BALANCE;positions.clear();history.clear();}
}
