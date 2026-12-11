package com.jarvis.mobile;
import android.service.notification.*;import android.app.Notification;import android.speech.tts.TextToSpeech;import java.util.Locale;
public class NotificationReader extends NotificationListenerService {
 private TextToSpeech voice; private boolean ready;
 public void onCreate(){super.onCreate();voice=new TextToSpeech(this,status->{if(status==TextToSpeech.SUCCESS&&voice!=null){ready=voice.setLanguage(new Locale("pt","BR"))>=0;voice.setPitch(.72f);voice.setSpeechRate(.9f);}});}
 public void onNotificationPosted(StatusBarNotification n){if(!ready||!getSharedPreferences("memory",0).getBoolean("read_notifications",false)||n.isOngoing())return;String pkg=n.getPackageName();if(!pkg.equals("com.whatsapp")&&!pkg.equals("com.google.android.gm")&&!pkg.equals("com.whatsapp.w4b"))return;Notification a=n.getNotification();if((a.flags&Notification.FLAG_GROUP_SUMMARY)!=0)return;android.app.KeyguardManager k=(android.app.KeyguardManager)getSystemService(KEYGUARD_SERVICE);if(k.isDeviceLocked())return;CharSequence title=a.extras.getCharSequence(Notification.EXTRA_TITLE),body=a.extras.getCharSequence(Notification.EXTRA_TEXT);if(body!=null)voice.speak("Comandante, nova notificação. "+(title==null?"":title)+". "+body,TextToSpeech.QUEUE_ADD,null,n.getKey());}
 public void onDestroy(){if(voice!=null)voice.shutdown();super.onDestroy();}
}