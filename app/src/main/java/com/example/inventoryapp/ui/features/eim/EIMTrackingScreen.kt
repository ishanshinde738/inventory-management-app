// com.example.inventoryapp/EIMTrackingScreen.kt
package com.example.inventoryapp.ui.features.eim

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
// --- FIX: Remove verticalScroll from the root Column ---
// import androidx.compose.foundation.rememberScrollState
// import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.inventoryapp.data.model.EIMLogEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EIMTrackingScreen(
    viewModel: EIMStationaryItemViewModel, // This is the Room-based ViewModel
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    // --- START: MODIFIED TO MATCH PANTRY ---
    val uniqueLogItemNames by viewModel.uniqueLogItemNames.collectAsState()
    val showCurrentMonth by viewModel.showCurrentMonthLogs.collectAsState()
    // This flow is pre-filtered by the ViewModel (defaults to current month)
    val filteredLogs by viewModel.filteredEimLogEntries.collectAsState()

    val isLogDropdownExpanded by viewModel.isLogDropdownExpanded.collectAsState()

    // This state is now local to the screen
    var selectedItemName by remember { mutableStateOf<String?>(null) }

    // This derived state filters the pre-filtered list by the selected item name
    val displayedLogs = remember(selectedItemName, filteredLogs) {
        if (selectedItemName == null) {
            emptyList()
        } else {
            filteredLogs.filter { it.item_name == selectedItemName }
        }
    }
    // --- END: MODIFIED TO MATCH PANTRY ---

    // Define custom colors that match the inventory app theme
    val peacockBlue = Color(0xFF005F73) // Deep peacock blue for text
    val lightSkyBlue = Color(0xFFE0F7FF) // Light sky blue for background
    val titleBackgroundBlue = Color(0xFF0891B2) // Medium blue that matches theme
    val titleGradientBlue = Color(0xFF0284C7) // Slightly different blue for gradient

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
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "EIM Tracking",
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
                                    contentDescription = "Home",
                                    tint = peacockBlue
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent // Make TopAppBar background transparent
                    )
                )
            }
        ) { paddingValues ->
            // --- FIX: Removed .verticalScroll() from this Column ---
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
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
                            text = "EIM Change Tracking",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Dropdown to select item for viewing logs
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = Color.White.copy(alpha = 0.95f)
                    ),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "Select Item to View Logs",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = peacockBlue,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        ExposedDropdownMenuBox(
                            expanded = isLogDropdownExpanded,
                            onExpandedChange = { viewModel.toggleLogDropdown() }
                        ) {
                            OutlinedTextField(
                                value = selectedItemName ?: "Select an item to view logs",
                                onValueChange = { },
                                readOnly = true,
                                label = {
                                    Text(
                                        "Select Item",
                                        color = peacockBlue.copy(alpha = 0.7f)
                                    )
                                },
                                trailingIcon = {
                                    Icon(
                                        imageVector = if (isLogDropdownExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Dropdown Arrow",
                                        tint = peacockBlue
                                    )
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
                                expanded = isLogDropdownExpanded,
                                onDismissRequest = { viewModel.toggleLogDropdown(false) }
                            ) {
                                uniqueLogItemNames.forEach { itemName ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                itemName,
                                                color = peacockBlue
                                            )
                                        },
                                        onClick = {
                                            selectedItemName = itemName
                                            // --- FIX: Filtering now done by derived state ---
                                            // filteredLogs = viewModel.getFilteredLogsByItemName(itemName)
                                            viewModel.toggleLogDropdown(false)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // --- START: ADDED BUTTON (from Pantry) ---
                Button(
                    onClick = { viewModel.toggleLogTimeframe() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = titleBackgroundBlue.copy(alpha = 0.8f)
                    )
                ) {
                    Text(
                        if (showCurrentMonth) "View Previous Months' Logs" else "View Current Month's Logs"
                    )
                }
                // --- END: ADDED BUTTON ---

                // Display filtered logs
                if (selectedItemName != null && displayedLogs.isNotEmpty()) {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = Color.White.copy(alpha = 0.95f)
                        ),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text(
                                text = "Log History for: $selectedItemName",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = peacockBlue,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 400.dp), // Limit height for scrolling
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // --- FIX: Use displayedLogs ---
                                items(displayedLogs) { logEntry ->
                                    LogEntryCard(logEntry = logEntry)
                                }
                            }
                        }
                    }
                } else if (selectedItemName != null && displayedLogs.isEmpty()) {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = Color.White.copy(alpha = 0.95f)
                        ),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "No log entries found for '$selectedItemName' in this period.",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            color = peacockBlue.copy(alpha = 0.6f)
                        )
                    }
                } else {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = Color.White.copy(alpha = 0.95f)
                        ),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Please select an item to view its log history",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            color = peacockBlue.copy(alpha = 0.6f)
                        )
                    }
                }

                // --- FIX: REMOVED SUMMARY SECTION (to match Pantry) ---

                // Add bottom padding for better scrolling experience
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

// --- This card correctly uses the Room EIMLogEntry ---
@Composable
fun LogEntryCard(logEntry: EIMLogEntry) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Header with timestamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    // Use the String timestamp from the Room model
                    text = logEntry.timestamp,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )

                // Field change indicator
                Surface(
                    // Use snake_case field_name
                    color = when (logEntry.field_name) {
                        "quantity" -> Color(0xFF4CAF50)
                        "name" -> Color(0xFF2196F3)
                        "mrp" -> Color(0xFFFF9800)
                        "item_added" -> Color(0xFF9C27B0)
                        "item_deleted" -> Color(0xFFF44336)
                        else -> MaterialTheme.colorScheme.primary
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        // Use snake_case field_name
                        text = logEntry.field_name.uppercase(),
                        fontSize = 10.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Change details
            Column {
                if (logEntry.field_name == "item_added" || logEntry.field_name == "item_deleted") {
                    // Special handling for item addition/deletion
                    Text(
                        text = if (logEntry.field_name == "item_added") "Item Added" else "Item Deleted",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        // Use snake_case new_value/old_value
                        text = logEntry.new_value ?: logEntry.old_value ?: "N/A",
                        fontSize = 14.sp,
                        color = if (logEntry.field_name == "item_added") Color(0xFF81C784) else Color(0xFFE57373)
                    )
                } else {
                    // Regular field changes
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "From:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            // Use snake_case old_value
                            text = logEntry.old_value ?: "N/A",
                            fontSize = 14.sp,
                            color = Color(0xFFE57373) // Light red for old value
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "To:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            // Use snake_case new_value
                            text = logEntry.new_value ?: "N/A",
                            fontSize = 14.sp,
                            color = Color(0xFF81C784) // Light green for new value
                        )
                    }
                }
            }
        }
    }
}