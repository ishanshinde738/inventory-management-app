// InventoryListScreen.kt - Updated with Blue Theme
package com.example.inventoryapp.ui.features.pantry

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
// --- FIX: Removed verticalScroll import ---
// import androidx.compose.foundation.rememberScrollState
// import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryListScreen(
    viewModel: PantryItemViewModel,
    onNavigateToScanner: () -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val pantryItems by viewModel.pantryItems.collectAsState()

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
                            "Pantry Inventory",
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
                    actions = {
                        IconButton(onClick = onNavigateToScanner) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Scan Barcode",
                                tint = peacockBlue
                            )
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
                        // --- FIX: Removed .verticalScroll(rememberScrollState()) ---
                        .padding(16.dp),
                    // --- FIX: Added verticalArrangement ---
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
                                text = "🍽️ Pantry Items Overview",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Items Display Card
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
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text(
                                text = "📋 Your Pantry Items:",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = peacockBlue,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            if (pantryItems.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            "📦 No items in pantry yet",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = peacockBlue.copy(alpha = 0.7f),
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            "Add some items to get started!",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = peacockBlue.copy(alpha = 0.5f),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    // --- FIX: Removed .heightIn(max = 400.dp) ---
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(pantryItems) { item ->
                                        PantryItemCard(
                                            item =item,
                                            onDeleteClick = { viewModel.deleteItem(item) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // --- FIX: Removed extra Spacer ---
                }
            }
        )
    }
}