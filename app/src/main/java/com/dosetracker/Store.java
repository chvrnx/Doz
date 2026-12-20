package com.dosetracker;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class Store extends SQLiteOpenHelper {
 Store(Context c){super(c,"records.db",null,2);}
 public void onCreate(SQLiteDatabase d){
  d.execSQL("CREATE TABLE records(id INTEGER PRIMARY KEY, dose INTEGER NOT NULL CHECK(dose BETWEEN 0 AND 20), time INTEGER NOT NULL)");
  d.execSQL("CREATE INDEX records_time ON records(time)");
 }
 public void onUpgrade(SQLiteDatabase d,int a,int b){if(a<2)d.execSQL("CREATE INDEX IF NOT EXISTS records_time ON records(time)");}
 private ContentValues values(int dose,long time){
  if(dose<0||dose>20||time<=0||time>System.currentTimeMillis())throw new IllegalArgumentException("Invalid record");
  ContentValues v=new ContentValues();v.put("dose",dose);v.put("time",time);return v;
 }
 void add(int dose,long time){getWritableDatabase().insertOrThrow("records",null,values(dose,time));}
 void edit(long id,int dose,long time){getWritableDatabase().update("records",values(dose,time),"id=?",new String[]{Long.toString(id)});}
 private long value(String sql,String[] args){try(Cursor c=getReadableDatabase().rawQuery(sql,args)){return c.moveToFirst()?c.getLong(0):0;}}
 long last(){return value("SELECT MAX(time) FROM records",null);}
 long sum(long since){return value("SELECT SUM(dose) FROM records WHERE time >= ? AND time <= ?",new String[]{Long.toString(since),Long.toString(System.currentTimeMillis())});}
 Cursor history(){return getReadableDatabase().rawQuery("SELECT id,dose,time FROM records ORDER BY time DESC,id DESC",null);}
 void remove(long id){getWritableDatabase().delete("records","id=?",new String[]{Long.toString(id)});}
}