package com.example.inventoryapp.ui.features.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.inventoryapp.data.model.User
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModifyUserScreen(
    viewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    // Safely collect states with error handling
    val users by viewModel.allUsers.collectAsState(initial = emptyList())
    val selectedUser by viewModel.selectedUser.collectAsState(initial = null)
    val modifiedUserFullName by viewModel.modifiedUserFullName.collectAsState(initial = "")
    val modifiedUsername by viewModel.modifiedUsername.collectAsState(initial = "")
    val modifiedPassword by viewModel.modifiedPassword.collectAsState(initial = "")
    val modifiedMobileNumber by viewModel.modifiedMobileNumber.collectAsState(initial = "")
    val modifiedEmailId by viewModel.modifiedEmailId.collectAsState(initial = "")
    val modifiedDepartment by viewModel.modifiedDepartment.collectAsState(initial = "")
    val adminMessage by viewModel.adminMessage.collectAsState(initial = null)

    val peacockBlue = Color(0xFF005F73)
    val lightSkyBlue = Color(0xFFE0F7FF)
    val titleBackgroundBlue = Color(0xFF0891B2)
    val titleGradientBlue = Color(0xFF0284C7)

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var isPasswordVisible by remember { mutableStateOf(false) }

    // Handle admin messages
    LaunchedEffect(adminMessage) {
        adminMessage?.let { message ->
            coroutineScope.launch {
                snackbarHostState.showSnackbar(
                    message = message,
                    duration = SnackbarDuration.Long
                )
                viewModel.clearMessage()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        lightSkyBlue,
                        lightSkyBlue.copy(alpha = 0.9f),
                        lightSkyBlue.copy(alpha = 0.8f),
                        lightSkyBlue
                    )
                )
            )
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { Text("Modify User", color = peacockBlue) },
                    navigationIcon = {
                        IconButton(onClick = {
                            viewModel.clearSelectedUser()
                            onNavigateBack()
                        }) {
                            Icon(Icons.Default.ArrowBack, "Back", tint = peacockBlue)
                        }
                    },
                    actions = {
                        if (selectedUser != null) {
                            TextButton(
                                onClick = { viewModel.clearSelectedUser() }
                            ) {
                                Text("Cancel", color = peacockBlue)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                if (selectedUser == null) {
                    // User Selection View
                    UserSelectionView(
                        users = users,
                        onUserSelected = { user -> viewModel.selectUser(user) },
                        peacockBlue = peacockBlue,
                        titleBackgroundBlue = titleBackgroundBlue,
                        titleGradientBlue = titleGradientBlue
                    )
                } else {
                    // User Editing View
                    UserEditingView(
                        selectedUser = selectedUser!!,
                        modifiedUserFullName = modifiedUserFullName,
                        modifiedUsername = modifiedUsername,
                        modifiedPassword = modifiedPassword,
                        modifiedMobileNumber = modifiedMobileNumber,
                        modifiedEmailId = modifiedEmailId,
                        modifiedDepartment = modifiedDepartment,
                        isPasswordVisible = isPasswordVisible,
                        onTogglePasswordVisibility = { isPasswordVisible = !isPasswordVisible },
                        onNameChange = { viewModel.onModifiedUserNameChange(it) },
                        onUsernameChange = { viewModel.onModifiedUsernameChange(it) },
                        onPasswordChange = { viewModel.onModifiedPasswordChange(it) },
                        onMobileNumberChange = { viewModel.onModifiedMobileNumberChange(it) },
                        onEmailIdChange = { viewModel.onModifiedEmailIdChange(it) },
                        onDepartmentChange = { viewModel.onModifiedDepartmentChange(it) },
                        onSaveUser = { viewModel.updateUser() },
                        peacockBlue = peacockBlue,
                        titleBackgroundBlue = titleBackgroundBlue,
                        titleGradientBlue = titleGradientBlue
                    )
                }
            }
        }
    }
}

