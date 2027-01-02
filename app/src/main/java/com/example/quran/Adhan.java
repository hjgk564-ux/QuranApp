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
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Build;
import java.util.Calendar;
import java.util.TimeZone;

/** ينبه بالأذان عند كل صلاة، ويحسب المواقيت على الجهاز بدون إنترنت */
public class Adhan extends BroadcastReceiver {
    static final String ACTION = "com.example.quran.ADHAN";
    private static final int[] PRAYERS = { 0, 2, 3, 4, 5 }; // بدون الشروق
    private static final String[] NAMES = { "الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء" };

    static void schedule(Context c) {
        AlarmManager alarms = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        PendingIntent old = pending(c, new Intent(c, Adhan.class).setAction(ACTION));
        alarms.cancel(old);
        SharedPreferences prefs = c.getSharedPreferences("quran", Context.MODE_PRIVATE);
        if (!prefs.getBoolean("adhan", false)) return;
        int city = Math.max(0, Math.min(MainActivity.COORDS.length - 1, prefs.getInt("city", 0)));
        long now = System.currentTimeMillis();
        for (int day = 0; day < 2; day++) {
            Calendar d = Calendar.getInstance();
            d.add(Calendar.DAY_OF_MONTH, day);
            d.set(Calendar.HOUR_OF_DAY, 12);
            double zone = TimeZone.getDefault().getOffset(d.getTimeInMillis()) / 3600000.0;
            double[] t = PrayerCalc.times(d.get(Calendar.YEAR), d.get(Calendar.MONTH) + 1,
                    d.get(Calendar.DAY_OF_MONTH), MainActivity.COORDS[city][0], MainActivity.COORDS[city][1], zone);
            for (int i : PRAYERS) {
                int minutes = (int) Math.round(t[i] * 60);
                Calendar at = (Calendar) d.clone();
                at.set(Calendar.HOUR_OF_DAY, minutes / 60);
                at.set(Calendar.MINUTE, minutes % 60);
                at.set(Calendar.SECOND, 0);
                at.set(Calendar.MILLISECOND, 0);
                long when = at.getTimeInMillis();
                if (when <= now + 30000) continue;
                PendingIntent p = pending(c, new Intent(c, Adhan.class).setAction(ACTION)
                        .putExtra("prayer", i).putExtra("at", when));
                if (Build.VERSION.SDK_INT >= 31 && !alarms.canScheduleExactAlarms())
                    alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, p);
                else
                    alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, p);
                return;
            }
        }
    }

    private static PendingIntent pending(Context c, Intent i) {
        return PendingIntent.getBroadcast(c, 2, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    @Override public void onReceive(Context c, Intent intent) {
        if (ACTION.equals(intent.getAction())
                && System.currentTimeMillis() - intent.getLongExtra("at", 0) < 10 * 60000L)
            show(c, intent.getIntExtra("prayer", 0));
        schedule(c); // الصلاة التالية، وأيضاً بعد إعادة التشغيل أو تغيير الوقت
    }

    private void show(Context c, int prayer) {
        NotificationManager manager = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        Uri sound = Uri.parse("android.resource://" + c.getPackageName() + "/raw/adhan");
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel =
                    new NotificationChannel("adhan", "الأذان", NotificationManager.IMPORTANCE_HIGH);
            channel.setSound(sound, new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION).build());
            manager.createNotificationChannel(channel);
            b = new Notification.Builder(c, "adhan");
        } else {
            b = new Notification.Builder(c).setSound(sound);
        }
        manager.notify(2, b.setSmallIcon(R.drawable.notify)
                .setContentTitle("حان الآن وقت صلاة " + NAMES[prayer])
                .setContentIntent(PendingIntent.getActivity(c, 0,
                        new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE))
                .setAutoCancel(true)
                .build());
    }
}
