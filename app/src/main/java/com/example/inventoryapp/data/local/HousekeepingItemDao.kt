// com.example.inventoryapp/HousekeepingItemDao.kt
package com.example.inventoryapp.data.local

import androidx.room.*
import com.example.inventoryapp.data.model.HousekeepingItem
import kotlinx.coroutines.flow.Flow

@Dao
interface HousekeepingItemDao {
    @Query("SELECT * FROM housekeeping_items ORDER BY name ASC")
    fun getAllItems(): Flow<List<HousekeepingItem>>

    @Query("SELECT * FROM housekeeping_items WHERE id = :id")
    suspend fun getItemById(id: Int): HousekeepingItem?

    @Query("SELECT * FROM housekeeping_items WHERE name = :name")
    suspend fun getItemByName(name: String): HousekeepingItem?

    // --- FIX 1: Change strategy to REPLACE ---
    // This works with the UNIQUE indices to "upsert" data.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: HousekeepingItem)

    // --- FIX 2: Add insertAll for batch syncing ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<HousekeepingItem>)
    // --- END FIX 2 ---

    // --- FIX 3: Change strategy to REPLACE ---
    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(item: HousekeepingItem)

    @Delete
    suspend fun delete(item: HousekeepingItem)

    @Query("DELETE FROM housekeeping_items")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM housekeeping_items")
    suspend fun getItemCount(): Int

    // --- FIX 4: Add function to get item by Firestore ID ---
    // This helps map cloud data to local data.
    @Query("SELECT * FROM housekeeping_items WHERE firestoreId = :firestoreId LIMIT 1")
    suspend fun getItemByFirestoreId(firestoreId: String): HousekeepingItem?
    // --- END FIX 4 ---
}