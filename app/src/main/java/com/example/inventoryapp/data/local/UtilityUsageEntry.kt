package com.example.inventoryapp.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "utility_usage_entries",
    indices = [Index(value = ["firestoreId"], unique = true)]
)
data class UtilityUsageEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val itemId: Int,
    val itemName: String,
    val departmentType: String, // "Pantry", "EIM", "Housekeeping"

    // Previous state (before usage)
    val previousQuantity: Int,
    val previousCumulativeValue: Double, // previousQuantity × MRP

    // Usage details
    val usedQuantity: Int,
    val mrp: Double,

    // Updated state (after usage)
    val updatedQuantity: Int,
    val updatedCumulativeValue: Double, // updatedQuantity × MRP

    // Returnable status
    val isReturnable: Boolean, // true = returnable, false = non-returnable
    val isReturned: Boolean = false, // true when returned item is added back

    // Metadata
    val timestamp: Long = System.currentTimeMillis(),
    val firestoreId: String? = null, // For cloud sync
    val isSynced: Boolean = false
)