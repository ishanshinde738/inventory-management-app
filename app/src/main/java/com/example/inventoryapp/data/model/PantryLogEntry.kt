// com.example.inventoryapp/PantryLogEntry.kt
package com.example.inventoryapp.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// --- FIX 1: Add indices with unique = true for firestoreId ---
// This ensures we never save the same cloud log twice.
@Entity(
    tableName = "pantry_log_table",
    indices = [
        Index(value = ["firestoreId"], unique = true)
    ]
)
data class PantryLogEntry(
    @PrimaryKey(autoGenerate = true)
    val log_id: Int = 0,
    val table_name: String = "pantry_item_table",
    val record_id: Int,
    val item_name: String,
    val field_name: String,
    val old_value: String?,
    val new_value: String?,
    val timestamp: String,

    // --- FIX 2: Add firestoreId field ---
    // This will store the unique document ID from Firestore.
    var firestoreId: String? = null
)