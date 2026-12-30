package com.cemil.sanalbot;
import android.app.*;import android.content.*;import android.content.pm.ServiceInfo;import android.os.*;

/** Foreground service that keeps the paper-trading loop alive. */
public class BotService extends Service {
 private PowerManager.WakeLock lock;
 static void start(Context c){Bot.of(c).prefs().edit().putBoolean("run",true).apply();Intent i=new Intent(c,BotService.class);if(Build.VERSION.SDK_INT>=26)c.startForegroundService(i);else c.startService(i);}
 static void stop(Context c,String why){Bot b=Bot.of(c);b.prefs().edit().putBoolean("run",false).apply();b.end(why);c.stopService(new Intent(c,BotService.class));}
 static Notification note(Context c,String channel,String msg){Notification.Builder b;
  if(Build.VERSION.SDK_INT>=26){((NotificationManager)c.getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(new NotificationChannel(channel,channel.equals("trade")?"İşlemler":"Arka plan taraması",channel.equals("trade")?NotificationManager.IMPORTANCE_DEFAULT:NotificationManager.IMPORTANCE_LOW));b=new Notification.Builder(c,channel);}else b=new Notification.Builder(c);
  b.setSmallIcon(android.R.drawable.stat_notify_sync).setContentTitle("ÇINAR-06 (sanal)").setContentText(msg).setContentIntent(PendingIntent.getActivity(c,0,new Intent(c,MainActivity.class),PendingIntent.FLAG_IMMUTABLE));
  if(channel.equals("run"))b.setOngoing(true).addAction(new Notification.Action.Builder(null,"Durdur",PendingIntent.getService(c,1,new Intent(c,BotService.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE)).build());
  return b.build();}
 @Override public int onStartCommand(Intent i,int flags,int id){
  Notification n=note(this,"run","Arka planda tarama açık");
  if(Build.VERSION.SDK_INT>=34)startForeground(1,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);else startForeground(1,n);
  Bot b=Bot.of(this);
  if((i!=null&&"stop".equals(i.getAction()))||!b.prefs().getBoolean("run",false)){stop(this,"Duraklatıldı.");return START_NOT_STICKY;}
  if(lock==null){lock=((PowerManager)getSystemService(POWER_SERVICE)).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"cinar:scan");lock.acquire();}
  b.begin();return START_STICKY;}
 @Override public void onDestroy(){if(lock!=null&&lock.isHeld())lock.release();super.onDestroy();}
 @Override public IBinder onBind(Intent i){return null;}
}
