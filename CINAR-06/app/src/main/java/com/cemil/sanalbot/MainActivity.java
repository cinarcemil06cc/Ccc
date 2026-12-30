package com.cemil.sanalbot;
import android.app.*;import android.content.*;import android.graphics.*;import android.graphics.drawable.GradientDrawable;import android.os.*;import android.view.*;import android.widget.*;
import org.json.*;import java.io.*;import java.net.*;import java.util.*;import java.util.concurrent.*;

/** Binance public-data scanner with local paper trading only. */
public class MainActivity extends Activity {
 static final int BG=0xFF0B1118,CARD=0xFF141D27,TXT=0xFFE8EEF4,DIM=0xFF8A9BAD,UP=0xFF3DCB91,DOWN=0xFFF06A72,ACC=0xFFE0B35A;
 static final String[] TABS={"Piyasa","Pozisyonlar","Performans"};
 Bot bot;DemoEngine demo;Map<String,Double> marks;Map<String,Bot.Row> rows;int tab;boolean onlySignals;
LinearLayout body,nav;TextView status,equity,sub;Button toggle;
String marketFilter="Tümü";

 @Override public void onCreate(Bundle b){super.onCreate(b);bot=Bot.of(this);demo=bot.demo;marks=bot.marks;rows=bot.rows;getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
  LinearLayout root=col();root.setBackgroundColor(BG);root.setFitsSystemWindows(true);root.setPadding(dp(16),dp(12),dp(16),0);
  root.addView(text("ÇINAR-06  •  SANAL İŞLEM",12,ACC));equity=text("",30,TXT);root.addView(equity);sub=text("",13,DIM);root.addView(sub);status=text("",12,DIM);root.addView(status);
  toggle=button("",v->{if(bot.running)BotService.stop(this,"Duraklatıldı.");else if(bot.expired()){bot.note="30 günlük deneme süresi doldu.";render();}else BotService.start(this);});root.addView(toggle);
  nav=new LinearLayout(this);nav.setBackground(shape(CARD));nav.setPadding(dp(4),dp(4),dp(4),dp(4));LinearLayout.LayoutParams navP=new LinearLayout.LayoutParams(-1,-2);navP.topMargin=dp(10);navP.bottomMargin=dp(8);root.addView(nav,navP);
  ScrollView sc=new ScrollView(this);body=col();sc.addView(body);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);
  if(Build.VERSION.SDK_INT>=33)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);}
 @Override protected void onStart(){super.onStart();bot.listener=this::render;if(bot.prefs().getBoolean("run",false)&&!bot.running)BotService.start(this);render();}
 @Override protected void onStop(){bot.listener=null;super.onStop();}
 int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
 TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(0,dp(3),0,dp(3));return t;}
 GradientDrawable shape(int c){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(12));return d;}
 Button button(String s,View.OnClickListener l){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(TXT);b.setBackground(shape(CARD));b.setPadding(dp(12),dp(10),dp(12),dp(10));b.setMinHeight(dp(44));b.setOnClickListener(l);return b;}
 void card(String title,String detail,int color,View.OnClickListener l){LinearLayout c=col();c.setBackground(shape(CARD));c.setPadding(dp(16),dp(12),dp(16),dp(12));GradientDrawable border=new GradientDrawable();border.setColor(CARD);border.setCornerRadius(dp(12));border.setStroke(dp(1),0x22FFFFFF);c.setBackground(border);c.addView(text(title,16,color));c.addView(text(detail,13,DIM));c.setOnClickListener(l);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(8);body.addView(c,p);}
 static String num(double n){return String.format(Locale.US,Math.abs(n)>=100?"%,.2f":Math.abs(n)>=1?"%.4f":"%.8f",n);}
 static String money(double n){return String.format(Locale.US,"%+,.2f USDT",n);}
 static String two(double n){return Double.isNaN(n)?"—":String.format(Locale.US,"%.2f",n);}
 static int tone(String s){return "LONG".equals(s)?UP:"SHORT".equals(s)?DOWN:TXT;}

 void render(){double open=0,margin=0;for(DemoEngine.Position p:demo.positions()){Double m=marks.get(p.symbol);if(m!=null)open+=demo.unrealized(p,m);margin+=p.margin;}
  equity.setText(String.format(Locale.US,"%,.2f USDT",demo.balance()+open));sub.setText("Açık K/Z "+money(open)+"  •  Teminat "+two(margin)+"  •  "+Math.max(0,(Bot.TRIAL_MS-System.currentTimeMillis()+bot.trialStart)/86400000L)+" gün kaldı\nBaşarı: "+(demo.trades()==0?"henüz işlem yok":"%"+two(demo.stats()[0])+" ("+demo.trades()+" işlem)"));
  status.setText(bot.note);toggle.setText(bot.running?"Taramayı duraklat":"Taramayı başlat");toggle.setBackground(shape(bot.running?0xFF2A3036:0xFF1E6B57));toggle.setTextColor(TXT);
  nav.removeAllViews();for(int i=0;i<3;i++){final int n=i;Button b=button(TABS[i],v->{tab=n;render();});b.setTextSize(12);b.setTextColor(i==tab?ACC:DIM);b.setBackground(shape(i==tab?0xFF263549:CARD));nav.addView(b,new LinearLayout.LayoutParams(0,-2,1));}
  body.removeAllViews();if(tab==0)market();else if(tab==1)positions();else performance();}
 void market(){LinearLayout tools=new LinearLayout(this);tools.setOrientation(LinearLayout.HORIZONTAL);
  tools.addView(button("Yön: "+marketFilter,v->{marketFilter="Tümü".equals(marketFilter)?"LONG":"LONG".equals(marketFilter)?"SHORT":"SHORT".equals(marketFilter)?"BEKLE":"Tümü";render();}),new LinearLayout.LayoutParams(0,-2,1));
  tools.addView(button("Sinyal ayarları",v->signalSettings()),new LinearLayout.LayoutParams(0,-2,1));body.addView(tools);
  body.addView(button(onlySignals?"Gösterim: yalnızca sinyaller":"Gösterim: tümü",v->{onlySignals=!onlySignals;render();}));
  List<Bot.Row> l=new ArrayList<>(rows.values());Collections.sort(l,(a,b)->{int rank=Integer.compare(b.score(),a.score());if(rank!=0)return rank;rank=Double.compare(b.vol,a.vol);if(rank!=0)return rank;rank=Double.compare(Math.abs(b.rsi-(b.signal.equals("LONG")?60:40)),Math.abs(a.rsi-(a.signal.equals("LONG")?60:40)));return rank!=0?-rank:a.sym.compareTo(b.sym);});
  card("Her 30 dakikada en iyi 5",bot.topFiveUpdatedAt==0?"İlk tam piyasa taraması bekleniyor.":String.format(Locale.US,"Son güncelleme %1$td.%1$tm %1$tR",bot.topFiveUpdatedAt),ACC,null);
  for(int i=0;i<bot.topFive.size();i++){Bot.Row r=bot.topFive.get(i);final Bot.Row item=r;card((i+1)+".  "+r.sym+"   "+r.signal+"  "+r.score+"/6",num(r.price)+"  •  RSI "+two(r.rsi)+"  •  ATR %"+two(r.atr)+"  •  Hacim "+two(r.vol)+"x",tone(r.signal),v->detail(item));}
  for(Bot.Row r:l){if(onlySignals&&"BEKLE".equals(r.signal))continue;if(!"Tümü".equals(marketFilter)&&!r.signal.equals(marketFilter))continue;if(!r.h4Confirmed||r.score()<bot.minScore||r.vol<bot.minVolume)continue;card(r.sym+"   "+r.signal+("BEKLE".equals(r.signal)?"":"  "+r.score()+"/6"),num(r.price)+"  •  RSI "+two(r.rsi)+"  •  ATR %"+two(r.atr)+"  •  Hacim "+two(r.vol)+"x"+"  •  4s "+(r.h4Confirmed?"onaylı":"bekle"),tone(r.signal),v->detail(r));}
  if(l.isEmpty())card("Henüz analiz yok","Taramayı başlatınca sözleşmeler burada listelenir.",TXT,null);}
 void detail(Bot.Row r){new AlertDialog.Builder(this).setTitle(r.sym+"  "+r.signal).setMessage("Fiyat: "+num(r.price)+"\nEMA "+bot.fastEma+" / "+bot.slowEma+": "+num(r.e9)+" / "+num(r.e21)+"\nEMA 50 / 200: "+num(r.e50)+" / "+num(r.e200)+"\nRSI 14: "+two(r.rsi)+"\nMACD histogram: "+num(r.macd)+"\nATR 14: %"+two(r.atr)+"\nHacim / 20 mum ort.: "+two(r.vol)+"x\n\nTeyit puanı: "+r.score()+"/6 (EMA yönü, EMA50/200 trendi, MACD, hacim, ATR). Sinyal için EMA, trend, MACD ve RSI birlikte değerlendirilir. Ters sinyal çıkışı iki farklı kapanmış 1 saatlik mumla doğrulanır; küçük fiyat geri çekilmeleri tek başına kapatma nedeni değildir. Yalnızca kapanmış mum kullanılır. Yatırım tavsiyesi değildir.").setPositiveButton("Kapat",null).show();}
 void positions(){for(DemoEngine.Position p:demo.positions()){Double m=marks.get(p.symbol);double pl=m==null?0:demo.unrealized(p,m),d=p.side.equals("LONG")?1:-1;
    card(p.symbol+"  "+p.side+"   "+(m==null?"fiyat bekleniyor":money(pl)),"Giriş "+num(p.entry)+"  •  Güncel "+(m==null?"—":num(m))+"\nKoruyucu stop "+num(p.entry*(1-d*DemoEngine.STOP_MOVE))+"  •  Hedef "+num(p.entry*(1+d*DemoEngine.TAKE_MOVE))+"\nTepe hareketi %"+two(p.peakMove*100)+"  •  ATR %"+two(p.atrPct)+"  •  Ters sinyal "+p.oppositeSignalBars+"/2\nKapatmak için dokunun",pl<0?DOWN:UP,v->{Double now=marks.get(p.symbol);if(now!=null&&bot.running)confirm(p.symbol+" güncel fiyattan kapatılsın mı?",()->{demo.close(p,marks.get(p.symbol),"ELLE");bot.save();render();});else Toast.makeText(this,"Güncel fiyat için taramayı başlatın.",Toast.LENGTH_SHORT).show();});}
  if(demo.openCount()==0)card("Açık pozisyon yok","En fazla 3 sanal pozisyon açılır.",TXT,null);}
 void rate(String label,String side,int limit){int n=0,w=0;for(DemoEngine.ClosedTrade t:demo.history()){if(side!=null&&!t.side.equals(side))continue;if(n==limit)break;n++;if(t.pnl>0)w++;}
  int pct=n==0?0:Math.round(100f*w/n);card(label+"   "+(n==0?"—":"%"+pct),n==0?"Kapanmış işlem yok":w+" kazanan  •  "+(n-w)+" kaybeden",n==0?TXT:pct>=50?UP:DOWN,null);
  ProgressBar p=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);p.setMax(100);p.setProgress(pct);p.setProgressTintList(android.content.res.ColorStateList.valueOf(pct>=50?UP:DOWN));body.addView(p,new LinearLayout.LayoutParams(-1,dp(14)));}
 void performance(){rate("Genel başarı",null,300);rate("LONG başarısı","LONG",300);rate("SHORT başarısı","SHORT",300);rate("Son 20 işlem",null,20);double[] s=demo.stats();card("Net K/Z "+money(s[1]),"İşlem "+demo.trades()+"  •  Kazanma %"+two(s[0])+"\nKâr faktörü "+two(s[2])+"  •  Maks. düşüş %"+two(s[3]),s[1]<0?DOWN:UP,null);
  final List<Double> c=demo.curve();body.addView(new View(this){final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);@Override protected void onDraw(Canvas g){if(c.size()<2)return;double lo=Collections.min(c),hi=Collections.max(c),span=Math.max(hi-lo,1);p.setColor(ACC);p.setStrokeWidth(dp(2));float w=getWidth(),h=getHeight()-dp(16);for(int i=1;i<c.size();i++)g.drawLine(w*(i-1)/(c.size()-1),(float)(dp(8)+h*(hi-c.get(i-1))/span),w*i/(c.size()-1),(float)(dp(8)+h*(hi-c.get(i))/span),p);}},new LinearLayout.LayoutParams(-1,dp(140)));
  for(DemoEngine.ClosedTrade t:demo.history().subList(0,Math.min(30,demo.trades())))card(t.symbol+"  "+t.side+"   "+money(t.pnl),t.reason+"  •  "+num(t.entry)+" → "+num(t.exit)+(t.time>0?String.format(Locale.US,"  •  %1$td.%1$tm %1$tR",t.time):""),t.pnl<0?DOWN:UP,null);
  body.addView(button("Demoyu sıfırla",v->confirm("Bakiye, pozisyonlar ve geçmiş silinsin mi?",()->{BotService.stop(this,"Demo sıfırlandı.");demo.reset();bot.save();render();})));}
 void signalSettings(){ScrollView sc=new ScrollView(this);LinearLayout box=col();sc.addView(box);box.setPadding(dp(20),dp(10),dp(20),dp(10));
  EditText fast=input("EMA hızlı",Integer.toString(bot.fastEma));box.addView(fast);EditText slow=input("EMA yavaş",Integer.toString(bot.slowEma));box.addView(slow);
  EditText score=input("Minimum teyit puanı (0-6)",Integer.toString(bot.minScore));box.addView(score);EditText volume=input("Minimum hacim çarpanı",two(bot.minVolume));box.addView(volume);
  EditText longMin=input("LONG RSI alt sınır",two(bot.longRsiMin));box.addView(longMin);EditText longMax=input("LONG RSI üst sınır",two(bot.longRsiMax));box.addView(longMax);
  EditText shortMin=input("SHORT RSI alt sınır",two(bot.shortRsiMin));box.addView(shortMin);EditText shortMax=input("SHORT RSI üst sınır",two(bot.shortRsiMax));box.addView(shortMax);
  new AlertDialog.Builder(this).setTitle("Gelişmiş sinyal ayarları").setView(sc).setPositiveButton("Uygula",(d,w)->{try{
   int f=Integer.parseInt(fast.getText().toString().trim()),s=Integer.parseInt(slow.getText().toString().trim()),n=Integer.parseInt(score.getText().toString().trim());
   double mv=Double.parseDouble(volume.getText().toString().trim()),lm=Double.parseDouble(longMin.getText().toString().trim()),lx=Double.parseDouble(longMax.getText().toString().trim()),sm=Double.parseDouble(shortMin.getText().toString().trim()),sx=Double.parseDouble(shortMax.getText().toString().trim());
   if(f<2||s<=f||n<0||n>6||mv<0||lm<0||lx>100||sm<0||sx>100||lm>lx||sm>sx){Toast.makeText(this,"Geçersiz aralık.",Toast.LENGTH_SHORT).show();return;}
   bot.fastEma=f;bot.slowEma=s;bot.minScore=n;bot.minVolume=mv;bot.longRsiMin=lm;bot.longRsiMax=lx;bot.shortRsiMin=sm;bot.shortRsiMax=sx;
   bot.prefs().edit().putInt("fastEma",f).putInt("slowEma",s).putInt("minScore7",n).putFloat("minVolume7",(float)mv).putFloat("longRsiMin7",(float)lm).putFloat("longRsiMax7",(float)lx).putFloat("shortRsiMin7",(float)sm).putFloat("shortRsiMax7",(float)sx).apply();render();Toast.makeText(this,"Ayarlar uygulandı.",Toast.LENGTH_SHORT).show();
  }catch(Exception e){Toast.makeText(this,"Sayısal değer girin.",Toast.LENGTH_SHORT).show();}}).setNegativeButton("Vazgeç",null).show();}
 EditText input(String label,String value){EditText e=new EditText(this);e.setHint(label);e.setText(value);e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);e.setTextColor(TXT);e.setHintTextColor(DIM);boxHint(e);return e;}
 void boxHint(EditText e){e.setPadding(dp(10),dp(8),dp(10),dp(8));e.setBackground(shape(CARD));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(6);e.setLayoutParams(p);}
 void confirm(String q,Runnable yes){new AlertDialog.Builder(this).setMessage(q).setPositiveButton("Evet",(d,w)->yes.run()).setNegativeButton("Vazgeç",null).show();}

}
