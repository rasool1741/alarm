package com.darooyad.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.darooyad.data.database.AppDatabase
import com.darooyad.data.model.DoseLog
import com.darooyad.service.NotificationHelper
import com.darooyad.util.JalaliConverter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Re-schedules all pending reminders after device reboot.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        NotificationHelper.createNotificationChannel(context)

        val pendingResult = goAsync()
        val db = AppDatabase.getInstance(context)
        val todayKey = JalaliConverter.today().toKey()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val medicines = db.medicineDao().getAllActive().first()
                val logs = db.doseLogDao().getForDate(todayKey).first()

                logs.filter { it.status == DoseLog.DoseStatus.PENDING }
                    .forEachIndexed { index, dose ->
                        val med = medicines.find { it.id == dose.medicineId } ?: return@forEachIndexed
                        NotificationHelper.scheduleDoseAlarm(
                            context = context,
                            requestCode = (dose.medicineId * 100 + index).toInt(),
                            triggerTimeMs = dose.scheduledTime,
                            medicineName = med.name,
                            dosage = med.dosage,
                            scheduledTime = "",
                            doseLogId = dose.id
                        )
                    }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
