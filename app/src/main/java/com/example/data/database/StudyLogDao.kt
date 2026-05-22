package com.example.data.database

import androidx.room.*
import com.example.data.model.StudyLog
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyLogDao {
    @Query("SELECT * FROM study_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<StudyLog>>

    @Query("SELECT * FROM study_logs WHERE timestamp >= :sinceTimestamp")
    suspend fun getLogsSince(sinceTimestamp: Long): List<StudyLog>

    @Query("SELECT COUNT(*) FROM study_logs")
    fun getTotalReviewsCountFlow(): Flow<Int>

    @Query("SELECT COUNT(*) FROM study_logs WHERE isSuccess = 1")
    fun getSuccessfulReviewsCountFlow(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: StudyLog): Long

    @Query("DELETE FROM study_logs")
    suspend fun clearAllLogs()
}
