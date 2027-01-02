package com.cemil.sanalbot;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;

/** Premium dark dashboard for the local paper-trading scanner. */
public class MainActivity extends Activity {
 static final int BG=0xFF090F16,SURFACE=0xFF111B26,CARD=0xFF142230,RAISED=0xFF1A2B3A;
 static final int TXT=0xFFF2F6F9,DIM=0xFF91A2B2,FAINT=0xFF647789,TEAL=0xFF4DDBB2;
 static final int UP=0xFF4DDBB2,DOWN=0xFFFF7185,ACC=0xFFFFC66D,LINE=0xFF263746;
 static final String[] TABS={"Piyasa","Pozisyonlar","Performans"};
 Bot bot;DemoEngine demo;Map<String,Double> marks;Map<String,Bot.Row> rows;
 int tab;boolean onlySignals;String marketFilter="Tümü";
 LinearLayout body,nav;TextView equity,portfolioMeta,status,statusPill,runButton,openPnl,openCount,serviceHint;

 @Override public void onCreate(Bundle state){
  super.onCreate(state);bot=Bot.of(this);demo=bot.demo;marks=bot.marks;rows=bot.rows;
  getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
  if(Build.VERSION.SDK_INT>=29){getWindow().getDecorView().setSystemUiVisibility(0);}
  LinearLayout root=vertical();root.setBackgroundColor(BG);root.setFitsSystemWindows(true);
  root.setPadding(dp(20),dp(10),dp(20),dp(8));
  root.addView(header(),matchWrap());
  root.addView(portfolioCard(),new LinearLayout.LayoutParams(-1,-2));
  root.addView(servicePanel(),new LinearLayout.LayoutParams(-1,-2));
  ScrollView sc=new ScrollView(this);sc.setClipToPadding(false);sc.setFillViewport(false);
  sc.setVerticalScrollBarEnabled(false);body=vertical();sc.addView(body);
  root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
  nav=horizontal();nav.setPadding(dp(5),dp(5),dp(5),dp(5));nav.setBackground(rounded(SURFACE,18,LINE));
  LinearLayout.LayoutParams navParams=new LinearLayout.LayoutParams(-1,-2);navParams.topMargin=dp(10);root.addView(nav,navParams);
  setContentView(root);
  if(Build.VERSION.SDK_INT>=33)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
 }

 @Override protected void onStart(){super.onStart();bot.listener=this::render;if(bot.prefs().getBoolean("run",false)&&!bot.running)BotService.start(this);render();}
 @Override protected void onStop(){bot.listener=null;super.onStop();}

