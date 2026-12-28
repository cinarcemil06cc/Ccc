package com.cemil.sanalbot;
import android.app.*;import android.content.*;import android.graphics.*;import android.graphics.drawable.GradientDrawable;import android.os.*;import android.view.*;import android.widget.*;
import org.json.*;import java.io.*;import java.net.*;import java.util.*;import java.util.concurrent.*;

/** Binance public-data scanner with local paper trading only. */
public class MainActivity extends Activity {
 static final int BG=0xFF0B1118,CARD=0xFF141D27,TXT=0xFFE8EEF4,DIM=0xFF8A9BAD,UP=0xFF3DCB91,DOWN=0xFFF06A72,ACC=0xFFE0B35A;
 static final String[] TABS={"Piyasa","Pozisyonlar","Rapor"};
 Bot bot;DemoEngine demo;Map<String,Double> marks;Map<String,Bot.Row> rows;int tab;boolean onlySignals;
LinearLayout body,nav;TextView status,equity,sub;Button toggle;

 @Override public void onCreate(Bundle b){super.onCreate(b);bot=Bot.of(this);demo=bot.demo;marks=bot.marks;rows=bot.rows;getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
  LinearLayout root=col();root.setBackgroundColor(BG);root.setFitsSystemWindows(true);root.setPadding(dp(16),dp(10),dp(16),dp(8));
  LinearLayout brand= new LinearLayout(this);brand.setGravity(Gravity.CENTER_VERTICAL);
  TextView logo=text("ÇINAR-06",19,TXT);logo.setTypeface(null,1);brand.addView(logo,new LinearLayout.LayoutParams(0,-2,1));
  TextView paper=text("SANAL • 15x",11,ACC);paper.setTypeface(null,1);paper.setPadding(dp(10),dp(6),dp(10),dp(6));paper.setBackground(shape(0xFF26313C));brand.addView(paper);root.addView(brand);
  LinearLayout summary=col();summary.setPadding(dp(16),dp(12),dp(16),dp(12));summary.setBackground(shape(CARD));
  summary.addView(text("PORTFÖY DEĞERİ",11,DIM));equity=text("",28,TXT);equity.setTypeface(null,1);summary.addView(equity);sub=text("",12,DIM);summary.addView(sub);
  LinearLayout.LayoutParams summaryParams=new LinearLayout.LayoutParams(-1,-2);summaryParams.topMargin=dp(10);root.addView(summary,summaryParams);
  status=text("",12,DIM);status.setPadding(dp(4),dp(6),dp(4),dp(6));root.addView(status);
  toggle=button("",v->{if(bot.running)BotService.stop(this,"Duraklatıldı.");else if(bot.expired()){bot.note="30 günlük deneme süresi doldu.";render();}else BotService.start(this);});
  toggle.setTextSize(15);toggle.setTypeface(null,1);root.addView(toggle,new LinearLayout.LayoutParams(-1,dp(50)));
  ScrollView sc=new ScrollView(this);sc.setClipToPadding(false);sc.setFillViewport(true);body=col();sc.addView(body);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
  nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER);nav.setPadding(dp(4),dp(4),dp(4),dp(4));nav.setBackground(shape(CARD));
  LinearLayout.LayoutParams navParams=new LinearLayout.LayoutParams(-1,-2);navParams.topMargin=dp(8);root.addView(nav,navParams);setContentView(root);
  if(Build.VERSION.SDK_INT>=33)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);}
 @Override protected void onStart(){super.onStart();bot.listener=this::render;if(bot.prefs().getBoolean("run",false)&&!bot.running)BotService.start(this);render();}
 @Override protected void onStop(){bot.listener=null;super.onStop();}
 int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
 TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(0,dp(3),0,dp(3));return t;}
 GradientDrawable shape(int c){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(12));return d;}
 Button button(String s,View.OnClickListener l){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(TXT);b.setBackground(shape(CARD));b.setOnClickListener(l);return b;}
 void card(String title,String detail,int color,View.OnClickListener l){LinearLayout c=col();c.setBackground(shape(CARD));c.setPadding(dp(14),dp(10),dp(14),dp(10));c.addView(text(title,16,color));c.addView(text(detail,13,DIM));c.setOnClickListener(l);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(8);body.addView(c,p);}
 View navItem(int index){boolean selected=index==tab;LinearLayout item=col();item.setGravity(Gravity.CENTER);item.setPadding(dp(4),dp(7),dp(4),dp(7));item.setBackground(shape(selected?0xFF3A3020:CARD));item.setClickable(true);item.setFocusable(true);
  TextView icon=text(new String[]{"◉","◇","▤"}[index],17,selected?ACC:DIM);icon.setGravity(Gravity.CENTER);item.addView(icon);
  TextView label=text(TABS[index],11,selected?ACC:DIM);label.setTypeface(null,selected?1:0);label.setGravity(Gravity.CENTER);item.addView(label);
  item.setOnClickListener(v->{tab=index;render();});return item;}
 static String num(double n){return String.format(Locale.US,Math.abs(n)>=100?"%,.2f":Math.abs(n)>=1?"%.4f":"%.8f",n);}
 static String money(double n){return String.format(Locale.US,"%+,.2f USDT",n);}
 static String two(double n){return Double.isNaN(n)?"—":String.format(Locale.US,"%.2f",n);}
 static int tone(String s){return "LONG".equals(s)?UP:"SHORT".equals(s)?DOWN:TXT;}

 void render(){double open=0,equityChange=0;for(DemoEngine.Position p:demo.positions()){Double m=marks.get(p.symbol);if(m!=null){open+=demo.netPnl(p,m);equityChange+=demo.unrealized(p,m)-p.qty*m*DemoEngine.FEE_RATE;}}
  equity.setText(String.format(Locale.US,"%,.2f USDT",demo.balance()+equityChange));sub.setText("Açık net K/Z "+money(open)+"  •  Kullanılabilir teminat "+two(Math.max(0,demo.freeMargin()))+"\n"+(demo.trades()==0?"Henüz kapanmış işlem yok":"Başarı %"+two(demo.stats()[0])+"  •  "+demo.trades()+" işlem"));
  status.setText(bot.note);status.setTextColor(bot.note.startsWith("Veri hatası")?DOWN:DIM);toggle.setText(bot.running?"BOTU DURAKLAT":"TARAMAYI BAŞLAT");toggle.setBackground(shape(bot.running?0xFF3B252A:0xFF17382E));toggle.setTextColor(bot.running?DOWN:UP);
  nav.removeAllViews();for(int i=0;i<3;i++){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.leftMargin=dp(3);p.rightMargin=dp(3);nav.addView(navItem(i),p);}
  body.removeAllViews();riskSummary();if(tab==0)market();else if(tab==1)positions();else performance();}
 void riskSummary(){card("İŞLEM PLANI  •  CANLI FİYAT / SANAL EMİR","Binance USDⓈ-M fiyatları yaklaşık 15 saniyede bir yenilenir.\n15x kaldıraç  •  300 USDT teminat ≈ 4.500 USDT pozisyon\nNet zarar kesim: −200 USDT  •  +200 USDT'de kâr koruması; üst hedef yok.\nKayıp stopu aşabilir (fiyat boşluğu/kayma). Gerçek emir gönderilmez.",ACC,null);}
 void market(){card("Piyasa tarayıcı","Hacme göre sıralanan USDT sürekli sözleşmeleri • 1 saatlik sinyaller",TXT,null);
  body.addView(button(onlySignals?"Yalnızca sinyaller gösteriliyor":"Tüm sözleşmeler gösteriliyor",v->{onlySignals=!onlySignals;render();}));
  List<Bot.Row> l=new ArrayList<>(rows.values());Collections.sort(l,(a,b)->b.score()!=a.score()?b.score()-a.score():a.signal.compareTo(b.signal)*-1);
  for(Bot.Row r:l){if(onlySignals&&"BEKLE".equals(r.signal))continue;Double live=marks.get(r.sym),move=bot.liveMoves.get(r.sym);String liveLine=live==null?"Canlı fiyat bekleniyor":"CANLI "+num(live)+"  •  15 sn "+(move==null?"—":String.format(Locale.US,"%+.3f%%",move));
   card(r.sym+"   "+r.signal+("BEKLE".equals(r.signal)?"":"  "+r.score()+"/3"),liveLine+"\nKapanmış mum "+num(r.price)+"  •  RSI "+two(r.rsi)+"  •  ATR %"+two(r.atr),tone(r.signal),v->detail(r));}
  if(l.isEmpty())card("Henüz analiz yok","Taramayı başlatınca sözleşmeler burada listelenir.",TXT,null);}
 void detail(Bot.Row r){new AlertDialog.Builder(this).setTitle(r.sym+"  "+r.signal).setMessage("Fiyat: "+num(r.price)+"\nEMA 9 / 21: "+num(r.e9)+" / "+num(r.e21)+"\nEMA 50 trendi: "+(r.price>r.e50?"yukarı":"aşağı")+"\nRSI 14: "+two(r.rsi)+"\nMACD histogram: "+num(r.macd)+"\nATR 14: %"+two(r.atr)+(r.atr>1.2?" (stop mesafesinden geniş)":"")+"\nHacim / 20 mum ort.: "+two(r.vol)+"x\n\nTeyit puanı: trend, MACD, hacim. İşlem açma kuralı EMA 9/21 + RSI'dır. Yatırım tavsiyesi değildir.").setPositiveButton("Kapat",null).show();}
 void positions(){card("Pozisyon özeti",demo.openCount()+" açık işlem  •  "+two(demo.freeMargin())+" USDT kullanılabilir teminat",TXT,null);
  for(DemoEngine.Position p:demo.positions()){Double m=marks.get(p.symbol);double pl=m==null?0:demo.netPnl(p,m);
    String risk=p.riskManaged?"Nominal "+two(p.qty*p.entry)+" USDT  •  Teminat "+two(p.margin)+" USDT\nZarar kesim (net −200): "+num(demo.triggerPrice(p,-DemoEngine.STOP_LOSS_USDT))+"\n"+(p.profitLocked?"Kâr koruması aktif (+200 USDT)":"Kâr koruması +200 USDT'de devreye girer"):"Önceki sürüm pozisyonu • Nominal "+two(p.qty*p.entry)+" USDT";
    card(p.symbol+"  "+p.side+"   "+(m==null?"fiyat bekleniyor":money(pl)),"Giriş "+num(p.entry)+"  •  Güncel "+(m==null?"—":num(m))+"\n"+risk+"\nKapatmak için dokunun",pl<0?DOWN:UP,v->{Double now=marks.get(p.symbol);if(now!=null&&bot.running)confirm(p.symbol+" güncel fiyattan kapatılsın mı?",()->{demo.close(p,marks.get(p.symbol),"ELLE");bot.save();render();});else Toast.makeText(this,"Güncel fiyat için taramayı başlatın.",Toast.LENGTH_SHORT).show();});}
  if(demo.openCount()==0)card("Açık pozisyon yok","Her sanal işlem 300 USDT teminat kullanır; yeterli bakiye oldukça işlem açılır.",TXT,null);}
 void rate(String label,String side,int limit){int n=0,w=0;for(DemoEngine.ClosedTrade t:demo.history()){if(side!=null&&!t.side.equals(side))continue;if(n==limit)break;n++;if(t.pnl>0)w++;}
  int pct=n==0?0:Math.round(100f*w/n);card(label+"   "+(n==0?"—":"%"+pct),n==0?"Kapanmış işlem yok":w+" kazanan  •  "+(n-w)+" kaybeden",n==0?TXT:pct>=50?UP:DOWN,null);
  ProgressBar p=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);p.setMax(100);p.setProgress(pct);p.setProgressTintList(android.content.res.ColorStateList.valueOf(pct>=50?UP:DOWN));body.addView(p,new LinearLayout.LayoutParams(-1,dp(14)));}
 void performance(){rate("Genel başarı",null,300);rate("LONG başarısı","LONG",300);rate("SHORT başarısı","SHORT",300);rate("Son 20 işlem",null,20);double[] s=demo.stats();card("Net K/Z "+money(s[1]),"İşlem "+demo.trades()+"  •  Kazanma %"+two(s[0])+"\nKâr faktörü "+two(s[2])+"  •  Maks. düşüş %"+two(s[3]),s[1]<0?DOWN:UP,null);
  final List<Double> c=demo.curve();body.addView(new View(this){final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);@Override protected void onDraw(Canvas g){if(c.size()<2)return;double lo=Collections.min(c),hi=Collections.max(c),span=Math.max(hi-lo,1);p.setColor(ACC);p.setStrokeWidth(dp(2));float w=getWidth(),h=getHeight()-dp(16);for(int i=1;i<c.size();i++)g.drawLine(w*(i-1)/(c.size()-1),(float)(dp(8)+h*(hi-c.get(i-1))/span),w*i/(c.size()-1),(float)(dp(8)+h*(hi-c.get(i))/span),p);}},new LinearLayout.LayoutParams(-1,dp(140)));
  for(DemoEngine.ClosedTrade t:demo.history().subList(0,Math.min(30,demo.trades())))card(t.symbol+"  "+t.side+"   "+money(t.pnl),t.reason+"  •  "+num(t.entry)+" → "+num(t.exit)+(t.time>0?String.format(Locale.US,"  •  %1$td.%1$tm %1$tR",t.time):""),t.pnl<0?DOWN:UP,null);
  body.addView(button("Demoyu sıfırla",v->confirm("Bakiye, pozisyonlar ve geçmiş silinsin mi?",()->{BotService.stop(this,"Demo sıfırlandı.");demo.reset();bot.save();render();})));}
 void confirm(String q,Runnable yes){new AlertDialog.Builder(this).setMessage(q).setPositiveButton("Evet",(d,w)->yes.run()).setNegativeButton("Vazgeç",null).show();}

}
