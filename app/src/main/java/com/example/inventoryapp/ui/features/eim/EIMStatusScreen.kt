package com.example.inventoryapp.ui.features.eim

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
// --- This is the ROOM model, which is correct ---
import com.example.inventoryapp.data.model.EIMStationaryItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EIMStatusScreen(
    viewModel: EIMStationaryItemViewModel, // This is the Room-based ViewModel
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    // --- eimItems is a StateFlow<List<EIMStationaryItem>> (Room model) ---
    val eimItems by viewModel.eimItems.collectAsState()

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
                            "EIM Item Status",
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
                // --- FIX: Removed .verticalScroll() from this Column ---
                // The LazyColumn below will handle its own scrolling.
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp) // Added spacing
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
                                text = "EIM Inventory Status Overview",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Summary Statistics Card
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
                                text = "Inventory Summary",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = peacockBlue,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Total Items:",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = peacockBlue.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "${eimItems.size}",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = titleBackgroundBlue
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Total Quantity:",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = peacockBlue.copy(alpha = 0.8f)
                                )
                                // --- Use Room 'EIMStationaryItem' properties ---
                                Text(
                                    text = "${eimItems.sumOf { it.quantity }}",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = titleBackgroundBlue
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // --- Use Room 'EIMStationaryItem' properties ---
                            val totalValue = eimItems.sumOf { (it.mrp ?: 0.0) * it.quantity }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Total Value:",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = peacockBlue.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "₹${String.format("%.2f", totalValue)}",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = titleBackgroundBlue
                                )
                            }
                        }
                    }

                    // Items Table Card
                    ElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            // --- FIX: Added .weight(1f) to allow LazyColumn to fill space ---
                            .weight(1f),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = Color.White.copy(alpha = 0.95f)
                        ),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Detailed Item List",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = peacockBlue,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            // Table Header
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        titleBackgroundBlue.copy(alpha = 0.1f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(vertical = 12.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TableCell(text = "ID", weight = 0.15f, isHeader = true, peacockBlue)
                                TableCell(text = "Item Name", weight = 0.4f, isHeader = true, peacockBlue)
                                TableCell(text = "Quantity", weight = 0.2f, isHeader = true, peacockBlue)
                                TableCell(text = "MRP", weight = 0.25f, isHeader = true, peacockBlue)
                            }

                            // Scrollable Table Body
                            if (eimItems.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "No items found in EIM inventory.",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = peacockBlue.copy(alpha = 0.6f)
                                    )
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                    // --- FIX: Removed .heightIn(max = 400.dp) ---
                                ) {
                                    // --- Use Room 'EIMStationaryItem' list ---
                                    items(eimItems) { item ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .border(
                                                    width = 0.5.dp,
                                                    color = peacockBlue.copy(alpha = 0.2f),
                                                    shape = RoundedCornerShape(4.dp)
                                                )
                                                .padding(vertical = 8.dp, horizontal = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // --- Use Room 'EIMStationaryItem' properties ---
                                            TableCell(
                                                text = item.id.toString(), // Use Room Int ID
                                                weight = 0.15f,
                                                isHeader = false,
                                                peacockBlue
                                            )
                                            TableCell(
                                                text = item.name,
                                                weight = 0.4f,
                                                isHeader = false,
                                                peacockBlue
                                            )
                                            TableCell(
                                                text = item.quantity.toString(),
                                                weight = 0.2f,
                                                isHeader = false,
                                                peacockBlue
                                            )
                                            TableCell(
                                                text = String.format("%.2f", item.mrp ?: 0.0),
                                                weight = 0.25f,
                                                isHeader = false,
                                                peacockBlue
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                }
            }
        )
    }
}

// --- CRASH FIX: Removed the broken `Int.take()` function ---
// The `item.id.toString()` in the TableCell call is all that's needed.

@Composable
private fun RowScope.TableCell(
    text: String,
    weight: Float,
    isHeader: Boolean = false,
    textColor: Color
) {
    Text(
        text = text,
        modifier = Modifier
            .weight(weight)
            .padding(8.dp),
        fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
        textAlign = TextAlign.Center,
        fontSize = if (isHeader) 14.sp else 12.sp,
        color = if (isHeader) textColor else textColor.copy(alpha = 0.8f)
    )
}