package com.cemil.sanalbot;
import android.app.*;import android.content.*;import android.os.*;
import org.json.*;import java.io.*;import java.net.*;import java.util.*;import java.util.concurrent.*;

/** State and data loop shared by the screen and the service. State is touched on the main thread only. */
final class Bot {
 static final long TRIAL_MS=30L*24*60*60*1000;
 private static Bot one;
 static synchronized Bot of(Context c){if(one==null)one=new Bot(c.getApplicationContext());return one;}
 final Context app;Runnable listener;
 static final class Row{String sym,signal;double price,rsi,e9,e21,e50,e200,macd,atr,vol;int score;long closeTime,analyzedAt;boolean h4Confirmed,executionConfirmed;
  int score(){return score;}}
 final Handler ui=new Handler(Looper.getMainLooper());final ExecutorService io=Executors.newSingleThreadExecutor();
 final DemoEngine demo=new DemoEngine();final Map<String,Double> marks=new HashMap<>();final Map<String,Row> rows=new LinkedHashMap<>();
 final ArrayList<Row> topFive=new ArrayList<>();final ArrayList<String> symbols=new ArrayList<>();int cursor,tick,gen,total;boolean running,busy;long trialStart,topFiveUpdatedAt,symbolsLoadedAt;String note="Hazır. Taramayı başlatın.";
 int fastEma=9,slowEma=21,minScore=6;double longRsiMin=54,longRsiMax=64,shortRsiMin=36,shortRsiMax=46,minVolume=1.5;
 final Runnable poll=new Runnable(){public void run(){if(!running)return;if(expired()){BotService.stop(app,"30 günlük deneme süresi doldu.");return;}fetch(tick++%4==0);ui.postDelayed(this,15000);}};
 private Bot(Context c){app=c;restore();}
 boolean expired(){return System.currentTimeMillis()-trialStart>=TRIAL_MS;}
 void begin(){if(running)return;running=true;tick=0;note="Veriler yükleniyor…";ui.post(poll);changed();}
 void end(String why){running=false;busy=false;gen++;ui.removeCallbacks(poll);note=why;changed();}
 void changed(){if(listener!=null)listener.run();}
 void alert(String msg){NotificationManager m=(NotificationManager)app.getSystemService(Context.NOTIFICATION_SERVICE);m.notify((int)(System.currentTimeMillis()%100000)+10,BotService.note(app,"trade",msg));}
 String get(String path)throws Exception{HttpURLConnection c=(HttpURLConnection)new URL("https://fapi.binance.com"+path).openConnection();c.setConnectTimeout(9000);c.setReadTimeout(9000);
  try{if(c.getResponseCode()!=200)throw new IOException("Binance HTTP "+c.getResponseCode());try(InputStream in=c.getInputStream()){ByteArrayOutputStream o=new ByteArrayOutputStream();byte[] b=new byte[8192];int n;while((n=in.read(b))>0)o.write(b,0,n);return o.toString("UTF-8");}}finally{c.disconnect();}}
 void loadSymbols()throws Exception{JSONArray c=new JSONObject(get("/fapi/v1/exchangeInfo")).getJSONArray("symbols");Set<String> ok=new HashSet<>();for(int i=0;i<c.length();i++){JSONObject x=c.getJSONObject(i);if("TRADING".equals(x.optString("status"))&&"PERPETUAL".equals(x.optString("contractType"))&&"USDT".equals(x.optString("quoteAsset")))ok.add(x.optString("symbol"));}
  JSONArray t=new JSONArray(get("/fapi/v1/ticker/24hr"));List<JSONObject> r=new ArrayList<>();for(int i=0;i<t.length();i++)if(ok.contains(t.getJSONObject(i).optString("symbol")))r.add(t.getJSONObject(i));
  Collections.sort(r,(a,b)->Double.compare(b.optDouble("quoteVolume"),a.optDouble("quoteVolume")));symbols.clear();for(JSONObject x:r)symbols.add(x.optString("symbol"));cursor=0;symbolsLoadedAt=System.currentTimeMillis();}
 Row analyze(String s)throws Exception{JSONArray k=new JSONArray(get("/fapi/v1/klines?symbol="+s+"&interval=1h&limit=201"));List<Double> h=new ArrayList<>(),l=new ArrayList<>(),c=new ArrayList<>(),v=new ArrayList<>();List<Double> h4=new ArrayList<>();long closeTime=0;
  for(int i=0;i<k.length()-1;i++){JSONArray x=k.getJSONArray(i);h.add(x.getDouble(2));l.add(x.getDouble(3));c.add(x.getDouble(4));v.add(x.getDouble(7));closeTime=x.getLong(6);}
  if(c.size()<200)return null;
  JSONArray h4k=new JSONArray(get("/fapi/v1/klines?symbol="+s+"&interval=4h&limit=201"));
  for(int i=0;i<h4k.length()-1;i++)h4.add(h4k.getJSONArray(i).getDouble(4));
  if(h4.size()<200)return null;
  Row r=new Row();r.sym=s;r.price=c.get(c.size()-1);r.signal=MarketEngine.signal(c,fastEma,slowEma,longRsiMin,longRsiMax,shortRsiMin,shortRsiMax);r.rsi=MarketEngine.rsi(c,14);r.e9=MarketEngine.ema(c,fastEma);r.e21=MarketEngine.ema(c,slowEma);r.e50=MarketEngine.ema(c,50);r.e200=MarketEngine.ema(c,200);r.macd=MarketEngine.macdHist(c);r.atr=MarketEngine.atrPct(h,l,c,14);r.closeTime=closeTime;r.analyzedAt=System.currentTimeMillis();
  r.h4Confirmed=MarketEngine.higherTimeframeConfirmed(h4,r.signal);
  double avg=0;for(int i=v.size()-21;i<v.size()-1;i++)avg+=v.get(i)/20;r.vol=avg>0?v.get(v.size()-1)/avg:0;
  r.executionConfirmed=MarketEngine.executionConfirmed(c,r.signal,r.vol,r.atr);
  r.score=MarketEngine.score(c,r.vol,r.atr,r.signal,fastEma,slowEma);return r;}
 void fetch(boolean scan){if(busy)return;busy=true;final int g=gen;io.execute(()->{
   Map<String,Double> px=new HashMap<>();List<Row> found=new ArrayList<>();String err=null;int failures=0;boolean cycleComplete=false;
   try{JSONArray a=new JSONArray(get("/fapi/v1/ticker/price"));for(int i=0;i<a.length();i++)px.put(a.getJSONObject(i).getString("symbol"),a.getJSONObject(i).getDouble("price"));
    if(scan){if(symbols.isEmpty()||System.currentTimeMillis()-symbolsLoadedAt>=6L*60*60*1000)loadSymbols();int size=symbols.size();if(size>0){int batch=Math.max(1,(size+29)/30),within=cursor%size,count=Math.min(batch,size-within);for(int i=0;i<count;i++){try{Row r=analyze(symbols.get(cursor++%size));if(r!=null)found.add(r);}catch(Exception e){failures++;}}cycleComplete=cursor>0&&cursor%size==0;}}
   }catch(Exception e){err=String.valueOf(e.getMessage());}
   final String error=err;final int failed=failures;final boolean completed=cycleComplete;final int count=symbols.size();ui.post(()->{if(g!=gen)return;busy=false;total=count;marks.putAll(px);
    for(String s:new ArrayList<>(marksOfOpen()))if(px.containsKey(s)){Bot.Row row=rows.get(s);double atr=row==null?Double.NaN:row.atr;if(demo.update(s,px.get(s),atr)){DemoEngine.ClosedTrade t=demo.history().get(0);alert(s+" "+t.reason+" • "+String.format(Locale.US,"%+.2f USDT",t.pnl));}}
    for(Row r:found){rows.remove(r.sym);rows.put(r.sym,r);double mark=marks.containsKey(r.sym)?marks.get(r.sym):r.price;
     if(demo.update(r.sym,mark,r.atr)){DemoEngine.ClosedTrade t=demo.history().get(0);alert(r.sym+" "+t.reason+" • "+String.format(Locale.US,"%+.2f USDT",t.pnl));}
     if(demo.evaluateSignal(r.sym,r.signal,r.score,r.closeTime,mark)){DemoEngine.ClosedTrade t=demo.history().get(0);alert(r.sym+" ters sinyal ile kapandı • "+String.format(Locale.US,"%+.2f USDT",t.pnl));}
     else if(r.h4Confirmed&&r.executionConfirmed&&r.score()>=minScore&&r.vol>=minVolume&&!demo.recentlyClosed(r.sym,System.currentTimeMillis()))if(demo.open(r.sym,r.signal,mark,r.atr))alert(r.sym+" "+r.signal+" açıldı • "+mark);}
    if(completed)refreshTopFive();
    note=error!=null?"Veri hatası: "+error:"Canlı • "+rows.size()+"/"+total+" sözleşme analiz edildi"+(failed>0?" • "+failed+" sembol analiz edilemedi":"")+(completed?" • İlk 5 güncellendi":"")+" • "+String.format(Locale.US,"%tT",System.currentTimeMillis());save();changed();});});}
 void refreshTopFive(){List<Row> ranked=new ArrayList<>();long now=System.currentTimeMillis();for(Row r:rows.values())if(r.h4Confirmed&&!"BEKLE".equals(r.signal)&&r.score()>=minScore&&r.vol>=minVolume&&now-r.analyzedAt<=40L*60*1000)ranked.add(r);
  Collections.sort(ranked,(a,b)->{int c=Integer.compare(b.score(),a.score());if(c!=0)return c;c=Double.compare(b.vol,a.vol);if(c!=0)return c;c=Double.compare(a.atr,b.atr);return c!=0?c:a.sym.compareTo(b.sym);});
  topFive.clear();for(int i=0;i<Math.min(5,ranked.size());i++)topFive.add(ranked.get(i));topFiveUpdatedAt=now;}
 List<String> marksOfOpen(){List<String> l=new ArrayList<>();for(DemoEngine.Position p:demo.positions())l.add(p.symbol);return l;}

