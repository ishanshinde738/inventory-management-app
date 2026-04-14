// com.example.inventoryapp/EIMLogEntry.kt
package com.example.inventoryapp.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// --- FIX 1: Add indices with unique = true for firestoreId ---
// This ensures we never save the same cloud log twice.
@Entity(
    tableName = "eim_log_table",
    indices = [
        Index(value = ["firestoreId"], unique = true)
    ]
)
data class EIMLogEntry(
    @PrimaryKey(autoGenerate = true)
    val log_id: Int = 0,
    val table_name: String,
    val record_id: Int,
    val item_name: String, // Ensure this field is present
    val field_name: String,
    val old_value: String?,
    val new_value: String?,
    val timestamp: String,

    // --- FIX 2: Add firestoreId field ---
    // This will store the unique document ID from Firestore.
    var firestoreId: String? = null
)