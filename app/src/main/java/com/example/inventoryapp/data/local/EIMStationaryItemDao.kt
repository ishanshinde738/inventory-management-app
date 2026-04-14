// com.example.inventoryapp/EIMStationaryItemDao.kt
package com.example.inventoryapp.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.inventoryapp.data.model.EIMStationaryItem
import kotlinx.coroutines.flow.Flow

@Dao
interface EIMStationaryItemDao {

    // --- FIX 1: Change strategy to REPLACE ---
    // If an item from the cloud has the same 'name' or 'firestoreId',
    // it will be replaced (updated) instead of creating a duplicate.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: EIMStationaryItem)

    // --- FIX 2: Add insertAll function for batch syncing ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<EIMStationaryItem>)
    // --- END FIX 2 ---

    // Deletes an EIMStationaryItem from the database.
    @Delete
    suspend fun delete(item: EIMStationaryItem)

    // --- FIX 3: Change strategy to REPLACE ---
    // This is a safety measure, though 'update' should already handle this.
    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(item: EIMStationaryItem)

    // Retrieves all EIMStationaryItems from the 'eim_stationary_item_table', ordered by name.
    @Query("SELECT * FROM eim_stationary_item_table ORDER BY name ASC")
    fun getAllItems(): Flow<List<EIMStationaryItem>>

    // Retrieves a single EIMStationaryItem by its ID.
    @Query("SELECT * FROM eim_stationary_item_table WHERE id = :id")
    suspend fun getItemById(id: Int): EIMStationaryItem?

    // We need this to retrieve an item's details (like its local ID)
    // to build a complete log entry *after* insertion.
    @Query("SELECT * FROM eim_stationary_item_table WHERE name = :name ORDER BY id DESC LIMIT 1")
    suspend fun getItemByName(name: String): EIMStationaryItem?

    // --- FIX 4: Add function to get item by Firestore ID ---
    // This helps map cloud data to local data.
    @Query("SELECT * FROM eim_stationary_item_table WHERE firestoreId = :firestoreId LIMIT 1")
    suspend fun getItemByFirestoreId(firestoreId: String): EIMStationaryItem?
    // --- END FIX 4 ---
}