package com.example.inventoryapp.data.local

import androidx.room.*
import com.example.inventoryapp.data.model.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserById(userId: Int): User?

    // ===== FIXED: CASE-INSENSITIVE LOGIN =====
    // Old query was failing because "Pantry" != "pantry"
    // Now uses LOWER() to make department comparison case-insensitive
    @Query("""
        SELECT * FROM users 
        WHERE username = :username 
        AND password = :password 
        AND LOWER(department) = LOWER(:department) 
        LIMIT 1
    """)
    suspend fun getUser(username: String, password: String, department: String): User?

    // ===== ADMIN CHECK =====
    @Query("SELECT * FROM users WHERE UPPER(userType) = 'ADMIN' LIMIT 1")
    suspend fun getAdmin(): User?

    // ===== GET USER BY USERNAME =====
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    // ===== NEW: GET USER BY USERNAME AND PASSWORD (NO DEPARTMENT CHECK) =====
    // Useful for admin login or when department doesn't matter
    @Query("""
        SELECT * FROM users 
        WHERE username = :username 
        AND password = :password 
        LIMIT 1
    """)
    suspend fun getUserByCredentials(username: String, password: String): User?
}