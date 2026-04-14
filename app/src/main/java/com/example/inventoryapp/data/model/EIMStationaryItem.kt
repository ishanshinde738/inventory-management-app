// com.example.inventoryapp/data/model/EIMStationaryItem.kt
package com.example.inventoryapp.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// --- FIX 1: Add indices with unique = true ---
@Entity(
    tableName = "eim_stationary_item_table",
    indices = [
        Index(value = ["name"], unique = true),
        Index(value = ["firestoreId"], unique = true)
    ]
)
// --- END FIX ---
data class EIMStationaryItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val mrp: Double? = null,
    val quantity: Int = 0,
    val timestamp: String? = null,

    // This will store the document ID from Firestore once the item is synced.
    var firestoreId: String? = null
)