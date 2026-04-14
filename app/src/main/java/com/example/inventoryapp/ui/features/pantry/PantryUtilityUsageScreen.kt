package com.example.inventoryapp.ui.features.pantry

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.example.inventoryapp.R
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantryUtilityUsageScreen(
    viewModel: PantryUtilityUsageViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val pantryItems by viewModel.pantryItems.collectAsState()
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
                            stringResource(R.string.pantry_utility),
                            color = peacockBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    navigationIcon = {
                        Row {
                            IconButton(onClick = onNavigateBack) {
                                Icon(
                                    Icons.Default.ArrowBack,
                                    stringResource(R.string.back),
                                    tint = peacockBlue
                                )
                            }
                            IconButton(onClick = onNavigateToHome) {
                                Icon(
                                    Icons.Default.Home,
                                    stringResource(R.string.home),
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
                            text = stringResource(R.string.utility_usage_desc),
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
                            text = stringResource(R.string.select_item_usage),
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
                                        stringResource(R.string.select_item_usage),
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
                                pantryItems.forEach { item ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    item.name,
                                                    color = peacockBlue,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Text(
                                                    "${stringResource(R.string.quantity)}: ${item.quantity}",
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
                                text = stringResource(R.string.current_details),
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
                                    text = "${stringResource(R.string.item_name)}:",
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
                                    text = "${stringResource(R.string.quantity)}:",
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
                                text = stringResource(R.string.utility_usage),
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
                                        stringResource(R.string.usage_qty),
                                        color = peacockBlue.copy(alpha = 0.7f)
                                    )
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = titleBackgroundBlue,
                                    unfocusedBorderColor = peacockBlue.copy(alpha = 0.5f),
                                    focusedTextColor = peacockBlue,
                                    unfocusedTextColor = peacockBlue
                                )
                            )

                            Divider(
                                color = peacockBlue.copy(alpha = 0.2f),
                                thickness = 1.dp
                            )

                            // Returnable/Non-Returnable Toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FilterChip(
                                    selected = !isReturnable,
                                    onClick = { viewModel.toggleReturnableStatus(false) },
                                    label = { Text(stringResource(R.string.non_returnable)) },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = nonReturnableRed,
                                        selectedLabelColor = Color.White
                                    )
                                )

                                FilterChip(
                                    selected = isReturnable,
                                    onClick = { viewModel.toggleReturnableStatus(true) },
                                    label = { Text(stringResource(R.string.returnable)) },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = returnableGreen,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }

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
                                        stringResource(R.string.process_usage),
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
                            Text(
                                text = stringResource(R.string.success_updated),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = peacockBlue
                            )

                            // Item Name
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${stringResource(R.string.item_name)}:",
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

                            // Used Quantity
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${stringResource(R.string.usage_qty)}:",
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
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}