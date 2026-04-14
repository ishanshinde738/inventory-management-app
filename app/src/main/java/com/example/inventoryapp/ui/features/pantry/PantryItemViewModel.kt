package com.example.inventoryapp.ui.features.pantry

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.inventoryapp.data.firestore.FirestoreRepository
import com.example.inventoryapp.data.firestore.Item as FirestoreItem
import com.example.inventoryapp.data.firestore.LogEntry as FirestoreLogEntry
import com.example.inventoryapp.data.local.PantryItemDao
import com.example.inventoryapp.data.local.PantryLogDao
import com.example.inventoryapp.data.model.PantryItem
import com.example.inventoryapp.data.model.PantryLogEntry
import com.example.inventoryapp.data.sync.SyncRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
// --- FIX: Added missing import ---
import java.util.Calendar
// --------------------------------
import java.util.*

class PantryItemViewModel(
    private val pantryItemDao: PantryItemDao,
    private val pantryLogDao: PantryLogDao,
    private val syncRepository: SyncRepository,
    private val firestoreRepository: FirestoreRepository
) : ViewModel() {

    // --- GENERAL ---
    val pantryItems: StateFlow<List<PantryItem>> = pantryItemDao.getAllItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    private val pantryLogEntries: StateFlow<List<PantryLogEntry>> = pantryLogDao.getAllLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trackedItemNames: StateFlow<List<String>> = pantryLogEntries
        .map { logs -> logs.map { it.item_name }.distinct().sorted() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _showCurrentMonthLogs = MutableStateFlow(true)
    val showCurrentMonthLogs: StateFlow<Boolean> = _showCurrentMonthLogs.asStateFlow()

    val filteredPantryLogEntries: StateFlow<List<PantryLogEntry>> =
        combine(pantryLogEntries, _showCurrentMonthLogs) { logs, showCurrent ->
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


    init {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                Log.d("PantryViewModel", "Initializing real-time listener for Pantry items...")
                firestoreRepository.getItemsFlow("pantry").collect { firestoreItems ->
                    if (firestoreItems.isNotEmpty()) {
                        val allLocalItems = pantryItems.first()
                        val roomItems = firestoreItems.map { firestoreItem ->
                            mapFirestoreItemToRoom(firestoreItem, allLocalItems)
                        }
                        pantryItemDao.insertAll(roomItems)
                        Log.d("PantryViewModel", "Synced down ${roomItems.size} Pantry items from Firestore.")
                    } else {
                        Log.d("PantryViewModel", "No Pantry items found in Firestore.")
                    }
                }
            } catch (e: Exception) {
                Log.e("PantryViewModel", "Failed to initialize Firestore item listener", e)
                _message.value = "Error connecting to cloud item data."
            }
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                Log.d("PantryViewModel", "Initializing real-time listener for Pantry logs...")
                firestoreRepository.getLogsFlow("pantry").collect { firestoreLogs ->
                    if (firestoreLogs.isNotEmpty()) {
                        val roomLogs = firestoreLogs.mapNotNull { firestoreLog ->
                            mapFirestoreLogToRoom(firestoreLog)
                        }
                        pantryLogDao.insertAll(roomLogs)
                        Log.d("PantryViewModel", "Synced down ${roomLogs.size} Pantry logs from Firestore.")
                    } else {
                        Log.d("PantryViewModel", "No Pantry logs found in Firestore.")
                    }
                }
            } catch (e: Exception) {
                Log.e("PantryViewModel", "Failed to initialize Firestore log listener", e)
                _message.value = "Error connecting to cloud log data."
            }
        }
    }

    private suspend fun mapFirestoreItemToRoom(firestoreItem: FirestoreItem, localItems: List<PantryItem>): PantryItem {
        val existingItem = firestoreItem.id?.let { pantryItemDao.getItemByFirestoreId(it) }

        return PantryItem(
            id = existingItem?.id ?: 0,
            name = firestoreItem.name,
            quantity = firestoreItem.quantity,
            mrp = firestoreItem.mrp,
            firestoreId = firestoreItem.id,
            expiryDate = existingItem?.expiryDate,
            timestamp = existingItem?.timestamp ?: SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(
                firestoreItem.lastUpdated?.toDate() ?: Date()
            )
        )
    }

    private suspend fun mapFirestoreLogToRoom(firestoreLog: FirestoreLogEntry): PantryLogEntry? {
        if (firestoreLog.id == null) return null

        val existingLog = pantryLogDao.getLogByFirestoreId(firestoreLog.id)
        val relatedItem = pantryItemDao.getItemByFirestoreId(firestoreLog.recordId)
        val localRecordId = relatedItem?.id ?: 0

        return PantryLogEntry(
            log_id = existingLog?.log_id ?: 0,
            table_name = "pantry_item_table",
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

    // --- ADDING ---
    val predefinedItems = listOf("Coffee", "Tea", "Sugar", "Milk", "Biscuits", "Snacks")
    val subcategories = listOf("Beverages", "Dairy", "Dry Goods", "Perishables")

    private val _addItemName = MutableStateFlow("")
    val addItemName: StateFlow<String> = _addItemName.asStateFlow()

    private val _addItemSubcategory = MutableStateFlow("")
    val addItemSubcategory: StateFlow<String> = _addItemSubcategory.asStateFlow()

    private val _addItemQuantity = MutableStateFlow("")
    val addItemQuantity: StateFlow<String> = _addItemQuantity.asStateFlow()

    private val _addItemMrp = MutableStateFlow("")
    val addItemMrp: StateFlow<String> = _addItemMrp.asStateFlow()

    private val _addItemExpiryDate = MutableStateFlow("")
    val addItemExpiryDate: StateFlow<String> = _addItemExpiryDate.asStateFlow()

    private val _lastAddedItemName = MutableStateFlow<String?>(null)
    val lastAddedItemName: StateFlow<String?> = _lastAddedItemName.asStateFlow()

    private val _lastAddedItemMrp = MutableStateFlow<String?>(null)
    val lastAddedItemMrp: StateFlow<String?> = _lastAddedItemMrp.asStateFlow()

    private val _lastAddedItemTimestamp = MutableStateFlow<String?>(null)
    val lastAddedItemTimestamp: StateFlow<String?> = _lastAddedItemTimestamp.asStateFlow()

    // --- MODIFYING ---
    private val _selectedItemToModify = MutableStateFlow<PantryItem?>(null)
    val selectedItemToModify: StateFlow<PantryItem?> = _selectedItemToModify.asStateFlow()
    private val _modifiedItemName = MutableStateFlow("")
    val modifiedItemName: StateFlow<String> = _modifiedItemName.asStateFlow()
    private val _modifiedItemQuantity = MutableStateFlow("")
    val modifiedItemQuantity: StateFlow<String> = _modifiedItemQuantity.asStateFlow()
    private val _modifiedItemMrp = MutableStateFlow("")
    val modifiedItemMrp: StateFlow<String> = _modifiedItemMrp.asStateFlow()
    private val _isModifyDropdownExpanded = MutableStateFlow(false)
    val isModifyDropdownExpanded: StateFlow<Boolean> = _isModifyDropdownExpanded.asStateFlow()
    private val _selectedItemNameForModifyDropdown = MutableStateFlow("Select an item to modify")
    val selectedItemNameForModifyDropdown: StateFlow<String> = _selectedItemNameForModifyDropdown.asStateFlow()
    private val _lastModifiedItemName = MutableStateFlow<String?>(null)
    val lastModifiedItemName: StateFlow<String?> = _lastModifiedItemName.asStateFlow()
    private val _lastModifiedItemMrp = MutableStateFlow<String?>(null)
    val lastModifiedItemMrp: StateFlow<String?> = _lastModifiedItemMrp.asStateFlow()
    private val _lastModifiedItemTimestamp = MutableStateFlow<String?>(null)
    val lastModifiedItemTimestamp: StateFlow<String?> = _lastModifiedItemTimestamp.asStateFlow()

    // --- UPDATING ---
    private val _selectedItemToUpdate = MutableStateFlow<PantryItem?>(null)
    val selectedItemToUpdate: StateFlow<PantryItem?> = _selectedItemToUpdate.asStateFlow()
    private val _updatedQuantity = MutableStateFlow("")
    val updatedQuantity: StateFlow<String> = _updatedQuantity.asStateFlow()
    private val _isUpdateDropdownExpanded = MutableStateFlow(false)
    val isUpdateDropdownExpanded: StateFlow<Boolean> = _isUpdateDropdownExpanded.asStateFlow()
    private val _selectedItemNameForUpdateDropdown = MutableStateFlow("Select an item to update")
    val selectedItemNameForUpdateDropdown: StateFlow<String> = _selectedItemNameForUpdateDropdown.asStateFlow()

    private val _perishedQuantity = MutableStateFlow("")
    val perishedQuantity: StateFlow<String> = _perishedQuantity.asStateFlow()

    // --- START: New States for Update Screen ---
    private val _updatedItemMrp = MutableStateFlow("")
    val updatedItemMrp: StateFlow<String> = _updatedItemMrp.asStateFlow()

    private val _updatedItemExpiryDate = MutableStateFlow("")
    val updatedItemExpiryDate: StateFlow<String> = _updatedItemExpiryDate.asStateFlow()
    // --- END: New States for Update Screen ---


    fun onPerishedQuantityChanged(qty: String) {
        if (qty.isEmpty() || qty.all { it.isDigit() }) {
            _perishedQuantity.value = qty
        }
    }

    // --- REMOVING ---
    private val _selectedItemToRemove = MutableStateFlow<PantryItem?>(null)
    val selectedItemToRemove: StateFlow<PantryItem?> = _selectedItemToRemove.asStateFlow()
    private val _isRemoveDropdownExpanded = MutableStateFlow(false)
    val isRemoveDropdownExpanded: StateFlow<Boolean> = _isRemoveDropdownExpanded.asStateFlow()
    private val _selectedItemNameForRemoveDropdown = MutableStateFlow("Select an item to remove")
    val selectedItemNameForRemoveDropdown: StateFlow<String> = _selectedItemNameForRemoveDropdown.asStateFlow()

    // --- HELPERS ---
    private suspend fun logChange(itemId: Int, itemName: String, fieldName: String, oldValue: String?, newValue: String?): PantryLogEntry {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val log = PantryLogEntry(
            record_id = itemId,
            item_name = itemName,
            field_name = fieldName,
            old_value = oldValue,
            new_value = newValue,
            timestamp = timestamp
        )
        pantryLogDao.insert(log)
        return pantryLogDao.getLatestLogByDetails(itemId, fieldName, newValue) ?: log
    }
    fun clearMessage() { _message.value = null }

    // --- ADD FUNCTIONS ---
    fun updateAddItemName(name: String) { _addItemName.value = name }
    fun updateAddItemSubcategory(subcategory: String) { _addItemSubcategory.value = subcategory }
    fun updateAddItemQuantity(quantity: String) { _addItemQuantity.value = quantity }
    fun updateAddItemMrp(mrp: String) { _addItemMrp.value = mrp }
    fun updateAddItemExpiryDate(date: String) { _addItemExpiryDate.value = date }

    fun submitNewPantryItemWithMrp() {
        val name = _addItemName.value
        val subcategory = _addItemSubcategory.value

        // --- CHANGE: Remove fields from Add screen ---
        val quantity = 0
        val mrp: Double? = null
        val expiryDate: String? = null
        // --- END CHANGE ---

        if (name.isBlank() || subcategory.isBlank()) {
            _message.value = "Please select an item and subcategory."
            return
        }

        // --- REMOVED: Validation for quantity and expiry date ---

        viewModelScope.launch(Dispatchers.IO) {
            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
            val finalItemName = "$name ($subcategory)"

            val newItem = PantryItem(
                name = finalItemName,
                quantity = quantity, // Will be 0
                mrp = mrp,         // Will be null
                timestamp = timestamp,
                expiryDate = expiryDate  // Will be null
            )

            try {
                pantryItemDao.insert(newItem)
            } catch (e: Exception) {
                launch(Dispatchers.Main) { _message.value = "Error: An item with this name already exists." }
                return@launch
            }

            val insertedItem = pantryItemDao.getItemByName(finalItemName)
            if (insertedItem == null) {
                launch(Dispatchers.Main) { _message.value = "Error: Item could not be saved." }
                return@launch
            }

            // --- CHANGE: Simplified log message ---
            val newLogValue = "Item Registered: $finalItemName"
            val roomLog = logChange(insertedItem.id, finalItemName, "item_added", null, newLogValue)
            // --- END CHANGE ---

            viewModelScope.launch(Dispatchers.IO) {
                syncRepository.syncNewPantryItem(insertedItem, roomLog)
            }

            launch(Dispatchers.Main) {
                _message.value = "Item '$finalItemName' added!";
                _lastAddedItemName.value = finalItemName;
                // --- CHANGE: Set MRP to "N/A" ---
                _lastAddedItemMrp.value = "N/A";
                // --- END CHANGE ---
                _lastAddedItemTimestamp.value = timestamp
                _addItemName.value = ""; _addItemQuantity.value = ""; _addItemMrp.value = ""; _addItemSubcategory.value = ""
                _addItemExpiryDate.value = ""
            }
        }
    }

    // --- MODIFY FUNCTIONS ---
    fun updateModifiedItemName(name: String) { _modifiedItemName.value = name }
    fun updateModifiedItemQuantity(quantity: String) { _modifiedItemQuantity.value = quantity }
    fun updateModifiedItemMrp(mrp: String) { _modifiedItemMrp.value = mrp }
    fun toggleModifyDropdown(isExpanded: Boolean? = null) { _isModifyDropdownExpanded.value = isExpanded ?: !_isModifyDropdownExpanded.value }

    fun loadItemForModification(item: PantryItem) {
        _selectedItemToModify.value = item; _modifiedItemName.value = item.name; _modifiedItemQuantity.value = item.quantity.toString()
        _modifiedItemMrp.value = item.mrp?.toString() ?: ""; _selectedItemNameForModifyDropdown.value = item.name; toggleModifyDropdown(false)
    }

    fun saveModifiedItem() {
        val originalItem = _selectedItemToModify.value ?: return
        val newName = _modifiedItemName.value.trim(); val newQuantity = _modifiedItemQuantity.value.toIntOrNull(); val newMrp = _modifiedItemMrp.value.toDoubleOrNull()
        if (newName.isBlank() || newQuantity == null || newQuantity < 0) { _message.value = "Error: Name and a valid quantity are required."; return }

        viewModelScope.launch(Dispatchers.IO) {
            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
            val updatedItem = originalItem.copy(name = newName, quantity = newQuantity, mrp = newMrp, timestamp = timestamp)

            pantryItemDao.update(updatedItem)

            val logsToSync = mutableListOf<PantryLogEntry>()
            if (originalItem.name != newName) {
                logsToSync.add(logChange(originalItem.id, newName, "name", originalItem.name, newName))
            }
            if (originalItem.quantity != newQuantity) {
                logsToSync.add(logChange(originalItem.id, newName, "quantity", originalItem.quantity.toString(), newQuantity.toString()))
            }
            if (originalItem.mrp != newMrp) {
                logsToSync.add(logChange(originalItem.id, newName, "mrp", originalItem.mrp?.toString(), newMrp?.toString()))
            }
            // Note: Expiry date modification is not included here.

            val representativeLog = logsToSync.firstOrNull()

            if (representativeLog != null) {
                viewModelScope.launch(Dispatchers.IO) {
                    syncRepository.syncUpdatedPantryItem(
                        cloudItemId = originalItem.firestoreId,
                        roomItem = updatedItem,
                        roomLog = representativeLog
                    )
                }
            }

            launch(Dispatchers.Main) {
                _message.value = "Item '$newName' updated!"; _lastModifiedItemName.value = newName
                _lastModifiedItemMrp.value = newMrp?.toString() ?: "N/A"; _lastModifiedItemTimestamp.value = timestamp; clearModificationStates()
            }
        }
    }

    fun clearModificationStates() {
        _selectedItemToModify.value = null; _modifiedItemName.value = ""; _modifiedItemQuantity.value = ""; _modifiedItemMrp.value = ""; _selectedItemNameForModifyDropdown.value = "Select an item to modify"
    }
    fun clearLastModifiedItemInfo() { _lastModifiedItemName.value = null; _lastModifiedItemMrp.value = null; _lastModifiedItemTimestamp.value = null }

    // --- UPDATE FUNCTIONS ---
    fun toggleUpdateDropdown(expand: Boolean? = null) { _isUpdateDropdownExpanded.value = expand ?: !_isUpdateDropdownExpanded.value }

    fun loadItemForUpdate(item: PantryItem) {
        _selectedItemToUpdate.value = item; _updatedQuantity.value = item.quantity.toString(); _selectedItemNameForUpdateDropdown.value = item.name; toggleUpdateDropdown(false)
        _perishedQuantity.value = ""
        // --- START: Load new states ---
        _updatedItemMrp.value = item.mrp?.toString() ?: ""
        _updatedItemExpiryDate.value = item.expiryDate ?: ""
        // --- END: Load new states ---
    }

    fun updateUpdatedItemQuantity(quantity: String) { if (quantity.matches(Regex("^\\d*$"))) { _updatedQuantity.value = quantity } }

    // --- START: New state update functions ---
    fun updateUpdatedItemMrp(mrp: String) { if (mrp.matches(Regex("^\\d*\\.?\\d*$"))) { _updatedItemMrp.value = mrp } }
    fun updateUpdatedItemExpiryDate(date: String) { _updatedItemExpiryDate.value = date }
    // --- END: New state update functions ---

    fun saveUpdatedItem() {
        val currentItem = _selectedItemToUpdate.value ?: return
        val newQuantity = _updatedQuantity.value.toIntOrNull()

        // --- START: Read new states ---
        val newMrp = _updatedItemMrp.value.toDoubleOrNull()
        val newExpiryDate = _updatedItemExpiryDate.value.trim().let { if (it.isBlank()) null else it }
        // --- END: Read new states ---

        if (newQuantity == null || newQuantity < 0) { _message.value = "Error: Quantity must be a valid number."; return }

        // --- START: New validation ---
        if (newExpiryDate != null && !newExpiryDate.matches(Regex("^\\d{2}/\\d{2}/\\d{4}$"))) {
            _message.value = "Expiry Date must be in DD/MM/YYYY format or left blank."
            return
        }
        // --- END: New validation ---

        viewModelScope.launch(Dispatchers.IO) {
            val oldQuantity = currentItem.quantity
            val logsToSync = mutableListOf<PantryLogEntry>()

            // --- START: Consolidate all log generation ---
            val perishedQty = _perishedQuantity.value.toIntOrNull() ?: 0
            if (perishedQty > 0) {
                val cost = perishedQty * (newMrp ?: currentItem.mrp ?: 0.0)
                logsToSync.add(logChange(currentItem.id, currentItem.name, "perished", "Qty: $perishedQty", "Cost: $cost"))
            }

            if (oldQuantity != newQuantity) {
                logsToSync.add(logChange(currentItem.id, currentItem.name, "quantity", oldQuantity.toString(), newQuantity.toString()))
            }
            if (currentItem.mrp != newMrp) {
                logsToSync.add(logChange(currentItem.id, currentItem.name, "mrp", currentItem.mrp?.toString(), newMrp?.toString()))
            }
            if (currentItem.expiryDate != newExpiryDate) {
                logsToSync.add(logChange(currentItem.id, currentItem.name, "expiry_date", currentItem.expiryDate, newExpiryDate))
            }
            // --- END: Consolidate all log generation ---


            // Check if any change was actually made
            if (logsToSync.isEmpty()) {
                launch(Dispatchers.Main) { _message.value = "No changes detected." }
                return@launch
            }

            // --- CHANGE: Update copy() to include new fields ---
            val updatedItem = currentItem.copy(
                quantity = newQuantity,
                mrp = newMrp,
                expiryDate = newExpiryDate,
                timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
            )
            pantryItemDao.update(updatedItem)

            // --- CHANGE: Use syncUpdatedPantryItem instead of syncPantryQuantity ---
            val representativeLog = logsToSync.first()
            viewModelScope.launch(Dispatchers.IO) {
                syncRepository.syncUpdatedPantryItem(
                    cloudItemId = currentItem.firestoreId,
                    roomItem = updatedItem,
                    roomLog = representativeLog
                )
            }
            // --- END CHANGE ---

            launch(Dispatchers.Main) { _message.value = "Item '${currentItem.name}' updated."; clearUpdateStates() }
        }
    }

    fun clearUpdateStates() {
        _selectedItemToUpdate.value = null; _updatedQuantity.value = ""; _selectedItemNameForUpdateDropdown.value = "Select an item to update"
        _perishedQuantity.value = ""
        // --- START: Clear new states ---
        _updatedItemMrp.value = ""
        _updatedItemExpiryDate.value = ""
        // --- END: Clear new states ---
    }

    // --- REMOVE/DELETE FUNCTIONS ---
    fun toggleRemoveDropdown(expand: Boolean? = null) { _isRemoveDropdownExpanded.value = expand ?: !_isRemoveDropdownExpanded.value }

    fun selectItemForRemoval(item: PantryItem) {
        _selectedItemToRemove.value = item; _selectedItemNameForRemoveDropdown.value = item.name; toggleRemoveDropdown(false)
    }

    fun confirmRemoval() {
        val itemToRemove = _selectedItemToRemove.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val logDetails = "Name: ${itemToRemove.name}, Qty: ${itemToRemove.quantity}, MRP: ${itemToRemove.mrp ?: "N/A"}"
            val roomLog = logChange(itemToRemove.id, itemToRemove.name, "item_deleted", logDetails, null)
            pantryItemDao.delete(itemToRemove)

            viewModelScope.launch(Dispatchers.IO) {
                syncRepository.syncDeletedPantryItem(itemToRemove.firestoreId, roomLog)
            }

            launch(Dispatchers.Main) { _message.value = "'${itemToRemove.name}' has been removed."; clearRemoveStates() }
        }
    }

    fun clearRemoveStates() { _selectedItemToRemove.value = null; _selectedItemNameForRemoveDropdown.value = "Select an item to remove" }

    fun deleteItem(item: PantryItem) {
        viewModelScope.launch(Dispatchers.IO) {
            val logDetails = "Name: ${item.name}, Qty: ${item.quantity}, MRP: ${item.mrp ?: "N/A"}"
            val roomLog = logChange(item.id, item.name, "item_deleted", logDetails, null)
            pantryItemDao.delete(item)

            viewModelScope.launch(Dispatchers.IO) {
                syncRepository.syncDeletedPantryItem(item.firestoreId, roomLog)
            }

            launch(Dispatchers.Main) {
                _message.value = "Item '${item.name}' was deleted."
            }
        }
    }

    // --- START: Request 1 (Added missing function) ---
    fun getItemsWithinDateRange(startDateStr: String, endDateStr: String): List<PantryItem> {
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

            pantryItems.value.filter { item ->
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
    // --- END: Request 1 ---
}