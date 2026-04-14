package com.example.inventoryapp.ui.features.eim

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EIMUtilityUsageScreen(
    viewModel: EIMUtilityUsageViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val eimItems by viewModel.eimItems.collectAsState()
    val selectedItem by viewModel.selectedItem.collectAsState()
    val usageQuantity by viewModel.usageQuantity.collectAsState()
    val isReturnable by viewModel.isReturnable.collectAsState()
    val lastUpdatedEntry by viewModel.lastUpdatedEntry.collectAsState()
    val message by viewModel.message.collectAsState()
    val isDropdownExpanded by viewModel.isDropdownExpanded.collectAsState()
    val selectedItemName by viewModel.selectedItemNameForDropdown.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Define custom colors that match the inventory app theme
    val peacockBlue = Color(0xFF005F73)
    val lightSkyBlue = Color(0xFFE0F7FF)
    val titleBackgroundBlue = Color(0xFF0891B2)
    val titleGradientBlue = Color(0xFF0284C7)
    val returnableGreen = Color(0xFF4CAF50)
    val nonReturnableRed = Color(0xFFF44336)

    LaunchedEffect(message) {
        message?.let {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(message = it)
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
                    title = {
                        Text(
                            "EIM Utility Usage",
                            color = peacockBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    navigationIcon = {
                        Row {
                            IconButton(onClick = onNavigateBack) {
                                Icon(
                                    Icons.Default.ArrowBack,
                                    "Back",
                                    tint = peacockBlue
                                )
                            }
                            IconButton(onClick = onNavigateToHome) {
                                Icon(
                                    Icons.Default.Home,
                                    "Home",
                                    tint = peacockBlue
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Title section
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
                            text = "EIM Utility Usage Management",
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
                            text = "Select Item for Usage",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = peacockBlue
                        )

                        ExposedDropdownMenuBox(
                            expanded = isDropdownExpanded,
                            onExpandedChange = { viewModel.toggleDropdown() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = selectedItemName,
                                onValueChange = {},
                                readOnly = true,
                                label = {
                                    Text(
                                        "Select Item",
                                        color = peacockBlue.copy(alpha = 0.7f)
                                    )
                                },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(
                                        expanded = isDropdownExpanded
                                    )
                                },
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = titleBackgroundBlue,
                                    unfocusedBorderColor = peacockBlue.copy(alpha = 0.5f),
                                    focusedTextColor = peacockBlue,
                                    unfocusedTextColor = peacockBlue
                                )
                            )
                            ExposedDropdownMenu(
                                expanded = isDropdownExpanded,
                                onDismissRequest = { viewModel.toggleDropdown(false) }
                            ) {
                                eimItems.forEach { item ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    item.name,
                                                    color = peacockBlue,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Text(
                                                    "Stock: ${item.quantity} | MRP: ₹${String.format("%.2f", item.mrp)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = peacockBlue.copy(alpha = 0.6f)
                                                )
                                            }
                                        },
                                        onClick = { viewModel.loadItemForUsage(item) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Item Details & Usage Form
                selectedItem?.let { item ->
                    // Current Item Details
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
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Current Item Details",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = peacockBlue
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Item Name:",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = peacockBlue.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = titleBackgroundBlue
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Available Quantity:",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = peacockBlue.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "${item.quantity}",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = titleBackgroundBlue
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
                                        color = peacockBlue.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = "₹${String.format("%.2f", mrp)}",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = titleBackgroundBlue
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Current Cumulative Value:",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = peacockBlue.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = "₹${String.format("%.2f", item.quantity * mrp)}",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = titleBackgroundBlue
                                    )
                                }
                            }
                        }
                    }

                    // Usage Form Card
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
                                text = "Usage Details",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = peacockBlue
                            )

                            OutlinedTextField(
                                value = usageQuantity,
                                onValueChange = { viewModel.updateUsageQuantity(it) },
                                label = {
                                    Text(
                                        "Usage Quantity",
                                        color = peacockBlue.copy(alpha = 0.7f)
                                    )
                                },
                                placeholder = { Text("Enter quantity to use") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = titleBackgroundBlue,
                                    unfocusedBorderColor = peacockBlue.copy(alpha = 0.5f),
                                    focusedTextColor = peacockBlue,
                                    unfocusedTextColor = peacockBlue
                                )
                            )

                            // Calculated Values Preview
                            val qty = usageQuantity.toIntOrNull()
                            if (qty != null && qty > 0) {
                                item.mrp?.let { mrp ->
                                    val usageValue = qty * mrp
                                    val remainingQty = if (isReturnable) item.quantity else (item.quantity - qty)
                                    val remainingValue = remainingQty * mrp

                                    ElevatedCard(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.elevatedCardColors(
                                            containerColor = titleBackgroundBlue.copy(alpha = 0.1f)
                                        ),
                                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "Preview Calculation",
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = peacockBlue
                                            )

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "Usage Value:",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = peacockBlue.copy(alpha = 0.8f)
                                                )
                                                Text(
                                                    text = "₹${String.format("%.2f", usageValue)}",
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = titleBackgroundBlue
                                                )
                                            }

                                            if (!isReturnable) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = "Remaining Quantity:",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = peacockBlue.copy(alpha = 0.8f)
                                                    )
                                                    Text(
                                                        text = "$remainingQty",
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            fontWeight = FontWeight.Bold
                                                        ),
                                                        color = if (remainingQty >= 0) returnableGreen else nonReturnableRed
                                                    )
                                                }

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = "Remaining Value:",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = peacockBlue.copy(alpha = 0.8f)
                                                    )
                                                    Text(
                                                        text = "₹${String.format("%.2f", remainingValue)}",
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            fontWeight = FontWeight.Bold
                                                        ),
                                                        color = titleBackgroundBlue
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Divider(
                                color = peacockBlue.copy(alpha = 0.2f),
                                thickness = 1.dp
                            )

                            // Returnable/Non-Returnable Toggle
                            Text(
                                text = "Item Return Status",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = peacockBlue
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FilterChip(
                                    selected = !isReturnable,
                                    onClick = { viewModel.toggleReturnableStatus(false) },
                                    label = { Text("Non-Returnable") },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = nonReturnableRed,
                                        selectedLabelColor = Color.White
                                    )
                                )

                                FilterChip(
                                    selected = isReturnable,
                                    onClick = { viewModel.toggleReturnableStatus(true) },
                                    label = { Text("Returnable") },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = returnableGreen,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }

                            Text(
                                text = if (isReturnable) {
                                    "ℹ️ Item will be tracked for return. Inventory won't change until returned."
                                } else {
                                    "⚠️ Item will be immediately subtracted from inventory."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = peacockBlue.copy(alpha = 0.7f),
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Process Button
                            Button(
                                onClick = { viewModel.processUtilityUsage() },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                enabled = usageQuantity.isNotBlank() && !isLoading,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = titleBackgroundBlue,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = Color.White
                                    )
                                } else {
                                    Text(
                                        "Process Usage",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // Last Updated Entry Result Card
                lastUpdatedEntry?.let { entry ->
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = if (entry.isReturnable)
                                returnableGreen.copy(alpha = 0.1f)
                            else
                                Color(0xFFFFF3E0)
                        ),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "✅ Last Updated Entry",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = peacockBlue
                                )

                                Badge(
                                    containerColor = if (entry.isReturnable) returnableGreen else nonReturnableRed
                                ) {
                                    Text(
                                        text = if (entry.isReturnable) "RETURNABLE" else "NON-RETURNABLE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }

                            Divider(color = peacockBlue.copy(alpha = 0.2f))

                            // Item Name
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Item Name:",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = peacockBlue.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = entry.itemName,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = peacockBlue
                                )
                            }

                            // Previous State
                            Text(
                                text = "Previous State:",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = peacockBlue
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "  Previous Quantity:",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = peacockBlue.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "${entry.previousQuantity}",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = titleBackgroundBlue
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "  Previous Cumulative Value:",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = peacockBlue.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "₹${String.format("%.2f", entry.previousCumulativeValue)}",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = titleBackgroundBlue
                                )
                            }

                            // Used Quantity
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Used Quantity:",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = peacockBlue.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "${entry.usedQuantity}",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (entry.isReturnable) returnableGreen else nonReturnableRed
                                )
                            }

                            // Updated State
                            Text(
                                text = "Updated State:",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = peacockBlue
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "  Updated Quantity:",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = peacockBlue.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "${entry.updatedQuantity}",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = titleBackgroundBlue
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "  Updated Cumulative Value:",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = peacockBlue.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "₹${String.format("%.2f", entry.updatedCumulativeValue)}",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = titleBackgroundBlue
                                )
                            }

                            // Timestamp
                            Text(
                                text = "Processed: ${SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(entry.timestamp))}",
                                style = MaterialTheme.typography.bodySmall,
                                color = peacockBlue.copy(alpha = 0.6f),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