 int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
 LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 LinearLayout.LayoutParams matchWrap(){return new LinearLayout.LayoutParams(-1,-2);}
 GradientDrawable rounded(int color,float radius,int stroke){
  GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));
  if(stroke!=0)d.setStroke(dp(1),stroke);return d;
 }
 GradientDrawable gradient(float radius,int start,int end){
  GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{start,end});
  d.setCornerRadius(dp(radius));d.setStroke(dp(1),0x5545B99E);return d;
 }
 TextView text(String value,int size,int color){
  TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);
  t.setFontFeatureSettings("kern");t.setIncludeFontPadding(false);return t;
 }
 TextView label(String value,int size,int color){
  TextView t=text(value,size,color);t.setLetterSpacing(.08f);t.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));return t;
 }
 TextView control(String value,int color,int background,Runnable action){
  TextView t=text(value,13,color);t.setGravity(Gravity.CENTER);t.setPadding(dp(14),dp(11),dp(14),dp(11));
  t.setBackground(rounded(background,14,0));t.setClickable(true);t.setFocusable(true);
  t.setOnClickListener(v->action.run());return t;
 }
 LinearLayout header(){
  LinearLayout h=horizontal();h.setPadding(0,dp(8),0,dp(15));
  TextView mark=label("C",19,BG);mark.setGravity(Gravity.CENTER);mark.setBackground(rounded(TEAL,14,0));
  LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(dp(42),dp(42));h.addView(mark,mp);
  LinearLayout brand=vertical();brand.setPadding(dp(11),0,0,0);
  brand.addView(label("ÇINAR-06",17,TXT));TextView caption=label("S A N A L   P İ Y A S A",9,FAINT);
  LinearLayout.LayoutParams cp=matchWrap();cp.topMargin=dp(4);brand.addView(caption,cp);h.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
  statusPill=text("●  BEKLEMEDE",10,DIM);statusPill.setGravity(Gravity.CENTER);statusPill.setPadding(dp(11),dp(8),dp(11),dp(8));
  statusPill.setBackground(rounded(RAISED,20,LINE));h.addView(statusPill);return h;
 }
 LinearLayout portfolioCard(){
  LinearLayout card=vertical();card.setPadding(dp(20),dp(18),dp(20),dp(17));card.setBackground(gradient(23,0xFF153345,0xFF13232F));
  LinearLayout top=horizontal();top.addView(label("SANAL PORTFÖY",10,0xFFA8C5D0),new LinearLayout.LayoutParams(0,-2,1));
  TextView demoTag=text("DEMO",10,ACC);demoTag.setGravity(Gravity.CENTER);demoTag.setPadding(dp(10),dp(5),dp(10),dp(5));demoTag.setBackground(rounded(0x33FFC66D,20,0));top.addView(demoTag);card.addView(top);
  equity=text("—",30,TXT);equity.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));
  LinearLayout.LayoutParams ep=matchWrap();ep.topMargin=dp(12);card.addView(equity,ep);
  portfolioMeta=text("",12,0xFFB4C4CE);LinearLayout.LayoutParams sm=matchWrap();sm.topMargin=dp(8);card.addView(portfolioMeta,sm);
  View divider=new View(this);divider.setBackgroundColor(0x3346BBA3);LinearLayout.LayoutParams dpv=new LinearLayout.LayoutParams(-1,dp(1));dpv.topMargin=dp(16);dpv.bottomMargin=dp(13);card.addView(divider,dpv);
  LinearLayout stats=horizontal();
  LinearLayout left=vertical();left.addView(label("AÇIK K/Z",9,0xFFA8C5D0));openPnl=text("—",14,TXT);LinearLayout.LayoutParams lp=matchWrap();lp.topMargin=dp(6);left.addView(openPnl,lp);
  LinearLayout right=vertical();right.setGravity(Gravity.END);right.addView(label("AÇIK POZİSYON",9,0xFFA8C5D0));openCount=text("0 / 3",14,TXT);LinearLayout.LayoutParams rp=matchWrap();rp.topMargin=dp(6);right.addView(openCount,rp);
  stats.addView(left,new LinearLayout.LayoutParams(0,-2,1));stats.addView(right,new LinearLayout.LayoutParams(0,-2,1));card.addView(stats);
  LinearLayout.LayoutParams p=matchWrap();p.bottomMargin=dp(12);card.setElevation(dp(2));return card;
 }
 LinearLayout servicePanel(){
  LinearLayout panel=horizontal();panel.setPadding(dp(13),dp(11),dp(12),dp(11));panel.setBackground(rounded(SURFACE,17,LINE));
  LinearLayout info=vertical();status=label("Tarama başlatılmadı",12,TXT);info.addView(status);
  serviceHint=text("1 saat / 4 saat çoklu teyit",10,DIM);LinearLayout.LayoutParams hp=matchWrap();hp.topMargin=dp(4);info.addView(serviceHint,hp);
  panel.addView(info,new LinearLayout.LayoutParams(0,-2,1));
  runButton=control("BAŞLAT",BG,TEAL,()->{if(bot.running)BotService.stop(this,"Duraklatıldı.");else if(bot.expired()){bot.note="30 günlük deneme süresi doldu.";render();}else BotService.start(this);});
  runButton.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));runButton.setPadding(dp(17),dp(12),dp(17),dp(12));panel.addView(runButton);
  LinearLayout.LayoutParams p=matchWrap();p.bottomMargin=dp(13);return panel;
 }
 void render(){
  double open=0,margin=0;for(DemoEngine.Position p:demo.positions()){Double m=marks.get(p.symbol);if(m!=null)open+=demo.unrealized(p,m);margin+=p.margin;}
  equity.setText(String.format(Locale.US,"%,.2f USDT",demo.balance()+open));
  openPnl.setText(money(open));openPnl.setTextColor(open<0?DOWN:UP);
  openCount.setText(demo.openCount()+" / "+DemoEngine.MAX_POSITIONS);
  long days=Math.max(0,(Bot.TRIAL_MS-System.currentTimeMillis()+bot.trialStart)/86400000L);
  portfolioMeta.setText("Serbest "+String.format(Locale.US,"%,.2f",demo.availableBalance())+" USDT   ·   "+days+" gün deneme");
  status.setText(bot.note.length()>48?bot.note.substring(0,45)+"…":bot.note);
  status.setTextColor(bot.running?TEAL:DIM);
  serviceHint.setText(bot.running?"Canlı takip · fiyatlar 15 sn'de bir":"1 saat / 4 saat çoklu teyit");
  runButton.setText(bot.running?"DURAKLAT":"TARAMAYI BAŞLAT");
  runButton.setTextColor(bot.running?TXT:BG);runButton.setBackground(rounded(bot.running?0xFF263746:TEAL,14,0));
  statusPill.setText(bot.running?"●  CANLI":"●  BEKLEMEDE");
  statusPill.setTextColor(bot.running?TEAL:DIM);statusPill.setBackground(rounded(bot.running?0x222DE2B1:RAISED,20,bot.running?0x554DDBB2:LINE));
  nav.removeAllViews();
  for(int i=0;i<TABS.length;i++){
   final int selected=i;TextView item=text(TABS[i],11,i==tab?TXT:DIM);item.setGravity(Gravity.CENTER);
   item.setPadding(dp(5),dp(12),dp(5),dp(12));item.setBackground(rounded(i==tab?RAISED:0,14,0));
   item.setOnClickListener(v->{tab=selected;render();});nav.addView(item,new LinearLayout.LayoutParams(0,-2,1));
  }
  body.removeAllViews();if(tab==0)market();else if(tab==1)positions();else performance();
 }
 void sectionHeader(String title,String detail){
  LinearLayout row=horizontal();LinearLayout titles=vertical();titles.addView(label(title,18,TXT));
  TextView sub=text(detail,11,DIM);LinearLayout.LayoutParams sp=matchWrap();sp.topMargin=dp(5);titles.addView(sub,sp);
  row.addView(titles,new LinearLayout.LayoutParams(0,-2,1));body.addView(row);
  LinearLayout.LayoutParams p=matchWrap();p.topMargin=dp(10);p.bottomMargin=dp(12);row.setLayoutParams(p);
 }
 void addGap(int height){View v=new View(this);body.addView(v,new LinearLayout.LayoutParams(1,dp(height)));}
 void addCard(View v){LinearLayout.LayoutParams p=matchWrap();p.bottomMargin=dp(10);body.addView(v,p);}
 void market(){
  sectionHeader("Piyasa görünümü",bot.total+" sözleşme tarama evreninde");
  LinearLayout actions=horizontal();
  TextView filter=control("YÖN  "+marketFilter,TXT,RAISED,()->{
   marketFilter="Tümü".equals(marketFilter)?"LONG":"LONG".equals(marketFilter)?"SHORT":"SHORT".equals(marketFilter)?"BEKLE":"Tümü";render();
  });
  actions.addView(filter,new LinearLayout.LayoutParams(0,-2,1));
  TextView settings=control("AYARLAR",TXT,SURFACE,()->signalSettings());LinearLayout.LayoutParams setp=new LinearLayout.LayoutParams(-2,-2);setp.leftMargin=dp(8);actions.addView(settings,setp);
   TextView risk=control("RİSK",TXT,SURFACE,()->riskSettings());LinearLayout.LayoutParams riskp=new LinearLayout.LayoutParams(-2,-2);riskp.leftMargin=dp(8);actions.addView(risk,riskp);
  addCard(actions);
  TextView toggleSignals=control(onlySignals?"●  Sinyaller":"○  Tüm analizler",onlySignals?TEAL:DIM,SURFACE,()->{onlySignals=!onlySignals;render();});
  addCard(toggleSignals);
  sectionHeader("Öne çıkanlar",bot.topFiveUpdatedAt==0?"İlk tarama tamamlanınca güncellenecek":String.format(Locale.US,"Güncellendi %1$td %1$tb · %1$tR",bot.topFiveUpdatedAt));
  if(bot.topFive.isEmpty())emptyState("Henüz fırsat yok","Sistem, tüm teyit koşulları sağlanan pariteleri burada gösterecek.");
  for(int i=0;i<bot.topFive.size();i++)addCard(marketRow(bot.topFive.get(i),i+1));
  addGap(8);sectionHeader("İzlenen varlıklar",rows.size()+" analiz edilmiş parite");
  List<Bot.Row> list=new ArrayList<>(rows.values());
  Collections.sort(list,(a,b)->{int c=Integer.compare(b.score(),a.score());if(c!=0)return c;c=Double.compare(b.vol,a.vol);return c!=0?c:a.sym.compareTo(b.sym);});
  int shown=0;for(Bot.Row r:list){
   if(onlySignals&&"BEKLE".equals(r.signal))continue;
   if(!"Tümü".equals(marketFilter)&&!r.signal.equals(marketFilter))continue;
   if(!r.h4Confirmed||r.score()<bot.minScore||r.vol<bot.minVolume)continue;
   addCard(marketRow(r,0));shown++;
  }
  if(rows.isEmpty()||shown==0)emptyState(rows.isEmpty()?"Analiz verisi bekleniyor":"Şu an açılacak sinyal bulunmadı",rows.isEmpty()?"Taramayı başlatınca piyasa analizi burada görünür.":bot.running?"Koşullar yeniden taranırken bekleyin · Tüm analizler görünümünü açabilirsiniz.":"Tarama başlatılmadı. Canlı piyasa analizini başlatın.");
 }
 LinearLayout marketRow(Bot.Row r,int rank){
  LinearLayout card=vertical();card.setPadding(dp(12),dp(11),dp(12),dp(11));card.setBackground(rounded(CARD,17,LINE));
  LinearLayout summary=horizontal();
  TextView marker=text(rank>0?String.format(Locale.US,"%02d",rank):"●",rank>0?11:13,rank>0?ACC:(r.signal.equals("LONG")?UP:r.signal.equals("SHORT")?DOWN:DIM));
  marker.setGravity(Gravity.CENTER);marker.setBackground(rounded(rank>0?0x22FFC66D:0x22FFFFFF,12,0));
  LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(dp(37),dp(37));summary.addView(marker,mp);
  LinearLayout center=vertical();center.setPadding(dp(11),0,dp(8),0);
  center.addView(label(r.sym,14,TXT));TextView meta=text("RSI "+two(r.rsi)+"  ·  Hacim "+two(r.vol)+"x  ·  "+r.score()+"/6",10,DIM);
  LinearLayout.LayoutParams metap=matchWrap();metap.topMargin=dp(5);center.addView(meta,metap);summary.addView(center,new LinearLayout.LayoutParams(0,-2,1));
  LinearLayout right=vertical();right.setGravity(Gravity.END);right.addView(label(num(r.price),12,TXT));
  TextView badge=text(r.signal,9,r.signal.equals("LONG")?UP:r.signal.equals("SHORT")?DOWN:DIM);badge.setGravity(Gravity.CENTER);badge.setPadding(dp(8),dp(4),dp(8),dp(4));
  badge.setBackground(rounded(r.signal.equals("LONG")?0x2239D8AA:r.signal.equals("SHORT")?0x22FF7185:0x22364756,20,0));
  LinearLayout.LayoutParams bp=matchWrap();bp.topMargin=dp(6);right.addView(badge,bp);summary.addView(right);card.addView(summary);
  summary.setOnClickListener(v->detail(r));
  if("LONG".equals(r.signal)||"SHORT".equals(r.signal)){
   TextView open=control("SİNYALİ SEÇ  ·  SANAL İŞLEM AÇ",TEAL,0x222DE2B1,()->manualOrder(r));
   LinearLayout.LayoutParams op=matchWrap();op.topMargin=dp(10);card.addView(open,op);
  }
  return card;
 }
 void positions(){
  sectionHeader("Pozisyonlar",demo.openCount()+" açık · sanal portföy");
  LinearLayout summary=vertical();summary.setPadding(dp(17),dp(15),dp(17),dp(15));summary.setBackground(rounded(SURFACE,18,LINE));
  summary.addView(label("SERBEST TEMİNAT",9,DIM));TextView balance=text(String.format(Locale.US,"%,.2f USDT",demo.availableBalance()),20,TXT);
  LinearLayout.LayoutParams bp=matchWrap();bp.topMargin=dp(7);summary.addView(balance,bp);addCard(summary);
  if(demo.openCount()==0){emptyState("Açık pozisyon yok","Uygun bir sinyal onaylandığında pozisyon burada listelenir.");return;}
  for(DemoEngine.Position p:demo.positions()){
   Double mark=marks.get(p.symbol);double pl=mark==null?0:demo.unrealized(p,mark);double direction=p.side.equals("LONG")?1:-1;
   LinearLayout card=vertical();card.setPadding(dp(16),dp(15),dp(16),dp(14));card.setBackground(rounded(CARD,18,LINE));
   LinearLayout head=horizontal();head.addView(label(p.symbol,16,TXT),new LinearLayout.LayoutParams(0,-2,1));
   TextView side=text(p.side,9,p.side.equals("LONG")?UP:DOWN);side.setGravity(Gravity.CENTER);side.setPadding(dp(9),dp(5),dp(9),dp(5));
   side.setBackground(rounded(p.side.equals("LONG")?0x2239D8AA:0x22FF7185,20,0));head.addView(side);card.addView(head);
   TextView origin=label(p.manual?"MANUEL SANAL İŞLEM":"SİNYAL İŞLEMİ",9,FAINT);LinearLayout.LayoutParams originp=matchWrap();originp.topMargin=dp(5);card.addView(origin,originp);
   LinearLayout values=horizontal();TextView value=text(mark==null?"Fiyat bekleniyor":money(pl),18,pl<0?DOWN:UP);
   value.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));values.addView(value,new LinearLayout.LayoutParams(0,-2,1));
   TextView entry=text("GİRİŞ  "+num(p.entry),10,DIM);values.addView(entry);LinearLayout.LayoutParams vp=matchWrap();vp.topMargin=dp(13);card.addView(values,vp);
   TextView details=text("Nominal "+String.format(Locale.US,"%,.2f",demo.nominal(p))+" USDT"+"    ·    Teminat "+String.format(Locale.US,"%,.2f",p.margin)+" USDT"+ "\nPiyasa "+(mark==null?"—":num(mark))+"    ·    Stop "+num(p.entry*(1-direction*DemoEngine.STOP_MOVE))+"    ·    Hedef "+num(p.entry*(1+direction*DemoEngine.TAKE_MOVE)),10,DIM);
   LinearLayout.LayoutParams dpv=matchWrap();dpv.topMargin=dp(8);card.addView(details,dpv);
   LinearLayout.LayoutParams cp=matchWrap();cp.topMargin=dp(13);card.addView(rule(),cp);
   TextView close=control("POZİSYONU KAPAT",TXT,RAISED,()->{
    Double now=marks.get(p.symbol);if(now!=null&&bot.running)confirm(p.symbol+" güncel fiyattan kapatılsın mı?",()->{demo.close(p,marks.get(p.symbol),"ELLE");bot.save();render();});
    else Toast.makeText(this,"Güncel fiyat için taramayı başlatın.",Toast.LENGTH_SHORT).show();
   });
   LinearLayout.LayoutParams closep=matchWrap();closep.topMargin=dp(12);card.addView(close,closep);addCard(card);
  }
 }
 View rule(){View v=new View(this);v.setBackgroundColor(LINE);return v;}
 void performance(){
  double[] stats=demo.stats();sectionHeader("Performans",demo.trades()+" kapanmış işlem");
  LinearLayout hero=vertical();hero.setPadding(dp(18),dp(18),dp(18),dp(17));hero.setBackground(gradient(20,0xFF19364A,0xFF142735));
  hero.addView(label("KAZANMA ORANI",9,0xFFA8C5D0));TextView rate=text(demo.trades()==0?"—":"%"+two(stats[0]),36,TXT);
  rate.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));LinearLayout.LayoutParams rp=matchWrap();rp.topMargin=dp(8);hero.addView(rate,rp);
  TextView rateHint=text(demo.trades()==0?"İlk kapanan işlemlerden sonra hesaplanır":demo.history().size()+" işlem üzerinden",11,0xFFA8C5D0);
  LinearLayout.LayoutParams hp=matchWrap();hp.topMargin=dp(5);hero.addView(rateHint,hp);addCard(hero);
  LinearLayout pair=horizontal();pair.addView(metricCard("NET K/Z",money(stats[1]),stats[1]<0?DOWN:UP),new LinearLayout.LayoutParams(0,-2,1));
  View spacer=new View(this);pair.addView(spacer,new LinearLayout.LayoutParams(dp(9),1));
  pair.addView(metricCard("KÂR FAKTÖRÜ",Double.isNaN(stats[2])?"—":two(stats[2]),TXT),new LinearLayout.LayoutParams(0,-2,1));addCard(pair);
  LinearLayout pair2=horizontal();pair2.addView(metricCard("İŞLEM SAYISI",Integer.toString(demo.trades()),TXT),new LinearLayout.LayoutParams(0,-2,1));
  View spacer2=new View(this);pair2.addView(spacer2,new LinearLayout.LayoutParams(dp(9),1));
  pair2.addView(metricCard("MAKS. DÜŞÜŞ","%"+two(stats[3]),stats[3]>10?DOWN:TXT),new LinearLayout.LayoutParams(0,-2,1));addCard(pair2);
  int[] all=demo.tradeCounts(null),longs=demo.tradeCounts("LONG"),shorts=demo.tradeCounts("SHORT");
  sectionHeader("İşlem sonuçları","Kapanan sanal işlemlerin sayısal dağılımı");
  LinearLayout outcomes=horizontal();
  outcomes.addView(metricCard("KÂRLI",Integer.toString(all[1]),UP),new LinearLayout.LayoutParams(0,-2,1));
  View outcomeGap=new View(this);outcomes.addView(outcomeGap,new LinearLayout.LayoutParams(dp(7),1));
  outcomes.addView(metricCard("ZARARLI",Integer.toString(all[2]),DOWN),new LinearLayout.LayoutParams(0,-2,1));
  View flatGap=new View(this);outcomes.addView(flatGap,new LinearLayout.LayoutParams(dp(7),1));
  outcomes.addView(metricCard("BAŞABAŞ",Integer.toString(all[3]),DIM),new LinearLayout.LayoutParams(0,-2,1));addCard(outcomes);
  addCard(metricCard("LONG",longs[0]+" işlem   ·   "+longs[1]+" kârlı   ·   "+longs[2]+" zararlı",TEAL));
  addCard(metricCard("SHORT",shorts[0]+" işlem   ·   "+shorts[1]+" kârlı   ·   "+shorts[2]+" zararlı",ACC));
  sectionHeader("Özsermaye eğrisi","Gerçekleşmiş sanal bakiye");
  final List<Double> curve=demo.curve();View chart=new View(this){
   final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
   @Override protected void onDraw(Canvas canvas){
    super.onDraw(canvas);float left=dp(12),right=getWidth()-dp(12),top=dp(12),bottom=getHeight()-dp(12);
    paint.setColor(LINE);paint.setStrokeWidth(dp(1));canvas.drawLine(left,(top+bottom)/2,right,(top+bottom)/2,paint);
    if(curve.size()<2)return;
    double low=Collections.min(curve),high=Collections.max(curve),span=Math.max(1,high-low);
    Path path=new Path();for(int i=0;i<curve.size();i++){float x=left+(right-left)*i/(curve.size()-1);
     float y=(float)(bottom-(bottom-top)*(curve.get(i)-low)/span);if(i==0)path.moveTo(x,y);else path.lineTo(x,y);}
    paint.setColor(TEAL);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(2.5f));paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);canvas.drawPath(path,paint);paint.setStyle(Paint.Style.FILL);
   }
  };
  chart.setBackground(rounded(SURFACE,18,LINE));addCard(chart);LinearLayout.LayoutParams chp=(LinearLayout.LayoutParams)chart.getLayoutParams();chp.height=dp(155);chart.setLayoutParams(chp);
  sectionHeader("Son işlemler","En yeni kapanışlar");
  if(demo.trades()==0)emptyState("Henüz işlem geçmişi yok","İşlemler kapandığında sonuçları burada görebilirsiniz.");
  for(DemoEngine.ClosedTrade t:demo.history().subList(0,Math.min(20,demo.trades())))addCard(tradeRow(t));
  TextView reset=control("DEMO VERİLERİNİ SIFIRLA",DOWN,SURFACE,()->confirm("Bakiye, açık pozisyonlar ve işlem geçmişi kalıcı olarak silinsin mi?",()->{
   BotService.stop(this,"Demo sıfırlandı.");demo.reset();bot.save();render();
  }));LinearLayout.LayoutParams resetp=matchWrap();resetp.topMargin=dp(8);body.addView(reset,resetp);
 }
 View metricCard(String title,String value,int color){
  LinearLayout c=vertical();c.setPadding(dp(13),dp(13),dp(12),dp(14));c.setBackground(rounded(CARD,16,LINE));
  c.addView(label(title,9,DIM));TextView v=text(value,15,color);v.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));
  LinearLayout.LayoutParams p=matchWrap();p.topMargin=dp(9);c.addView(v,p);return c;
 }
 View tradeRow(DemoEngine.ClosedTrade t){
  LinearLayout c=horizontal();c.setPadding(dp(14),dp(13),dp(14),dp(13));c.setBackground(rounded(CARD,16,LINE));
  LinearLayout left=vertical();left.addView(label(t.symbol,13,TXT));TextView details=text(t.side+"  ·  "+t.reason,10,DIM);
  LinearLayout.LayoutParams dpv=matchWrap();dpv.topMargin=dp(5);left.addView(details,dpv);c.addView(left,new LinearLayout.LayoutParams(0,-2,1));
  LinearLayout right=vertical();right.setGravity(Gravity.END);right.addView(label(money(t.pnl),12,t.pnl<0?DOWN:UP));
  if(t.time>0){TextView date=text(String.format(Locale.US,"%1$td %1$tb · %1$tR",t.time),9,DIM);LinearLayout.LayoutParams dt=matchWrap();dt.topMargin=dp(5);right.addView(date,dt);}
  c.addView(right);return c;
 }
 void emptyState(String title,String message){
  LinearLayout box=vertical();box.setGravity(Gravity.CENTER);box.setPadding(dp(20),dp(24),dp(20),dp(24));box.setBackground(rounded(SURFACE,18,LINE));
  TextView icon=label("—",20,TEAL);icon.setGravity(Gravity.CENTER);box.addView(icon);
  TextView t=label(title,14,TXT);t.setGravity(Gravity.CENTER);LinearLayout.LayoutParams tp=matchWrap();tp.topMargin=dp(9);box.addView(t,tp);
  TextView msg=text(message,11,DIM);msg.setGravity(Gravity.CENTER);LinearLayout.LayoutParams mp=matchWrap();mp.topMargin=dp(6);box.addView(msg,mp);addCard(box);
 }
 static String num(double n){return String.format(Locale.US,Math.abs(n)>=100?"%,.2f":Math.abs(n)>=1?"%.4f":"%.8f",n);}
 static String money(double n){return String.format(Locale.US,"%+,.2f USDT",n);}
 static String two(double n){return Double.isNaN(n)||Double.isInfinite(n)?"—":String.format(Locale.US,"%.2f",n);}
 void detail(Bot.Row r){
  LinearLayout content=vertical();content.setPadding(dp(20),dp(10),dp(20),dp(4));
  String[] keys={"Fiyat","EMA "+bot.fastEma+" / "+bot.slowEma,"EMA 50 / 200","RSI 14","MACD histogram","ATR 14","Hacim / 20 mum","Teyit puanı","4 saat teyidi"};
  String[] values={num(r.price),num(r.e9)+" / "+num(r.e21),num(r.e50)+" / "+num(r.e200),two(r.rsi),num(r.macd),"%"+two(r.atr),two(r.vol)+"x",r.score()+"/6",r.h4Confirmed?"ONAYLI":"BEKLEMEDE"};
  for(int i=0;i<keys.length;i++){LinearLayout row=horizontal();row.setPadding(0,dp(8),0,dp(8));row.addView(text(keys[i],12,DIM),new LinearLayout.LayoutParams(0,-2,1));row.addView(label(values[i],12,i==8?(r.h4Confirmed?UP:ACC):TXT));content.addView(row);if(i<keys.length-1)content.addView(rule(),new LinearLayout.LayoutParams(-1,dp(1)));}
  new AlertDialog.Builder(this).setTitle(r.sym+"  ·  "+r.signal).setView(content)
   .setMessage("Yalnızca kapanmış mumlar kullanılır. Bu ekran sanal işlem analizidir, yatırım tavsiyesi veya kâr garantisi değildir.")
   .setPositiveButton("Kapat",null).show();
 }
 void signalSettings(){
  ScrollView sc=new ScrollView(this);LinearLayout box=vertical();sc.addView(box);box.setPadding(dp(18),dp(10),dp(18),dp(8));
  EditText fast=input("EMA hızlı",Integer.toString(bot.fastEma));box.addView(fast);
  EditText slow=input("EMA yavaş",Integer.toString(bot.slowEma));box.addView(slow);
  EditText score=input("Minimum teyit puanı (0-6)",Integer.toString(bot.minScore));box.addView(score);
  EditText volume=input("Minimum hacim çarpanı",two(bot.minVolume));box.addView(volume);
  EditText longMin=input("LONG RSI alt sınır",two(bot.longRsiMin));box.addView(longMin);
  EditText longMax=input("LONG RSI üst sınır",two(bot.longRsiMax));box.addView(longMax);
  EditText shortMin=input("SHORT RSI alt sınır",two(bot.shortRsiMin));box.addView(shortMin);
  EditText shortMax=input("SHORT RSI üst sınır",two(bot.shortRsiMax));box.addView(shortMax);
  new AlertDialog.Builder(this).setTitle("Sinyal ayarları").setView(sc).setPositiveButton("Uygula",(d,w)->{
   try{
    int f=Integer.parseInt(fast.getText().toString().trim()),s=Integer.parseInt(slow.getText().toString().trim()),n=Integer.parseInt(score.getText().toString().trim());
    double mv=Double.parseDouble(volume.getText().toString().trim()),lm=Double.parseDouble(longMin.getText().toString().trim()),lx=Double.parseDouble(longMax.getText().toString().trim()),sm=Double.parseDouble(shortMin.getText().toString().trim()),sx=Double.parseDouble(shortMax.getText().toString().trim());
    if(f<2||s<=f||n<0||n>6||mv<0||lm<0||lx>100||sm<0||sx>100||lm>lx||sm>sx){Toast.makeText(this,"Geçersiz aralık.",Toast.LENGTH_SHORT).show();return;}
    bot.fastEma=f;bot.slowEma=s;bot.minScore=n;bot.minVolume=mv;bot.longRsiMin=lm;bot.longRsiMax=lx;bot.shortRsiMin=sm;bot.shortRsiMax=sx;
    bot.prefs().edit().putInt("fastEma",f).putInt("slowEma",s).putInt("minScore10",n).putFloat("minVolume10",(float)mv)
    .putFloat("longRsiMin10",(float)lm).putFloat("longRsiMax10",(float)lx).putFloat("shortRsiMin10",(float)sm).putFloat("shortRsiMax10",(float)sx).apply();
    render();Toast.makeText(this,"Ayarlar kaydedildi.",Toast.LENGTH_SHORT).show();
   }catch(Exception e){Toast.makeText(this,"Sayısal değer girin.",Toast.LENGTH_SHORT).show();}
  }).setNegativeButton("Vazgeç",null).show();
 }
 void riskSettings(){
  ScrollView sc=new ScrollView(this);LinearLayout box=vertical();sc.addView(box);box.setPadding(dp(18),dp(10),dp(18),dp(8));
  box.addView(label("İşlem başı teminat (USDT)",12,DIM));
  EditText margin=input("Teminat: 1–1000 USDT",two(demo.marginPerTrade()));box.addView(margin);
  box.addView(label("Kaldıraç (1x–125x)",12,DIM));EditText leverage=input("Kaldıraç",Integer.toString(demo.leverage()));box.addView(leverage);
  TextView explanation=text("Varsayılan: 250 USDT teminat · 10x. Nominal işlem büyüklüğü teminat × kaldıraçtır. Bu ayar yalnızca sanal işlemleri etkiler.",11,DIM);
  LinearLayout.LayoutParams exp=matchWrap();exp.topMargin=dp(10);box.addView(explanation,exp);
  new AlertDialog.Builder(this).setTitle("Sanal işlem riski").setView(sc).setPositiveButton("Kaydet",(d,w)->{
   try{
    double m=Double.parseDouble(margin.getText().toString().trim());int lev=Integer.parseInt(leverage.getText().toString().trim());
    if(Double.isNaN(m)||Double.isInfinite(m)||m<1||m>1000||lev<1||lev>125){
     Toast.makeText(this,"Teminat 1–1000 USDT, kaldıraç 1x–125x aralığında olmalı.",Toast.LENGTH_LONG).show();return;
    }
    demo.setRisk(m,lev);bot.prefs().edit().putFloat("marginPerTrade",(float)m).putInt("leverage",lev).apply();
    bot.save();render();Toast.makeText(this,"Yeni işlemler için risk ayarı kaydedildi.",Toast.LENGTH_SHORT).show();
   }catch(NumberFormatException e){Toast.makeText(this,"Geçerli teminat ve kaldıraç girin.",Toast.LENGTH_SHORT).show();}
  }).setNegativeButton("İptal",null).show();
 }
 void manualOrder(Bot.Row row){
  if(!bot.running){Toast.makeText(this,"Canlı fiyat için önce taramayı başlatın.",Toast.LENGTH_LONG).show();return;}
  Double price=marks.get(row.sym);if(price==null||price<=0){Toast.makeText(this,"Bu paritenin canlı fiyatı henüz alınmadı.",Toast.LENGTH_LONG).show();return;}
  if(demo.position(row.sym)!=null){Toast.makeText(this,"Bu paritede zaten açık pozisyon var.",Toast.LENGTH_SHORT).show();return;}
  String[] directions={"LONG","SHORT"};int selected="SHORT".equals(row.signal)?1:0;
  new AlertDialog.Builder(this).setTitle(row.sym+" · sanal işlem yönü")
   .setSingleChoiceItems(directions,selected,(dialog,which)->{
    String side=directions[which];dialog.dismiss();
    double margin=Math.min(demo.marginPerTrade(),demo.availableBalance());
    double notional=margin*demo.leverage();
    String msg=String.format(Locale.US,"%s için yaklaşık %.2f USDT teminat ve %.2f USDT nominal tutar (%dx). Canlı fiyat: %s. Sanal işlem açılsın mı?",
      side,margin,notional,demo.leverage(),num(price));
    confirm(msg,()->{
     Double live=marks.get(row.sym);
     if(live==null||live<=0){Toast.makeText(this,"Canlı fiyat alınamadı; işlem açılmadı.",Toast.LENGTH_LONG).show();return;}
     if(!demo.open(row.sym,side,live,row.atr,true)){Toast.makeText(this,"İşlem açılamadı. Açık pozisyon sayısını ve kullanılabilir bakiyeyi kontrol edin.",Toast.LENGTH_LONG).show();return;}
     bot.save();bot.alert(row.sym+" manuel "+side+" açıldı · "+String.format(Locale.US,"%.2f USDT nominal",demo.nominal(demo.position(row.sym))));
     Toast.makeText(this,"Sanal "+side+" açıldı.",Toast.LENGTH_SHORT).show();render();
    });
   }).setNegativeButton("İptal",null).show();
 }
 EditText input(String hint,String value){
  EditText e=new EditText(this);e.setHint(hint);e.setText(value);e.setSingleLine(true);
  e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
  e.setTextColor(TXT);e.setHintTextColor(DIM);e.setPadding(dp(12),dp(8),dp(12),dp(8));e.setBackground(rounded(CARD,12,LINE));
  LinearLayout.LayoutParams p=matchWrap();p.topMargin=dp(7);e.setLayoutParams(p);return e;
 }
 void confirm(String message,Runnable yes){
  new AlertDialog.Builder(this).setMessage(message).setPositiveButton("Evet",(d,w)->yes.run()).setNegativeButton("İptal",null).show();
 }
}
