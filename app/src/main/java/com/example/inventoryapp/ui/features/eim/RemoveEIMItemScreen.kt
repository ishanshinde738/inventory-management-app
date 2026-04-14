// com.example.inventoryapp/RemoveEIMItemScreen.kt
package com.example.inventoryapp.ui.features.eim

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
// --- FIX 1: Remove viewModel() default import ---
// import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemoveEIMItemScreen(
    // --- FIX 2: Remove the default value `= viewModel()` ---
    viewModel: EIMStationaryItemViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    // --- These will now collect from the *correct* ViewModel ---
    val eimItems by viewModel.eimItems.collectAsState()
    val selectedItemToRemove by viewModel.selectedEIMItemToRemove.collectAsState()

    val message by viewModel.message.collectAsState()
    val isRemoveDropdownExpanded by viewModel.isRemoveDropdownExpanded.collectAsState()
    val selectedItemNameForRemoveDropdown by viewModel.selectedItemNameForRemoveDropdown.collectAsState()
    val lastRemovedItemName by viewModel.lastRemovedEIMItemName.collectAsState()
    val lastRemovedItemMrp by viewModel.lastRemovedEIMItemMrp.collectAsState()
    val lastRemovedItemTimestamp by viewModel.lastRemovedEIMItemTimestamp.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Define custom colors that match the inventory app theme
    val peacockBlue = Color(0xFF005F73) // Deep peacock blue for text
    val lightSkyBlue = Color(0xFFE0F7FF) // Light sky blue for background
    val titleBackgroundBlue = Color(0xFF0891B2) // Medium blue that matches theme
    val titleGradientBlue = Color(0xFF0284C7) // Slightly different blue for gradient

    LaunchedEffect(message) {
        message?.let {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(
                    message = it,
                    duration = SnackbarDuration.Short
                )
                viewModel.clearMessage()
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.clearLastRemovedEIMItemInfo()
        }
    }

    // Apply light blue background to entire screen including TopAppBar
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
            containerColor = Color.Transparent, // Make scaffold background transparent
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Remove EIM Item",
                            color = peacockBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    navigationIcon = {
                        Row {
                            IconButton(onClick = onNavigateBack) {
                                Icon(
                                    Icons.Default.ArrowBack,
                                    contentDescription = "Back",
                                    tint = peacockBlue
                                )
                            }
                            IconButton(onClick = onNavigateToHome) {
                                Icon(
                                    Icons.Default.Home,
                                    contentDescription = "Home Screen",
                                    tint = peacockBlue
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent // Make TopAppBar background transparent
                    )
                )
            },
            content = { paddingValues ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState()) // Enable scrolling for all content
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Title section with theme-matching background
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = titleBackgroundBlue
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            titleBackgroundBlue,
                                            titleGradientBlue,
                                            titleBackgroundBlue
                                        )
                                    )
                                )
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "🗑️ Remove EIM Item",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Item Selection Card
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = Color.White.copy(alpha = 0.95f)
                        ),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "Select an item to remove:",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = peacockBlue
                            )

                            ExposedDropdownMenuBox(
                                expanded = isRemoveDropdownExpanded,
                                onExpandedChange = { viewModel.toggleRemoveDropdown() },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = selectedItemNameForRemoveDropdown,
                                    onValueChange = { /* Read-only */ },
                                    readOnly = true,
                                    label = {
                                        Text(
                                            "Select Item",
                                            color = peacockBlue.copy(alpha = 0.7f)
                                        )
                                    },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(
                                            expanded = isRemoveDropdownExpanded
                                        )
                                    },
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = titleBackgroundBlue,
                                        unfocusedBorderColor = peacockBlue.copy(alpha = 0.5f),
                                        focusedTextColor = peacockBlue,
                                        unfocusedTextColor = peacockBlue
                                    )
                                )

                                ExposedDropdownMenu(
                                    expanded = isRemoveDropdownExpanded,
                                    onDismissRequest = { viewModel.toggleRemoveDropdown(false) }
                                ) {
                                    if (eimItems.isEmpty()) {
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    "No items available",
                                                    color = peacockBlue.copy(alpha = 0.6f)
                                                )
                                            },
                                            onClick = { viewModel.toggleRemoveDropdown(false) },
                                            enabled = false
                                        )
                                    } else {
                                        eimItems.forEach { item ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        item.name,
                                                        color = peacockBlue
                                                    )
                                                },
                                                onClick = {
                                                    viewModel.selectEIMItemForRemoval(item)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    selectedItemToRemove?.let { item ->
                        // Confirmation Card
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f)
                            ),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    text = "⚠️ Confirm Removal",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Name:",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }

                                item.mrp?.let { mrp ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "MRP:",
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontWeight = FontWeight.Medium
                                            ),
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        Text(
                                            text = "₹${String.format("%.2f", mrp)}",
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }

                                Text(
                                    text = "This action cannot be undone.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { viewModel.confirmEIMRemoval() },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.error
                                        ),
                                        modifier = Modifier.weight(1f).height(56.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(
                                            "Confirm Delete",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = Color.White
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = { viewModel.clearRemoveEIMStates() },
                                        modifier = Modifier.weight(1f).height(56.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(
                                            "Cancel",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Medium
                                            ),
                                            color = peacockBlue
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Fix smart cast issue by capturing values in local variables
                    val removedItemName = lastRemovedItemName
                    val removedItemMrp = lastRemovedItemMrp
                    val removedItemTimestamp = lastRemovedItemTimestamp

                    if (removedItemName != null && removedItemMrp != null) {
                        // Success Card
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = Color(0xFF4CAF50).copy(alpha = 0.1f)
                            ),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "✅ EIM Item Removed Successfully!",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color(0xFF2E7D32),
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Name:",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = peacockBlue.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = removedItemName, // Using local variable
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = peacockBlue
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "MRP:",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = peacockBlue.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = "₹$removedItemMrp", // Using local variable
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = titleBackgroundBlue
                                    )
                                }

                                removedItemTimestamp?.let { timestamp ->
                                    Text(
                                        text = "Removed On: $timestamp",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = peacockBlue.copy(alpha = 0.6f),
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Add bottom padding for better scrolling experience
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        )
    }
}