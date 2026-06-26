package com.darooyad.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val dosage: String,
    val times: List<String>, // stored as JSON string "08:00,12:00,20:00"
    val frequency: Frequency = Frequency.DAILY,
    val daysOfWeek: List<Int> = emptyList(), // 1=Saturday ... 7=Friday (Persian week)
    val startDate: Long = System.currentTimeMillis(),
    val color: Int = 0,
    val notes: String = "",
    val isActive: Boolean = true,
    val pillIcon: Int = 0 // index of pill icon type
) {
    enum class Frequency {
        DAILY, SPECIFIC_DAYS, AS_NEEDED
    }
}
