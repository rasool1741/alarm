package com.darooyad.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.darooyad.data.model.DoseLog
import kotlinx.coroutines.flow.Flow

@Dao
interface DoseLogDao {
    @Query("SELECT * FROM dose_logs WHERE dateKey = :dateKey ORDER BY scheduledTime ASC")
    fun getForDate(dateKey: String): Flow<List<DoseLog>>

    @Query("SELECT * FROM dose_logs WHERE dateKey BETWEEN :startDate AND :endDate ORDER BY scheduledTime ASC")
    fun getForDateRange(startDate: String, endDate: String): Flow<List<DoseLog>>

    @Query("SELECT * FROM dose_logs WHERE medicineId = :medicineId AND scheduledTime = :time LIMIT 1")
    suspend fun findExisting(medicineId: Long, time: Long): DoseLog?

    @Query("SELECT * FROM dose_logs WHERE id = :id")
    suspend fun getById(id: Long): DoseLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: DoseLog): Long

    @Update
    suspend fun update(log: DoseLog)

    @Query("UPDATE dose_logs SET status = :status, takenTime = :takenTime WHERE id = :id")
    suspend fun updateStatus(id: Long, status: Int, takenTime: Long?)

    @Query("DELETE FROM dose_logs WHERE medicineId = :medicineId")
    suspend fun deleteForMedicine(medicineId: Long)
}
