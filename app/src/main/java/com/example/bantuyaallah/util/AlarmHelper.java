package com.example.bantuyaallah.util;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import com.example.bantuyaallah.model.Materi;
import com.example.bantuyaallah.receiver.AlarmReceiver;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AlarmHelper {

    public static void setAlarm(Context context, Materi materi) {
        if (materi.getDeadline() == null || materi.getDeadline().isEmpty()) return;

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        try {
            Date deadlineDate = sdf.parse(materi.getDeadline());
            if (deadlineDate == null) return;

            Calendar calendar = Calendar.getInstance();
            calendar.setTime(deadlineDate);
            // Set alarm time to 08:00 AM on the day before the deadline
            calendar.add(Calendar.DAY_OF_YEAR, -1);
            calendar.set(Calendar.HOUR_OF_DAY, 8);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);

            long alarmTimeMillis = calendar.getTimeInMillis();
            long currentTimeMillis = System.currentTimeMillis();

            // Only set alarm if it is in the future
            if (alarmTimeMillis > currentTimeMillis) {
                AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
                Intent intent = new Intent(context, AlarmReceiver.class);
                intent.putExtra("MATERI_ID", materi.getId());
                intent.putExtra("JUDUL_MATERI", materi.getJudulMateri());
                intent.putExtra("NAMA_PELAJARAN", materi.getNamaPelajaran());

                PendingIntent pendingIntent = PendingIntent.getBroadcast(
                        context,
                        materi.getId(),
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                );

                if (alarmManager != null) {
                    // Use setAndAllowWhileIdle for battery-saving doze mode bypass
                    alarmManager.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            alarmTimeMillis,
                            pendingIntent
                    );
                }
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    public static void cancelAlarm(Context context, int materiId) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                materiId,
                intent,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE
        );

        if (alarmManager != null && pendingIntent != null) {
            alarmManager.cancel(pendingIntent);
            pendingIntent.cancel();
        }
    }
}
