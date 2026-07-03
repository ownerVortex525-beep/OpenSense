package com.opensense.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.opensense.data.model.ScanResult
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanResultDao {

    @Insert
    suspend fun insert(result: ScanResult): Long

    @Query("SELECT * FROM scan_results ORDER BY timestamp DESC")
    fun getAllResults(): Flow<List<ScanResult>>

    @Query("SELECT * FROM scan_results WHERE scanType = :type ORDER BY timestamp DESC")
    fun getResultsByType(type: String): Flow<List<ScanResult>>

    @Query("SELECT * FROM scan_results ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentResults(limit: Int): Flow<List<ScanResult>>

    @Query("SELECT * FROM scan_results WHERE id = :id")
    suspend fun getResultById(id: Long): ScanResult?

    @Query("DELETE FROM scan_results")
    suspend fun deleteAll()

    @Query("DELETE FROM scan_results WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM scan_results")
    fun getTotalScans(): Flow<Int>

    @Query("SELECT AVG(score) FROM scan_results")
    fun getAverageScore(): Flow<Float>
}
