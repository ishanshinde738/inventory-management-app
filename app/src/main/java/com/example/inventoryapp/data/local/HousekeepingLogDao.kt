// com.example.inventoryapp/HousekeepingLogDao.kt
package com.example.inventoryapp.data.local

import androidx.room.*
import com.example.inventoryapp.data.model.HousekeepingLogEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface HousekeepingLogDao {
    @Query("SELECT * FROM housekeeping_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<HousekeepingLogEntry>>

    @Query("SELECT * FROM housekeeping_logs WHERE record_id = :recordId ORDER BY timestamp DESC")
    fun getLogsForItem(recordId: Int): Flow<List<HousekeepingLogEntry>>

    @Query("SELECT * FROM housekeeping_logs WHERE item_name = :itemName ORDER BY timestamp DESC")
    fun getLogsByItemName(itemName: String): Flow<List<HousekeepingLogEntry>>

    // --- FIX 1: Change strategy to REPLACE ---
    // This will "upsert" logs from the cloud, preventing duplicates.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: HousekeepingLogEntry)

    // --- FIX 2: Add insertAll for batch syncing ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<HousekeepingLogEntry>)
    // --- END FIX 2 ---

    @Delete
    suspend fun delete(log: HousekeepingLogEntry)

    @Query("DELETE FROM housekeeping_logs")
    suspend fun deleteAll()

    @Query("DELETE FROM housekeeping_logs WHERE record_id = :recordId")
    suspend fun deleteLogsForItem(recordId: Int)

    @Query("SELECT * FROM housekeeping_logs WHERE timestamp BETWEEN :startDate AND :endDate ORDER BY timestamp DESC")
    suspend fun getLogsByDateRange(startDate: String, endDate: String): List<HousekeepingLogEntry>

    /**
     * Retrieves the most recent log entry that matches a specific set of details.
     * This is used to get the complete log object (including its auto-generated log_id)
     * immediately after insertion, so it can be passed to the SyncRepository.
     */
    @Query("SELECT * FROM housekeeping_logs WHERE record_id = :recordId AND field_name = :fieldName AND new_value = :newValue ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestLogByDetails(recordId: Int, fieldName: String, newValue: String?): HousekeepingLogEntry?

    // --- FIX 3: Add function to get log by Firestore ID ---
    // This helps map cloud data to local data.
    @Query("SELECT * FROM housekeeping_logs WHERE firestoreId = :firestoreId LIMIT 1")
    suspend fun getLogByFirestoreId(firestoreId: String): HousekeepingLogEntry?
    // --- END FIX 3 ---
}