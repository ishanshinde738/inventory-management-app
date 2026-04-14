package com.example.inventoryapp.ui.features.auth

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventoryapp.data.local.UserDao
import com.example.inventoryapp.data.sync.SyncRepository
import com.example.inventoryapp.data.firestore.FirestoreRepository
import com.example.inventoryapp.data.utils.SessionManager
import com.example.inventoryapp.data.model.User as RoomUser
import com.example.inventoryapp.data.firestore.User as FirestoreUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val userDao: UserDao,
    private val syncRepository: SyncRepository,
    private val firestoreRepository: FirestoreRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    // --- Login State ---
    private val _username = MutableStateFlow("")
    val username: StateFlow<String> = _username.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _isPasswordVisible = MutableStateFlow(false)
    val isPasswordVisible: StateFlow<Boolean> = _isPasswordVisible.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // --- Registration State ---
    private val _regDepartment = MutableStateFlow("")
    val regDepartment: StateFlow<String> = _regDepartment.asStateFlow()

    // --- Session State ---
    private val _currentSession = MutableStateFlow<RoomUser?>(null)
    val currentSession: StateFlow<RoomUser?> = _currentSession.asStateFlow()

    // --- Alias for currentUser (used by OfficeInventoryMainMenu) ---
    val currentUser: StateFlow<RoomUser?> = _currentSession

    init {
        viewModelScope.launch {
            _currentSession.value = sessionManager.getUserSession()
        }
    }

    // --- Actions ---
    fun onUsernameChange(newValue: String) {
        _username.value = newValue
    }

    fun onPasswordChange(newValue: String) {
        _password.value = newValue
    }

    fun togglePasswordVisibility() {
        _isPasswordVisible.value = !_isPasswordVisible.value
    }

    fun clearMessage() {
        _message.value = null
    }

    fun updateRegDepartment(dept: String) {
        _regDepartment.value = dept
    }

    // ===== FIXED LOGIN FUNCTION WITH CLOUD FALLBACK =====
    fun login(department: String) {
        Log.d("AUTH_DEBUG", "Login called: username=${_username.value}, dept=$department")

        val user = _username.value.trim()
        val pass = _password.value.trim()

        if (user.isBlank() || pass.isBlank()) {
            _message.value = "Please enter username and password"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            try {
                // STEP 1: Try local database first (faster)
                Log.d("AUTH_DEBUG", "Checking local database...")
                var localUser = userDao.getUser(user, pass, department)

                if (localUser != null) {
                    // Success - user found locally
                    sessionManager.saveUserSession(localUser)
                    _currentSession.value = localUser
                    _message.value = "Login Success"
                    Log.d("AUTH_DEBUG", "Login successful (local) for user: ${localUser.fullName}")
                } else {
                    // STEP 2: User not found locally, try Firestore
                    Log.d("AUTH_DEBUG", "User not found locally, checking Firestore...")

                    try {
                        val firestoreUser = firestoreRepository.authenticateUserByUsername(user)

                        if (firestoreUser != null && firestoreUser.password == pass) {
                            // Check department match (case-insensitive)
                            if (firestoreUser.department.equals(department, ignoreCase = true)) {
                                // Convert Firestore User to Room User
                                val roomUser = RoomUser(
                                    id = 0, // Will auto-generate
                                    username = firestoreUser.username,
                                    password = firestoreUser.password,
                                    fullName = firestoreUser.fullName,
                                    mobileNumber = firestoreUser.mobileNumber,
                                    email = firestoreUser.email,
                                    department = firestoreUser.department,
                                    userType = firestoreUser.userType
                                )

                                // Save to local database for future offline access
                                userDao.insertUser(roomUser)

                                // Get the inserted user with proper ID
                                localUser = userDao.getUserByUsername(user)

                                if (localUser != null) {
                                    sessionManager.saveUserSession(localUser)
                                    _currentSession.value = localUser
                                    _message.value = "Login Success (Cloud Sync)"
                                    Log.d("AUTH_DEBUG", "Login successful (Firestore) for user: ${localUser.fullName}")
                                } else {
                                    _message.value = "Login failed - sync error"
                                }
                            } else {
                                _message.value = "Invalid credentials for $department"
                                Log.d("AUTH_DEBUG", "Department mismatch: ${firestoreUser.department} != $department")
                            }
                        } else {
                            _message.value = "Invalid credentials for $department"
                            Log.d("AUTH_DEBUG", "Invalid Firestore credentials")
                        }
                    } catch (e: Exception) {
                        Log.e("AUTH_DEBUG", "Firestore check failed: ${e.message}")
                        _message.value = "Invalid credentials for $department"
                    }
                }
            } catch (e: Exception) {
                _message.value = "Error: ${e.message}"
                Log.e("AUTH_DEBUG", "Login error: ${e.message}", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ===== FIXED REGISTER FUNCTION WITH FIRESTORE SYNC ENABLED =====
    fun register(
        fullName: String,
        username: String,
        password: String,
        mobileNumber: String,
        emailId: String,
        department: String
    ) {
        Log.d("AUTH_DEBUG", "Register called: username=$username, dept=$department")

        // Validation
        if (fullName.isBlank() || username.isBlank() || password.isBlank() || department.isBlank()) {
            _message.value = "Please fill in all required fields"
            return
        }

        if (mobileNumber.isNotEmpty() && mobileNumber.length != 10) {
            _message.value = "Mobile number must be 10 digits"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Check if username already exists in local database
                val existingLocalUser = userDao.getUserByUsername(username)
                if (existingLocalUser != null) {
                    _message.value = "Username already exists"
                    Log.d("AUTH_DEBUG", "Registration failed - username exists locally")
                    _isLoading.value = false
                    return@launch
                }

                // Check if username exists in Firestore
                try {
                    val existingFirestoreUser = firestoreRepository.authenticateUserByUsername(username)
                    if (existingFirestoreUser != null) {
                        _message.value = "Username already exists"
                        Log.d("AUTH_DEBUG", "Registration failed - username exists in Firestore")
                        _isLoading.value = false
                        return@launch
                    }
                } catch (e: Exception) {
                    Log.w("AUTH_DEBUG", "Could not check Firestore for existing user: ${e.message}")
                    // Continue with registration anyway
                }

                // Create new Room user
                val newRoomUser = RoomUser(
                    id = 0,  // Auto-generate
                    username = username,
                    password = password,
                    fullName = fullName,
                    mobileNumber = mobileNumber,
                    email = emailId,
                    department = department,
                    userType = "USER"
                )

                // STEP 1: Insert into local database
                val userId = userDao.insertUser(newRoomUser)
                Log.d("AUTH_DEBUG", "User saved to local database with ID: $userId")

                // STEP 2: Sync to Firestore
                try {
                    val firestoreUser = FirestoreUser(
                        id = null, // Firestore will auto-generate
                        username = username,
                        password = password,
                        fullName = fullName,
                        mobileNumber = mobileNumber,
                        email = emailId,
                        department = department,
                        userType = "USER"
                    )

                    val firestoreDocId = firestoreRepository.addUser(firestoreUser)
                    Log.d("AUTH_DEBUG", "User synced to Firestore with ID: $firestoreDocId")

                    _message.value = "Registration successful! Please login."
                } catch (e: Exception) {
                    // Registration succeeded locally but Firestore sync failed
                    Log.e("AUTH_DEBUG", "Firestore sync failed (user saved locally): ${e.message}")
                    _message.value = "Registration successful! (Offline mode - Please login)"
                }

            } catch (e: Exception) {
                _message.value = "Registration failed: ${e.message}"
                Log.e("AUTH_DEBUG", "Registration error: ${e.message}", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            sessionManager.clearSession()
            _currentSession.value = null
        }
    }
}