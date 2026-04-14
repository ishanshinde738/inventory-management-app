package com.example.inventoryapp.ui.features.pantry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.inventoryapp.data.firestore.FirestoreRepository
import com.example.inventoryapp.data.local.PantryItemDao
import com.example.inventoryapp.data.local.PantryLogDao
import com.example.inventoryapp.data.sync.SyncRepository

class PantryItemViewModelFactory(
    private val pantryItemDao: PantryItemDao,
    private val pantryLogDao: PantryLogDao,
    private val syncRepository: SyncRepository,
    private val firestoreRepository: FirestoreRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PantryItemViewModel::class.java)) {
            return PantryItemViewModel(pantryItemDao, pantryLogDao, syncRepository, firestoreRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}