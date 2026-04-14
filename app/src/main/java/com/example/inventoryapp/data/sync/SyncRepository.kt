package com.example.inventoryapp.data.sync

import com.example.inventoryapp.data.firestore.FirestoreRepository
import com.example.inventoryapp.data.local.*
import com.example.inventoryapp.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class SyncRepository(
    private val firestoreRepo: FirestoreRepository,
    private val pantryItemDao: PantryItemDao,
    private val pantryLogDao: PantryLogDao,
    private val eimItemDao: EIMStationaryItemDao,
    private val eimLogDao: EIMLogDao,
    private val housekeepingItemDao: HousekeepingItemDao,
    private val housekeepingLogDao: HousekeepingLogDao,
    private val userDao: UserDao,
    private val adminDao: AdminDao
) {

    // =================================================================================
    // --- PANTRY SYNC METHODS ---
    // =================================================================================

    /**
     * Syncs a newly added Pantry item to Firestore
     */
    suspend fun syncNewPantryItem(roomItem: PantryItem, roomLog: PantryLogEntry) = withContext(Dispatchers.IO) {
        try {
            // Add item to Firestore
            val firestoreId = firestoreRepo.addPantryItem(roomItem)

            if (firestoreId != null) {
                // Update local item with Firestore ID
                pantryItemDao.update(roomItem.copy(firestoreId = firestoreId))

                // FIX: Use insert() instead of update() - logs are immutable
                pantryLogDao.insert(roomLog.copy(firestoreId = firestoreId))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Syncs an updated Pantry item to Firestore
     */
    suspend fun syncUpdatedPantryItem(
        cloudItemId: String?,
        roomItem: PantryItem,
        roomLog: PantryLogEntry
    ) = withContext(Dispatchers.IO) {
        try {
            if (cloudItemId != null) {
                // Update existing item in Firestore
                firestoreRepo.updatePantryItem(roomItem.copy(firestoreId = cloudItemId))
            } else {
                // Item doesn't have Firestore ID yet, add it
                val firestoreId = firestoreRepo.addPantryItem(roomItem)
                if (firestoreId != null) {
                    pantryItemDao.update(roomItem.copy(firestoreId = firestoreId))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Syncs a deleted Pantry item to Firestore
     */
    suspend fun syncDeletedPantryItem(cloudItemId: String?, roomLog: PantryLogEntry) = withContext(Dispatchers.IO) {
        try {
            if (cloudItemId != null) {
                // Delete from Firestore
                firestoreRepo.deleteItem("pantry", cloudItemId)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // =================================================================================
    // --- EIM SYNC METHODS ---
    // =================================================================================

    /**
     * Syncs a newly added EIM item to Firestore
     */
    suspend fun syncNewEimItem(roomItem: EIMStationaryItem, roomLog: EIMLogEntry) = withContext(Dispatchers.IO) {
        try {
            val firestoreId = firestoreRepo.addEIMItem(roomItem)

            if (firestoreId != null) {
                eimItemDao.update(roomItem.copy(firestoreId = firestoreId))
                // FIX: Use insertLog() instead of updateLog()
                eimLogDao.insertLog(roomLog.copy(firestoreId = firestoreId))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Syncs an updated EIM item to Firestore
     */
    suspend fun syncUpdatedEimItem(
        cloudItemId: String?,
        roomItem: EIMStationaryItem,
        roomLog: EIMLogEntry
    ) = withContext(Dispatchers.IO) {
        try {
            if (cloudItemId != null) {
                firestoreRepo.updateEIMItem(roomItem.copy(firestoreId = cloudItemId))
            } else {
                val firestoreId = firestoreRepo.addEIMItem(roomItem)
                if (firestoreId != null) {
                    eimItemDao.update(roomItem.copy(firestoreId = firestoreId))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Syncs a deleted EIM item to Firestore
     */
    suspend fun syncDeletedEimItem(cloudItemId: String?, roomLog: EIMLogEntry) = withContext(Dispatchers.IO) {
        try {
            if (cloudItemId != null) {
                firestoreRepo.deleteItem("eim", cloudItemId)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Syncs EIM item quantity update to Firestore
     */
    suspend fun syncEimQuantity(
        cloudItemId: String?,
        newQuantity: Int,
        roomLog: EIMLogEntry
    ) = withContext(Dispatchers.IO) {
        try {
            if (cloudItemId != null) {
                firestoreRepo.updateItemQuantity("eim", cloudItemId, newQuantity)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // =================================================================================
    // --- HOUSEKEEPING SYNC METHODS ---
    // =================================================================================

    /**
     * Syncs a newly added Housekeeping item to Firestore
     */
    suspend fun syncNewHousekeepingItem(roomItem: HousekeepingItem, roomLog: HousekeepingLogEntry) = withContext(Dispatchers.IO) {
        try {
            val firestoreId = firestoreRepo.addHousekeepingItem(roomItem)

            if (firestoreId != null) {
                housekeepingItemDao.update(roomItem.copy(firestoreId = firestoreId))
                // FIX: Use insert() instead of update()
                housekeepingLogDao.insert(roomLog.copy(firestoreId = firestoreId))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Syncs an updated Housekeeping item to Firestore
     */
    suspend fun syncUpdatedHousekeepingItem(
        cloudItemId: String?,
        roomItem: HousekeepingItem,
        roomLog: HousekeepingLogEntry
    ) = withContext(Dispatchers.IO) {
        try {
            if (cloudItemId != null) {
                firestoreRepo.updateHousekeepingItem(roomItem.copy(firestoreId = cloudItemId))
            } else {
                val firestoreId = firestoreRepo.addHousekeepingItem(roomItem)
                if (firestoreId != null) {
                    housekeepingItemDao.update(roomItem.copy(firestoreId = firestoreId))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Syncs a deleted Housekeeping item to Firestore
     */
    suspend fun syncDeletedHousekeepingItem(cloudItemId: String?, roomLog: HousekeepingLogEntry) = withContext(Dispatchers.IO) {
        try {
            if (cloudItemId != null) {
                firestoreRepo.deleteItem("housekeeping", cloudItemId)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Syncs Housekeeping item quantity update to Firestore
     */
    suspend fun syncHousekeepingQuantity(
        cloudItemId: String?,
        newQuantity: Int,
        roomLog: HousekeepingLogEntry
    ) = withContext(Dispatchers.IO) {
        try {
            if (cloudItemId != null) {
                firestoreRepo.updateItemQuantity("housekeeping", cloudItemId, newQuantity)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // =================================================================================
    // --- LEGACY BATCH SYNC METHODS (Original) ---
    // =================================================================================

    suspend fun syncUsers() = withContext(Dispatchers.IO) {
        try {
            val localUsers = userDao.getAllUsers().first()
            // Logic to upload users to Firestore could go here
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun userToMap(user: User): Map<String, Any> {
        return mapOf(
            "username" to user.username,
            "password" to user.password,
            "fullName" to user.fullName,
            "mobileNumber" to user.mobileNumber,
            "email" to user.email,
            "department" to user.department,
            "userType" to user.userType
        )
    }

    suspend fun syncPantryItems() = withContext(Dispatchers.IO) {
        try {
            val localItems = pantryItemDao.getAllItems().first()

            localItems.forEach { item ->
                if (item.firestoreId == null) {
                    val newId = firestoreRepo.addPantryItem(item)
                    if (newId != null) {
                        pantryItemDao.update(item.copy(firestoreId = newId))
                    }
                } else {
                    firestoreRepo.updatePantryItem(item)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun syncPantryLogs() = withContext(Dispatchers.IO) {
        try {
            val unsyncedLogs = pantryLogDao.getAllLogs().first()
            // Upload logic here
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun syncEimItems() = withContext(Dispatchers.IO) {
        try {
            val localItems = eimItemDao.getAllItems().first()
            localItems.forEach { item ->
                if (item.firestoreId == null) {
                    val newId = firestoreRepo.addEIMItem(item)
                    if (newId != null) {
                        eimItemDao.update(item.copy(firestoreId = newId))
                    }
                } else {
                    firestoreRepo.updateEIMItem(item)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun syncEimLogs() = withContext(Dispatchers.IO) {
        try {
            // Logic for EIM logs
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun syncHousekeepingItems() = withContext(Dispatchers.IO) {
        try {
            val localItems = housekeepingItemDao.getAllItems().first()
            localItems.forEach { item ->
                if (item.firestoreId == null) {
                    val newId = firestoreRepo.addHousekeepingItem(item)
                    if (newId != null) {
                        housekeepingItemDao.update(item.copy(firestoreId = newId))
                    }
                } else {
                    firestoreRepo.updateHousekeepingItem(item)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun syncHousekeepingLogs() = withContext(Dispatchers.IO) {
        try {
            // Logic for Housekeeping logs
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}