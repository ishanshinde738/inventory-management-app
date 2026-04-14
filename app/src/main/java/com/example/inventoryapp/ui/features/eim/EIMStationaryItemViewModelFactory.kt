package com.example.inventoryapp.ui.features.eim

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
// --- FIX 1: Import FirestoreRepository ---
import com.example.inventoryapp.data.firestore.FirestoreRepository
import com.example.inventoryapp.data.local.EIMLogDao
import com.example.inventoryapp.data.local.EIMStationaryItemDao
import com.example.inventoryapp.data.sync.SyncRepository

class EIMStationaryItemViewModelFactory(
    private val dao: EIMStationaryItemDao,
    private val logDao: EIMLogDao,
    private val syncRepository: SyncRepository,
    // --- FIX 2: Add FirestoreRepository to the constructor ---
    private val firestoreRepository: FirestoreRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EIMStationaryItemViewModel::class.java)) {
            // --- FIX 3: Pass all dependencies to the ViewModel ---
            return EIMStationaryItemViewModel(dao, logDao, syncRepository, firestoreRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}