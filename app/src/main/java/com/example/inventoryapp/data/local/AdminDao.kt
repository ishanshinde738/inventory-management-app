// com.example.inventoryapp/AdminDao.kt
package com.example.inventoryapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update // <-- IMPORT Update
import com.example.inventoryapp.data.model.Admin

@Dao
interface AdminDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(admin: Admin)

    @Query("SELECT * FROM admins WHERE username = :username AND password = :password")
    suspend fun getAdmin(username: String, password: String): Admin?

    // --- NEW FUNCTION ---
    /**
     * Updates an existing Admin in the database.
     * This is required by the SyncRepository to add the firestoreId.
     */
    @Update
    suspend fun updateAdmin(admin: Admin)
    // --- END NEW FUNCTION ---

    // --- NEW FUNCTION ---
    /**
     * Retrieves an Admin by username.
     * This is required by the AdminViewModel to check if a username already exists.
     */
    @Query("SELECT * FROM admins WHERE username = :username")
    suspend fun getAdminByUsername(username: String): Admin?
    // --- END NEW FUNCTION ---
}