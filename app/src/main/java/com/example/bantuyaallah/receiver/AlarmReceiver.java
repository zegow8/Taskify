package com.example.bantuyaallah.receiver;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.example.bantuyaallah.R;
import com.example.bantuyaallah.activity.MainActivity;

public class AlarmReceiver extends BroadcastReceiver {
    private static final String CHANNEL_ID = "taskify_deadline_channel";
    private static final String CHANNEL_NAME = "Pengingat PR Taskify";

    @Override
    public void onReceive(Context context, Intent intent) {
        String judulMateri = intent.getStringExtra("JUDUL_MATERI");
        String namaPelajaran = intent.getStringExtra("NAMA_PELAJARAN");
        int materiId = intent.getIntExtra("MATERI_ID", 0);

        if (judulMateri == null) judulMateri = "Tugas Sekolah";
        if (namaPelajaran == null) namaPelajaran = "Pelajaran";

        NotificationManager notificationManager = (NotificationManager) 
                context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Create notification channel for API 26+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Saluran untuk pengingat PR di Taskify");
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }

        // PendingIntent to open MainActivity when clicked
        Intent clickIntent = new Intent(context, MainActivity.class);
        clickIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                materiId,
                clickIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Build notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm) // Bawaan android
                .setContentTitle("Ada PR yang musti dikerjain nih! 📝")
                .setContentText("PR " + namaPelajaran + ": \"" + judulMateri + "\" deadlinenya besok, buruan cek! 💪")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        if (notificationManager != null) {
            notificationManager.notify(materiId, builder.build());
        }
    }
}
