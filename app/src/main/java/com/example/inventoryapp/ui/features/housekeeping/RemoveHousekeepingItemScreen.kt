package com.example.inventoryapp.ui.features.housekeeping

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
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
import com.example.inventoryapp.R
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemoveHousekeepingItemScreen(
    viewModel: HousekeepingItemViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val housekeepingItems by viewModel.housekeepingItems.collectAsState()
    val message by viewModel.message.collectAsState()
    val isRemoveDropdownExpanded by viewModel.isRemoveDropdownExpanded.collectAsState()
    val selectedItemName by viewModel.selectedItemNameForRemoveDropdown.collectAsState()
    val selectedItemToRemove by viewModel.selectedHousekeepingItemToRemove.collectAsState()
    val lastRemovedItemName by viewModel.lastRemovedHousekeepingItemName.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val peacockBlue = Color(0xFF005F73)
    val lightSkyBlue = Color(0xFFE0F7FF)
    val titleBackgroundBlue = Color(0xFF0891B2)
    val titleGradientBlue = Color(0xFF0284C7)

    LaunchedEffect(message) { message?.let { coroutineScope.launch { snackbarHostState.showSnackbar(it); viewModel.clearMessage() } } }
    DisposableEffect(Unit) { onDispose { viewModel.clearLastRemovedHousekeepingItemInfo(); viewModel.clearRemoveHousekeepingStates() } }

    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(lightSkyBlue, lightSkyBlue.copy(0.9f), lightSkyBlue.copy(0.8f), lightSkyBlue)))) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.delete), color = peacockBlue, fontWeight = FontWeight.SemiBold) },
                    navigationIcon = { Row { IconButton(onClick = onNavigateBack) { Icon(Icons.Default.ArrowBack, stringResource(R.string.back), tint = peacockBlue) }; IconButton(onClick = onNavigateToHome) { Icon(Icons.Default.Home, stringResource(R.string.home), tint = peacockBlue) } } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { paddingValues ->
            Column(modifier = Modifier.fillMaxSize().padding(paddingValues).verticalScroll(rememberScrollState()).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {

                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = titleBackgroundBlue), elevation = CardDefaults.cardElevation(8.dp), shape = RoundedCornerShape(16.dp)) {
                    Box(modifier = Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(titleBackgroundBlue, titleGradientBlue, titleBackgroundBlue))).padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.delete), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = Color.White, textAlign = TextAlign.Center)
                    }
                }

                ElevatedCard(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.elevatedCardColors(containerColor = Color.White.copy(0.95f)), elevation = CardDefaults.elevatedCardElevation(6.dp), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(stringResource(R.string.select_item_update), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = peacockBlue)
                        ExposedDropdownMenuBox(expanded = isRemoveDropdownExpanded, onExpandedChange = { viewModel.toggleRemoveDropdown() }, modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(value = selectedItemName, onValueChange = {}, readOnly = true, label = { Text(stringResource(R.string.select_item_update), color = peacockBlue.copy(0.7f)) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isRemoveDropdownExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = titleBackgroundBlue, unfocusedBorderColor = peacockBlue.copy(0.5f)))
                            ExposedDropdownMenu(expanded = isRemoveDropdownExpanded, onDismissRequest = { viewModel.toggleRemoveDropdown(false) }) {
                                housekeepingItems.forEach { item -> DropdownMenuItem(text = { Text(item.name, color = peacockBlue) }, onClick = { viewModel.selectHousekeepingItemForRemoval(item) }) }
                            }
                        }
                    }
                }

                selectedItemToRemove?.let { item ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(0.8f)), elevation = CardDefaults.elevatedCardElevation(6.dp), shape = RoundedCornerShape(12.dp)) {
                        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(stringResource(R.string.confirm_logout), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onErrorContainer)
                            Text("${stringResource(R.string.item_name)}: ${item.name}", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onErrorContainer)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { viewModel.confirmHousekeepingRemoval() }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error), modifier = Modifier.weight(1f).height(56.dp), shape = RoundedCornerShape(12.dp)) { Text(stringResource(R.string.delete)) }
                                OutlinedButton(onClick = { viewModel.clearRemoveHousekeepingStates() }, modifier = Modifier.weight(1f).height(56.dp), shape = RoundedCornerShape(12.dp)) { Text(stringResource(R.string.cancel), color = peacockBlue) }
                            }
                        }
                    }
                }

                if (lastRemovedItemName != null) {
                    ElevatedCard(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF4CAF50).copy(0.1f)), elevation = CardDefaults.elevatedCardElevation(6.dp), shape = RoundedCornerShape(12.dp)) {
                        Column(modifier = Modifier.padding(20.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(R.string.success_deleted), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF2E7D32))
                            Text("${stringResource(R.string.item_name)}: $lastRemovedItemName", style = MaterialTheme.typography.bodyLarge, color = peacockBlue)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}