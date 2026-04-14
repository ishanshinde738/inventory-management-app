// com.example.inventoryapp/AuthViewModelFactory.kt
package com.example.inventoryapp.ui.features.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.inventoryapp.data.firestore.FirestoreRepository
import com.example.inventoryapp.data.local.UserDao
import com.example.inventoryapp.data.sync.SyncRepository
// --- FIX 1: Import SessionManager ---
import com.example.inventoryapp.data.utils.SessionManager

class AuthViewModelFactory(
    private val userDao: UserDao,
    private val syncRepository: SyncRepository,
    private val firestoreRepository: FirestoreRepository,
    // --- FIX 2: Add SessionManager to the constructor ---
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            // --- FIX 3: Pass all dependencies to ViewModel ---
            return AuthViewModel(userDao, syncRepository, firestoreRepository, sessionManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}