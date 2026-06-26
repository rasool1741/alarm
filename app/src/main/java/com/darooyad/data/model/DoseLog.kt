package com.darooyad.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dose_logs")
data class DoseLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val medicineId: Long,
    val scheduledTime: Long,
    val takenTime: Long? = null,
    val status: DoseStatus = DoseStatus.PENDING,
    val dateKey: String = "" // Jalali date key "1405/04/04" for calendar queries
) {
    enum class DoseStatus {
        PENDING, TAKEN, MISSED, SNOOZED
    }
}
