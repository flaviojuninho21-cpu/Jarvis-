package com.jarvis.mobile;
import android.content.*;import org.json.*;import java.net.*;import java.io.*;import java.util.*;
final class FusionBrain {
 private final Context context; private final ArrayDeque<String> recent=new ArrayDeque<>();
 FusionBrain(Context c){context=c.getApplicationContext();}
 static final Object LOCAL_LOCK=new Object();
 String localAnswer(String question) throws Exception {java.io.File f=new java.io.File(context.getFilesDir(),"brain.task");if(!f.isFile())return null; synchronized(LOCAL_LOCK){String prompt="Você é JARVIS JU. Responda naturalmente em português. Contexto recente: "+recent.toString()+"\nPergunta: "+redact(question);try(com.google.mediapipe.tasks.genai.llminference.LlmInference engine=com.google.mediapipe.tasks.genai.llminference.LlmInference.createFromOptions(context,com.google.mediapipe.tasks.genai.llminference.LlmInference.LlmInferenceOptions.builder().setModelPath(f.getAbsolutePath()).setMaxTokens(512).build())){String a=engine.generateResponse(prompt);recent.add(redact(question));recent.add(redact(a));while(recent.size()>12)recent.removeFirst();return a;}}}
 static String redact(String s){return s.replaceAll("(?i)(senha|password|token|api key)\\s*[:=]\\s*\\S+","$1: [oculto]").replaceAll("(?i)[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}","[email oculto]");}
 synchronized String answer(String question) throws Exception {
 android.content.SharedPreferences p=context.getSharedPreferences("memory",0);
 String endpoint=p.getString("fusion_endpoint","").trim(),model=p.getString("fusion_model","").trim();
 if(p.getBoolean("offline_only",false)||endpoint.isEmpty()||model.isEmpty())return localAnswer(question);
 URL url=new URL(endpoint);if(!url.getProtocol().equals("https")&&!url.getHost().equals("localhost")&&!url.getHost().equals("127.0.0.1"))throw new IOException("Use HTTPS ou servidor local no aparelho.");
 JSONArray messages=new JSONArray().put(new JSONObject().put("role","system").put("content","Você é JARVIS JU, assistente de Flávio. Responda em português brasileiro, de forma breve e natural. Não afirme executar ações que não executou."));
 boolean memory=p.getBoolean("conversation_memory",false);
 if(memory){JSONArray saved=new JSONArray(p.getString("fusion_history","[]"));for(int i=0;i<saved.length();i++)messages.put(saved.getJSONObject(i));}
 else for(String s:recent)messages.put(new JSONObject(s));
 JSONObject user=new JSONObject().put("role","user").put("content",redact(question));messages.put(user);
 HttpURLConnection c=(HttpURLConnection)url.openConnection();try{c.setInstanceFollowRedirects(false);c.setConnectTimeout(10000);c.setReadTimeout(60000);c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");byte[] bytes=new JSONObject().put("model",model).put("messages",messages).put("stream",false).toString().getBytes("UTF-8");try(OutputStream o=c.getOutputStream()){o.write(bytes);}if(c.getResponseCode()!=200)throw new IOException("HTTP "+c.getResponseCode());ByteArrayOutputStream b=new ByteArrayOutputStream();try(InputStream in=c.getInputStream()){byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1){if(b.size()+n>1000000)throw new IOException("Resposta muito grande");b.write(buf,0,n);}}String reply=new JSONObject(b.toString("UTF-8")).getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");JSONObject assistant=new JSONObject().put("role","assistant").put("content",redact(reply));if(memory){messages.put(assistant);JSONArray keep=new JSONArray();for(int i=Math.max(1,messages.length()-12);i<messages.length();i++)keep.put(messages.getJSONObject(i));p.edit().putString("fusion_history",keep.toString()).apply();}else{recent.add(user.toString());recent.add(assistant.toString());while(recent.size()>12)recent.removeFirst();}return reply;}finally{c.disconnect();}
 }
}
