package com.ant.calismasaati
import android.app.*
import android.content.*
import android.os.Build
import java.time.*
class Reminder:BroadcastReceiver(){
 override fun onReceive(c:Context,i:Intent){val day=LocalDate.now().dayOfWeek;val s=Store(c);val show=day==DayOfWeek.WEDNESDAY||s.remaining().isNotEmpty();s.close();if(show){val n=c.getSystemService(NotificationManager::class.java);n.createNotificationChannel(NotificationChannel("weekly","Haftalık sayaçlar",NotificationManager.IMPORTANCE_HIGH));val p=PendingIntent.getActivity(c,0,Intent(c,MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE);if(Build.VERSION.SDK_INT<33||c.checkSelfPermission("android.permission.POST_NOTIFICATIONS")==android.content.pm.PackageManager.PERMISSION_GRANTED)n.notify(1,Notification.Builder(c,"weekly").setSmallIcon(R.drawable.clock).setContentTitle("Çalışma Saati").setContentText(if(day==DayOfWeek.FRIDAY)"Sayaçlar Son Gün" else "Çalışma Saatlerini Gir").setContentIntent(p).setAutoCancel(true).build())};schedule(c)}
 companion object{fun schedule(c:Context){val now=ZonedDateTime.now();val next=(0L..7L).mapNotNull{offset->val d=now.toLocalDate().plusDays(offset);val t=when(d.dayOfWeek){DayOfWeek.WEDNESDAY,DayOfWeek.THURSDAY->LocalTime.of(13,0);DayOfWeek.FRIDAY->LocalTime.of(8,30);else->null};t?.let{d.atTime(it).atZone(now.zone)}}.first{it>now};val a=c.getSystemService(AlarmManager::class.java);val p=PendingIntent.getBroadcast(c,0,Intent(c,Reminder::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE);val time=next.toInstant().toEpochMilli();if(Build.VERSION.SDK_INT<31||a.canScheduleExactAlarms())a.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,time,p) else a.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,time,p)}}
}
class Boot:BroadcastReceiver(){override fun onReceive(c:Context,i:Intent){Reminder.schedule(c)}}
