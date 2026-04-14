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
fun ModifyEIMItemScreen(
    viewModel: EIMStationaryItemViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val eimItems by viewModel.eimItems.collectAsState()
    val selectedItem by viewModel.selectedEIMItemToModify.collectAsState()
    val modifiedItemName by viewModel.modifiedEIMItemName.collectAsState()
    val modifiedItemMrp by viewModel.modifiedEIMItemMrp.collectAsState()
    val message by viewModel.message.collectAsState()
    val isModifyDropdownExpanded by viewModel.isModifyDropdownExpanded.collectAsState()
    val selectedItemNameForModifyDropdown by viewModel.selectedItemNameForModifyDropdown.collectAsState()
    val lastModifiedItemName by viewModel.lastModifiedEIMItemName.collectAsState()
    val lastModifiedItemMrp by viewModel.lastModifiedEIMItemMrp.collectAsState()
    val lastModifiedItemTimestamp by viewModel.lastModifiedEIMItemTimestamp.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val peacockBlue = Color(0xFF005F73)
    val lightSkyBlue = Color(0xFFE0F7FF)
    val titleBackgroundBlue = Color(0xFF0891B2)
    val titleGradientBlue = Color(0xFF0284C7)

    LaunchedEffect(message) {
        message?.let {
            coroutineScope.launch { snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Short); viewModel.clearMessage() }
        }
    }

    DisposableEffect(Unit) { onDispose { viewModel.clearLastModifiedEIMItemInfo() } }

    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(lightSkyBlue, lightSkyBlue.copy(0.9f), lightSkyBlue.copy(0.8f), lightSkyBlue)))) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.modify_eim_item), color = peacockBlue, fontWeight = FontWeight.SemiBold) },
                    navigationIcon = { Row { IconButton(onClick = onNavigateBack) { Icon(Icons.Default.ArrowBack, stringResource(R.string.back), tint = peacockBlue) }; IconButton(onClick = onNavigateToHome) { Icon(Icons.Default.Home, stringResource(R.string.home), tint = peacockBlue) } } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { paddingValues ->
            Column(modifier = Modifier.fillMaxSize().padding(paddingValues).verticalScroll(rememberScrollState()).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {

                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = titleBackgroundBlue), elevation = CardDefaults.cardElevation(8.dp), shape = RoundedCornerShape(16.dp)) {
                    Box(modifier = Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(titleBackgroundBlue, titleGradientBlue, titleBackgroundBlue))).padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.modify_details), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = Color.White, textAlign = TextAlign.Center)
                    }
                }

                ElevatedCard(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.elevatedCardColors(containerColor = Color.White.copy(0.95f)), elevation = CardDefaults.elevatedCardElevation(6.dp), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(stringResource(R.string.select_item_update), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = peacockBlue)

                        ExposedDropdownMenuBox(expanded = isModifyDropdownExpanded, onExpandedChange = { viewModel.toggleModifyDropdown() }, modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(value = selectedItemNameForModifyDropdown, onValueChange = {}, readOnly = true, label = { Text(stringResource(R.string.select_item_update), color = peacockBlue.copy(0.7f)) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isModifyDropdownExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = titleBackgroundBlue, unfocusedBorderColor = peacockBlue.copy(0.5f), focusedTextColor = peacockBlue, unfocusedTextColor = peacockBlue))
                            ExposedDropdownMenu(expanded = isModifyDropdownExpanded, onDismissRequest = { viewModel.toggleModifyDropdown(false) }) {
                                if (eimItems.isEmpty()) { DropdownMenuItem(text = { Text(stringResource(R.string.no_items_pantry), color = peacockBlue.copy(0.6f)) }, onClick = { viewModel.toggleModifyDropdown(false) }, enabled = false) }
                                else { eimItems.forEach { item -> DropdownMenuItem(text = { Text(item.name, color = peacockBlue) }, onClick = { viewModel.loadEIMItemForModification(item) }) } }
                            }
                        }
                    }
                }

                selectedItem?.let { item ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.elevatedCardColors(containerColor = Color.White.copy(0.95f)), elevation = CardDefaults.elevatedCardElevation(6.dp), shape = RoundedCornerShape(12.dp)) {
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text("${stringResource(R.string.update)}: ${item.name}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = peacockBlue)

                            OutlinedTextField(value = modifiedItemName, onValueChange = { viewModel.updateModifiedEIMItemName(it) }, label = { Text(stringResource(R.string.new_item_name), color = peacockBlue.copy(0.7f)) }, modifier = Modifier.fillMaxWidth(), singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = titleBackgroundBlue, unfocusedBorderColor = peacockBlue.copy(0.5f), focusedTextColor = peacockBlue, unfocusedTextColor = peacockBlue))
                            OutlinedTextField(value = modifiedItemMrp, onValueChange = { viewModel.updateModifiedEIMItemMrp(it) }, label = { Text(stringResource(R.string.new_mrp_optional), color = peacockBlue.copy(0.7f)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = titleBackgroundBlue, unfocusedBorderColor = peacockBlue.copy(0.5f), focusedTextColor = peacockBlue, unfocusedTextColor = peacockBlue))

                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { viewModel.saveModifiedEIMItem() }, modifier = Modifier.weight(1f).height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = titleBackgroundBlue, contentColor = Color.White), shape = RoundedCornerShape(12.dp)) { Text(stringResource(R.string.save)) }
                                OutlinedButton(onClick = { viewModel.clearEIMModificationStates() }, modifier = Modifier.weight(1f).height(56.dp), shape = RoundedCornerShape(12.dp)) { Text(stringResource(R.string.cancel), color = peacockBlue) }
                            }
                        }
                    }
                }

                if (lastModifiedItemName != null && lastModifiedItemMrp != null) {
                    ElevatedCard(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF4CAF50).copy(0.1f)), elevation = CardDefaults.elevatedCardElevation(4.dp), shape = RoundedCornerShape(12.dp)) {
                        Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(R.string.item_updated_success), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF2E7D32), modifier = Modifier.padding(bottom = 4.dp))
                            Text("${stringResource(R.string.item_name)}: $lastModifiedItemName", style = MaterialTheme.typography.bodyLarge, color = peacockBlue)
                            Text("MRP: $lastModifiedItemMrp", style = MaterialTheme.typography.bodyLarge, color = peacockBlue)
                            lastModifiedItemTimestamp?.let { Text("${stringResource(R.string.log_updated)}: $it", style = MaterialTheme.typography.bodySmall, color = peacockBlue.copy(0.7f), modifier = Modifier.padding(top = 4.dp)) }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}