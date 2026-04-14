// com.example.inventoryapp/Admin.kt
package com.example.inventoryapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "admins")
data class Admin(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String,
    val password: String, // This will be the SHA-256 hash

    // --- NEW FIELDS ---
    val fullName: String,
    val mobileNumber: String,
    val emailId: String,
    // --- END NEW FIELDS ---

    // Field for syncing
    var firestoreId: String? = null
)