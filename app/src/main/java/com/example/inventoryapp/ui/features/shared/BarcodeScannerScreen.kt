// BarcodeScannerScreen.kt - Updated with Blue Theme
package com.example.inventoryapp.ui.features.shared

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import android.util.Log
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.inventoryapp.data.model.ScannedItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarcodeScannerScreen(
    viewModel: BarcodeScannerViewModel = viewModel(),
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scannedItems by viewModel.scannedItems.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    // Define custom colors that match the inventory app theme
    val peacockBlue = Color(0xFF005F73) // Deep peacock blue for text
    val lightSkyBlue = Color(0xFFE0F7FF) // Light sky blue for background
    val titleBackgroundBlue = Color(0xFF0891B2) // Medium blue that matches theme
    val titleGradientBlue = Color(0xFF0284C7) // Slightly different blue for gradient

    // Launcher for selecting an image from the gallery
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                // For now, we'll just add a placeholder since ML Kit dependencies are missing
                // You'll need to add the proper ML Kit dependencies to make this work
                val content = "Scanned from gallery: ${uri.path}"
                viewModel.addScannedItem(content)
                Log.d("BarcodeGallery", "Selected image: $content")
            } catch (e: Exception) {
                viewModel.setErrorMessage("Failed to process image: ${e.message}")
                Log.e("BarcodeGallery", "Error processing image", e)
            }
        } ?: run {
            viewModel.setErrorMessage("No image selected from gallery.")
        }
    }

    // Launcher for permission requests
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Start barcode scan - you'll need to implement this with proper ML Kit dependencies
            viewModel.setErrorMessage("Camera scanning not implemented yet - add ML Kit dependencies")
        } else {
            viewModel.setErrorMessage("Camera permission is required for scanning.")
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
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Scan Barcode/QR Code",
                            color = peacockBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = peacockBlue
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent // Make TopAppBar background transparent
                    )
                )
            },
            content = { paddingValues: PaddingValues ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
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
                                text = "📱 Barcode & QR Code Scanner",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Scan Options Card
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
                                text = "📷 Scanning Options",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = peacockBlue
                            )

                            // Scan Code (Live) button
                            Button(
                                onClick = {
                                    // For now, just show a message since ML Kit dependencies are missing
                                    viewModel.setErrorMessage("Live scanning requires ML Kit dependencies. Please add them to build.gradle")
                                },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = titleBackgroundBlue,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    "📹 Scan Code (Live Camera)",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }

                            // Scan from Gallery button
                            Button(
                                onClick = {
                                    imagePickerLauncher.launch("image/*")
                                },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF4CAF50),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    "🖼️ Scan from Gallery",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                    }

                    // Display Error Message if any
                    errorMessage?.let { message: String ->
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            ),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "⚠️ Error: $message",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }

                    // Scanned Items Table Header
                    if (scannedItems.isNotEmpty()) {
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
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
                                    text = "📋 Scanned Details:",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = peacockBlue,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            titleBackgroundBlue.copy(alpha = 0.1f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(vertical = 12.dp, horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Raw Content",
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = peacockBlue
                                    )
                                    Text(
                                        text = "Mfg. Date",
                                        modifier = Modifier.weight(0.7f),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = peacockBlue
                                    )
                                    Text(
                                        text = "Exp. Date",
                                        modifier = Modifier.weight(0.7f),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = peacockBlue
                                    )
                                }

                                HorizontalDivider(color = peacockBlue.copy(alpha = 0.3f))

                                // Scanned Items List (Tabular Format)
                                LazyColumn(
                                    modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    items(scannedItems) { item: ScannedItem ->
                                        ScannedItemRow(item = item)
                                    }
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

@Composable
fun ScannedItemRow(item: ScannedItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE0F7FF).copy(alpha = 0.3f)
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.rawContent,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF005F73)
            )
            Text(
                text = item.manufacturingDate ?: "N/A",
                modifier = Modifier.weight(0.7f),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF005F73)
            )
            Text(
                text = item.expiryDate ?: "N/A",
                modifier = Modifier.weight(0.7f),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF005F73)
            )
        }
    }
}