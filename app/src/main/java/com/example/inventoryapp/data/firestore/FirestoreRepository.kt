package com.example.inventoryapp.data.firestore

import android.util.Log
import com.example.inventoryapp.data.model.EIMStationaryItem
import com.example.inventoryapp.data.model.HousekeepingItem
import com.example.inventoryapp.data.model.PantryItem
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.snapshots
import com.google.firebase.firestore.ktx.toObjects
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Repository for handling all Firestore database operations.
 *
 * @param firestore An instance of FirebaseFirestore. Defaults to Firebase.firestore.
 */
class FirestoreRepository(
    private val firestore: FirebaseFirestore = Firebase.firestore
) {

    /**
     * Gets the reference to a specific department's subcollection.
     * @param departmentId The document ID of the department (e.g., "eim", "pantry").
     * @param subcollectionName The name of the subcollection (e.g., "items", "log").
     */
    private fun getDepartmentSubcollection(
        departmentId: String,
        subcollectionName: String
    ) = firestore.collection("departments")
        .document(departmentId)
        .collection(subcollectionName)

    // =================================================================================
    // --- ITEM C.R.U.D. FUNCTIONS ---
    // =================================================================================

    /**
     * Adds a new Item to a specific department's 'items' subcollection.
     *
     * @param departmentId The department to add to (e.g., "eim", "pantry").
     * @param item The Item object to add.
     * @return The Document ID (String) of the newly created item.
     */
    suspend fun addItemToDepartment(departmentId: String, item: Item): String {
        try {
            val documentReference = getDepartmentSubcollection(departmentId, "items")
                .add(item)
                .await()
            return documentReference.id
        } catch (e: Exception) {
            Log.e("FirestoreRepository", "Failed to add item", e)
            throw Exception("Failed to add item: ${e.message}", e)
        }
    }

    /**
     * Updates only the quantity for a specific item.
     *
     * @param departmentId The item's department (e.g., "pantry").
     * @param itemId The document ID of the item to update.
     * @param newQuantity The new quantity value.
     */
    suspend fun updateItemQuantity(departmentId: String, itemId: String, newQuantity: Int) {
        try {
            getDepartmentSubcollection(departmentId, "items")
                .document(itemId)
                .update(
                    mapOf(
                        "quantity" to newQuantity,
                        "lastUpdated" to FieldValue.serverTimestamp()
                    )
                ).await()
        } catch (e: Exception) {
            Log.e("FirestoreRepository", "Failed to update quantity", e)
            throw Exception("Failed to update quantity: ${e.message}", e)
        }
    }

    /**
     * Updates the core details of a specific item.
     *
     * @param departmentId The item's department (e.g., "pantry").
     * @param itemId The document ID of the item to update.
     * @param newName The new name for the item.
     * @param newQuantity The new quantity for the item.
     * @param newMrp The new MRP for the item (can be null).
     */
    suspend fun updateItemDetails(
        departmentId: String,
        itemId: String,
        newName: String,
        newQuantity: Int,
        newMrp: Double?
    ) {
        try {
            getDepartmentSubcollection(departmentId, "items")
                .document(itemId)
                .update(
                    mapOf(
                        "name" to newName,
                        "quantity" to newQuantity,
                        "mrp" to newMrp,
                        "lastUpdated" to FieldValue.serverTimestamp()
                    )
                ).await()
        } catch (e: Exception) {
            Log.e("FirestoreRepository", "Failed to update item details", e)
            throw Exception("Failed to update item details: ${e.message}", e)
        }
    }

    /**
     * Deletes a specific item from a department.
     *
     * @param departmentId The item's department (e.g., "pantry").
     * @param itemId The document ID of the item to delete.
     */
    suspend fun deleteItem(departmentId: String, itemId: String) {
        try {
            getDepartmentSubcollection(departmentId, "items")
                .document(itemId)
                .delete()
                .await()
        } catch (e: Exception) {
            Log.e("FirestoreRepository", "Failed to delete item", e)
            throw Exception("Failed to delete item: ${e.message}", e)
        }
    }

    /**
     * Fetches all items from a department as a Flow for real-time updates.
     *
     * @param departmentId The department to get items from (e.g., "eim", "pantry").
     * @return A Flow emitting the list of Items.
     */
    fun getItemsFlow(departmentId: String): Flow<List<Item>> {
        val collectionRef = getDepartmentSubcollection(departmentId, "items")
        return collectionRef.snapshots()
            .map { querySnapshot ->
                querySnapshot.toObjects(Item::class.java)
            }
    }

    // =================================================================================
    // --- PANTRY ITEM SPECIFIC METHODS (NEW) ---
    // =================================================================================

    /**
     * Adds a PantryItem to Firestore.
     * Converts the local PantryItem model to Firestore Item model.
     *
     * @param pantryItem The PantryItem to add.
     * @return The Firestore Document ID (String), or null if failed.
     */
    suspend fun addPantryItem(pantryItem: PantryItem): String? {
        return try {
            val firestoreItem = Item(
                name = pantryItem.name,
                quantity = pantryItem.quantity,
                mrp = pantryItem.mrp
            )
            addItemToDepartment("pantry", firestoreItem)
        } catch (e: Exception) {
            Log.e("FirestoreRepository", "Failed to add pantry item", e)
            null
        }
    }

    /**
     * Updates a PantryItem in Firestore.
     *
     * @param pantryItem The PantryItem to update (must have firestoreId).
     */
    suspend fun updatePantryItem(pantryItem: PantryItem) {
        try {
            if (pantryItem.firestoreId == null) {
                Log.e("FirestoreRepository", "Cannot update pantry item without firestoreId")
                return
            }
            updateItemDetails(
                departmentId = "pantry",
                itemId = pantryItem.firestoreId!!,
                newName = pantryItem.name,
                newQuantity = pantryItem.quantity,
                newMrp = pantryItem.mrp
            )
        } catch (e: Exception) {
            Log.e("FirestoreRepository", "Failed to update pantry item", e)
        }
    }

    // =================================================================================
    // --- EIM ITEM SPECIFIC METHODS (NEW) ---
    // =================================================================================

    /**
     * Adds an EIMStationaryItem to Firestore.
     * Converts the local EIMStationaryItem model to Firestore Item model.
     *
     * @param eimItem The EIMStationaryItem to add.
     * @return The Firestore Document ID (String), or null if failed.
     */
    suspend fun addEIMItem(eimItem: EIMStationaryItem): String? {
        return try {
            val firestoreItem = Item(
                name = eimItem.name,
                quantity = eimItem.quantity,
                mrp = eimItem.mrp
            )
            addItemToDepartment("eim", firestoreItem)
        } catch (e: Exception) {
            Log.e("FirestoreRepository", "Failed to add EIM item", e)
            null
        }
    }

    /**
     * Updates an EIMStationaryItem in Firestore.
     *
     * @param eimItem The EIMStationaryItem to update (must have firestoreId).
     */
    suspend fun updateEIMItem(eimItem: EIMStationaryItem) {
        try {
            if (eimItem.firestoreId == null) {
                Log.e("FirestoreRepository", "Cannot update EIM item without firestoreId")
                return
            }
            updateItemDetails(
                departmentId = "eim",
                itemId = eimItem.firestoreId!!,
                newName = eimItem.name,
                newQuantity = eimItem.quantity,
                newMrp = eimItem.mrp
            )
        } catch (e: Exception) {
            Log.e("FirestoreRepository", "Failed to update EIM item", e)
        }
    }

    // =================================================================================
    // --- HOUSEKEEPING ITEM SPECIFIC METHODS (NEW) ---
    // =================================================================================

    /**
     * Adds a HousekeepingItem to Firestore.
     * Converts the local HousekeepingItem model to Firestore Item model.
     *
     * @param housekeepingItem The HousekeepingItem to add.
     * @return The Firestore Document ID (String), or null if failed.
     */
    suspend fun addHousekeepingItem(housekeepingItem: HousekeepingItem): String? {
        return try {
            val firestoreItem = Item(
                name = housekeepingItem.name,
                quantity = housekeepingItem.quantity,
                mrp = housekeepingItem.mrp
            )
            addItemToDepartment("housekeeping", firestoreItem)
        } catch (e: Exception) {
            Log.e("FirestoreRepository", "Failed to add housekeeping item", e)
            null
        }
    }

    /**
     * Updates a HousekeepingItem in Firestore.
     *
     * @param housekeepingItem The HousekeepingItem to update (must have firestoreId).
     */
    suspend fun updateHousekeepingItem(housekeepingItem: HousekeepingItem) {
        try {
            if (housekeepingItem.firestoreId == null) {
                Log.e("FirestoreRepository", "Cannot update housekeeping item without firestoreId")
                return
            }
            updateItemDetails(
                departmentId = "housekeeping",
                itemId = housekeepingItem.firestoreId!!,
                newName = housekeepingItem.name,
                newQuantity = housekeepingItem.quantity,
                newMrp = housekeepingItem.mrp
            )
        } catch (e: Exception) {
            Log.e("FirestoreRepository", "Failed to update housekeeping item", e)
        }
    }

    // =================================================================================
    // --- LOG C.R.U.D. FUNCTIONS ---
    // =================================================================================

    /**
     * Adds a new LogEntry to a specific department's 'log' subcollection.
     *
     * @param departmentId The department to log to (e.g., "eim", "pantry").
     * @param logEntry The LogEntry object to add.
     */
    suspend fun addLogToDepartment(departmentId: String, logEntry: LogEntry) {
        try {
            getDepartmentSubcollection(departmentId, "log")
                .add(logEntry)
                .await()
        } catch (e: Exception) {
            Log.e("FirestoreRepository", "Failed to add log", e)
            throw Exception("Failed to add log entry: ${e.message}", e)
        }
    }

    /**
     * Fetches all logs from a department as a Flow for real-time updates.
     *
     * @param departmentId The department to get logs from (e.g., "eim", "pantry").
     * @return A Flow emitting the list of LogEntries, ordered by timestamp.
     */
    fun getLogsFlow(departmentId: String): Flow<List<LogEntry>> {
        val collectionRef = getDepartmentSubcollection(departmentId, "log")
            .orderBy("timestamp", Query.Direction.DESCENDING) // Show newest logs first

        return collectionRef.snapshots()
            .map { querySnapshot ->
                querySnapshot.toObjects(LogEntry::class.java)
            }
    }

    // =================================================================================
    // --- USER C.R.U.D. FUNCTIONS ---
    // =================================================================================

    /**
     * NEW: Authenticates a user by fetching their data from Firestore by username.
     * @param username The username to search for.
     * @return A Firestore User object if found, otherwise null.
     */
    suspend fun authenticateUserByUsername(username: String): User? {
        try {
            val querySnapshot = firestore.collection("user")
                .whereEqualTo("username", username)
                .limit(1)
                .get()
                .await()

            if (querySnapshot.isEmpty) {
                return null // User not found
            }
            // Return the first matching user
            return querySnapshot.documents[0].toObject(User::class.java)
        } catch (e: Exception) {
            Log.e("FirestoreRepository", "Error authenticating user", e)
            return null
        }
    }

    /**
     * Adds a new User to the top-level 'user' collection.
     * @return The Document ID (String) of the newly created user.
     */
    suspend fun addUser(user: User): String {
        try {
            val docRef = firestore.collection("user")
                .add(user)
                .await()
            return docRef.id
        } catch (e: Exception) {
            Log.e("FirestoreRepository", "Failed to add user", e)
            throw Exception("Failed to add user: ${e.message}", e)
        }
    }

    /**
     * Updates an existing User in the 'user' collection.
     */
    suspend fun updateUser(userId: String, user: User) {
        try {
            firestore.collection("user")
                .document(userId)
                .set(user) // .set() will overwrite the entire document
                .await()
        } catch (e: Exception) {
            Log.e("FirestoreRepository", "Failed to update user", e)
            throw Exception("Failed to update user: ${e.message}", e)
        }
    }

    /**
     * Deletes a User from the 'user' collection.
     */
    suspend fun deleteUser(userId: String) {
        try {
            firestore.collection("user")
                .document(userId)
                .delete()
                .await()
        } catch (e: Exception) {
            Log.e("FirestoreRepository", "Failed to delete user", e)
            throw Exception("Failed to delete user: ${e.message}", e)
        }
    }

    // =================================================================================
    // --- ADMIN C.R.U.D. FUNCTIONS ---
    // =================================================================================

    /**
     * NEW: Authenticates an admin by fetching their data from Firestore by username.
     * @param username The username to search for.
     * @return A Firestore Admin object if found, otherwise null.
     */
    suspend fun authenticateAdminByUsername(username: String): Admin? {
        try {
            val querySnapshot = firestore.collection("admin")
                .whereEqualTo("username", username)
                .limit(1)
                .get()
                .await()

            if (querySnapshot.isEmpty) {
                return null // Admin not found
            }
            // Return the first matching admin
            return querySnapshot.documents[0].toObject(Admin::class.java)
        } catch (e: Exception) {
            Log.e("FirestoreRepository", "Error authenticating admin", e)
            return null
        }
    }

    /**
     * Adds a new Admin to the top-level 'admin' collection.
     * @return The Document ID (String) of the newly created admin.
     */
    suspend fun addAdmin(admin: Admin): String {
        try {
            val docRef = firestore.collection("admin")
                .add(admin)
                .await()
            return docRef.id
        } catch (e: Exception) {
            Log.e("FirestoreRepository", "Failed to add admin", e)
            throw Exception("Failed to add admin: ${e.message}", e)
        }
    }
}