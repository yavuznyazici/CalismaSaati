package com.ant.calismasaati
import android.content.Context
import android.database.sqlite.SQLiteOpenHelper
import android.database.sqlite.SQLiteDatabase
import java.time.LocalDate
import java.time.DayOfWeek
import java.time.temporal.TemporalAdjusters

data class Reading(val date: LocalDate,val value: Double,val kind: String)
class Store(c: Context): SQLiteOpenHelper(c,"meters.db",null,1) {
 override fun onConfigure(db: SQLiteDatabase){db.setForeignKeyConstraintsEnabled(true)}
 override fun onCreate(db: SQLiteDatabase){
  db.execSQL("CREATE TABLE equipment(id TEXT PRIMARY KEY)")
  db.execSQL("CREATE TABLE reading(id TEXT REFERENCES equipment(id) ON DELETE CASCADE, day TEXT, value REAL NOT NULL, kind TEXT NOT NULL, PRIMARY KEY(id,day))")
  seed.forEach{(id,v)->db.execSQL("INSERT INTO equipment VALUES(?)",arrayOf(id));db.execSQL("INSERT INTO reading VALUES(?,?,?,?)",arrayOf(id,"2026-12-08",v,"seed"))}
 }
 override fun onUpgrade(db: SQLiteDatabase,oldVersion:Int,newVersion:Int) = Unit
 fun ids():List<String> = readableDatabase.rawQuery("SELECT id FROM equipment ORDER BY id",null).use{c->buildList{while(c.moveToNext())add(c.getString(0))}}
 fun readings(id:String):List<Reading> = readableDatabase.rawQuery("SELECT day,value,kind FROM reading WHERE id=? ORDER BY day",arrayOf(id)).use{c->buildList{while(c.moveToNext())add(Reading(LocalDate.parse(c.getString(0)),c.getDouble(1),c.getString(2)))}}
 fun add(id:String){writableDatabase.execSQL("INSERT INTO equipment VALUES(?)",arrayOf(id))}
 fun delete(id:String){writableDatabase.delete("equipment","id=?",arrayOf(id))}
 fun remove(id:String,d:LocalDate){writableDatabase.delete("reading","id=? AND day=?",arrayOf(id,d.toString()))}
 fun save(id:String,r:Reading,old:LocalDate?=null){
  val rows=readings(id).filter{it.date!=old}; require(rows.none{it.date==r.date}){"Aynı gün veri girişi mevcut"}; require(r.value.isFinite() && r.value>=0){"Geçersiz değer"}; require(r.date<=LocalDate.now()){"Gelecek tarih girilemez"}
  val all=(rows+r).sortedBy{it.date}; all.zipWithNext().forEach{(a,b)-> if(b.kind!="reset") {require(b.value>=a.value){"bir önceki sayaç değerinden düşük"};require(b.value-a.value<=java.time.temporal.ChronoUnit.DAYS.between(a.date,b.date)*20.0+1e-8){"aşırı kullanım kontrol et"}}}
  val db=writableDatabase;db.beginTransaction();try{if(old!=null)remove(id,old);db.execSQL("INSERT INTO reading VALUES(?,?,?,?)",arrayOf(id,r.date.toString(),r.value,r.kind));db.setTransactionSuccessful()}finally{db.endTransaction()}
 }
 fun remaining(today:LocalDate=LocalDate.now()):List<String>{val start=today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));return ids().filter{id->readings(id).none{it.date>=start && it.date<=today}}}
}
