package com.cemil.sanalbot;
import android.app.*;import android.content.*;import android.os.*;
import org.json.*;import java.io.*;import java.net.*;import java.util.*;import java.util.concurrent.*;

/** State and data loop shared by the screen and the service. State is touched on the main thread only. */
final class Bot {
 static final long TRIAL_MS=30L*24*60*60*1000;
 private static Bot one;
 static synchronized Bot of(Context c){if(one==null)one=new Bot(c.getApplicationContext());return one;}
 final Context app;Runnable listener;
 static final class Row{String sym,signal;double price,rsi,e9,e21,e50,macd,adx,atr,vol;
  int score(){if("BEKLE".equals(signal))return 0;int d="LONG".equals(signal)?1:-1,n=0;if((price-e50)*d>0)n++;if(macd*d>0)n++;if(vol>=1)n++;if(adx>=20)n++;return n;}}
 final Handler ui=new Handler(Looper.getMainLooper());final ExecutorService io=Executors.newSingleThreadExecutor();
 final DemoEngine demo=new DemoEngine();final Map<String,Double> marks=new HashMap<>();final Map<String,Row> rows=new LinkedHashMap<>();
 final ArrayList<String> symbols=new ArrayList<>();int cursor,tick,gen,total;boolean running,busy;long trialStart;String note="Hazır. Taramayı başlatın.";
 int fastEma=9,slowEma=21,minScore=2;double longRsiMin=50,longRsiMax=67,shortRsiMin=33,shortRsiMax=50,minVolume=1;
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
  Collections.sort(r,(a,b)->Double.compare(b.optDouble("quoteVolume"),a.optDouble("quoteVolume")));for(JSONObject x:r)symbols.add(x.optString("symbol"));}
 Row analyze(String s)throws Exception{JSONArray k=new JSONArray(get("/fapi/v1/klines?symbol="+s+"&interval=1h&limit=200"));List<Double> h=new ArrayList<>(),l=new ArrayList<>(),c=new ArrayList<>(),v=new ArrayList<>();
  for(int i=0;i<k.length()-1;i++){JSONArray x=k.getJSONArray(i);h.add(x.getDouble(2));l.add(x.getDouble(3));c.add(x.getDouble(4));v.add(x.getDouble(7));}
  if(c.size()<55)return null;Row r=new Row();r.sym=s;r.price=c.get(c.size()-1);r.signal=MarketEngine.signal(c,fastEma,slowEma,longRsiMin,longRsiMax,shortRsiMin,shortRsiMax);r.rsi=MarketEngine.rsi(c,14);r.e9=MarketEngine.ema(c,fastEma);r.e21=MarketEngine.ema(c,slowEma);r.e50=MarketEngine.ema(c,50);r.macd=MarketEngine.macdHist(c);r.adx=MarketEngine.adx(h,l,c,14);r.atr=MarketEngine.atrPct(h,l,c,14);
  double avg=0;for(int i=v.size()-21;i<v.size()-1;i++)avg+=v.get(i)/20;r.vol=avg>0?v.get(v.size()-1)/avg:0;return r;}
 void fetch(boolean scan){if(busy)return;busy=true;final int g=gen;io.execute(()->{
   Map<String,Double> px=new HashMap<>();List<Row> found=new ArrayList<>();String err=null;
   try{JSONArray a=new JSONArray(get("/fapi/v1/ticker/price"));for(int i=0;i<a.length();i++)px.put(a.getJSONObject(i).getString("symbol"),a.getJSONObject(i).getDouble("price"));
    if(scan){if(symbols.isEmpty())loadSymbols();    for(int i=0;i<Math.min(24,symbols.size());i++){try{Row r=analyze(symbols.get(cursor++%symbols.size()));if(r!=null)found.add(r);}catch(Exception ignored){}}}
   }catch(Exception e){err=String.valueOf(e.getMessage());}
   final String error=err;final int count=symbols.size();ui.post(()->{if(g!=gen)return;busy=false;total=count;marks.putAll(px);
    for(String s:new ArrayList<>(marksOfOpen()))if(px.containsKey(s)&&demo.update(s,px.get(s))){DemoEngine.ClosedTrade t=demo.history().get(0);alert(s+" "+t.reason+" • "+String.format(Locale.US,"%+.2f USDT",t.pnl));}
    for(Row r:found){rows.remove(r.sym);rows.put(r.sym,r);if(r.score()<minScore||r.vol<minVolume)continue;if(!demo.recentlyClosed(r.sym,System.currentTimeMillis()))if(demo.open(r.sym,r.signal,r.price))alert(r.sym+" "+r.signal+" açıldı • "+r.price);}
    note=error!=null?"Veri hatası: "+error:"Canlı • "+rows.size()+"/"+total+" sözleşme analiz edildi • "+String.format(Locale.US,"%tT",System.currentTimeMillis());save();changed();});});}
 List<String> marksOfOpen(){List<String> l=new ArrayList<>();for(DemoEngine.Position p:demo.positions())l.add(p.symbol);return l;}

 SharedPreferences prefs(){return app.getSharedPreferences("cinar06_demo",Context.MODE_PRIVATE);}
 void restore(){SharedPreferences p=app.getSharedPreferences("cinar06_demo",Context.MODE_PRIVATE);trialStart=p.getLong("trialStart",0);if(trialStart==0){trialStart=System.currentTimeMillis();p.edit().putLong("trialStart",trialStart).apply();}
  fastEma=p.getInt("fastEma",9);slowEma=p.getInt("slowEma",21);minScore=p.getInt("minScore",2);minVolume=p.getFloat("minVolume",1f);
  longRsiMin=p.getFloat("longRsiMin",50f);longRsiMax=p.getFloat("longRsiMax",67f);shortRsiMin=p.getFloat("shortRsiMin",33f);shortRsiMax=p.getFloat("shortRsiMax",50f);
  try{demo.restoreBalance(p.contains("balance2")?Double.parseDouble(p.getString("balance2","1000")):p.getFloat("balance",1000));
   JSONArray a=new JSONArray(p.getString("history","[]"));for(int i=0;i<a.length();i++){JSONObject x=a.getJSONObject(i);demo.restoreTrade(new DemoEngine.ClosedTrade(x.getString("symbol"),x.getString("side"),x.getDouble("entry"),x.getDouble("exit"),x.getDouble("pnl"),x.getString("reason"),x.optLong("time")));}
   JSONArray o=new JSONArray(p.getString("positions","[]"));for(int i=0;i<o.length();i++){JSONObject x=o.getJSONObject(i);demo.restorePosition(new DemoEngine.Position(x.getString("symbol"),x.getString("side"),x.getDouble("entry"),x.getDouble("qty"),x.getDouble("margin"),x.optDouble("peakMove")));}
  }catch(Exception e){note="Kayıtlı veri okunamadı.";}}
 void save(){try{JSONArray a=new JSONArray(),o=new JSONArray();for(DemoEngine.ClosedTrade t:demo.history())a.put(new JSONObject().put("symbol",t.symbol).put("side",t.side).put("entry",t.entry).put("exit",t.exit).put("pnl",t.pnl).put("reason",t.reason).put("time",t.time));
   for(DemoEngine.Position q:demo.positions())o.put(new JSONObject().put("symbol",q.symbol).put("side",q.side).put("entry",q.entry).put("qty",q.qty).put("margin",q.margin).put("peakMove",q.peakMove));
   app.getSharedPreferences("cinar06_demo",Context.MODE_PRIVATE).edit().putString("balance2",Double.toString(demo.balance())).putString("history",a.toString()).putString("positions",o.toString()).apply();}catch(JSONException e){note="Kayıt hatası.";}}
}
