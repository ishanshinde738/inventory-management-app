package com.example.inventoryapp.ui.features.eim

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
// --- FIX 1: Import FirestoreRepository and new mapping helpers ---
import com.example.inventoryapp.data.firestore.FirestoreRepository
import com.example.inventoryapp.data.firestore.Item as FirestoreItem
import com.example.inventoryapp.data.firestore.LogEntry as FirestoreLogEntry
import com.example.inventoryapp.data.local.EIMLogDao
import com.example.inventoryapp.data.local.EIMStationaryItemDao
import com.example.inventoryapp.data.model.EIMLogEntry
import com.example.inventoryapp.data.model.EIMStationaryItem
import com.example.inventoryapp.data.sync.SyncRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
// --- FIX: Add combine import ---
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
// --- FIX: Add Calendar import ---
import java.util.Calendar
import java.util.Date
import java.util.Locale

class EIMStationaryItemViewModel(
    private val dao: EIMStationaryItemDao,
    private val logDao: EIMLogDao,
    private val syncRepository: SyncRepository,
    // --- FIX 2: Add FirestoreRepository for the real-time listener ---
    private val firestoreRepository: FirestoreRepository
) : ViewModel() {

    // --- Flows still read from Room DAOs (local-first) ---
    private val _eimItems = dao.getAllItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val eimItems: StateFlow<List<EIMStationaryItem>> = _eimItems

    private val _eimLogEntries = logDao.getAllLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    // Make this private as the public one will be filtered
    private val eimLogEntries: StateFlow<List<EIMLogEntry>> = _eimLogEntries

    // --- START: ADDED FOR MONTH FILTERING (from PantryViewModel) ---
    private val _showCurrentMonthLogs = MutableStateFlow(true)
    val showCurrentMonthLogs: StateFlow<Boolean> = _showCurrentMonthLogs.asStateFlow()

    val filteredEimLogEntries: StateFlow<List<EIMLogEntry>> =
        combine(eimLogEntries, _showCurrentMonthLogs) { logs, showCurrent ->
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


    // --- FIX 3: Add init block for "real-time sync-down" logic ---
    init {
        // --- Listener 1: Sync Items ---
        viewModelScope.launch(Dispatchers.IO) {
            try {
                Log.d("EIMViewModel", "Initializing real-time listener for EIM items...")
                firestoreRepository.getItemsFlow("eim").collect { firestoreItems ->
                    if (firestoreItems.isNotEmpty()) {
                        val roomItems = firestoreItems.map { firestoreItem ->
                            mapFirestoreItemToRoom(firestoreItem)
                        }
                        dao.insertAll(roomItems)
                        Log.d("EIMViewModel", "Synced down ${roomItems.size} EIM items from Firestore.")
                    } else {
                        Log.d("EIMViewModel", "No EIM items found in Firestore.")
                    }
                }
            } catch (e: Exception) {
                Log.e("EIMViewModel", "Failed to initialize Firestore item listener", e)
                _message.value = "Error connecting to cloud item data."
            }
        }

        // --- Listener 2: Sync Logs (This fixes the tracking screen) ---
        viewModelScope.launch(Dispatchers.IO) {
            try {
                Log.d("EIMViewModel", "Initializing real-time listener for EIM logs...")
                firestoreRepository.getLogsFlow("eim").collect { firestoreLogs ->
                    if (firestoreLogs.isNotEmpty()) {
                        val roomLogs = firestoreLogs.mapNotNull { firestoreLog ->
                            mapFirestoreLogToRoom(firestoreLog)
                        }
                        logDao.insertAll(roomLogs)
                        Log.d("EIMViewModel", "Synced down ${roomLogs.size} EIM logs from Firestore.")
                    } else {
                        Log.d("EIMViewModel", "No EIM logs found in Firestore.")
                    }
                }
            } catch (e: Exception) {
                Log.e("EIMViewModel", "Failed to initialize Firestore log listener", e)
                _message.value = "Error connecting to cloud log data."
            }
        }
    }

    /**
     * Helper function to map a Firestore Item to a Room EIMStationaryItem.
     */
    private suspend fun mapFirestoreItemToRoom(firestoreItem: FirestoreItem): EIMStationaryItem {
        // --- THIS IS THE FIX ---
        // Find existing local item by its firestoreId to preserve the local primary key
        val existingItem = firestoreItem.id?.let { dao.getItemByFirestoreId(it) }
        // --- END THE FIX ---

        return EIMStationaryItem(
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
     * Helper function to map a Firestore LogEntry to a Room EIMLogEntry.
     */
    private suspend fun mapFirestoreLogToRoom(firestoreLog: FirestoreLogEntry): EIMLogEntry? {
        if (firestoreLog.id == null) return null // Cannot save a log without a cloud ID

        // Find existing local item by firestoreId to preserve local primary key
        val existingLog = logDao.getLogByFirestoreId(firestoreLog.id)

        // Find the local item ID it's related to
        // This assumes the item (or a record of it) was synced
        val relatedItem = dao.getItemByFirestoreId(firestoreLog.recordId)
        val localRecordId = relatedItem?.id ?: 0 // Default to 0 if item not found (e.g., deleted)

        return EIMLogEntry(
            log_id = existingLog?.log_id ?: 0, // Use 0 to auto-generate if new
            table_name = "eim_stationary_item_table",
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
    // --- END OF NEW FUNCTIONS ---


    private val _newEIMItemName = MutableStateFlow("")
    val newEIMItemName: StateFlow<String> = _newEIMItemName.asStateFlow()

    private val _newEIMItemMrp = MutableStateFlow("")
    val newEIMItemMrp: StateFlow<String> = _newEIMItemMrp.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _lastAddedEIMItemName = MutableStateFlow<String?>(null)
    val lastAddedEIMItemName: StateFlow<String?> = _lastAddedEIMItemName.asStateFlow()

    private val _lastAddedEIMItemMrp = MutableStateFlow<String?>(null)
    val lastAddedEIMItemMrp: StateFlow<String?> = _lastAddedEIMItemMrp.asStateFlow()

    private val _lastAddedEIMItemTimestamp = MutableStateFlow<String?>(null)
    val lastAddedEIMItemTimestamp: StateFlow<String?> = _lastAddedEIMItemTimestamp.asStateFlow()

    private val _selectedEIMItemToModify = MutableStateFlow<EIMStationaryItem?>(null)
    val selectedEIMItemToModify: StateFlow<EIMStationaryItem?> = _selectedEIMItemToModify.asStateFlow()

    private val _modifiedEIMItemName = MutableStateFlow("")
    val modifiedEIMItemName: StateFlow<String> = _modifiedEIMItemName.asStateFlow()

    private val _modifiedEIMItemMrp = MutableStateFlow("")
    val modifiedEIMItemMrp: StateFlow<String> = _modifiedEIMItemMrp.asStateFlow()

    private val _isModifyDropdownExpanded = MutableStateFlow(false)
    val isModifyDropdownExpanded: StateFlow<Boolean> = _isModifyDropdownExpanded.asStateFlow()

    private val _selectedItemNameForModifyDropdown = MutableStateFlow("Select an item")
    val selectedItemNameForModifyDropdown: StateFlow<String> = _selectedItemNameForModifyDropdown.asStateFlow()

    private val _lastModifiedEIMItemName = MutableStateFlow<String?>(null)
    val lastModifiedEIMItemName: StateFlow<String?> = _lastModifiedEIMItemName.asStateFlow()
    private val _lastModifiedEIMItemMrp = MutableStateFlow<String?>(null)
    val lastModifiedEIMItemMrp: StateFlow<String?> = _lastModifiedEIMItemMrp.asStateFlow()
    private val _lastModifiedEIMItemTimestamp = MutableStateFlow<String?>(null)
    val lastModifiedEIMItemTimestamp: StateFlow<String?> = _lastModifiedEIMItemTimestamp.asStateFlow()

    private val _selectedEIMItemToRemove = MutableStateFlow<EIMStationaryItem?>(null)
    val selectedEIMItemToRemove: StateFlow<EIMStationaryItem?> = _selectedEIMItemToRemove.asStateFlow()

    private val _isRemoveDropdownExpanded = MutableStateFlow(false)
    val isRemoveDropdownExpanded: StateFlow<Boolean> = _isRemoveDropdownExpanded.asStateFlow()

    private val _selectedItemNameForRemoveDropdown = MutableStateFlow("Select an item to remove")
    val selectedItemNameForRemoveDropdown: StateFlow<String> = _selectedItemNameForRemoveDropdown.asStateFlow()

    private val _lastRemovedEIMItemName = MutableStateFlow<String?>(null)
    val lastRemovedEIMItemName: StateFlow<String?> = _lastRemovedEIMItemName.asStateFlow()
    private val _lastRemovedEIMItemMrp = MutableStateFlow<String?>(null)
    val lastRemovedEIMItemMrp: StateFlow<String?> = _lastRemovedEIMItemMrp.asStateFlow()
    private val _lastRemovedEIMItemTimestamp = MutableStateFlow<String?>(null)
    val lastRemovedEIMItemTimestamp: StateFlow<String?> = _lastRemovedEIMItemTimestamp.asStateFlow()

    private val _selectedEIMItemToUpdate = MutableStateFlow<EIMStationaryItem?>(null)
    val selectedEIMItemToUpdate: StateFlow<EIMStationaryItem?> = _selectedEIMItemToUpdate.asStateFlow()

    private val _updatedEIMItemQuantity = MutableStateFlow("")
    val updatedEIMItemQuantity: StateFlow<String> = _updatedEIMItemQuantity.asStateFlow()

    private val _isUpdateDropdownExpanded = MutableStateFlow(false)
    val isUpdateDropdownExpanded: StateFlow<Boolean> = _isUpdateDropdownExpanded.asStateFlow()

    private val _selectedItemNameForUpdateDropdown = MutableStateFlow("Select an item to update")
    val selectedItemNameForUpdateDropdown: StateFlow<String> = _selectedItemNameForUpdateDropdown.asStateFlow()

    private val _lastUpdatedEIMItemName = MutableStateFlow<String?>(null)
    val lastUpdatedEIMItemName: StateFlow<String?> = _lastUpdatedEIMItemName.asStateFlow()
    private val _lastUpdatedEIMItemQuantity = MutableStateFlow<String?>(null)
    val lastUpdatedEIMItemQuantity: StateFlow<String?> = _lastUpdatedEIMItemQuantity.asStateFlow()
    private val _lastUpdatedEIMItemMrp = MutableStateFlow<String?>(null)
    val lastUpdatedEIMItemMrp: StateFlow<String?> = _lastUpdatedEIMItemMrp.asStateFlow()
    private val _lastUpdatedEIMItemTimestamp = MutableStateFlow<String?>(null)
    val lastUpdatedEIMItemTimestamp: StateFlow<String?> = _lastUpdatedEIMItemTimestamp.asStateFlow()

    // This is correct, it uses the FULL log list to populate the dropdown
    val uniqueLogItemNames: StateFlow<List<String>> = eimLogEntries.map { logs ->
        logs.map { it.item_name }.distinct().sorted()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _selectedLogEntry = MutableStateFlow<EIMLogEntry?>(null)
    val selectedLogEntry: StateFlow<EIMLogEntry?> = _selectedLogEntry.asStateFlow()

    private val _isLogDropdownExpanded = MutableStateFlow(false)
    val isLogDropdownExpanded: StateFlow<Boolean> = _isLogDropdownExpanded.asStateFlow()

    private val _selectedLogItemNameForDropdown = MutableStateFlow("Select an item to view logs")
    val selectedLogItemNameForDropdown: StateFlow<String> = _selectedLogItemNameForDropdown.asStateFlow()

    private suspend fun logChange(itemId: Int, itemName: String, fieldName: String, oldValue: String?, newValue: String?): EIMLogEntry {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val logEntry = EIMLogEntry(
            table_name = "eim_stationary_item_table",
            record_id = itemId,
            item_name = itemName,
            field_name = fieldName,
            old_value = oldValue,
            new_value = newValue,
            timestamp = timestamp
        )
        logDao.insertLog(logEntry)

        // Retrieve the log we just inserted
        return logDao.getLatestLogByDetails(itemId, fieldName, newValue) ?: logEntry
    }

    fun updateNewEIMItemName(name: String) {
        _newEIMItemName.value = name
        _message.value = null
        _lastAddedEIMItemName.value = null
        _lastAddedEIMItemMrp.value = null
        _lastAddedEIMItemTimestamp.value = null
    }

    fun updateNewEIMItemMrp(mrp: String) {
        if (mrp.matches(Regex("^\\d*\\.?\\d*$"))) {
            _newEIMItemMrp.value = mrp
            _message.value = null
            _lastAddedEIMItemName.value = null
            _lastAddedEIMItemMrp.value = null
            _lastAddedEIMItemTimestamp.value = null
        }
    }

    fun addEIMItem(name: String, mrpString: String) {
        val trimmedName = name.trim()
        val mrp = mrpString.toDoubleOrNull()

        if (trimmedName.isEmpty()) {
            _message.value = "Error: Item Name cannot be empty."
            return
        }
        if (mrp == null || mrp < 0) {
            _message.value = "Error: MRP must be a valid positive number."
            return
        }

        val currentTimestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Write to Room DB first
                val newItem = EIMStationaryItem(
                    name = trimmedName,
                    mrp = mrp,
                    quantity = 0,
                    timestamp = currentTimestamp
                )
                dao.insert(newItem)

                // We need the local ID for the log, so we fetch the item we just inserted
                val insertedItem = dao.getItemByName(trimmedName)
                if (insertedItem != null) {
                    val logMessage = "Item added with MRP: ${String.format("%.2f", mrp)}, Quantity: 0"
                    val roomLog = logChange(insertedItem.id, insertedItem.name, "item_added", null, logMessage)

                    // Call SyncRepository to sync this new item
                    viewModelScope.launch(Dispatchers.IO) {
                        syncRepository.syncNewEimItem(insertedItem, roomLog)
                    }
                }

                launch(Dispatchers.Main) {
                    _message.value = "Success: EIM item '$trimmedName' added with MRP $mrp on $currentTimestamp!"
                    _lastAddedEIMItemName.value = trimmedName
                    _lastAddedEIMItemMrp.value = String.format("%.2f", mrp)
                    _lastAddedEIMItemTimestamp.value = currentTimestamp
                    _newEIMItemName.value = ""
                    _newEIMItemMrp.value = ""
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    _message.value = "Error adding item: ${e.localizedMessage}"
                }
                e.printStackTrace()
            }
        }
    }

    fun loadEIMItemForModification(item: EIMStationaryItem) {
        _selectedEIMItemToModify.value = item
        _modifiedEIMItemName.value = item.name
        _modifiedEIMItemMrp.value = item.mrp?.toString() ?: ""
        _selectedItemNameForModifyDropdown.value = item.name
        toggleModifyDropdown(false)
        _message.value = null
        _lastModifiedEIMItemName.value = null
        _lastModifiedEIMItemMrp.value = null
        _lastModifiedEIMItemTimestamp.value = null
    }

    fun updateModifiedEIMItemName(name: String) {
        _modifiedEIMItemName.value = name
        _message.value = null
        _lastModifiedEIMItemName.value = null
        _lastModifiedEIMItemMrp.value = null
        _lastModifiedEIMItemTimestamp.value = null
    }

    fun updateModifiedEIMItemMrp(mrp: String) {
        if (mrp.matches(Regex("^\\d*\\.?\\d*$"))) {
            _modifiedEIMItemMrp.value = mrp
            _message.value = null
            _lastModifiedEIMItemName.value = null
            _lastModifiedEIMItemMrp.value = null
            _lastModifiedEIMItemTimestamp.value = null
        }
    }

    fun saveModifiedEIMItem() {
        val currentTimestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val currentItem = _selectedEIMItemToModify.value
        val newName = _modifiedEIMItemName.value.trim()
        val newMrp = _modifiedEIMItemMrp.value.toDoubleOrNull()

        if (currentItem == null) {
            _message.value = "Error: No EIM item selected for modification."
            return
        }
        if (newName.isEmpty()) {
            _message.value = "Error: Item Name cannot be empty."
            return
        }
        if (_modifiedEIMItemMrp.value.isNotEmpty() && (newMrp == null || newMrp < 0)) {
            _message.value = "Error: MRP must be a valid positive number or empty."
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Write to Room DB first
                // We keep the original quantity as this screen only modifies name/mrp
                val updatedItem = currentItem.copy(
                    name = newName,
                    mrp = newMrp,
                    timestamp = currentTimestamp
                )
                dao.update(updatedItem)

                val logsToSync = mutableListOf<EIMLogEntry>()
                if (currentItem.name != updatedItem.name) {
                    logsToSync.add(logChange(updatedItem.id, updatedItem.name, "name", currentItem.name, updatedItem.name))
                }
                if (currentItem.mrp != updatedItem.mrp) {
                    logsToSync.add(logChange(updatedItem.id, updatedItem.name, "mrp", currentItem.mrp?.toString() ?: "null", updatedItem.mrp?.toString() ?: "null"))
                }

                // Call SyncRepository to sync updates
                val representativeLog = logsToSync.firstOrNull()
                if (representativeLog != null) {
                    viewModelScope.launch(Dispatchers.IO) {
                        syncRepository.syncUpdatedEimItem(
                            cloudItemId = currentItem.firestoreId,
                            roomItem = updatedItem,
                            roomLog = representativeLog
                        )
                    }
                }

                launch(Dispatchers.Main) {
                    _message.value = "EIM item '${updatedItem.name}' updated successfully!"
                    _lastModifiedEIMItemName.value = updatedItem.name
                    _lastModifiedEIMItemMrp.value = String.format("%.2f", updatedItem.mrp ?: 0.0)
                    _lastModifiedEIMItemTimestamp.value = currentTimestamp
                    clearEIMModificationStates()
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    _message.value = "Error updating EIM item: ${e.localizedMessage}"
                }
                e.printStackTrace()
            }
        }
    }

    fun clearEIMModificationStates() {
        _selectedEIMItemToModify.value = null
        _modifiedEIMItemName.value = ""
        _modifiedEIMItemMrp.value = ""
        _message.value = null
        _selectedItemNameForModifyDropdown.value = "Select an item"
    }

    fun clearLastModifiedEIMItemInfo() {
        _lastModifiedEIMItemName.value = null
        _lastModifiedEIMItemMrp.value = null
        _lastModifiedEIMItemTimestamp.value = null
    }

    fun toggleModifyDropdown(expand: Boolean? = null) {
        _isModifyDropdownExpanded.value = expand ?: !_isModifyDropdownExpanded.value
    }

    fun toggleRemoveDropdown(expand: Boolean? = null) {
        _isRemoveDropdownExpanded.value = expand ?: !_isRemoveDropdownExpanded.value
    }

    fun selectEIMItemForRemoval(item: EIMStationaryItem) {
        _selectedEIMItemToRemove.value = item
        _selectedItemNameForRemoveDropdown.value = item.name
        toggleRemoveDropdown(false)
        _message.value = null
        _lastRemovedEIMItemName.value = null
        _lastRemovedEIMItemMrp.value = null
        _lastRemovedEIMItemTimestamp.value = null
    }

    fun confirmEIMRemoval() {
        val itemToRemove = _selectedEIMItemToRemove.value
        if (itemToRemove != null) {
            deleteEIMItem(itemToRemove)
        } else {
            _message.value = "Error: No EIM item selected for removal."
        }
    }

    fun deleteEIMItem(item: EIMStationaryItem) {
        val currentTimestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Write log to Room first, then delete
                val logMessage = "Item existed with MRP: ${String.format("%.2f", item.mrp ?: 0.0)}, Quantity: ${item.quantity}"
                val roomLog = logChange(item.id, item.name, "item_deleted", logMessage, null)
                dao.delete(item)

                // Call SyncRepository to sync deletion
                viewModelScope.launch(Dispatchers.IO) {
                    syncRepository.syncDeletedEimItem(item.firestoreId, roomLog)
                }

                launch(Dispatchers.Main) {
                    _message.value = "EIM item '${item.name}' removed successfully!"
                    _lastRemovedEIMItemName.value = item.name
                    _lastRemovedEIMItemMrp.value = String.format("%.2f", item.mrp ?: 0.0)
                    _lastRemovedEIMItemTimestamp.value = currentTimestamp
                    clearRemoveEIMStates()
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    _message.value = "Error deleting item: ${e.localizedMessage}"
                }
                e.printStackTrace()
            }
        }
    }

    fun clearRemoveEIMStates() {
        _selectedEIMItemToRemove.value = null
        _selectedItemNameForRemoveDropdown.value = "Select an item to remove"
        _message.value = null
    }

    fun clearLastRemovedEIMItemInfo() {
        _lastRemovedEIMItemName.value = null
        _lastRemovedEIMItemMrp.value = null
        _lastRemovedEIMItemTimestamp.value = null
    }

    fun clearLastUpdatedEIMItemInfo() {
        _lastUpdatedEIMItemName.value = null
        _lastUpdatedEIMItemQuantity.value = null
        _lastUpdatedEIMItemMrp.value = null
        _lastUpdatedEIMItemTimestamp.value = null
    }

    fun loadEIMItemForUpdate(item: EIMStationaryItem) {
        _selectedEIMItemToUpdate.value = item
        _updatedEIMItemQuantity.value = item.quantity.toString()
        _selectedItemNameForUpdateDropdown.value = item.name
        toggleUpdateDropdown(false)
        _message.value = null
        clearLastUpdatedEIMItemInfo()
    }

    fun updateUpdatedEIMItemQuantity(quantity: String) {
        if (quantity.matches(Regex("^\\d*$"))) {
            _updatedEIMItemQuantity.value = quantity
            _message.value = null
            clearLastUpdatedEIMItemInfo()
        }
    }

    fun saveUpdatedEIMItem() {
        val currentTimestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val currentItem = _selectedEIMItemToUpdate.value
        val newQuantity = _updatedEIMItemQuantity.value.toIntOrNull()

        if (currentItem == null) {
            _message.value = "Error: No EIM item selected for update."
            return
        }
        if (newQuantity == null || newQuantity < 0) {
            _message.value = "Error: Quantity must be a valid positive number."
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val oldQuantity = currentItem.quantity
                if (oldQuantity == newQuantity) {
                    launch(Dispatchers.Main) { _message.value = "No change in quantity." }
                    return@launch
                }

                // Write to Room DB first
                val updatedItem = currentItem.copy(quantity = newQuantity, timestamp = currentTimestamp)
                dao.update(updatedItem)
                val roomLog = logChange(currentItem.id, currentItem.name, "quantity", oldQuantity.toString(), newQuantity.toString())

                // Call SyncRepository to sync quantity
                viewModelScope.launch(Dispatchers.IO) {
                    syncRepository.syncEimQuantity(currentItem.firestoreId, newQuantity, roomLog)
                }

                launch(Dispatchers.Main) {
                    _message.value = "Item '${updatedItem.name}' updated successfully!"
                    _lastUpdatedEIMItemName.value = updatedItem.name
                    _lastUpdatedEIMItemQuantity.value = updatedItem.quantity.toString()
                    _lastUpdatedEIMItemMrp.value = String.format("%.2f", updatedItem.mrp ?: 0.0)
                    _lastUpdatedEIMItemTimestamp.value = updatedItem.timestamp

                    clearUpdateStates()
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    _message.value = "Error updating EIM item: ${e.localizedMessage}"
                }
                e.printStackTrace()
            }
        }
    }

    fun clearUpdateStates() {
        _selectedEIMItemToUpdate.value = null
        _updatedEIMItemQuantity.value = ""
        _selectedItemNameForUpdateDropdown.value = "Select an item to update"
        _message.value = null
    }

    fun toggleUpdateDropdown(expand: Boolean? = null) {
        _isUpdateDropdownExpanded.value = expand ?: !_isUpdateDropdownExpanded.value
    }

    fun clearMessage() {
        _message.value = null
    }

    // Functions for EIM Log Tracking
    fun toggleLogDropdown(expand: Boolean? = null) {
        _isLogDropdownExpanded.value = expand ?: !_isLogDropdownExpanded.value
    }

    fun selectLogItemForDisplay(logEntry: EIMLogEntry) {
        _selectedLogEntry.value = logEntry
        _selectedLogItemNameForDropdown.value = "Log for: ${logEntry.item_name} - ${logEntry.timestamp}"
        toggleLogDropdown(false)
    }

    // --- REMOVED getFilteredLogsByItemName() ---
    // The filtering is now done in the UI layer from the combined flow

    // NEW FUNCTION ADDED HERE
    fun getItemsWithinDateRange(startDateStr: String, endDateStr: String): List<EIMStationaryItem> {
        // Input format from DatePicker is "d/M/yyyy"
        val inputFormat = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
        // Timestamp format in the database is "yyyy-MM-dd HH:mm:ss"
        val dbTimestampFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

        return try {
            // Parse the start and end dates from the picker
            val startDate = inputFormat.parse(startDateStr)
            // Set the end date to the end of the day to include all items on that day
            val endDateCalendar = Calendar.getInstance().apply {
                time = inputFormat.parse(endDateStr)!!
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
            }
            val endDate = endDateCalendar.time

            // Filter the list of all items
            eimItems.value.filter { item ->
                // Use Room 'timestamp' field
                item.timestamp?.let { timestamp ->
                    try {
                        val itemDate = dbTimestampFormat.parse(timestamp)
                        // Check if the item's date is not before the start date AND not after the end date
                        itemDate != null && !itemDate.before(startDate) && !itemDate.after(endDate)
                    } catch (e: Exception) {
                        false // Error parsing this item's timestamp
                    }
                } ?: false // If timestamp is null, don't include it
            }
        } catch (e: Exception) {
            // If date parsing fails, return an empty list
            e.printStackTrace()
            emptyList()
        }
    }
}