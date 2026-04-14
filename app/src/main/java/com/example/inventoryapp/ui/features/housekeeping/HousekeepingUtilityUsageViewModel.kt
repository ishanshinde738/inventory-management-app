package com.example.inventoryapp.ui.features.housekeeping

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventoryapp.data.local.AppDatabase
import com.example.inventoryapp.data.model.HousekeepingItem
import com.example.inventoryapp.data.local.UtilityUsageEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HousekeepingUtilityUsageViewModel(application: Application) : AndroidViewModel(application) {

    private val housekeepingItemDao = AppDatabase.getDatabase(application).housekeepingItemDao()
    private val utilityUsageDao = AppDatabase.getDatabase(application).utilityUsageDao()

    // All housekeeping items for dropdown
    private val _housekeepingItems = MutableStateFlow<List<HousekeepingItem>>(emptyList())
    val housekeepingItems: StateFlow<List<HousekeepingItem>> = _housekeepingItems.asStateFlow()

    // Selected item state
    private val _selectedItem = MutableStateFlow<HousekeepingItem?>(null)
    val selectedItem: StateFlow<HousekeepingItem?> = _selectedItem.asStateFlow()

    // Dropdown state
    private val _isDropdownExpanded = MutableStateFlow(false)
    val isDropdownExpanded: StateFlow<Boolean> = _isDropdownExpanded.asStateFlow()

    private val _selectedItemNameForDropdown = MutableStateFlow("Select Item")
    val selectedItemNameForDropdown: StateFlow<String> = _selectedItemNameForDropdown.asStateFlow()

    // Usage quantity input
    private val _usageQuantity = MutableStateFlow("")
    val usageQuantity: StateFlow<String> = _usageQuantity.asStateFlow()

    // Returnable status
    private val _isReturnable = MutableStateFlow(false)
    val isReturnable: StateFlow<Boolean> = _isReturnable.asStateFlow()

    // Last updated entry result
    private val _lastUpdatedEntry = MutableStateFlow<UtilityUsageEntry?>(null)
    val lastUpdatedEntry: StateFlow<UtilityUsageEntry?> = _lastUpdatedEntry.asStateFlow()

    // Message for Snackbar
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    // Loading state
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadHousekeepingItems()
        loadLastEntry()
    }

    // Load all housekeeping items
    private fun loadHousekeepingItems() {
        viewModelScope.launch {
            housekeepingItemDao.getAllItems().collect { items ->
                _housekeepingItems.value = items
            }
        }
    }

    // Load last updated entry for result display
    private fun loadLastEntry() {
        viewModelScope.launch {
            val lastEntry = utilityUsageDao.getLastEntryByDepartment("Housekeeping")
            _lastUpdatedEntry.value = lastEntry
        }
    }

    // Toggle dropdown
    fun toggleDropdown(expanded: Boolean? = null) {
        _isDropdownExpanded.value = expanded ?: !_isDropdownExpanded.value
    }

    // Load selected item for usage
    fun loadItemForUsage(item: HousekeepingItem) {
        _selectedItem.value = item
        _selectedItemNameForDropdown.value = item.name
        _isDropdownExpanded.value = false
        _usageQuantity.value = ""
        _isReturnable.value = false
    }

    // Update usage quantity input
    fun updateUsageQuantity(quantity: String) {
        // Only allow positive integers
        if (quantity.isEmpty() || quantity.all { it.isDigit() }) {
            _usageQuantity.value = quantity
        }
    }

    // Toggle returnable status
    fun toggleReturnableStatus(returnable: Boolean) {
        _isReturnable.value = returnable
    }

    // Process utility usage
    fun processUtilityUsage() {
        val item = _selectedItem.value
        val quantityStr = _usageQuantity.value

        // Validation
        if (item == null) {
            _message.value = "Please select an item"
            return
        }

        if (quantityStr.isBlank()) {
            _message.value = "Please enter usage quantity"
            return
        }

        val usedQty = quantityStr.toIntOrNull()
        if (usedQty == null || usedQty <= 0) {
            _message.value = "Please enter a valid positive quantity"
            return
        }

        if (usedQty > item.quantity) {
            _message.value = "Insufficient stock! Available: ${item.quantity}"
            return
        }

        viewModelScope.launch {
            try {
                _isLoading.value = true

                // Calculate values
                val mrp = item.mrp ?: 0.0
                val previousQuantity = item.quantity
                val previousCumulativeValue = previousQuantity * mrp

                val updatedQuantity: Int
                val updatedCumulativeValue: Double

                if (_isReturnable.value) {
                    // Returnable: Don't subtract from main inventory yet
                    // Just store the entry for tracking
                    updatedQuantity = previousQuantity // No change to main inventory
                    updatedCumulativeValue = previousCumulativeValue // No change

                    _message.value = "✅ ${usedQty} units of ${item.name} marked as returnable"
                } else {
                    // Non-returnable: Subtract immediately from main inventory
                    updatedQuantity = previousQuantity - usedQty
                    updatedCumulativeValue = updatedQuantity * mrp

                    // Update the housekeeping item
                    val updatedItem = item.copy(quantity = updatedQuantity)
                    housekeepingItemDao.update(updatedItem)

                    _message.value = "✅ ${usedQty} units of ${item.name} used (Non-returnable)"
                }

                // Create utility usage entry
                val usageEntry = UtilityUsageEntry(
                    itemId = item.id,
                    itemName = item.name,
                    departmentType = "Housekeeping",
                    previousQuantity = previousQuantity,
                    previousCumulativeValue = previousCumulativeValue,
                    usedQuantity = usedQty,
                    mrp = mrp,
                    updatedQuantity = updatedQuantity,
                    updatedCumulativeValue = updatedCumulativeValue,
                    isReturnable = _isReturnable.value,
                    isReturned = false,
                    timestamp = System.currentTimeMillis()
                )

                // Insert usage entry
                utilityUsageDao.insert(usageEntry)

                // Reload last entry for result display
                loadLastEntry()

                // Clear form
                clearForm()

            } catch (e: Exception) {
                _message.value = "Error: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Return a returnable item
    fun returnItem(entryId: Long) {
        viewModelScope.launch {
            try {
                _isLoading.value = true

                val entry = utilityUsageDao.getEntryById(entryId)
                if (entry == null) {
                    _message.value = "Entry not found"
                    return@launch
                }

                if (!entry.isReturnable) {
                    _message.value = "This item is non-returnable"
                    return@launch
                }

                if (entry.isReturned) {
                    _message.value = "Item already returned"
                    return@launch
                }

                // Get the current housekeeping item
                val currentItem = housekeepingItemDao.getItemById(entry.itemId)
                if (currentItem == null) {
                    _message.value = "Item not found in inventory"
                    return@launch
                }

                // Add the quantity back to inventory
                val newQuantity = currentItem.quantity + entry.usedQuantity
                val updatedItem = currentItem.copy(quantity = newQuantity)
                housekeepingItemDao.update(updatedItem)

                // Mark entry as returned
                utilityUsageDao.markAsReturned(entryId)

                _message.value = "✅ ${entry.usedQuantity} units of ${entry.itemName} returned successfully"

                // Reload last entry
                loadLastEntry()

            } catch (e: Exception) {
                _message.value = "Error returning item: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Clear form
    fun clearForm() {
        _selectedItem.value = null
        _selectedItemNameForDropdown.value = "Select Item"
        _usageQuantity.value = ""
        _isReturnable.value = false
    }

    // Clear message
    fun clearMessage() {
        _message.value = null
    }

    // Clear last updated entry
    fun clearLastUpdatedEntry() {
        _lastUpdatedEntry.value = null
    }
}
