package com.example.inventoryapp.ui.features.housekeeping

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.inventoryapp.R
import com.example.inventoryapp.data.model.HousekeepingLogEntry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HousekeepingTrackingScreen(
    viewModel: HousekeepingItemViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val trackedItemNames by viewModel.trackedItemNames.collectAsState()
    val showCurrentMonth by viewModel.showCurrentMonthLogs.collectAsState()
    val filteredLogs by viewModel.filteredHousekeepingLogEntries.collectAsState()

    var selectedItemName by remember { mutableStateOf<String?>(null) }
    var isDropdownExpanded by remember { mutableStateOf(false) }

    val displayedLogs = remember(selectedItemName, filteredLogs) {
        if (selectedItemName == null) emptyList() else filteredLogs.filter { it.item_name == selectedItemName }
    }

    val peacockBlue = Color(0xFF005F73)
    val lightSkyBlue = Color(0xFFE0F7FF)
    val titleBackgroundBlue = Color(0xFF0891B2)
    val titleGradientBlue = Color(0xFF0284C7)

    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(lightSkyBlue, lightSkyBlue.copy(0.9f), lightSkyBlue.copy(0.8f), lightSkyBlue)))) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.track_changes), color = peacockBlue, fontWeight = FontWeight.SemiBold) },
                    navigationIcon = { Row { IconButton(onClick = onNavigateBack) { Icon(Icons.Default.ArrowBack, stringResource(R.string.back), tint = peacockBlue) }; IconButton(onClick = onNavigateToHome) { Icon(Icons.Default.Home, stringResource(R.string.home), tint = peacockBlue) } } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { paddingValues ->
            Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = titleBackgroundBlue), elevation = CardDefaults.cardElevation(8.dp), shape = RoundedCornerShape(16.dp)) {
                    Box(modifier = Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(titleBackgroundBlue, titleGradientBlue, titleBackgroundBlue))).padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.track_changes), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = Color.White, textAlign = TextAlign.Center)
                    }
                }

                ElevatedCard(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.elevatedCardColors(containerColor = Color.White.copy(0.95f)), elevation = CardDefaults.elevatedCardElevation(6.dp), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(stringResource(R.string.select_item_usage), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = peacockBlue, modifier = Modifier.padding(bottom = 12.dp))
                        ExposedDropdownMenuBox(expanded = isDropdownExpanded, onExpandedChange = { isDropdownExpanded = !isDropdownExpanded }) {
                            OutlinedTextField(value = selectedItemName ?: stringResource(R.string.select_item_usage), onValueChange = {}, readOnly = true, label = { Text(stringResource(R.string.select_item_usage)) }, trailingIcon = { Icon(if (isDropdownExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, null) }, modifier = Modifier.fillMaxWidth().menuAnchor())
                            ExposedDropdownMenu(expanded = isDropdownExpanded, onDismissRequest = { isDropdownExpanded = false }) {
                                trackedItemNames.forEach { itemName -> DropdownMenuItem(text = { Text(itemName) }, onClick = { selectedItemName = itemName; isDropdownExpanded = false }) }
                            }
                        }
                    }
                }

                Button(onClick = { viewModel.toggleLogTimeframe() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = titleBackgroundBlue.copy(0.8f))) {
                    Text(if (showCurrentMonth) stringResource(R.string.view_prev_month) else stringResource(R.string.view_curr_month))
                }

                if (selectedItemName != null) {
                    ElevatedCard(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.elevatedCardColors(containerColor = Color.White.copy(0.95f)), elevation = CardDefaults.elevatedCardElevation(6.dp), shape = RoundedCornerShape(12.dp)) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("${stringResource(R.string.activity_logs)}: $selectedItemName", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = peacockBlue, modifier = Modifier.padding(bottom = 16.dp))
                            if (displayedLogs.isEmpty()) { Text(stringResource(R.string.no_logs), style = MaterialTheme.typography.bodyLarge, color = peacockBlue.copy(0.6f)) }
                            else { LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { items(displayedLogs) { logEntry -> HousekeepingLogEntryCard(logEntry) } } }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun HousekeepingLogEntryCard(logEntry: HousekeepingLogEntry) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), elevation = CardDefaults.cardElevation(2.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = logEntry.timestamp, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Surface(color = MaterialTheme.colorScheme.primary.copy(0.2f), shape = RoundedCornerShape(12.dp)) {
                    Text(text = logEntry.field_name?.uppercase() ?: "UNKNOWN", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "From: ${logEntry.old_value ?: stringResource(R.string.n_a)}", fontSize = 14.sp)
            Text(text = "To: ${logEntry.new_value ?: stringResource(R.string.n_a)}", fontSize = 14.sp)
        }
    }
}