package com.cemil.sanalbot;
import java.util.*;

/** Indicators over chronological, closed candles. */
public final class MarketEngine {
 private MarketEngine(){}
 public static double ema(List<Double> v,int n){if(n<=0||v.size()<n)return Double.NaN;double k=2.0/(n+1),e=0;for(int i=0;i<n;i++)e+=v.get(i);e/=n;for(int i=n;i<v.size();i++)e=v.get(i)*k+e*(1-k);return e;}
 public static double rsi(List<Double> p,int n){if(n<=0||p.size()<=n)return Double.NaN;double g=0,l=0;for(int i=1;i<p.size();i++){double d=p.get(i)-p.get(i-1),up=Math.max(d,0),dn=Math.max(-d,0);if(i<=n){g+=up/n;l+=dn/n;}else{g=(g*(n-1)+up)/n;l=(l*(n-1)+dn)/n;}}return l==0?100:100-100/(1+g/l);}
 public static String signal(List<Double> c){return signal(c,9,21,50,67,33,50);}
 public static String signal(List<Double> c,int fastEma,int slowEma,double longRsiMin,double longRsiMax,double shortRsiMin,double shortRsiMax){
  if(c.size()<Math.max(200,slowEma+1))return "BEKLE";
  double a=ema(c,fastEma),b=ema(c,slowEma),trend=ema(c,50),r=rsi(c,14),macd=macdHist(c),price=c.get(c.size()-1);
  if(a>b&&price>trend&&macd>0&&r>=longRsiMin&&r<=longRsiMax)return "LONG";
  if(a<b&&price<trend&&macd<0&&r>=shortRsiMin&&r<=shortRsiMax)return "SHORT";
  return "BEKLE";
 }
 public static int score(List<Double> c,double relativeVolume,double atrPct,String side,int fastEma,int slowEma){
  if(c.size()<200||!("LONG".equals(side)||"SHORT".equals(side)))return 0;
  int direction="LONG".equals(side)?1:-1,score=0;
  double fast=ema(c,fastEma),slow=ema(c,slowEma),trend=ema(c,50),longTrend=ema(c,200),price=c.get(c.size()-1),macd=macdHist(c);
  if((fast-slow)*direction>0)score++;
  if((price-trend)*direction>0)score++;
  if((trend-longTrend)*direction>0)score++;
  if(macd*direction>0)score++;
  if(relativeVolume>=1.5)score++;
  if(atrPct>=0.15&&atrPct<=4.0)score++;
  return score;
 }
 /** Higher-timeframe trend confirmation using closed 4-hour candles. */
 public static boolean higherTimeframeConfirmed(List<Double> c,String side){
  if(c.size()<200||!("LONG".equals(side)||"SHORT".equals(side)))return false;
  int direction="LONG".equals(side)?1:-1;
  double fast=ema(c,9),slow=ema(c,21),trend=ema(c,50),longTrend=ema(c,200);
  double price=c.get(c.size()-1),r=rsi(c,14),macd=macdHist(c);
  double past=c.get(c.size()-7),momentum=(price-past)/past*100.0*direction;
  if((fast-slow)*direction<=0||(trend-longTrend)*direction<=0||(price-trend)*direction<=0||macd*direction<=0||momentum<0.4)return false;
  return "LONG".equals(side)?r>=52&&r<=65:"SHORT".equals(side)?r>=35&&r<=48:false;
 }
 /** Execution-quality gate using the latest closed 1-hour candles. */
 public static boolean executionConfirmed(List<Double> c,String side,double relativeVolume,double atrPct){
  if(c.size()<210||!("LONG".equals(side)||"SHORT".equals(side)))return false;
  int direction="LONG".equals(side)?1:-1;
  double fast=ema(c,9),slow=ema(c,21),trend=ema(c,50),longTrend=ema(c,200);
  double price=c.get(c.size()-1),r=rsi(c,14),macd=macdHist(c);
  if(relativeVolume<1.5||atrPct<0.3||atrPct>3.0)return false;
  if((fast-slow)*direction<=0||(price-trend)*direction<=0||(trend-longTrend)*direction<=0||macd*direction<=0)return false;
  if("LONG".equals(side)&&(r<54||r>64))return false;
  if("SHORT".equals(side)&&(r<36||r>46))return false;
  int rising=0;
  for(int i=c.size()-4;i<c.size();i++)if((c.get(i)-c.get(i-1))*direction>0)rising++;
  double momentum=(price-c.get(c.size()-7))/c.get(c.size()-7)*100.0*direction;
  return rising>=2&&momentum>=0.4;
 }
 /** MACD(12,26,9) histogram. */
 public static double macdHist(List<Double> c){if(c.size()<35)return Double.NaN;List<Double> m=new ArrayList<>();for(int i=26;i<=c.size();i++){List<Double> s=c.subList(0,i);m.add(ema(s,12)-ema(s,26));}return m.get(m.size()-1)-ema(m,9);}
 public static double atrPct(List<Double> h,List<Double> l,List<Double> c,int n){if(c.size()<=n)return Double.NaN;double s=0;for(int i=c.size()-n;i<c.size();i++){double pc=c.get(i-1);s+=Math.max(h.get(i)-l.get(i),Math.max(Math.abs(h.get(i)-pc),Math.abs(l.get(i)-pc)));}return s/n/c.get(c.size()-1)*100;}
}
