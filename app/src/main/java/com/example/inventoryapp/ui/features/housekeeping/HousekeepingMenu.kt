package com.example.inventoryapp.ui.features.housekeeping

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
import androidx.compose.ui.graphics.vector.ImageVector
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
fun HousekeepingMenu(
    onNavigateToAddItem: () -> Unit,
    onNavigateToViewItems: () -> Unit,
    onNavigateToEditItem: () -> Unit,
    onNavigateToDeleteItem: () -> Unit,
    onNavigateToUpdateItem: () -> Unit,
    onNavigateToItemTracking: () -> Unit,
    onNavigateToUtilityUsage: () -> Unit,
    onNavigateToStatus: () -> Unit,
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
                    title = { Text(stringResource(R.string.menu_housekeeping), color = peacockBlue, fontWeight = FontWeight.SemiBold) },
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

                // --- HEADER CARD ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = titleBackgroundBlue)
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
                            text = stringResource(R.string.housekeeping_title),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.95f),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // BUTTON 1: Register Item - WHITE ICON + DARK BLUE BORDER
                HousekeepingMenuButton(
                    title = stringResource(R.string.register_item),
                    subtitle = stringResource(R.string.register_item_desc),
                    icon = Icons.Default.Add,
                    iconColor = Color.White,
                    iconBgColor = Color(0xFF1976D2).copy(alpha = 0.3f),
                    borderColor = Color(0xFF0D47A1),
                    onClick = onNavigateToAddItem
                )

                // BUTTON 2: Update - WHITE ICON + DARK GREEN BORDER
                HousekeepingMenuButton(
                    title = stringResource(R.string.update),
                    subtitle = stringResource(R.string.item_update_desc),
                    icon = Icons.Default.Edit,
                    iconColor = Color.White,
                    iconBgColor = Color(0xFF388E3C).copy(alpha = 0.3f),
                    borderColor = Color(0xFF1B5E20),
                    onClick = onNavigateToUpdateItem
                )

                // BUTTON 3: Use Item - WHITE ICON + DARK ORANGE/RED BORDER
                HousekeepingMenuButton(
                    title = stringResource(R.string.utility_usage),
                    subtitle = stringResource(R.string.utility_usage_desc),
                    icon = Icons.Default.Build,
                    iconColor = Color.White,
                    iconBgColor = Color(0xFFFF5722).copy(alpha = 0.3f),
                    borderColor = Color(0xFFBF360C),
                    onClick = onNavigateToUtilityUsage
                )

                // BUTTON 4: Track Item Use - WHITE ICON + DARK YELLOW BORDER
                HousekeepingMenuButton(
                    title = stringResource(R.string.track_changes),
                    subtitle = stringResource(R.string.track_changes_desc),
                    icon = Icons.Default.Timeline,
                    iconColor = Color.White,
                    iconBgColor = Color(0xFFFDD835).copy(alpha = 0.3f),
                    borderColor = Color(0xFFF57F17),
                    onClick = onNavigateToItemTracking
                )

                // BUTTON 5: Usage Status and Reports - WHITE ICON + PURPLE BORDER
                HousekeepingMenuButton(
                    title = stringResource(R.string.housekeeping_status_reports),
                    subtitle = stringResource(R.string.view_report),
                    icon = Icons.Default.BarChart,
                    iconColor = Color.White,
                    iconBgColor = Color(0xFF9C27B0).copy(alpha = 0.3f),
                    borderColor = Color(0xFF6A1B9A),
                    onClick = onNavigateToReport
                )

                // BUTTON 6: Help & Support - WHITE ICON + RED BORDER
                HousekeepingMenuButton(
                    title = stringResource(R.string.menu_help),
                    subtitle = stringResource(R.string.click_help),
                    icon = Icons.Default.HelpCenter,
                    iconColor = Color.White,
                    iconBgColor = Color(0xFFF44336).copy(alpha = 0.3f),
                    borderColor = Color(0xFFC62828),
                    onClick = onNavigateToHelp
                )

                // BUTTON 7: Logout - WHITE ICON + DARK RED BORDER
                HousekeepingMenuButton(
                    title = stringResource(R.string.logout),
                    subtitle = stringResource(R.string.logout),
                    icon = Icons.Default.Logout,
                    iconColor = Color.White,
                    iconBgColor = Color(0xFFF44336).copy(alpha = 0.3f),
                    borderColor = Color(0xFFD32F2F),
                    onClick = { showLogoutDialog = true }
                )
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(stringResource(R.string.confirm_logout)) },
            text = { Text(stringResource(R.string.confirm_logout_msg)) },
            confirmButton = {
                Button(
                    onClick = { showLogoutDialog = false; onNavigateBack() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) {
                    Text(stringResource(R.string.yes_logout))
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showLogoutDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun HousekeepingMenuButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconColor: Color,
    iconBgColor: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White.copy(alpha = 0.95f)),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(iconBgColor)
                    .border(3.dp, borderColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                    tint = iconColor
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFF005F73)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF005F73).copy(alpha = 0.7f)
                )
            }
        }
    }
}