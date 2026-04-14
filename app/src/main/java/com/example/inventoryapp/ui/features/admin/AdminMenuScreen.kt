package com.example.inventoryapp.ui.features.admin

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.inventoryapp.R

@Composable
fun AdminMenuScreen(
    onNavigateToUserStatus: () -> Unit,
    onNavigateToViewLog: () -> Unit,
    onNavigateToGenerateReport: () -> Unit,
    onLogout: () -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier.fillMaxSize().background(Color.White)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.anand_logo),
                        contentDescription = "Logo",
                        modifier = Modifier.height(80.dp).padding(bottom = 8.dp)
                    )
                    Text(
                        text = stringResource(R.string.admin_control_panel),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1976D2)
                    )
                    Text(
                        text = stringResource(R.string.inventory_management_system),
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }

            // Buttons
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AdminMenuButton(
                    title = stringResource(R.string.user_status),
                    subtitle = stringResource(R.string.user_management),
                    icon = Icons.Default.Person,
                    onClick = onNavigateToUserStatus
                )

                AdminMenuButton(
                    title = stringResource(R.string.view_log),
                    subtitle = stringResource(R.string.activity_logs),
                    icon = Icons.Default.List,
                    onClick = onNavigateToViewLog
                )

                AdminMenuButton(
                    title = stringResource(R.string.generate_report),
                    subtitle = stringResource(R.string.monthly_report_title),
                    icon = Icons.Default.Assessment,
                    onClick = onNavigateToGenerateReport
                )

                Spacer(modifier = Modifier.height(8.dp))

                AdminMenuButton(
                    title = stringResource(R.string.logout),
                    subtitle = "",
                    icon = Icons.Default.Logout,
                    onClick = { showLogoutDialog = true },
                    backgroundColor = Color(0xFFD32F2F),
                    textColor = Color.White
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, null, tint = Color(0xFFFF9800))
                    Text(stringResource(R.string.confirm_logout))
                }
            },
            text = { Text(stringResource(R.string.confirm_logout_msg)) },
            confirmButton = {
                Button(
                    onClick = { showLogoutDialog = false; onLogout() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) {
                    Text(stringResource(R.string.yes_logout))
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showLogoutDialog = false }) { Text(stringResource(R.string.cancel)) }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
private fun AdminMenuButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    backgroundColor: Color = Color(0xFF1976D2),
    textColor: Color = Color.White
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(80.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = textColor, modifier = Modifier.size(32.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textColor)
                if (subtitle.isNotEmpty()) {
                    Text(text = subtitle, fontSize = 13.sp, color = textColor.copy(alpha = 0.9f))
                }
            }
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = textColor.copy(alpha = 0.7f))
        }
    }
}