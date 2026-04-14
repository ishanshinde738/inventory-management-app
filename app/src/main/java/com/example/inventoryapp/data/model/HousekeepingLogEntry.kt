// com.example.inventoryapp/data/model/HousekeepingLogEntry.kt
package com.example.inventoryapp.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// --- FIX 1: Add indices with unique = true for firestoreId ---
// This ensures we never save the same cloud log twice.
@Entity(
    tableName = "housekeeping_logs",
    indices = [
        Index(value = ["firestoreId"], unique = true)
    ]
)
data class HousekeepingLogEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val record_id: Int,
    val item_name: String,
    val field_name: String,
    val old_value: String? = null,
    val new_value: String? = null,
    val timestamp: String,

    // --- FIX 2: Add firestoreId field ---
    // This will store the unique document ID from Firestore.
    var firestoreId: String? = null
)