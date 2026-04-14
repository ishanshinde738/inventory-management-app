package com.example.inventoryapp.data.firestore

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

/**
 * Model for an Admin document in the 'admin' collection.
 * Based on the 'Admin.kt' model in memory.
 */
data class Admin(
    @DocumentId
    val id: String? = null,
    val username: String = "",
    val password: String = "", // This will be the SHA-256 hash

    // --- NEW FIELDS ---
    val fullName: String = "",
    val mobileNumber: String = "",
    val emailId: String = ""
    // --- END NEW FIELDS ---
)

/**
 * Model for a User document in the 'user' collection.
 *
 * ===== FIXED: NOW MATCHES ROOM USER MODEL =====
 * - Changed 'name' to 'fullName'
 * - Changed 'emailId' to 'email'
 * - Added 'userType' field
 * - ID is String (Firestore document ID)
 */
data class User(
    @DocumentId
    val id: String? = null,
    val username: String = "",
    val password: String = "", // Plain text or hashed
    val fullName: String = "", // FIXED: Was 'name'
    val mobileNumber: String = "",
    val email: String = "", // FIXED: Was 'emailId'
    val department: String = "",
    val userType: String = "USER" // NEW: "ADMIN" or "USER"
)

/**
 * Model for a Department document in the 'departments' collection.
 * The document ID (e.g., "eim", "pantry") is the key.
 */
data class Department(
    @DocumentId
    val id: String? = null, // This will be "eim", "pantry", "housekeeping"
    val displayName: String = "" // e.g., "EIM Stationary"
)

/**
 * Generic model for an Item in a department's 'items' subcollection.
 * Consolidates fields from PantryItem, EIMStationaryItem, etc.
 */
data class Item(
    @DocumentId
    val id: String? = null,
    val name: String = "",
    val quantity: Int = 0,
    val mrp: Double? = null,
    @ServerTimestamp
    val lastUpdated: Timestamp? = null
)

/**
 * Generic model for a LogEntry in a department's 'log' subcollection.
 * Consolidates fields from PantryLogEntry, EIMLogEntry, etc.
 */
data class LogEntry(
    @DocumentId
    val id: String? = null,
    val recordId: String = "", // The DocumentId of the Item being logged
    val itemName: String = "", // Denormalized item name for quick reads
    val fieldName: String = "", // e.g., "quantity", "item_added", "mrp"
    val oldValue: String? = null,
    val newValue: String? = null,
    @ServerTimestamp
    val timestamp: Timestamp? = null
)