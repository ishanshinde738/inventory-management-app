// com.example.inventoryapp/EIMLogDao.kt
package com.example.inventoryapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.inventoryapp.data.model.EIMLogEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface EIMLogDao {

    // --- FIX 1: Change strategy to REPLACE ---
    // This will "upsert" logs from the cloud, preventing duplicates.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(logEntry: EIMLogEntry)

    // --- FIX 2: Add insertAll for batch syncing ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<EIMLogEntry>)
    // --- END FIX 2 ---

    // NEW: Function to retrieve all log entries, ordered by timestamp descending
    @Query("SELECT * FROM eim_log_table ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<EIMLogEntry>>

    @Query("SELECT * FROM eim_log_table WHERE timestamp BETWEEN :startDate AND :endDate ORDER BY timestamp DESC")
    suspend fun getLogsByDateRange(startDate: String, endDate: String): List<EIMLogEntry>

    /**
     * Retrieves the most recent log entry that matches a specific set of details.
     * This is used to get the complete log object (including its auto-generated log_id)
     * immediately after insertion, so it can be passed to the SyncRepository.
     */
    @Query("SELECT * FROM eim_log_table WHERE record_id = :recordId AND field_name = :fieldName AND new_value = :newValue ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestLogByDetails(recordId: Int, fieldName: String, newValue: String?): EIMLogEntry?

    // --- FIX 3: Add function to get log by Firestore ID ---
    // This helps map cloud data to local data.
    @Query("SELECT * FROM eim_log_table WHERE firestoreId = :firestoreId LIMIT 1")
    suspend fun getLogByFirestoreId(firestoreId: String): EIMLogEntry?
    // --- END FIX 3 ---
}