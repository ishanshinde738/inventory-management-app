package com.example.inventoryapp.ui.features.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventoryapp.data.local.UserDao
import com.example.inventoryapp.data.local.AdminDao
import com.example.inventoryapp.data.model.User
import com.example.inventoryapp.data.sync.SyncRepository
import com.example.inventoryapp.data.firestore.FirestoreRepository
import com.example.inventoryapp.data.utils.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val adminDao: AdminDao,
    private val userDao: UserDao,
    private val syncRepository: SyncRepository,
    private val firestoreRepository: FirestoreRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    // --- Admin Login State ---
    private val _adminUsername = MutableStateFlow("")
    val adminUsername: StateFlow<String> = _adminUsername.asStateFlow()

    private val _adminPassword = MutableStateFlow("")
    val adminPassword: StateFlow<String> = _adminPassword.asStateFlow()

    private val _isAdminPasswordVisible = MutableStateFlow(false)
    val isAdminPasswordVisible: StateFlow<Boolean> = _isAdminPasswordVisible.asStateFlow()

    private val _adminMessage = MutableStateFlow<String?>(null)
    val adminMessage: StateFlow<String?> = _adminMessage.asStateFlow()

    private val _isAdminLoggedIn = MutableStateFlow(false)
    val isAdminLoggedIn: StateFlow<Boolean> = _isAdminLoggedIn.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // --- NEW: User Management State ---
    val allUsers: StateFlow<List<User>> = userDao.getAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedUser = MutableStateFlow<User?>(null)
    val selectedUser: StateFlow<User?> = _selectedUser.asStateFlow()

    // --- NEW: Modify User Form States ---
    private val _modifiedUserFullName = MutableStateFlow("")
    val modifiedUserFullName: StateFlow<String> = _modifiedUserFullName.asStateFlow()

    private val _modifiedUsername = MutableStateFlow("")
    val modifiedUsername: StateFlow<String> = _modifiedUsername.asStateFlow()

    private val _modifiedPassword = MutableStateFlow("")
    val modifiedPassword: StateFlow<String> = _modifiedPassword.asStateFlow()

    private val _modifiedMobileNumber = MutableStateFlow("")
    val modifiedMobileNumber: StateFlow<String> = _modifiedMobileNumber.asStateFlow()

    private val _modifiedEmailId = MutableStateFlow("")
    val modifiedEmailId: StateFlow<String> = _modifiedEmailId.asStateFlow()

    private val _modifiedDepartment = MutableStateFlow("")
    val modifiedDepartment: StateFlow<String> = _modifiedDepartment.asStateFlow()

    // --- Login Actions ---
    fun onAdminUsernameChange(newValue: String) {
        _adminUsername.value = newValue
    }

    fun onAdminPasswordChange(newValue: String) {
        _adminPassword.value = newValue
    }

    fun toggleAdminPasswordVisibility() {
        _isAdminPasswordVisible.value = !_isAdminPasswordVisible.value
    }

    fun clearMessage() {
        _adminMessage.value = null
    }

    fun login() {
        val username = _adminUsername.value
        val password = _adminPassword.value

        if (username.isBlank() || password.isBlank()) {
            _adminMessage.value = "Please enter username and password"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            val adminUser = userDao.getUser(username, password, "Admin")

            if (adminUser != null && adminUser.userType == "ADMIN") {
                sessionManager.saveUserSession(adminUser)
                _isAdminLoggedIn.value = true
                _adminMessage.value = "Login Success"
            } else {
                _adminMessage.value = "Invalid Admin Credentials"
            }
            _isLoading.value = false
        }
    }

    // --- Registration Actions ---
    fun registerAdmin(username: String, pass: String, confirmPass: String, fullName: String, mobile: String, email: String, key: String) {
        if (username.isBlank() || pass.isBlank() || fullName.isBlank()) {
            _adminMessage.value = "All fields are required"
            return
        }
        if (pass != confirmPass) {
            _adminMessage.value = "Passwords do not match"
            return
        }
        if (key != "Anand@123") {
            _adminMessage.value = "Invalid Developer Key"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            val existingUser = userDao.getUserByUsername(username)

            if (existingUser != null) {
                _adminMessage.value = "Username already exists!"
            } else {
                val adminUser = User(
                    username = username,
                    password = pass,
                    fullName = fullName,
                    mobileNumber = mobile,
                    email = email,
                    department = "Admin",
                    userType = "ADMIN"
                )
                userDao.insertUser(adminUser)
                sessionManager.saveUserSession(adminUser)
                _adminMessage.value = "Admin Registered Successfully"
            }
            _isLoading.value = false
        }
    }

    // --- NEW: User Management Functions ---

    fun selectUser(user: User) {
        _selectedUser.value = user
        _modifiedUserFullName.value = user.fullName
        _modifiedUsername.value = user.username
        _modifiedPassword.value = user.password
        _modifiedMobileNumber.value = user.mobileNumber
        _modifiedEmailId.value = user.email
        _modifiedDepartment.value = user.department
    }

    fun clearSelectedUser() {
        _selectedUser.value = null
        _modifiedUserFullName.value = ""
        _modifiedUsername.value = ""
        _modifiedPassword.value = ""
        _modifiedMobileNumber.value = ""
        _modifiedEmailId.value = ""
        _modifiedDepartment.value = ""
    }

    // --- NEW: Modify User State Update Functions ---

    fun onModifiedUserNameChange(name: String) {
        _modifiedUserFullName.value = name
    }

    fun onModifiedUsernameChange(username: String) {
        _modifiedUsername.value = username
    }

    fun onModifiedPasswordChange(password: String) {
        _modifiedPassword.value = password
    }

    fun onModifiedMobileNumberChange(mobile: String) {
        _modifiedMobileNumber.value = mobile
    }

    fun onModifiedEmailIdChange(email: String) {
        _modifiedEmailId.value = email
    }

    fun onModifiedDepartmentChange(department: String) {
        _modifiedDepartment.value = department
    }

    // --- NEW: Update User Function ---

    fun updateUser() {
        val currentUser = _selectedUser.value ?: run {
            _adminMessage.value = "No user selected"
            return
        }

        val newFullName = _modifiedUserFullName.value.trim()
        val newUsername = _modifiedUsername.value.trim()
        val newPassword = _modifiedPassword.value.trim()
        val newMobile = _modifiedMobileNumber.value.trim()
        val newEmail = _modifiedEmailId.value.trim()
        val newDepartment = _modifiedDepartment.value.trim()

        if (newFullName.isBlank() || newUsername.isBlank() || newPassword.isBlank()) {
            _adminMessage.value = "Name, Username, and Password are required"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true

            val updatedUser = currentUser.copy(
                fullName = newFullName,
                username = newUsername,
                password = newPassword,
                mobileNumber = newMobile,
                email = newEmail,
                department = newDepartment
            )

            userDao.updateUser(updatedUser)
            _adminMessage.value = "User updated successfully"
            clearSelectedUser()

            _isLoading.value = false
        }
    }

    // --- FIXED: Delete User Function ---
    fun deleteUser(user: User) {
        viewModelScope.launch {
            try {
                _isLoading.value = true

                // Delete from local database
                userDao.deleteUser(user)

                // CRITICAL FIX: Clear selected user IMMEDIATELY to prevent UI crash
                clearSelectedUser()

                _adminMessage.value = "User '${user.username}' deleted successfully"
            } catch (e: Exception) {
                _adminMessage.value = "Error deleting user: ${e.message}"
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Add user functionality for UserStatusScreen
    fun addUser(user: User) {
        viewModelScope.launch {
            userDao.insertUser(user)
            _adminMessage.value = "User added successfully"
        }
    }
}