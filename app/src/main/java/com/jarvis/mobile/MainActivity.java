package com.jarvis.mobile;
import android.app.*;import android.os.*;import android.content.*;import android.content.pm.*;import android.graphics.*;import android.view.*;import android.widget.*;import android.speech.RecognizerIntent;import android.speech.tts.TextToSpeech;import java.util.*;
public class MainActivity extends Activity {
 TextToSpeech tts; boolean ready; LinearLayout chat; ScrollView scroll; EditText input; int blue=0xff36cfff;
 public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xff061321);getWindow().setNavigationBarColor(0xff061321);
 LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(20,20,20,20);root.setBackgroundColor(0xff061321);setContentView(root);
 TextView title=new TextView(this);title.setText("J A R V I S / BETA 1.0");title.setTextColor(blue);title.setTextSize(22);title.setGravity(17);root.addView(title);
 View orb=new View(this){Paint p=new Paint(3);protected void onDraw(Canvas c){float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(x,y)*.7f;p.setShader(new RadialGradient(x,y,r,new int[]{0xffa8efff,0xff087ac8,0xff061321},null,Shader.TileMode.CLAMP));c.drawCircle(x,y,r,p);p.setShader(null);p.setColor(blue);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);c.drawCircle(x,y,r,p);c.drawArc(x-r-12,y-r-12,x+r+12,y+r+12,(SystemClock.uptimeMillis()%4000)*.09f,240,false,p);p.setStyle(Paint.Style.FILL);postInvalidateDelayed(40);}};root.addView(orb,new LinearLayout.LayoutParams(-1,220));
 scroll=new ScrollView(this);chat=new LinearLayout(this);chat.setOrientation(1);scroll.addView(chat);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
 input=new EditText(this);input.setHint("Digite um comando");input.setSingleLine(true);root.addView(input);LinearLayout buttons=new LinearLayout(this);root.addView(buttons);
 Button send=new Button(this);send.setText("Enviar");buttons.addView(send,new LinearLayout.LayoutParams(0,-2,1));send.setOnClickListener(v->{String s=input.getText().toString();input.setText("");handle(s);});
 Button mic=new Button(this);mic.setText("Falar");buttons.addView(mic,new LinearLayout.LayoutParams(0,-2,1));mic.setOnClickListener(v->{try{Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"pt-BR");startActivityForResult(i,10);}catch(Exception e){say("Reconhecimento de voz indisponível.");}});
 tts=new TextToSpeech(this,s->{if(s==TextToSpeech.SUCCESS&&tts!=null)ready=tts.setLanguage(new Locale("pt","BR"))>=0;});line("JARVIS","Sistema local pronto. Diga ajuda para ver comandos.");}
 void line(String who,String s){TextView t=new TextView(this);t.setText(who+": "+s);t.setTextColor(who.equals("JARVIS")?blue:0xffeeeeee);t.setTextSize(16);t.setPadding(8,12,8,12);chat.addView(t);scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));}
 void say(String s){line("JARVIS",s);if(ready)tts.speak(s,TextToSpeech.QUEUE_FLUSH,null,"reply");}
 void handle(String raw){if(raw.trim().isEmpty())return;line("Você",raw);String s=raw.toLowerCase(new Locale("pt","BR")).trim();SharedPreferences prefs=getSharedPreferences("memory",0);
 if(s.startsWith("meu nome é ")){String n=raw.trim().substring(11).trim();prefs.edit().putString("name",n).apply();say("Prazer, "+n+". Vou lembrar seu nome.");}
 else if(s.contains("meu nome"))say("Seu nome é "+prefs.getString("name","ainda desconhecido"));
 else if(s.contains("horas"))say(new java.text.SimpleDateFormat("HH:mm",new Locale("pt","BR")).format(new Date()));
 else if(s.startsWith("abrir ")){String name=s.substring(6).trim();for(ResolveInfo a:getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){if(a.loadLabel(getPackageManager()).toString().toLowerCase(new Locale("pt","BR")).contains(name)){Intent i=getPackageManager().getLaunchIntentForPackage(a.activityInfo.packageName);if(i!=null){say("Abrindo "+name);startActivity(i);return;}}}say("Não encontrei esse aplicativo.");}
 else if(s.startsWith("lembrar ")){prefs.edit().putString("note",raw.trim().substring(8)).apply();say("Informação salva.");}
 else if(s.contains("memória"))say(prefs.getString("note","Nenhuma informação salva."));
 else if(s.contains("ajuda"))say("Comandos: abrir aplicativo, que horas são, meu nome é, lembrar informação, memória.");
 else say("Olá, "+prefs.getString("name","comandante")+". Nesta beta uso comandos locais. A inteligência artificial online ainda não está conectada.");}
 protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==10&&c==RESULT_OK&&d!=null){ArrayList<String> a=d.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(a!=null&&!a.isEmpty())handle(a.get(0));}}
 protected void onDestroy(){if(tts!=null)tts.shutdown();super.onDestroy();}
}