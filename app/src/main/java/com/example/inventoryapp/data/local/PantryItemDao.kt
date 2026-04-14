// com.example.inventoryapp/PantryItemDao.kt
package com.example.inventoryapp.data.local

import androidx.room.*
import com.example.inventoryapp.data.model.PantryItem
import kotlinx.coroutines.flow.Flow

@Dao
interface PantryItemDao {
    // --- FIX 1: Change strategy to REPLACE ---
    // This works with the UNIQUE indices to "upsert" data.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: PantryItem): Long

    // --- FIX 2: Add insertAll for batch syncing ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<PantryItem>)
    // --- END FIX 2 ---

    // --- FIX 3: Change strategy to REPLACE ---
    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(item: PantryItem)

    @Delete
    suspend fun delete(item: PantryItem)

    @Query("SELECT * from pantry_item_table WHERE id = :id")
    suspend fun getItemById(id: Int): PantryItem?

    // We need this to retrieve an item's details (like its local ID)
    // to build a complete log entry *after* insertion.
    @Query("SELECT * from pantry_item_table WHERE name = :name ORDER BY id DESC LIMIT 1")
    suspend fun getItemByName(name: String): PantryItem?

    // --- FIX 4: Add function to get item by Firestore ID ---
    @Query("SELECT * from pantry_item_table WHERE firestoreId = :firestoreId LIMIT 1")
    suspend fun getItemByFirestoreId(firestoreId: String): PantryItem?
    // --- END FIX 4 ---

    @Query("SELECT * from pantry_item_table ORDER BY name ASC")
    fun getAllItems(): Flow<List<PantryItem>>
}