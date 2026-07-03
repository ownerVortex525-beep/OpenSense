package com.opensense.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.opensense.data.model.ThreatSignature

@Dao
interface ThreatSignatureDao {

    @Insert
    suspend fun insertAll(signatures: List<ThreatSignature>)

    @Query("SELECT * FROM threat_signatures WHERE type = :type")
    suspend fun getByType(type: String): List<ThreatSignature>

    @Query("SELECT * FROM threat_signatures")
    suspend fun getAll(): List<ThreatSignature>

    @Query("SELECT COUNT(*) FROM threat_signatures")
    suspend fun getCount(): Int
}
