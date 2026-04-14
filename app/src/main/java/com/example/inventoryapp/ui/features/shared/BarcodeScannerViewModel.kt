// com.example.inventoryapp/BarcodeScannerViewModel.kt
package com.example.inventoryapp.ui.features.shared

import androidx.lifecycle.ViewModel
import com.example.inventoryapp.data.model.ScannedItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class BarcodeScannerViewModel : ViewModel() {

    // StateFlow to hold the list of scanned items
    private val _scannedItems = MutableStateFlow<List<ScannedItem>>(emptyList())
    val scannedItems: StateFlow<List<ScannedItem>> = _scannedItems.asStateFlow()

    // State for any error messages
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Function to add a new scanned item to the list
    fun addScannedItem(content: String) {
        _errorMessage.value = null // Clear any previous errors
        val newItem = ScannedItem.parseFromBarcodeContent(content)
        _scannedItems.value = _scannedItems.value + newItem
    }

    // Function to clear all scanned items (optional)
    fun clearScannedItems() {
        _scannedItems.value = emptyList()
    }

    // Function to set an error message
    fun setErrorMessage(message: String) {
        _errorMessage.value = message
    }
}