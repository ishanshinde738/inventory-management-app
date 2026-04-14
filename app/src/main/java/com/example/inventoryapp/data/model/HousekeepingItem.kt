// com.example.inventoryapp/data/model/HousekeepingItem.kt
package com.example.inventoryapp.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// --- FIX 1: Add indices with unique = true ---
// This prevents duplicate entries for 'name' or 'firestoreId'
@Entity(
    tableName = "housekeeping_items",
    indices = [
        Index(value = ["name"], unique = true),
        Index(value = ["firestoreId"], unique = true)
    ]
)
// --- END FIX ---
data class HousekeepingItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val quantity: Int,
    val mrp: Double? = null,
    val timestamp: String? = null,

    // This will store the document ID from Firestore once the item is synced.
    var firestoreId: String? = null
)