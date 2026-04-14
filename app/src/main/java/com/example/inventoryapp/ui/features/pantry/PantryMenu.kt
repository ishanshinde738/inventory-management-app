package com.example.inventoryapp.ui.features.pantry

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.inventoryapp.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantryMenu(
    onNavigateToAddItem: () -> Unit,
    onNavigateToUpdateItem: () -> Unit,
    onNavigateToItemTracking: () -> Unit,
    onNavigateToStatus: () -> Unit,
    onNavigateToUtilityUsage: () -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToReport: () -> Unit,
    onNavigateToHelp: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    val peacockBlue = Color(0xFF005F73)
    val titleBackgroundBlue = Color(0xFF0891B2)

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFE0F7FF))) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.menu_pantry), color = peacockBlue, fontWeight = FontWeight.SemiBold) },
                    navigationIcon = { IconButton(onClick = { showLogoutDialog = true }) { Icon(Icons.Default.ArrowBack, "Back", tint = peacockBlue) } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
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
                // --- UPDATED HEADER CARD ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = titleBackgroundBlue)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.anand_logo),
                            contentDescription = "ANAND Logo",
                            modifier = Modifier.height(40.dp),
                            contentScale = ContentScale.FillHeight,
                            colorFilter = ColorFilter.tint(Color.White)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.company_name),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.pantry_title),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.95f),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                PantryMenuButton(stringResource(R.string.pantry_add_item), stringResource(R.string.register_item_desc), Icons.Default.Add, onNavigateToAddItem, Color.White, Color(0xFF1976D2).copy(alpha = 0.3f), Color(0xFF0D47A1))
                PantryMenuButton(stringResource(R.string.pantry_update_qty), stringResource(R.string.item_update_desc), Icons.Default.Edit, onNavigateToUpdateItem, Color.White, Color(0xFF388E3C).copy(alpha = 0.3f), Color(0xFF1B5E20))
                PantryMenuButton(stringResource(R.string.pantry_utility), stringResource(R.string.utility_usage_desc), Icons.Default.Build, onNavigateToUtilityUsage, Color.White, Color(0xFFFF5722).copy(alpha = 0.3f), Color(0xFFBF360C))
                PantryMenuButton(stringResource(R.string.pantry_track), stringResource(R.string.track_changes_desc), Icons.Default.Timeline, onNavigateToItemTracking, Color.White, Color(0xFFFDD835).copy(alpha = 0.3f), Color(0xFFF57F17))
                PantryMenuButton("Pantry Status & Reports", stringResource(R.string.view_report), Icons.Default.BarChart, onNavigateToReport, Color.White, Color(0xFF9C27B0).copy(alpha = 0.3f), Color(0xFF6A1B9A))
                PantryMenuButton(stringResource(R.string.menu_help), stringResource(R.string.click_help), Icons.Default.HelpCenter, onNavigateToHelp, Color.White, Color(0xFFF44336).copy(alpha = 0.3f), Color(0xFFC62828))
                PantryMenuButton(stringResource(R.string.logout), stringResource(R.string.logout), Icons.Default.Logout, { showLogoutDialog = true }, Color.White, Color(0xFFF44336).copy(alpha = 0.3f), Color(0xFFD32F2F))
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(stringResource(R.string.confirm_logout)) },
            text = { Text(stringResource(R.string.confirm_logout_msg)) },
            confirmButton = { Button(onClick = { showLogoutDialog = false; onNavigateBack() }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))) { Text(stringResource(R.string.yes_logout)) } },
            dismissButton = { OutlinedButton(onClick = { showLogoutDialog = false }) { Text(stringResource(R.string.cancel)) } }
        )
    }
}

@Composable
private fun PantryMenuButton(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit, iconColor: Color, iconBgColor: Color, borderColor: Color) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.elevatedCardColors(containerColor = Color.White.copy(alpha = 0.95f)), elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(60.dp).clip(CircleShape).background(iconBgColor).border(3.dp, borderColor, CircleShape), contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(32.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold), color = Color(0xFF005F73))
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF005F73).copy(alpha = 0.7f))
            }
        }
    }
}