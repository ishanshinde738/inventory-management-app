// com.example.inventoryapp/DeleteUserScreen.kt
package com.example.inventoryapp.ui.features.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.inventoryapp.data.model.User
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeleteUserScreen(viewModel: AdminViewModel, onNavigateBack: () -> Unit) {
    val users by viewModel.allUsers.collectAsState()
    val selectedUser by viewModel.selectedUser.collectAsState()
    val adminMessage by viewModel.adminMessage.collectAsState()

    val peacockBlue = Color(0xFF005F73)
    val lightSkyBlue = Color(0xFFE0F7FF)
    val titleBackgroundBlue = Color(0xFF0891B2)
    val titleGradientBlue = Color(0xFF0284C7)

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Handle admin messages and navigate back on successful deletion
    LaunchedEffect(adminMessage) {
        adminMessage?.let { message ->
            coroutineScope.launch {
                snackbarHostState.showSnackbar(
                    message = message,
                    duration = SnackbarDuration.Short
                )
                viewModel.clearMessage()
                if (message.contains("deleted successfully")) {
                    onNavigateBack()
                }
            }
        }
    }

    Scaffold(
        containerColor = lightSkyBlue,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Delete User", color = peacockBlue) },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.clearSelectedUser() // Clear selection on back press
                        onNavigateBack()
                    }) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = peacockBlue)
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
                UserSelectionForDeletion(
                    users = users,
                    onUserSelected = { user -> viewModel.selectUser(user) },
                    peacockBlue = peacockBlue,
                    titleBackgroundBlue = titleBackgroundBlue,
                    titleGradientBlue = titleGradientBlue
                )
            } else {
                // Deletion Confirmation View
                DeletionConfirmation(
                    selectedUser = selectedUser!!,
                    onConfirmDelete = { viewModel.deleteUser(selectedUser!!) },
                    onCancel = { viewModel.clearSelectedUser() },
                    peacockBlue = peacockBlue,
                    titleBackgroundBlue = titleBackgroundBlue,
                    titleGradientBlue = titleGradientBlue
                )
            }
        }
    }
}

@Composable
private fun UserSelectionForDeletion(
    users: List<User>,
    onUserSelected: (User) -> Unit,
    peacockBlue: Color,
    titleBackgroundBlue: Color,
    titleGradientBlue: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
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
                        Icons.Default.DeleteForever,
                        contentDescription = "Delete User",
                        modifier = Modifier.size(48.dp),
                        tint = Color.White
                    )
                    Text(
                        text = "Select User to Delete",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // User List - FIXED: Using ElevatedCard with onClick instead of Card with clickable
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(users) { user ->
                ElevatedCard(
                    onClick = { onUserSelected(user) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Person, contentDescription = "User", tint = peacockBlue)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text("Username: ${user.username}", style = MaterialTheme.typography.bodyMedium, color = peacockBlue.copy(alpha = 0.7f))
                        }
                        Icon(Icons.Default.ArrowForwardIos, contentDescription = "Select", tint = peacockBlue.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DeletionConfirmation(
    selectedUser: User,
    onConfirmDelete: () -> Unit,
    onCancel: () -> Unit,
    peacockBlue: Color,
    titleBackgroundBlue: Color,
    titleGradientBlue: Color
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = "Warning",
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = "Confirm Deletion",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Text(
                    text = "Are you sure you want to permanently delete this user? This action cannot be undone.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.5f))
                Text("ID: ${selectedUser.id}", fontWeight = FontWeight.SemiBold)
                Text("Name: ${selectedUser.fullName}", fontWeight = FontWeight.SemiBold)
                Text("Username: ${selectedUser.username}", fontWeight = FontWeight.SemiBold)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
            ) {
                Text("Cancel")
            }
            Button(
                onClick = { showDeleteDialog = true },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Delete User")
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Final Confirmation") },
            text = { Text("Permanently delete ${selectedUser.fullName}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onConfirmDelete()
                        showDeleteDialog = false
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}