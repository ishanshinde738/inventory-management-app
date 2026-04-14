// com.example.inventoryapp/HousekeepingItemViewModelFactory.kt
package com.example.inventoryapp.ui.features.housekeeping

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
// --- FIX 1: Import FirestoreRepository ---
import com.example.inventoryapp.data.firestore.FirestoreRepository
import com.example.inventoryapp.data.local.HousekeepingItemDao
import com.example.inventoryapp.data.local.HousekeepingLogDao
import com.example.inventoryapp.data.sync.SyncRepository

class HousekeepingItemViewModelFactory(
    private val dao: HousekeepingItemDao,
    private val logDao: HousekeepingLogDao,
    private val syncRepository: SyncRepository,
    // --- FIX 2: Add FirestoreRepository to the constructor ---
    private val firestoreRepository: FirestoreRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HousekeepingItemViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            // --- FIX 3: Pass all dependencies to the ViewModel ---
            return HousekeepingItemViewModel(dao, logDao, syncRepository, firestoreRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}