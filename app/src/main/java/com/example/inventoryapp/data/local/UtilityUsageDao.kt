package com.example.inventoryapp.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UtilityUsageDao {

    // Insert operations
    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insert(entry: UtilityUsageEntry): Long

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertAll(entries: List<UtilityUsageEntry>)

    // Update operations
    @Update
    suspend fun update(entry: UtilityUsageEntry)

    // Delete operations
    @Delete
    suspend fun delete(entry: UtilityUsageEntry)

    @Query("DELETE FROM utility_usage_entries")
    suspend fun deleteAll()

    // Query all entries
    @Query("SELECT * FROM utility_usage_entries ORDER BY timestamp DESC")
    fun getAllEntries(): Flow<List<UtilityUsageEntry>>

    // Query by department
    @Query("SELECT * FROM utility_usage_entries WHERE departmentType = :department ORDER BY timestamp DESC")
    fun getEntriesByDepartment(department: String): Flow<List<UtilityUsageEntry>>

    // Query returnable entries (not yet returned)
    @Query("SELECT * FROM utility_usage_entries WHERE departmentType = :department AND isReturnable = 1 AND isReturned = 0 ORDER BY timestamp DESC")
    fun getReturnableEntries(department: String): Flow<List<UtilityUsageEntry>>

    // Query non-returnable entries
    @Query("SELECT * FROM utility_usage_entries WHERE departmentType = :department AND isReturnable = 0 ORDER BY timestamp DESC")
    fun getNonReturnableEntries(department: String): Flow<List<UtilityUsageEntry>>

    // Query returned entries
    @Query("SELECT * FROM utility_usage_entries WHERE departmentType = :department AND isReturned = 1 ORDER BY timestamp DESC")
    fun getReturnedEntries(department: String): Flow<List<UtilityUsageEntry>>

    // Query by item ID
    @Query("SELECT * FROM utility_usage_entries WHERE itemId = :itemId ORDER BY timestamp DESC")
    fun getEntriesByItemId(itemId: Long): Flow<List<UtilityUsageEntry>>

    // Get single entry by ID
    @Query("SELECT * FROM utility_usage_entries WHERE id = :id")
    suspend fun getEntryById(id: Long): UtilityUsageEntry?

    // Get last entry for specific department
    @Query("SELECT * FROM utility_usage_entries WHERE departmentType = :department ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastEntryByDepartment(department: String): UtilityUsageEntry?

    // Query entries by Firestore ID
    @Query("SELECT * FROM utility_usage_entries WHERE firestoreId = :firestoreId")
    suspend fun getEntryByFirestoreId(firestoreId: String): UtilityUsageEntry?

    // Query unsynced entries
    @Query("SELECT * FROM utility_usage_entries WHERE isSynced = 0")
    suspend fun getUnsyncedEntries(): List<UtilityUsageEntry>

    // Mark entry as returned
    @Query("UPDATE utility_usage_entries SET isReturned = 1 WHERE id = :entryId")
    suspend fun markAsReturned(entryId: Long)

    // Update sync status
    @Query("UPDATE utility_usage_entries SET isSynced = 1, firestoreId = :firestoreId WHERE id = :id")
    suspend fun updateSyncStatus(id: Long, firestoreId: String)

    // Count entries by department
    @Query("SELECT COUNT(*) FROM utility_usage_entries WHERE departmentType = :department")
    suspend fun getCountByDepartment(department: String): Int

    // Get total used quantity for an item
    @Query("SELECT SUM(usedQuantity) FROM utility_usage_entries WHERE itemId = :itemId AND isReturnable = 0")
    suspend fun getTotalUsedQuantity(itemId: Long): Int?

    // Get pending returnable quantity for an item
    @Query("SELECT SUM(usedQuantity) FROM utility_usage_entries WHERE itemId = :itemId AND isReturnable = 1 AND isReturned = 0")
    suspend fun getPendingReturnableQuantity(itemId: Long): Int?
}