// com.example.inventoryapp/data/model/PantryItem.kt
package com.example.inventoryapp.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pantry_item_table",
    indices = [
        Index(value = ["name"], unique = true),
        Index(value = ["firestoreId"], unique = true)
    ]
)
data class PantryItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    var name: String,
    var quantity: Int,
    var mrp: Double?,
    var timestamp: String? = null,

    // --- NEW FIELD ADDED ---
    var expiryDate: String? = null,
    // --- END NEW FIELD ---

    var firestoreId: String? = null
)