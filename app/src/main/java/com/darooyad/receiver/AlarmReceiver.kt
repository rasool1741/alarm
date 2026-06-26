package com.darooyad.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.darooyad.data.database.AppDatabase
import com.darooyad.data.model.DoseLog
import com.darooyad.service.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            "ACTION_SHOW" -> {
                val name = intent.getStringExtra("medicineName") ?: ""
                val dosage = intent.getStringExtra("dosage") ?: ""
                val time = intent.getStringExtra("scheduledTime") ?: ""
                val logId = intent.getLongExtra("doseLogId", -1)
                val notifId = intent.getIntExtra("notificationId", 0)

                NotificationHelper.showDoseNotification(
                    context = context,
                    notificationId = notifId,
                    medicineName = name,
                    dosage = dosage,
                    scheduledTime = time,
                    doseLogId = logId
                )
            }

            "ACTION_TAKEN" -> {
                val logId = intent.getLongExtra("doseLogId", -1)
                val notifId = intent.getIntExtra("notificationId", 0)
                markTaken(context, logId)
                NotificationHelper.dismissNotification(context, notifId)
            }

            "ACTION_SNOOZE" -> {
                val logId = intent.getLongExtra("doseLogId", -1)
                val notifId = intent.getIntExtra("notificationId", 0)
                NotificationHelper.dismissNotification(context, notifId)
                // Schedule a 15-minute snooze alarm
                val snoozeTrigger = System.currentTimeMillis() + 15 * 60 * 1000
                NotificationHelper.scheduleDoseAlarm(
                    context = context,
                    requestCode = notifId + 50000,
                    triggerTimeMs = snoozeTrigger,
                    medicineName = "یادآوری مجدد",
                    dosage = "",
                    scheduledTime = "",
                    doseLogId = logId
                )
            }
        }
    }

    private fun markTaken(context: Context, doseLogId: Long) {
        if (doseLogId < 0) return
        val db = AppDatabase.getInstance(context)
        CoroutineScope(Dispatchers.IO).launch {
            db.doseLogDao().updateStatus(
                doseLogId,
                DoseLog.DoseStatus.TAKEN.ordinal,
                System.currentTimeMillis()
            )
        }
    }
}
