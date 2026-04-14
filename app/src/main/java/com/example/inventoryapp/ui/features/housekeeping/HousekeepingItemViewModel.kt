package com.example.inventoryapp.ui.features.housekeeping

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
// --- FIX 1: Import FirestoreRepository and mapping helpers ---
import com.example.inventoryapp.data.firestore.FirestoreRepository
import com.example.inventoryapp.data.firestore.Item as FirestoreItem
import com.example.inventoryapp.data.firestore.LogEntry as FirestoreLogEntry
import com.example.inventoryapp.data.local.HousekeepingItemDao
import com.example.inventoryapp.data.local.HousekeepingLogDao
import com.example.inventoryapp.data.model.HousekeepingItem
import com.example.inventoryapp.data.model.HousekeepingLogEntry
import com.example.inventoryapp.data.sync.SyncRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
// --- FIX: Add Calendar import ---
import java.util.Calendar
import java.util.*

class HousekeepingItemViewModel(
    private val dao: HousekeepingItemDao,
    private val logDao: HousekeepingLogDao,
    private val syncRepository: SyncRepository,
    // --- FIX 2: Add FirestoreRepository ---
    private val firestoreRepository: FirestoreRepository
) : ViewModel() {

    // --- Core Data & Logs (Read from local Room DB) ---
    val housekeepingItems: StateFlow<List<HousekeepingItem>> = dao.getAllItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Make this private as the public one will be filtered
    private val housekeepingLogEntries: StateFlow<List<HousekeepingLogEntry>> = logDao.getAllLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // This is correct, it uses the FULL log list to populate the dropdown
    val trackedItemNames: StateFlow<List<String>> = housekeepingLogEntries
        .map { logs -> logs.map { it.item_name }.distinct().sorted() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- START: ADDED FOR MONTH FILTERING (from PantryViewModel) ---
    private val _showCurrentMonthLogs = MutableStateFlow(true)
    val showCurrentMonthLogs: StateFlow<Boolean> = _showCurrentMonthLogs.asStateFlow()

    val filteredHousekeepingLogEntries: StateFlow<List<HousekeepingLogEntry>> =
        combine(housekeepingLogEntries, _showCurrentMonthLogs) { logs, showCurrent ->
            val currentMonthFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())
            val currentMonthKey = currentMonthFormat.format(Date())

            logs.filter {
                val logMonthKey = try {
                    val logDate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).parse(it.timestamp)
                    currentMonthFormat.format(logDate ?: Date())
                } catch (e: Exception) {
                    null
                }

                if (showCurrent) {
                    logMonthKey == currentMonthKey
                } else {
                    logMonthKey != currentMonthKey
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun toggleLogTimeframe() {
        _showCurrentMonthLogs.value = !_showCurrentMonthLogs.value
    }
    // --- END: ADDED FOR MONTH FILTERING ---

    // --- FIX 3: Add init block for real-time listeners ---
    init {
        // --- Listener 1: Sync Items ---
        viewModelScope.launch(Dispatchers.IO) {
            try {
                Log.d("HousekeepingViewModel", "Initializing real-time listener for Housekeeping items...")
                firestoreRepository.getItemsFlow("housekeeping").collect { firestoreItems ->
                    if (firestoreItems.isNotEmpty()) {
                        val roomItems = firestoreItems.map { firestoreItem ->
                            mapFirestoreItemToRoom(firestoreItem)
                        }
                        dao.insertAll(roomItems)
                        Log.d("HousekeepingViewModel", "Synced down ${roomItems.size} Housekeeping items from Firestore.")
                    } else {
                        Log.d("HousekeepingViewModel", "No Housekeeping items found in Firestore.")
                    }
                }
            } catch (e: Exception) {
                Log.e("HousekeepingViewModel", "Failed to initialize Firestore item listener", e)
                _message.value = "Error connecting to cloud item data."
            }
        }

        // --- Listener 2: Sync Logs (This fixes the tracking screen) ---
        viewModelScope.launch(Dispatchers.IO) {
            try {
                Log.d("HousekeepingViewModel", "Initializing real-time listener for Housekeeping logs...")
                firestoreRepository.getLogsFlow("housekeeping").collect { firestoreLogs ->
                    if (firestoreLogs.isNotEmpty()) {
                        val roomLogs = firestoreLogs.mapNotNull { firestoreLog ->
                            mapFirestoreLogToRoom(firestoreLog)
                        }
                        logDao.insertAll(roomLogs)
                        Log.d("HousekeepingViewModel", "Synced down ${roomLogs.size} Housekeeping logs from Firestore.")
                    } else {
                        Log.d("HousekeepingViewModel", "No Housekeeping logs found in Firestore.")
                    }
                }
            } catch (e: Exception) {
                Log.e("HousekeepingViewModel", "Failed to initialize Firestore log listener", e)
                _message.value = "Error connecting to cloud log data."
            }
        }
    }

    /**
     * Helper function to map a Firestore Item to a Room HousekeepingItem.
     */
    private suspend fun mapFirestoreItemToRoom(firestoreItem: FirestoreItem): HousekeepingItem {
        val existingItem = firestoreItem.id?.let { dao.getItemByFirestoreId(it) }

        return HousekeepingItem(
            id = existingItem?.id ?: 0, // Use 0 to auto-generate if new
            name = firestoreItem.name,
            quantity = firestoreItem.quantity,
            mrp = firestoreItem.mrp,
            firestoreId = firestoreItem.id,
            timestamp = existingItem?.timestamp ?: SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(
                firestoreItem.lastUpdated?.toDate() ?: Date()
            )
        )
    }

    /**
     * Helper function to map a Firestore LogEntry to a Room HousekeepingLogEntry.
     */
    private suspend fun mapFirestoreLogToRoom(firestoreLog: FirestoreLogEntry): HousekeepingLogEntry? {
        if (firestoreLog.id == null) return null // Cannot save a log without a cloud ID

        val existingLog = logDao.getLogByFirestoreId(firestoreLog.id)

        val relatedItem = dao.getItemByFirestoreId(firestoreLog.recordId)
        val localRecordId = relatedItem?.id ?: 0 // Default to 0 if item not found

        return HousekeepingLogEntry(
            id = existingLog?.id ?: 0, // Use 0 to auto-generate if new
            record_id = localRecordId,
            item_name = firestoreLog.itemName,
            field_name = firestoreLog.fieldName,
            old_value = firestoreLog.oldValue,
            new_value = firestoreLog.newValue,
            timestamp = firestoreLog.timestamp?.toDate()?.let {
                SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(it)
            } ?: SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
            firestoreId = firestoreLog.id
        )
    }
    // --- END FIX 3 ---

    // --- General Message State ---
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    // --- Add Item States ---
    private val _newHousekeepingItemName = MutableStateFlow("")
    val newHousekeepingItemName: StateFlow<String> = _newHousekeepingItemName.asStateFlow()

    private val _newHousekeepingItemMrp = MutableStateFlow("")
    val newHousekeepingItemMrp: StateFlow<String> = _newHousekeepingItemMrp.asStateFlow()

    private val _lastAddedHousekeepingItemName = MutableStateFlow<String?>(null)
    val lastAddedHousekeepingItemName: StateFlow<String?> = _lastAddedHousekeepingItemName.asStateFlow()

    private val _lastAddedHousekeepingItemMrp = MutableStateFlow<String?>(null)
    val lastAddedHousekeepingItemMrp: StateFlow<String?> = _lastAddedHousekeepingItemMrp.asStateFlow()

    // --- Modify Item States ---
    private val _selectedHousekeepingItemToModify = MutableStateFlow<HousekeepingItem?>(null)
    val selectedHousekeepingItemToModify: StateFlow<HousekeepingItem?> = _selectedHousekeepingItemToModify.asStateFlow()

    private val _modifiedHousekeepingItemName = MutableStateFlow("")
    val modifiedHousekeepingItemName: StateFlow<String> = _modifiedHousekeepingItemName.asStateFlow()

    private val _modifiedHousekeepingItemQuantity = MutableStateFlow("")
    val modifiedHousekeepingItemQuantity: StateFlow<String> = _modifiedHousekeepingItemQuantity.asStateFlow()

    private val _modifiedHousekeepingItemMrp = MutableStateFlow("")
    val modifiedHousekeepingItemMrp: StateFlow<String> = _modifiedHousekeepingItemMrp.asStateFlow()

    private val _isModifyDropdownExpanded = MutableStateFlow(false)
    val isModifyDropdownExpanded: StateFlow<Boolean> = _isModifyDropdownExpanded.asStateFlow()

    private val _selectedItemNameForModifyDropdown = MutableStateFlow("Select an item")
    val selectedItemNameForModifyDropdown: StateFlow<String> = _selectedItemNameForModifyDropdown.asStateFlow()

    private val _lastModifiedHousekeepingItemName = MutableStateFlow<String?>(null)
    val lastModifiedHousekeepingItemName: StateFlow<String?> = _lastModifiedHousekeepingItemName.asStateFlow()

    private val _lastModifiedHousekeepingItemMrp = MutableStateFlow<String?>(null)
    val lastModifiedHousekeepingItemMrp: StateFlow<String?> = _lastModifiedHousekeepingItemMrp.asStateFlow()

    private val _lastModifiedHousekeepingItemTimestamp = MutableStateFlow<String?>(null)
    val lastModifiedHousekeepingItemTimestamp: StateFlow<String?> = _lastModifiedHousekeepingItemTimestamp.asStateFlow()

    // --- Remove Item States ---
    private val _selectedHousekeepingItemToRemove = MutableStateFlow<HousekeepingItem?>(null)
    val selectedHousekeepingItemToRemove: StateFlow<HousekeepingItem?> = _selectedHousekeepingItemToRemove.asStateFlow()

    private val _isRemoveDropdownExpanded = MutableStateFlow(false)
    val isRemoveDropdownExpanded: StateFlow<Boolean> = _isRemoveDropdownExpanded.asStateFlow()

    private val _selectedItemNameForRemoveDropdown = MutableStateFlow("Select an item to remove")
    val selectedItemNameForRemoveDropdown: StateFlow<String> = _selectedItemNameForRemoveDropdown.asStateFlow()

    private val _lastRemovedHousekeepingItemName = MutableStateFlow<String?>(null)
    val lastRemovedHousekeepingItemName: StateFlow<String?> = _lastRemovedHousekeepingItemName.asStateFlow()

    private val _lastRemovedHousekeepingItemMrp = MutableStateFlow<String?>(null)
    val lastRemovedHousekeepingItemMrp: StateFlow<String?> = _lastRemovedHousekeepingItemMrp.asStateFlow()

    private val _lastRemovedHousekeepingItemTimestamp = MutableStateFlow<String?>(null)
    val lastRemovedHousekeepingItemTimestamp: StateFlow<String?> = _lastRemovedHousekeepingItemTimestamp.asStateFlow()

    // --- Item Update States ---
    private val _selectedItemToUpdate = MutableStateFlow<HousekeepingItem?>(null)
    val selectedItemToUpdate: StateFlow<HousekeepingItem?> = _selectedItemToUpdate.asStateFlow()

    private val _updatedQuantity = MutableStateFlow("")
    val updatedQuantity: StateFlow<String> = _updatedQuantity.asStateFlow()

    private val _isUpdateDropdownExpanded = MutableStateFlow(false)
    val isUpdateDropdownExpanded: StateFlow<Boolean> = _isUpdateDropdownExpanded.asStateFlow()

    private val _selectedItemNameForUpdateDropdown = MutableStateFlow("Select item to update")
    val selectedItemNameForUpdateDropdown: StateFlow<String> = _selectedItemNameForUpdateDropdown.asStateFlow()

    // --- Helper Functions ---
    private suspend fun logChange(itemId: Int, itemName: String, fieldName: String, oldValue: String?, newValue: String?): HousekeepingLogEntry {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val log = HousekeepingLogEntry(
            record_id = itemId,
            item_name = itemName,
            field_name = fieldName,
            old_value = oldValue,
            new_value = newValue,
            timestamp = timestamp
        )
        logDao.insert(log)

        // Retrieve the log we just inserted
        return logDao.getLatestLogByDetails(itemId, fieldName, newValue) ?: log
    }

    fun clearMessage() {
        _message.value = null
    }

    // --- ADD ITEM FUNCTIONS ---
    fun updateNewHousekeepingItemName(name: String) {
        _newHousekeepingItemName.value = name
    }

    fun updateNewHousekeepingItemMrp(mrp: String) {
        if (mrp.matches(Regex("^\\d*\\.?\\d*$"))) {
            _newHousekeepingItemMrp.value = mrp
        }
    }

    fun addHousekeepingItem(name: String, mrpString: String) {
        val trimmedName = name.trim()
        val mrp = mrpString.toDoubleOrNull()

        if (trimmedName.isEmpty()) {
            _message.value = "Error: Item Name is required."
            return
        }

        if (mrp == null || mrp < 0) {
            _message.value = "Error: Valid MRP is required."
            return
        }

        val currentTimestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Write to Room DB first
                val newItem = HousekeepingItem(
                    name = trimmedName,
                    quantity = 0,
                    mrp = mrp,
                    timestamp = currentTimestamp
                )
                dao.insert(newItem)

                // Log the addition
                val insertedItem = dao.getItemByName(trimmedName)
                if (insertedItem != null) {
                    val logMessage = "Item added with MRP: ${String.format("%.2f", mrp)}, Quantity: 0"
                    val roomLog = logChange(insertedItem.id, insertedItem.name, "item_added", null, logMessage)

                    // Call SyncRepository to sync this new item
                    viewModelScope.launch(Dispatchers.IO) {
                        syncRepository.syncNewHousekeepingItem(insertedItem, roomLog)
                    }
                }

                launch(Dispatchers.Main) {
                    _message.value = "Success: '$trimmedName' added."
                    _lastAddedHousekeepingItemName.value = trimmedName
                    _lastAddedHousekeepingItemMrp.value = String.format("%.2f", mrp)
                    _newHousekeepingItemName.value = ""
                    _newHousekeepingItemMrp.value = ""
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    _message.value = "Error: An item with this name already exists."
                }
            }
        }
    }

    // --- MODIFY ITEM FUNCTIONS ---
    fun loadHousekeepingItemForModification(item: HousekeepingItem) {
        _selectedHousekeepingItemToModify.value = item
        _modifiedHousekeepingItemName.value = item.name
        _modifiedHousekeepingItemQuantity.value = item.quantity.toString()
        _modifiedHousekeepingItemMrp.value = item.mrp?.toString() ?: ""
        _selectedItemNameForModifyDropdown.value = item.name
        toggleModifyDropdown(false)
    }

    fun updateModifiedHousekeepingItemName(name: String) {
        _modifiedHousekeepingItemName.value = name
    }

    fun updateModifiedHousekeepingItemQuantity(quantity: String) {
        if (quantity.matches(Regex("^\\d*$"))) {
            _modifiedHousekeepingItemQuantity.value = quantity
        }
    }

    fun updateModifiedHousekeepingItemMrp(mrp: String) {
        if (mrp.matches(Regex("^\\d*\\.?\\d*$"))) {
            _modifiedHousekeepingItemMrp.value = mrp
        }
    }

    fun saveModifiedHousekeepingItem() {
        val currentItem = _selectedHousekeepingItemToModify.value
        val newName = _modifiedHousekeepingItemName.value.trim()
        val newQuantity = _modifiedHousekeepingItemQuantity.value.toIntOrNull()
        val newMrp = _modifiedHousekeepingItemMrp.value.toDoubleOrNull()

        if (currentItem == null) {
            _message.value = "Error: No item selected."
            return
        }

        if (newName.isEmpty()) {
            _message.value = "Error: Name is required."
            return
        }

        if (newQuantity == null || newQuantity < 0) {
            _message.value = "Error: Valid quantity is required."
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Write to Room DB first
                val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                val updatedItem = currentItem.copy(
                    name = newName,
                    quantity = newQuantity,
                    mrp = newMrp,
                    timestamp = timestamp
                )
                dao.update(updatedItem)

                // Log changes
                val logsToSync = mutableListOf<HousekeepingLogEntry>()
                if (currentItem.name != newName) {
                    logsToSync.add(logChange(currentItem.id, newName, "name", currentItem.name, newName))
                }
                if (currentItem.quantity != newQuantity) {
                    logsToSync.add(logChange(currentItem.id, newName, "quantity", currentItem.quantity.toString(), newQuantity.toString()))
                }
                if (currentItem.mrp != newMrp) {
                    logsToSync.add(logChange(currentItem.id, newName, "mrp", currentItem.mrp?.toString(), newMrp?.toString()))
                }

                // Call SyncRepository to sync updates
                val representativeLog = logsToSync.firstOrNull()
                if (representativeLog != null) {
                    viewModelScope.launch(Dispatchers.IO) {
                        syncRepository.syncUpdatedHousekeepingItem(
                            cloudItemId = currentItem.firestoreId,
                            roomItem = updatedItem,
                            roomLog = representativeLog
                        )
                    }
                }

                launch(Dispatchers.Main) {
                    _message.value = "Item modified successfully!"
                    _lastModifiedHousekeepingItemName.value = updatedItem.name
                    _lastModifiedHousekeepingItemMrp.value = String.format("%.2f", updatedItem.mrp ?: 0.0)
                    _lastModifiedHousekeepingItemTimestamp.value = updatedItem.timestamp
                    clearHousekeepingModificationStates()
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    _message.value = "Error: Failed to modify item. Name may already exist."
                }
            }
        }
    }

    fun clearHousekeepingModificationStates() {
        _selectedHousekeepingItemToModify.value = null
        _modifiedHousekeepingItemName.value = ""
        _modifiedHousekeepingItemQuantity.value = ""
        _modifiedHousekeepingItemMrp.value = ""
        _selectedItemNameForModifyDropdown.value = "Select an item"
    }

    fun clearLastModifiedHousekeepingItemInfo() {
        _lastModifiedHousekeepingItemName.value = null
        _lastModifiedHousekeepingItemMrp.value = null
        _lastModifiedHousekeepingItemTimestamp.value = null
    }

    fun toggleModifyDropdown(expand: Boolean? = null) {
        _isModifyDropdownExpanded.value = expand ?: !_isModifyDropdownExpanded.value
    }

    // --- REMOVE ITEM FUNCTIONS ---
    fun toggleRemoveDropdown(expand: Boolean? = null) {
        _isRemoveDropdownExpanded.value = expand ?: !_isRemoveDropdownExpanded.value
    }

    fun selectHousekeepingItemForRemoval(item: HousekeepingItem) {
        _selectedHousekeepingItemToRemove.value = item
        _selectedItemNameForRemoveDropdown.value = item.name
        toggleRemoveDropdown(false)
    }

    fun confirmHousekeepingRemoval() {
        val itemToRemove = _selectedHousekeepingItemToRemove.value ?: return

        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Write log to Room first, then delete
                val logMessage = "Item existed with MRP: ${String.format("%.2f", itemToRemove.mrp ?: 0.0)}, Quantity: ${itemToRemove.quantity}"
                val roomLog = logChange(
                    itemToRemove.id,
                    itemToRemove.name,
                    "item_deleted",
                    logMessage,
                    null
                )
                dao.delete(itemToRemove)

                // Call SyncRepository to sync deletion
                viewModelScope.launch(Dispatchers.IO) {
                    syncRepository.syncDeletedHousekeepingItem(itemToRemove.firestoreId, roomLog)
                }

                launch(Dispatchers.Main) {
                    _message.value = "'${itemToRemove.name}' removed!"
                    _lastRemovedHousekeepingItemName.value = itemToRemove.name
                    _lastRemovedHousekeepingItemMrp.value = String.format("%.2f", itemToRemove.mrp ?: 0.0)
                    _lastRemovedHousekeepingItemTimestamp.value = itemToRemove.timestamp
                    clearRemoveHousekeepingStates()
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    _message.value = "Error: Failed to remove item."
                }
            }
        }
    }

    fun clearRemoveHousekeepingStates() {
        _selectedHousekeepingItemToRemove.value = null
        _selectedItemNameForRemoveDropdown.value = "Select an item to remove"
    }

    fun clearLastRemovedHousekeepingItemInfo() {
        _lastRemovedHousekeepingItemName.value = null
        _lastRemovedHousekeepingItemMrp.value = null
        // --- FIX 4: Corrected variable name ---
        _lastRemovedHousekeepingItemTimestamp.value = null
    }

    // --- ITEM UPDATE FUNCTIONS ---
    fun toggleUpdateDropdown(expand: Boolean? = null) {
        _isUpdateDropdownExpanded.value = expand ?: !_isUpdateDropdownExpanded.value
    }

    fun loadItemForUpdate(item: HousekeepingItem) {
        _selectedItemToUpdate.value = item
        _updatedQuantity.value = item.quantity.toString()
        _selectedItemNameForUpdateDropdown.value = item.name
        toggleUpdateDropdown(false)
    }

    fun updateUpdatedItemQuantity(quantity: String) {
        if (quantity.matches(Regex("^\\d*$"))) {
            _updatedQuantity.value = quantity
        }
    }

    fun saveUpdatedItem() {
        val currentItem = _selectedItemToUpdate.value ?: return
        val newQuantity = _updatedQuantity.value.toIntOrNull()

        if (newQuantity == null || newQuantity < 0) {
            _message.value = "Error: Invalid quantity."
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val oldQuantity = currentItem.quantity
                if (oldQuantity != newQuantity) {
                    // Write to Room DB first
                    val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                    val updatedItem = currentItem.copy(
                        quantity = newQuantity,
                        timestamp = timestamp
                    )
                    dao.update(updatedItem)
                    val roomLog = logChange(currentItem.id, currentItem.name, "quantity", oldQuantity.toString(), newQuantity.toString())

                    // Call SyncRepository to sync quantity
                    viewModelScope.launch(Dispatchers.IO) {
                        syncRepository.syncHousekeepingQuantity(currentItem.firestoreId, newQuantity, roomLog)
                    }

                    launch(Dispatchers.Main) {
                        _message.value = "Quantity updated for '${currentItem.name}'."
                        clearUpdateStates()
                    }
                } else {
                    launch(Dispatchers.Main) {
                        _message.value = "No change in quantity."
                    }
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    _message.value = "Error: Failed to update quantity."
                }
            }
        }
    }

    fun clearUpdateStates() {
        _selectedItemToUpdate.value = null
        _updatedQuantity.value = ""
        _selectedItemNameForUpdateDropdown.value = "Select item to update"
    }

    // --- REPORTING FUNCTION ---
    fun getItemsWithinDateRange(startDateStr: String, endDateStr: String): List<HousekeepingItem> {
        val inputFormat = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
        val dbFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

        return try {
            val startDate = inputFormat.parse(startDateStr)
            val endCalendar = Calendar.getInstance().apply {
                time = inputFormat.parse(endDateStr)!!
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
            }
            val endDate = endCalendar.time

            housekeepingItems.value.filter { item ->
                item.timestamp?.let { timestamp ->
                    try {
                        val itemDate = dbFormat.parse(timestamp)
                        itemDate != null && !itemDate.before(startDate) && !itemDate.after(endDate)
                    } catch (e: Exception) {
                        false
                    }
                } ?: false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // --- TRACKING FUNCTIONS ---
    // --- REMOVED getFilteredLogsByItemName() ---
    // The filtering is now done in the UI layer from the combined flow
}