package com.darooyad.data.repository

import com.darooyad.data.database.DoseLogDao
import com.darooyad.data.database.MedicineDao
import com.darooyad.data.model.DoseLog
import com.darooyad.data.model.Medicine
import com.darooyad.util.JalaliDate
import com.darooyad.util.JalaliConverter
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class MedicineRepository(
    private val medicineDao: MedicineDao,
    private val doseLogDao: DoseLogDao
) {
    fun getAllActive(): Flow<List<Medicine>> = medicineDao.getAllActive()
    fun getAll(): Flow<List<Medicine>> = medicineDao.getAll()

    suspend fun getById(id: Long): Medicine? = medicineDao.getById(id)

    suspend fun insert(medicine: Medicine): Long = medicineDao.insert(medicine)

    suspend fun update(medicine: Medicine) = medicineDao.update(medicine)

    suspend fun delete(medicine: Medicine) {
        medicineDao.delete(medicine)
        doseLogDao.deleteForMedicine(medicine.id)
    }

    fun getDosesForDate(jalali: JalaliDate): Flow<List<DoseLog>> =
        doseLogDao.getForDate(jalali.toKey())

    fun getDosesForRange(start: JalaliDate, end: JalaliDate): Flow<List<DoseLog>> =
        doseLogDao.getForDateRange(start.toKey(), end.toKey())

    suspend fun markDoseTaken(logId: Long) {
        doseLogDao.updateStatus(logId, DoseLog.DoseStatus.TAKEN.ordinal, System.currentTimeMillis())
    }

    suspend fun markDoseMissed(logId: Long) {
        doseLogDao.updateStatus(logId, DoseLog.DoseStatus.MISSED.ordinal, null)
    }

    suspend fun snoozeDose(logId: Long) {
        doseLogDao.updateStatus(logId, DoseLog.DoseStatus.SNOOZED.ordinal, null)
    }

    /**
     * Generates today's dose logs for all active medicines if not already present.
     * Called when the user opens the home screen.
     */
    suspend fun ensureTodayDoses(medicines: List<Medicine>, today: JalaliDate = JalaliConverter.today()) {
        val calendar = Calendar.getInstance()
        val nowKey = today.toKey()

        medicines.forEach { medicine ->
            // Respect frequency settings
            if (!shouldTakeToday(medicine, calendar)) return@forEach

            medicine.times.forEach { time ->
                val (hour, minute) = parseTime(time)
                val scheduledCal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val scheduledTime = scheduledCal.timeInMillis

                val existing = doseLogDao.findExisting(medicine.id, scheduledTime)
                if (existing == null) {
                    doseLogDao.insert(
                        DoseLog(
                            medicineId = medicine.id,
                            scheduledTime = scheduledTime,
                            status = DoseLog.DoseStatus.PENDING,
                            dateKey = nowKey
                        )
                    )
                }
            }
        }
    }

    private fun shouldTakeToday(medicine: Medicine, calendar: Calendar): Boolean {
        return when (medicine.frequency) {
            Medicine.Frequency.DAILY -> true
            Medicine.Frequency.AS_NEEDED -> false
            Medicine.Frequency.SPECIFIC_DAYS -> {
                // Convert java day (Sunday=1) to Persian week day (Saturday=1)
                val javaDay = calendar.get(Calendar.DAY_OF_WEEK)
                val persianDay = when (javaDay) {
                    Calendar.SATURDAY -> 1
                    Calendar.SUNDAY -> 2
                    Calendar.MONDAY -> 3
                    Calendar.TUESDAY -> 4
                    Calendar.WEDNESDAY -> 5
                    Calendar.THURSDAY -> 6
                    Calendar.FRIDAY -> 7
                    else -> 1
                }
                medicine.daysOfWeek.contains(persianDay)
            }
        }
    }

    private fun parseTime(time: String): Pair<Int, Int> {
        val parts = time.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: 8
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return hour to minute
    }
}
