package com.example.inventoryapp.ui.features.pantry

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
fun AddItemWithMrpScreen(
    viewModel: PantryItemViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val itemName by viewModel.addItemName.collectAsState()
    val itemSubcategory by viewModel.addItemSubcategory.collectAsState()
    val predefinedItems = viewModel.predefinedItems
    val subcategories = viewModel.subcategories

    var itemNameExpanded by remember { mutableStateOf(false) }
    var subcategoryExpanded by remember { mutableStateOf(false) }

    val message by viewModel.message.collectAsState()
    val lastAddedItemName by viewModel.lastAddedItemName.collectAsState()
    val lastAddedItemMrp by viewModel.lastAddedItemMrp.collectAsState()
    val lastAddedItemTimestamp by viewModel.lastAddedItemTimestamp.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val peacockBlue = Color(0xFF005F73)
    val lightSkyBlue = Color(0xFFE0F7FF)
    val titleBackgroundBlue = Color(0xFF0891B2)
    val titleGradientBlue = Color(0xFF0284C7)

    LaunchedEffect(message) {
        message?.let {
            coroutineScope.launch { snackbarHostState.showSnackbar(it); viewModel.clearMessage() }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(lightSkyBlue, lightSkyBlue.copy(0.9f), lightSkyBlue.copy(0.8f), lightSkyBlue)))) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    // --- FIX: Changed 'add_pantry_item' to 'pantry_add_item' ---
                    title = { Text(stringResource(R.string.pantry_add_item), color = peacockBlue, fontWeight = FontWeight.SemiBold) },
                    navigationIcon = { Row { IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = peacockBlue) }; IconButton(onClick = onNavigateToHome) { Icon(Icons.Default.Home, stringResource(R.string.home), tint = peacockBlue) } } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { paddingValues ->
            Column(modifier = Modifier.fillMaxSize().padding(paddingValues).verticalScroll(rememberScrollState()).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {

                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = titleBackgroundBlue), elevation = CardDefaults.cardElevation(8.dp), shape = RoundedCornerShape(16.dp)) {
                    Box(modifier = Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(titleBackgroundBlue, titleGradientBlue, titleBackgroundBlue))).padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.add_new_pantry_item), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = Color.White, textAlign = TextAlign.Center)
                    }
                }

                ElevatedCard(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.elevatedCardColors(containerColor = Color.White.copy(0.95f)), elevation = CardDefaults.elevatedCardElevation(6.dp), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(stringResource(R.string.item_information), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = peacockBlue)

                        ExposedDropdownMenuBox(expanded = itemNameExpanded, onExpandedChange = { itemNameExpanded = !itemNameExpanded }, modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(value = itemName, onValueChange = {}, readOnly = true, label = { Text(stringResource(R.string.item_name), color = peacockBlue.copy(0.7f)) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = itemNameExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = titleBackgroundBlue, unfocusedBorderColor = peacockBlue.copy(0.5f)))
                            ExposedDropdownMenu(expanded = itemNameExpanded, onDismissRequest = { itemNameExpanded = false }) {
                                predefinedItems.forEach { item -> DropdownMenuItem(text = { Text(item) }, onClick = { viewModel.updateAddItemName(item); itemNameExpanded = false }) }
                            }
                        }

                        ExposedDropdownMenuBox(expanded = subcategoryExpanded, onExpandedChange = { subcategoryExpanded = !subcategoryExpanded }, modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(value = itemSubcategory, onValueChange = {}, readOnly = true, label = { Text(stringResource(R.string.subcategory), color = peacockBlue.copy(0.7f)) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subcategoryExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = titleBackgroundBlue, unfocusedBorderColor = peacockBlue.copy(0.5f)))
                            ExposedDropdownMenu(expanded = subcategoryExpanded, onDismissRequest = { subcategoryExpanded = false }) {
                                subcategories.forEach { category -> DropdownMenuItem(text = { Text(category) }, onClick = { viewModel.updateAddItemSubcategory(category); subcategoryExpanded = false }) }
                            }
                        }

                        Button(onClick = { viewModel.submitNewPantryItemWithMrp() }, modifier = Modifier.fillMaxWidth().height(56.dp), enabled = itemName.isNotBlank() && itemSubcategory.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = titleBackgroundBlue, contentColor = Color.White), shape = RoundedCornerShape(12.dp)) {
                            Text(stringResource(R.string.submit), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                        }
                    }
                }

                if (lastAddedItemName != null) {
                    ElevatedCard(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF4CAF50).copy(0.1f)), elevation = CardDefaults.elevatedCardElevation(6.dp), shape = RoundedCornerShape(12.dp)) {
                        Column(modifier = Modifier.padding(20.dp).fillMaxWidth()) {
                            Text(stringResource(R.string.success_added), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF2E7D32), modifier = Modifier.padding(bottom = 8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${stringResource(R.string.item_name)}:", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium), color = peacockBlue.copy(0.8f))
                                Text(lastAddedItemName!!, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = peacockBlue)
                            }
                            lastAddedItemTimestamp?.let { Text("${stringResource(R.string.log_created)}: $it", style = MaterialTheme.typography.bodySmall, color = peacockBlue.copy(0.6f), modifier = Modifier.padding(top = 8.dp)) }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}