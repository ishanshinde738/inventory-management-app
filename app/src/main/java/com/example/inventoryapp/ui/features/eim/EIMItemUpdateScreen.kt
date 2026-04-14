package com.example.inventoryapp.ui.features.eim

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.inventoryapp.R
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EIMItemUpdateScreen(
    viewModel: EIMStationaryItemViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val eimItems by viewModel.eimItems.collectAsState()
    val selectedItem by viewModel.selectedEIMItemToUpdate.collectAsState()
    val updatedQuantity by viewModel.updatedEIMItemQuantity.collectAsState()
    val message by viewModel.message.collectAsState()
    val isUpdateDropdownExpanded by viewModel.isUpdateDropdownExpanded.collectAsState()
    val selectedItemNameForUpdateDropdown by viewModel.selectedItemNameForUpdateDropdown.collectAsState()
    val lastUpdatedItemName by viewModel.lastUpdatedEIMItemName.collectAsState()
    val lastUpdatedItemQuantity by viewModel.lastUpdatedEIMItemQuantity.collectAsState()
    val lastUpdatedItemMrp by viewModel.lastUpdatedEIMItemMrp.collectAsState()
    val lastUpdatedItemTimestamp by viewModel.lastUpdatedEIMItemTimestamp.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val peacockBlue = Color(0xFF005F73)
    val lightSkyBlue = Color(0xFFE0F7FF)
    val titleBackgroundBlue = Color(0xFF0891B2)
    val titleGradientBlue = Color(0xFF0284C7)

    LaunchedEffect(message) { message?.let { coroutineScope.launch { snackbarHostState.showSnackbar(it); viewModel.clearMessage() } } }
    DisposableEffect(Unit) { onDispose { viewModel.clearLastUpdatedEIMItemInfo() } }

    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(lightSkyBlue, lightSkyBlue.copy(0.9f), lightSkyBlue.copy(0.8f), lightSkyBlue)))) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.item_update), color = peacockBlue, fontWeight = FontWeight.SemiBold) },
                    navigationIcon = { Row { IconButton(onClick = onNavigateBack) { Icon(Icons.Default.ArrowBack, "Back", tint = peacockBlue) }; IconButton(onClick = onNavigateToHome) { Icon(Icons.Default.Home, "Home", tint = peacockBlue) } } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { paddingValues ->
            Column(modifier = Modifier.fillMaxSize().padding(paddingValues).verticalScroll(rememberScrollState()).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {

                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = titleBackgroundBlue), elevation = CardDefaults.cardElevation(8.dp), shape = RoundedCornerShape(16.dp)) {
                    Box(modifier = Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(titleBackgroundBlue, titleGradientBlue, titleBackgroundBlue))).padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.update_pantry_quantities), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = Color.White, textAlign = TextAlign.Center)
                    }
                }

                ElevatedCard(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.elevatedCardColors(containerColor = Color.White.copy(0.95f)), elevation = CardDefaults.elevatedCardElevation(6.dp), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(stringResource(R.string.select_item_update), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = peacockBlue)
                        ExposedDropdownMenuBox(expanded = isUpdateDropdownExpanded, onExpandedChange = { viewModel.toggleUpdateDropdown() }, modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(value = selectedItemNameForUpdateDropdown, onValueChange = {}, readOnly = true, label = { Text(stringResource(R.string.select_item_update), color = peacockBlue.copy(0.7f)) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isUpdateDropdownExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = titleBackgroundBlue, unfocusedBorderColor = peacockBlue.copy(0.5f), focusedTextColor = peacockBlue, unfocusedTextColor = peacockBlue))
                            ExposedDropdownMenu(expanded = isUpdateDropdownExpanded, onDismissRequest = { viewModel.toggleUpdateDropdown(false) }) {
                                eimItems.forEach { item -> DropdownMenuItem(text = { Text(item.name, color = peacockBlue) }, onClick = { viewModel.loadEIMItemForUpdate(item) }) }
                            }
                        }
                    }
                }

                selectedItem?.let { item ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.elevatedCardColors(containerColor = Color.White.copy(0.95f)), elevation = CardDefaults.elevatedCardElevation(6.dp), shape = RoundedCornerShape(12.dp)) {
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("${stringResource(R.string.current_details)} ${item.name}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = peacockBlue)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(stringResource(R.string.quantity) + ":", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium), color = peacockBlue.copy(0.8f))
                                Text("${item.quantity}", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = titleBackgroundBlue)
                            }
                            OutlinedTextField(value = updatedQuantity, onValueChange = { viewModel.updateUpdatedEIMItemQuantity(it) }, label = { Text(stringResource(R.string.new_quantity), color = peacockBlue.copy(0.7f)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = titleBackgroundBlue, unfocusedBorderColor = peacockBlue.copy(0.5f), focusedTextColor = peacockBlue, unfocusedTextColor = peacockBlue))
                            Button(onClick = { viewModel.saveUpdatedEIMItem() }, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = titleBackgroundBlue, contentColor = Color.White), shape = RoundedCornerShape(12.dp)) { Text(stringResource(R.string.update), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)) }
                        }
                    }
                }

                if (lastUpdatedItemName != null) {
                    ElevatedCard(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF4CAF50).copy(0.1f)), elevation = CardDefaults.elevatedCardElevation(6.dp), shape = RoundedCornerShape(12.dp)) {
                        Column(modifier = Modifier.padding(20.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(R.string.item_updated_success), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF2E7D32), modifier = Modifier.padding(bottom = 8.dp))
                            Text("${stringResource(R.string.item_name)}: $lastUpdatedItemName", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = peacockBlue)
                            Text("${stringResource(R.string.new_quantity)}: $lastUpdatedItemQuantity", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = titleBackgroundBlue)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}