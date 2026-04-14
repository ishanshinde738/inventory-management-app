package com.example.inventoryapp.ui.features.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.inventoryapp.data.firestore.FirestoreRepository
import com.example.inventoryapp.data.local.AdminDao
import com.example.inventoryapp.data.local.UserDao
import com.example.inventoryapp.data.sync.SyncRepository
import com.example.inventoryapp.data.utils.SessionManager

class AdminViewModelFactory(
    private val adminDao: AdminDao,
    private val userDao: UserDao,
    private val syncRepository: SyncRepository,
    private val firestoreRepository: FirestoreRepository,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AdminViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AdminViewModel(
                adminDao,
                userDao,
                syncRepository,
                firestoreRepository,
                sessionManager
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}