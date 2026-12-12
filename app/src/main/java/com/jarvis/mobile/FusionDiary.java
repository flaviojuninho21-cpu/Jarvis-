package com.jarvis.mobile;
import android.content.*;import android.database.Cursor;import android.database.sqlite.*;import java.util.*;
final class FusionDiary extends SQLiteOpenHelper {
 FusionDiary(Context c){super(c,"fusion_diary.db",null,1);}
 public void onCreate(SQLiteDatabase db){db.execSQL("CREATE TABLE diary(id INTEGER PRIMARY KEY, ts INTEGER, question TEXT, answer TEXT)");}
 public void onUpgrade(SQLiteDatabase db,int a,int b){}
 void save(String q,String a){ContentValues v=new ContentValues();v.put("ts",System.currentTimeMillis());v.put("question",FusionBrain.redact(q));v.put("answer",FusionBrain.redact(a));SQLiteDatabase db=getWritableDatabase();db.insert("diary",null,v);db.execSQL("DELETE FROM diary WHERE id NOT IN (SELECT id FROM diary ORDER BY id DESC LIMIT 500)");}
 String recall(String q){Set<String> words=new HashSet<>(Arrays.asList(q.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+")));StringBuilder out=new StringBuilder();try(Cursor c=getReadableDatabase().rawQuery("SELECT question,answer FROM diary ORDER BY id DESC LIMIT 100",null)){int n=0;while(c.moveToNext()&&n<5){String line=c.getString(0)+" — "+c.getString(1);String lower=line.toLowerCase(Locale.ROOT);boolean hit=false;for(String w:words)if(w.length()>3&&lower.contains(w)){hit=true;break;}if(hit){out.append(line.substring(0,Math.min(600,line.length()))).append("\n");n++;}}}return out.toString();}
 void clearAll(){getWritableDatabase().delete("diary",null,null);}
}
