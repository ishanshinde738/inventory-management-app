// com.example.inventoryapp/OfficeInventoryMainMenu.kt
package com.example.inventoryapp.ui.features.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.inventoryapp.ui.features.auth.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficeInventoryMainMenu(
    authViewModel: AuthViewModel,
    onNavigateToEIM: () -> Unit,
    onNavigateToPantry: () -> Unit,
    onNavigateToHousekeeping: () -> Unit,
    onNavigateToHelp: () -> Unit,
    onLogout: () -> Unit
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val peacockBlue = Color(0xFF005F73)
    val lightSkyBlue = Color(0xFFE0F7FF)
    val titleBackgroundBlue = Color(0xFF0891B2)
    val titleGradientBlue = Color(0xFF0284C7)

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
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Main Menu",
                            color = peacockBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    actions = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            // --- MODIFICATION START: Use username for greeting ---
                            currentUser?.let { user ->
                                Text(
                                    text = "Hi, ${user.username}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = peacockBlue,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                            }
                            // --- MODIFICATION END ---
                            IconButton(
                                onClick = {
                                    authViewModel.logout()
                                    onLogout()
                                }
                            ) {
                                Icon(
                                    Icons.Default.Logout,
                                    contentDescription = "Logout",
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
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = titleBackgroundBlue
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        shape = RoundedCornerShape(12.dp)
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
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "ANAND Automotive Pvt Ltd",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "(Pune Office)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White.copy(alpha = 0.9f),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                // --- MODIFICATION START: Welcome message with username ---
                                currentUser?.let { user ->
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Welcome, ${user.username}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White.copy(alpha = 0.8f),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                // --- MODIFICATION END ---
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = lightSkyBlue.copy(alpha = 0.9f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Inventory Management",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = peacockBlue,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = lightSkyBlue.copy(alpha = 0.7f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            GridButton(
                                title = "EIM",
                                subtitle = "",
                                icon = Icons.Default.Inventory,
                                backgroundColor = Color(0xFF2196F3).copy(alpha = 0.2f),
                                iconColor = Color(0xFF1565C0),
                                onClick = onNavigateToEIM,
                                modifier = Modifier.weight(1f)
                            )
                            GridButton(
                                title = "Pantry",
                                subtitle = "",
                                icon = Icons.Default.Restaurant,
                                backgroundColor = Color(0xFF4CAF50).copy(alpha = 0.2f),
                                iconColor = Color(0xFF2E7D32),
                                onClick = onNavigateToPantry,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            GridButton(
                                title = "Housekeeping",
                                subtitle = "",
                                icon = Icons.Default.CleaningServices,
                                backgroundColor = Color(0xFF9C27B0).copy(alpha = 0.2f),
                                iconColor = Color(0xFF6A1B9A),
                                onClick = onNavigateToHousekeeping,
                                modifier = Modifier.weight(1f)
                            )
                            GridButton(
                                title = "Asset Tracking",
                                subtitle = "",
                                icon = Icons.Default.TrackChanges,
                                backgroundColor = Color(0xFFFF9800).copy(alpha = 0.2f),
                                iconColor = Color(0xFFE65100),
                                onClick = { /* TODO */ },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            GridButton(
                                title = "SOP",
                                subtitle = "",
                                icon = Icons.Default.Description,
                                backgroundColor = Color(0xFF607D8B).copy(alpha = 0.2f),
                                iconColor = Color(0xFF37474F),
                                onClick = { /* TODO */ },
                                modifier = Modifier.weight(1f)
                            )
                            GridButton(
                                title = "Help",
                                subtitle = "",
                                icon = Icons.Default.Help,
                                backgroundColor = Color(0xFFF44336).copy(alpha = 0.2f),
                                iconColor = Color(0xFFC62828),
                                onClick = onNavigateToHelp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}

@Composable
private fun GridButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    backgroundColor: Color,
    iconColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val peacockBlue = Color(0xFF005F73)

    ElevatedCard(
        onClick = onClick,
        modifier = modifier
            .aspectRatio(1f)
            .fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = Color.White.copy(alpha = 0.95f)
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(backgroundColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    tint = iconColor
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = peacockBlue,
                textAlign = TextAlign.Center,
                maxLines = 2,
                minLines = 1
            )
            if (subtitle.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = peacockBlue.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
        }
    }
}