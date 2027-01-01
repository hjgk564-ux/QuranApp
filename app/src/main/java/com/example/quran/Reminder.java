package com.example.quran;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

public class Reminder extends BroadcastReceiver {
    static final String ACTION = "com.example.quran.REMIND";

    // hours = 0 يعني التذكير متوقف
    static void schedule(Context c, int hours) {
        AlarmManager alarms = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        PendingIntent p = PendingIntent.getBroadcast(c, 1,
                new Intent(c, Reminder.class).setAction(ACTION),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        alarms.cancel(p);
        if (hours > 0) {
            long every = hours * AlarmManager.INTERVAL_HOUR;
            alarms.setInexactRepeating(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + every, every, p);
        }
    }

    @Override public void onReceive(Context c, Intent intent) {
        SharedPreferences prefs = c.getSharedPreferences("quran", Context.MODE_PRIVATE);
        int hours = prefs.getInt("remind", 0);
        if (!ACTION.equals(intent.getAction())) { // بعد إعادة التشغيل أو التحديث
            schedule(c, hours);
            return;
        }
        if (hours == 0) return;
        NotificationManager manager = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                    new NotificationChannel("dhikr", "تذكير بالأذكار", NotificationManager.IMPORTANCE_DEFAULT));
            b = new Notification.Builder(c, "dhikr");
        } else {
            b = new Notification.Builder(c);
        }
        int i = prefs.getInt("remindIndex", 0) % MainActivity.DHIKR.length;
        prefs.edit().putInt("remindIndex", i + 1).apply();
        manager.notify(1, b.setSmallIcon(R.drawable.notify)
                .setContentTitle(MainActivity.DHIKR[i])
                .setContentIntent(PendingIntent.getActivity(c, 0,
                        new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE))
                .setAutoCancel(true)
                .build());
    }
}
