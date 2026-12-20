package com.dosetracker;
import android.content.*; import android.database.sqlite.*; import android.database.Cursor;
public class Store extends SQLiteOpenHelper {
 Store(Context c){super(c,"records.db",null,1);} public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE records(id INTEGER PRIMARY KEY, dose INTEGER NOT NULL, time INTEGER NOT NULL)");} public void onUpgrade(SQLiteDatabase d,int a,int b){}
 void add(int dose,long time){ContentValues v=new ContentValues();v.put("dose",dose);v.put("time",time);getWritableDatabase().insertOrThrow("records",null,v);}
 long value(String sql){try(Cursor c=getReadableDatabase().rawQuery(sql,null)){return c.moveToFirst()?c.getLong(0):0;}}
 long last(){return value("SELECT MAX(time) FROM records");} long sum(long since){return value("SELECT SUM(dose) FROM records WHERE time >= "+since);}
 Cursor history(){return getReadableDatabase().rawQuery("SELECT id,dose,time FROM records ORDER BY time DESC,id DESC",null);}
 void remove(long id){getWritableDatabase().delete("records","id=?",new String[]{Long.toString(id)});}
}