@Composable
private fun UserSelectionView(
    users: List<User>,
    onUserSelected: (User) -> Unit,
    peacockBlue: Color,
    titleBackgroundBlue: Color,
    titleGradientBlue: Color
) {
    // Header Card
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = titleBackgroundBlue),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(titleBackgroundBlue, titleGradientBlue, titleBackgroundBlue)
                    )
                )
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "Modify User",
                    modifier = Modifier.size(48.dp),
                    tint = Color.White
                )
                Text(
                    text = "Select User to Modify",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Choose a user to edit their information",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(24.dp))

    // User List
    if (users.isEmpty()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.PersonOff,
                        contentDescription = "No Users",
                        modifier = Modifier.size(48.dp),
                        tint = peacockBlue.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "No users found",
                        color = peacockBlue.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(users) { user ->
                Card(
                    onClick = { onUserSelected(user) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Card(
                            modifier = Modifier.size(48.dp),
                            colors = CardDefaults.cardColors(containerColor = titleBackgroundBlue.copy(alpha = 0.1f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = "User",
                                    tint = titleBackgroundBlue,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = user.fullName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = peacockBlue
                            )
                            Text(
                                text = "Username: ${user.username}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = peacockBlue.copy(alpha = 0.7f)
                            )
                            if (user.id != null) {
                                Text(
                                    text = "ID: ${user.id}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = peacockBlue.copy(alpha = 0.5f)
                                )
                            }
                        }

                        Icon(
                            Icons.Default.ArrowForwardIos,
                            contentDescription = "Select",
                            tint = peacockBlue.copy(alpha = 0.5f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UserEditingView(
    selectedUser: User,
    modifiedUserFullName: String,
    modifiedUsername: String,
    modifiedPassword: String,
    modifiedMobileNumber: String,
    modifiedEmailId: String,
    modifiedDepartment: String,
    isPasswordVisible: Boolean,
    onTogglePasswordVisibility: () -> Unit,
    onNameChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onMobileNumberChange: (String) -> Unit,
    onEmailIdChange: (String) -> Unit,
    onDepartmentChange: (String) -> Unit,
    onSaveUser: () -> Unit,
    peacockBlue: Color,
    titleBackgroundBlue: Color,
    titleGradientBlue: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = titleBackgroundBlue),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(titleBackgroundBlue, titleGradientBlue, titleBackgroundBlue)
                        )
                    )
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.EditNote,
                        contentDescription = "Edit User",
                        modifier = Modifier.size(48.dp),
                        tint = Color.White
                    )
                    Text(
                        text = "Editing User",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    if (selectedUser.id != null) {
                        Text(
                            text = "User ID: ${selectedUser.id}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Edit Form
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.elevatedCardColors(containerColor = Color.White.copy(alpha = 0.95f)),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "User Information",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = peacockBlue
                )

                // Name Field
                OutlinedTextField(
                    value = modifiedUserFullName,
                    onValueChange = onNameChange,
                    label = { Text("Full Name", color = peacockBlue.copy(alpha = 0.7f)) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Name",
                            tint = peacockBlue
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = titleBackgroundBlue,
                        unfocusedBorderColor = peacockBlue.copy(alpha = 0.5f),
                        focusedTextColor = peacockBlue,
                        unfocusedTextColor = peacockBlue
                    )
                )

                // Username Field
                OutlinedTextField(
                    value = modifiedUsername,
                    onValueChange = onUsernameChange,
                    label = { Text("Username", color = peacockBlue.copy(alpha = 0.7f)) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.AccountCircle,
                            contentDescription = "Username",
                            tint = peacockBlue
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = titleBackgroundBlue,
                        unfocusedBorderColor = peacockBlue.copy(alpha = 0.5f),
                        focusedTextColor = peacockBlue,
                        unfocusedTextColor = peacockBlue
                    )
                )

                // Password Field
                OutlinedTextField(
                    value = modifiedPassword,
                    onValueChange = onPasswordChange,
                    label = { Text("Password", color = peacockBlue.copy(alpha = 0.7f)) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = "Password",
                            tint = peacockBlue
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = onTogglePasswordVisibility) {
                            Icon(
                                imageVector = if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (isPasswordVisible) "Hide password" else "Show password",
                                tint = peacockBlue
                            )
                        }
                    },
                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = titleBackgroundBlue,
                        unfocusedBorderColor = peacockBlue.copy(alpha = 0.5f),
                        focusedTextColor = peacockBlue,
                        unfocusedTextColor = peacockBlue
                    )
                )

                // Mobile Number Field
                OutlinedTextField(
                    value = modifiedMobileNumber,
                    onValueChange = { newValue ->
                        // Only allow digits and limit to 10 characters
                        if (newValue.all { it.isDigit() } && newValue.length <= 10) {
                            onMobileNumberChange(newValue)
                        }
                    },
                    label = { Text("Mobile Number (10 digits)", color = peacockBlue.copy(alpha = 0.7f)) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Phone,
                            contentDescription = "Mobile",
                            tint = peacockBlue
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = titleBackgroundBlue,
                        unfocusedBorderColor = peacockBlue.copy(alpha = 0.5f),
                        focusedTextColor = peacockBlue,
                        unfocusedTextColor = peacockBlue
                    ),
                    isError = modifiedMobileNumber.isNotEmpty() && modifiedMobileNumber.length != 10,
                    supportingText = {
                        if (modifiedMobileNumber.isNotEmpty() && modifiedMobileNumber.length != 10) {
                            Text(
                                "Mobile number must be exactly 10 digits",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                )

                // Email ID Field
                OutlinedTextField(
                    value = modifiedEmailId,
                    onValueChange = onEmailIdChange,
                    label = { Text("Email ID", color = peacockBlue.copy(alpha = 0.7f)) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Email,
                            contentDescription = "Email",
                            tint = peacockBlue
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = titleBackgroundBlue,
                        unfocusedBorderColor = peacockBlue.copy(alpha = 0.5f),
                        focusedTextColor = peacockBlue,
                        unfocusedTextColor = peacockBlue
                    )
                )

                // Department Dropdown
                var isDepartmentDropdownExpanded by remember { mutableStateOf(false) }
                val departments = listOf("Pantry", "EIM", "Housekeeping")

                ExposedDropdownMenuBox(
                    expanded = isDepartmentDropdownExpanded,
                    onExpandedChange = { isDepartmentDropdownExpanded = it }
                ) {
                    OutlinedTextField(
                        value = modifiedDepartment,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Department", color = peacockBlue.copy(alpha = 0.7f)) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Business,
                                contentDescription = "Department",
                                tint = peacockBlue
                            )
                        },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDepartmentDropdownExpanded)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = titleBackgroundBlue,
                            unfocusedBorderColor = peacockBlue.copy(alpha = 0.5f),
                            focusedTextColor = peacockBlue,
                            unfocusedTextColor = peacockBlue
                        )
                    )

                    ExposedDropdownMenu(
                        expanded = isDepartmentDropdownExpanded,
                        onDismissRequest = { isDepartmentDropdownExpanded = false }
                    ) {
                        departments.forEach { dept ->
                            DropdownMenuItem(
                                text = { Text(dept) },
                                onClick = {
                                    onDepartmentChange(dept)
                                    isDepartmentDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Save Button (Full Width)
                Button(
                    onClick = onSaveUser,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = titleBackgroundBlue,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    enabled = modifiedUserFullName.isNotBlank() &&
                            modifiedUsername.isNotBlank() &&
                            modifiedPassword.isNotBlank() &&
                            (modifiedMobileNumber.isEmpty() || modifiedMobileNumber.length == 10)
                ) {
                    Icon(
                        Icons.Default.Save,
                        contentDescription = "Save",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Save Changes",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }
}