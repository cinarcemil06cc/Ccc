package com.cemil.sanalbot;
import java.util.*;

/** Indicators over chronological, closed candles. */
public final class MarketEngine {
 private MarketEngine(){}
 public static double ema(List<Double> v,int n){if(n<=0||v.size()<n)return Double.NaN;double k=2.0/(n+1),e=0;for(int i=0;i<n;i++)e+=v.get(i);e/=n;for(int i=n;i<v.size();i++)e=v.get(i)*k+e*(1-k);return e;}
 public static double rsi(List<Double> p,int n){if(n<=0||p.size()<=n)return Double.NaN;double g=0,l=0;for(int i=1;i<p.size();i++){double d=p.get(i)-p.get(i-1),up=Math.max(d,0),dn=Math.max(-d,0);if(i<=n){g+=up/n;l+=dn/n;}else{g=(g*(n-1)+up)/n;l=(l*(n-1)+dn)/n;}}return l==0?100:100-100/(1+g/l);}
 public static String signal(List<Double> c){if(c.size()<55)return "BEKLE";double a=ema(c,9),b=ema(c,21),r=rsi(c,14);if(a>b&&r>=50&&r<=67)return "LONG";if(a<b&&r>=33&&r<=50)return "SHORT";return "BEKLE";}
 /** MACD(12,26,9) histogram. */
 public static double macdHist(List<Double> c){if(c.size()<35)return Double.NaN;List<Double> m=new ArrayList<>();for(int i=26;i<=c.size();i++){List<Double> s=c.subList(0,i);m.add(ema(s,12)-ema(s,26));}return m.get(m.size()-1)-ema(m,9);}
 public static double atrPct(List<Double> h,List<Double> l,List<Double> c,int n){if(c.size()<=n)return Double.NaN;double s=0;for(int i=c.size()-n;i<c.size();i++){double pc=c.get(i-1);s+=Math.max(h.get(i)-l.get(i),Math.max(Math.abs(h.get(i)-pc),Math.abs(l.get(i)-pc)));}return s/n/c.get(c.size()-1)*100;}
}