 SharedPreferences prefs(){return app.getSharedPreferences("cinar06_demo",Context.MODE_PRIVATE);}
 void restore(){SharedPreferences p=app.getSharedPreferences("cinar06_demo",Context.MODE_PRIVATE);trialStart=p.getLong("trialStart",0);if(trialStart==0){trialStart=System.currentTimeMillis();p.edit().putLong("trialStart",trialStart).apply();}
  fastEma=p.getInt("fastEma",9);slowEma=p.getInt("slowEma",21);minScore=p.getInt("minScore10",6);minVolume=p.getFloat("minVolume10",1.5f);
  longRsiMin=p.getFloat("longRsiMin10",54f);longRsiMax=p.getFloat("longRsiMax10",64f);shortRsiMin=p.getFloat("shortRsiMin10",36f);shortRsiMax=p.getFloat("shortRsiMax10",46f);
   demo.setRisk(p.getFloat("marginPerTrade",250f),p.getInt("leverage",10));
  try{demo.restoreBalance(p.contains("balance2")?Double.parseDouble(p.getString("balance2","1000")):p.getFloat("balance",1000));
   JSONArray a=new JSONArray(p.getString("history","[]"));for(int i=0;i<a.length();i++){JSONObject x=a.getJSONObject(i);demo.restoreTrade(new DemoEngine.ClosedTrade(x.getString("symbol"),x.getString("side"),x.getDouble("entry"),x.getDouble("exit"),x.getDouble("pnl"),x.getString("reason"),x.optLong("time")));}
   JSONArray o=new JSONArray(p.getString("positions","[]"));for(int i=0;i<o.length();i++){JSONObject x=o.getJSONObject(i);demo.restorePosition(new DemoEngine.Position(x.getString("symbol"),x.getString("side"),x.getDouble("entry"),x.getDouble("qty"),x.getDouble("margin"),x.optDouble("peakMove"),x.optDouble("atrPct",1.0),x.optInt("oppositeSignalBars",0),x.optLong("lastSignalBarTime",0),x.optLong("openedAt",0),x.optBoolean("manual",false)));}
  }catch(Exception e){note="Kayıtlı veri okunamadı.";}}
 void save(){try{JSONArray a=new JSONArray(),o=new JSONArray();for(DemoEngine.ClosedTrade t:demo.history())a.put(new JSONObject().put("symbol",t.symbol).put("side",t.side).put("entry",t.entry).put("exit",t.exit).put("pnl",t.pnl).put("reason",t.reason).put("time",t.time));
   for(DemoEngine.Position q:demo.positions())o.put(new JSONObject().put("symbol",q.symbol).put("side",q.side).put("entry",q.entry).put("qty",q.qty).put("margin",q.margin).put("peakMove",q.peakMove).put("atrPct",q.atrPct).put("oppositeSignalBars",q.oppositeSignalBars).put("lastSignalBarTime",q.lastSignalBarTime).put("openedAt",q.openedAt).put("manual",q.manual));
   app.getSharedPreferences("cinar06_demo",Context.MODE_PRIVATE).edit().putString("balance2",Double.toString(demo.balance())).putString("history",a.toString()).putString("positions",o.toString()).apply();}catch(JSONException e){note="Kayıt hatası.";}}
}
