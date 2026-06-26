package com.darooyad.service

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.darooyad.R
import com.darooyad.receiver.AlarmReceiver
import java.util.Calendar

object NotificationHelper {

    const val CHANNEL_ID = "darooyad_medicine_reminder"
    const val CHANNEL_NAME = "یادآوری دارو"
    const val CHANNEL_DESC = "یادآوری زمان مصرف داروهای شما"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESC
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500, 200, 500)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    /**
     * Shows a notification for a medicine dose reminder.
     */
    fun showDoseNotification(
        context: Context,
        notificationId: Int,
        medicineName: String,
        dosage: String,
        scheduledTime: String,
        doseLogId: Long
    ) {
        createNotificationChannel(context)

        // "Taken" action
        val takenIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = "ACTION_TAKEN"
            putExtra("doseLogId", doseLogId)
            putExtra("notificationId", notificationId)
        }
        val takenPending = PendingIntent.getBroadcast(
            context, notificationId, takenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // "Snooze" action
        val snoozeIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = "ACTION_SNOOZE"
            putExtra("doseLogId", doseLogId)
            putExtra("notificationId", notificationId)
        }
        val snoozePending = PendingIntent.getBroadcast(
            context, notificationId + 10000, snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("💊 زمان مصرف دارو")
            .setContentText("$medicineName — $dosage")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("زمان مصرف $medicineName ($dosage) رسیده است.\nساعت: $scheduledTime")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 500, 200, 500, 200, 500))
            .addAction(android.R.drawable.ic_menu_save, "مصرف شد", takenPending)
            .addAction(android.R.drawable.ic_menu_revert, "تعویق ۱۵ دقیقه", snoozePending)
            .build()

        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            == PackageManager.PERMISSION_GRANTED
        ) {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }

    /**
     * Schedule an exact-time alarm for a dose.
     */
    fun scheduleDoseAlarm(
        context: Context,
        requestCode: Int,
        triggerTimeMs: Long,
        medicineName: String,
        dosage: String,
        scheduledTime: String,
        doseLogId: Long
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "ACTION_SHOW"
            putExtra("medicineName", medicineName)
            putExtra("dosage", dosage)
            putExtra("scheduledTime", scheduledTime)
            putExtra("doseLogId", doseLogId)
            putExtra("notificationId", requestCode)
        }
        val pending = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Use setExactAndAllowWhileIdle for reliable delivery even in Doze mode
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTimeMs,
                pending
            )
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTimeMs, pending)
        }
    }

    /**
     * Cancel a previously scheduled alarm.
     */
    fun cancelAlarm(context: Context, requestCode: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pending)
    }

    fun dismissNotification(context: Context, notificationId: Int) {
        NotificationManagerCompat.from(context).cancel(notificationId)
    }
}
