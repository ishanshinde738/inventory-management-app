package com.example.inventoryapp.ui.features.pantry

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.inventoryapp.R

@Composable
fun AnandAutomotiveMenu(
    onNavigateBack: () -> Unit,
    onNavigateToItemUpdate: () -> Unit,
    onNavigateToItemRegistration: () -> Unit,
    onNavigateToTrack: () -> Unit,
    onNavigateToStatus: () -> Unit,
    onNavigateToReport: () -> Unit,
    onNavigateToHomeScreen: () -> Unit,
    onNavigateToHelp: () -> Unit
) {
    // State for logout confirmation dialog
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Scroll state for the menu
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo and Title
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.anand_logo),
                        contentDescription = "ANAND Logo",
                        modifier = Modifier
                            .height(80.dp)
                            .padding(bottom = 8.dp)
                    )
                    Text(
                        text = "Pantry Department",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1976D2)
                    )
                    Text(
                        text = "Anand Automotive Inventory",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }

            // Menu Options
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Item Update Button
                PantryMenuButton(
                    title = "Item Update",
                    subtitle = "Add or remove stock quantity",
                    icon = Icons.Default.Update,
                    onClick = onNavigateToItemUpdate,
                    backgroundColor = Color(0xFF1976D2)
                )

                // Item Registration Button
                PantryMenuButton(
                    title = "Item Registration",
                    subtitle = "Register, modify, or remove items",
                    icon = Icons.Default.AppRegistration,
                    onClick = onNavigateToItemRegistration,
                    backgroundColor = Color(0xFF1976D2)
                )

                // Track Items Button
                PantryMenuButton(
                    title = "Track Items",
                    subtitle = "View item transaction history",
                    icon = Icons.Default.History,
                    onClick = onNavigateToTrack,
                    backgroundColor = Color(0xFF1976D2)
                )

                // Status Button
                PantryMenuButton(
                    title = "Status",
                    subtitle = "Check current inventory status",
                    icon = Icons.Default.Inventory,
                    onClick = onNavigateToStatus,
                    backgroundColor = Color(0xFF1976D2)
                )

                // Report Button
                PantryMenuButton(
                    title = "Report",
                    subtitle = "Generate inventory reports",
                    icon = Icons.Default.Assessment,
                    onClick = onNavigateToReport,
                    backgroundColor = Color(0xFF1976D2)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Help Button
                PantryMenuButton(
                    title = "Help",
                    subtitle = "Get assistance and guidelines",
                    icon = Icons.Default.Help,
                    onClick = onNavigateToHelp,
                    backgroundColor = Color(0xFF388E3C),
                    textColor = Color.White
                )

                // Logout Button
                PantryMenuButton(
                    title = "Logout",
                    subtitle = "Exit pantry department",
                    icon = Icons.Default.Logout,
                    onClick = { showLogoutDialog = true },
                    backgroundColor = Color(0xFFD32F2F),
                    textColor = Color.White
                )
            }

            // Add bottom padding for scroll
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Logout Confirmation Dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = Color(0xFFFF9800)
                    )
                    Text(
                        text = "Confirm Logout",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Text(
                    text = "Are you sure you want to logout?\n\nYou will need to login again to access the Pantry Department.",
                    fontSize = 16.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onNavigateBack() // This calls authViewModel.logout() and navigates to LOGIN
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Yes, Logout")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showLogoutDialog = false },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFF1976D2)
                    )
                ) {
                    Text("Cancel")
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
private fun PantryMenuButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    backgroundColor: Color = Color(0xFF1976D2),
    textColor: Color = Color.White
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(32.dp)
            )
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = textColor.copy(alpha = 0.9f)
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = textColor.copy(alpha = 0.7f)
            )
        }
    }
}