// com.example.inventoryapp/MainMenuScreen.kt
package com.example.inventoryapp.ui.features.main

import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.inventoryapp.R

/**
 * MainMenuScreen
 *
 * NOTE: With department-based routing, regular users bypass this screen.
 * This screen is now primarily a fallback for:
 * - Users with unrecognized departments
 * - Testing purposes
 * - Future admin access from main menu
 *
 * Department users go directly to:
 * - Pantry users → ANAND_AUTOMOTIVE_MENU
 * - EIM users → EIM_MENU
 * - Housekeeping users → HOUSEKEEPING_MENU
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainMenuScreen(
    onNavigateBack: () -> Unit,
    onNavigateToAnandAutomotive: () -> Unit,
    onNavigateToHousekeeping: () -> Unit,
    onNavigateToEIM: () -> Unit,
    onNavigateToHelp: () -> Unit,
    onLogout: () -> Unit
) {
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
                    navigationIcon = {
                        IconButton(
                            onClick = { onNavigateBack() }
                        ) {
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = "Back to Login",
                                tint = peacockBlue
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { onLogout() }) {
                            Icon(
                                Icons.Default.Logout,
                                contentDescription = "Logout",
                                tint = peacockBlue
                            )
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
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ANAND Logo Header Card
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
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // ANAND Logo
                            Image(
                                painter = painterResource(id = R.drawable.anand_logo),
                                contentDescription = "ANAND Automotive Logo",
                                modifier = Modifier
                                    .height(45.dp)
                                    .widthIn(max = 120.dp),
                                contentScale = ContentScale.Fit,
                                colorFilter = ColorFilter.tint(Color.White)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            // Company Text
                            Column(
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(
                                    text = "ANAND Automotive Pvt Ltd",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = "Inventory Management System",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }

                // Welcome Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.95f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Welcome to Inventory Management",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = peacockBlue,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Select a module to manage your inventory",
                            style = MaterialTheme.typography.bodyMedium,
                            color = peacockBlue.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }

                // Menu Options
                // NOTE: All modules shown here. If you want to restrict this screen to admin only,
                // you can add department checks here. Currently kept as-is for fallback compatibility.

                MainMenuButton(
                    title = "Pantry Management",
                    subtitle = "Manage pantry items and consumables",
                    icon = Icons.Default.Restaurant,
                    backgroundColor = Color(0xFF4CAF50).copy(alpha = 0.2f),
                    iconColor = Color(0xFF2E7D32),
                    onClick = onNavigateToAnandAutomotive
                )

                MainMenuButton(
                    title = "Housekeeping",
                    subtitle = "Manage housekeeping supplies",
                    icon = Icons.Default.CleaningServices,
                    backgroundColor = Color(0xFF2196F3).copy(alpha = 0.2f),
                    iconColor = Color(0xFF1565C0),
                    onClick = onNavigateToHousekeeping
                )

                MainMenuButton(
                    title = "EIM Stationary",
                    subtitle = "Manage stationary and office supplies",
                    icon = Icons.Default.Inventory,
                    backgroundColor = Color(0xFFFF9800).copy(alpha = 0.2f),
                    iconColor = Color(0xFFE65100),
                    onClick = onNavigateToEIM
                )

                MainMenuButton(
                    title = "Help & Support",
                    subtitle = "Get help and documentation",
                    icon = Icons.Default.Help,
                    backgroundColor = Color(0xFF9C27B0).copy(alpha = 0.2f),
                    iconColor = Color(0xFF6A1B9A),
                    onClick = onNavigateToHelp
                )

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun MainMenuButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    backgroundColor: Color,
    iconColor: Color,
    onClick: () -> Unit
) {
    val peacockBlue = Color(0xFF005F73)

    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = Color.White.copy(alpha = 0.95f)
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(backgroundColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = iconColor
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = peacockBlue
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = peacockBlue.copy(alpha = 0.7f)
                )
            }

            Icon(
                Icons.Default.ArrowForwardIos,
                contentDescription = "Navigate",
                modifier = Modifier.size(16.dp),
                tint = peacockBlue.copy(alpha = 0.5f)
            )
        }
    }
}