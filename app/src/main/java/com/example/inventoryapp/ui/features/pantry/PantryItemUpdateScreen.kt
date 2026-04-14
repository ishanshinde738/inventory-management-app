package com.example.inventoryapp.ui.features.pantry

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
import java.text.DecimalFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantryItemUpdateScreen(
    viewModel: PantryItemViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val pantryItems by viewModel.pantryItems.collectAsState()
    val selectedItem by viewModel.selectedItemToUpdate.collectAsState()
    val updatedQuantity by viewModel.updatedQuantity.collectAsState()
    val message by viewModel.message.collectAsState()
    val isDropdownExpanded by viewModel.isUpdateDropdownExpanded.collectAsState()
    val selectedItemName by viewModel.selectedItemNameForUpdateDropdown.collectAsState()
    val perishedQuantity by viewModel.perishedQuantity.collectAsState()
    val updatedMrp by viewModel.updatedItemMrp.collectAsState()
    val updatedExpiryDate by viewModel.updatedItemExpiryDate.collectAsState()

    val numberFormat = DecimalFormat("#,##,##,##0.00")
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val peacockBlue = Color(0xFF005F73)
    val lightSkyBlue = Color(0xFFE0F7FF)
    val titleBackgroundBlue = Color(0xFF0891B2)
    val titleGradientBlue = Color(0xFF0284C7)

    LaunchedEffect(message) { message?.let { coroutineScope.launch { snackbarHostState.showSnackbar(it); viewModel.clearMessage() } } }

    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(lightSkyBlue, lightSkyBlue.copy(0.9f), lightSkyBlue.copy(0.8f), lightSkyBlue)))) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.pantry_item_update), color = peacockBlue, fontWeight = FontWeight.SemiBold) },
                    navigationIcon = { Row { IconButton(onClick = onNavigateBack) { Icon(Icons.Default.ArrowBack, stringResource(R.string.back), tint = peacockBlue) }; IconButton(onClick = onNavigateToHome) { Icon(Icons.Default.Home, stringResource(R.string.home), tint = peacockBlue) } } },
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
                        Text(stringResource(R.string.select_pantry_update), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = peacockBlue)
                        ExposedDropdownMenuBox(expanded = isDropdownExpanded, onExpandedChange = { viewModel.toggleUpdateDropdown() }, modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(value = selectedItemName, onValueChange = {}, readOnly = true, label = { Text(stringResource(R.string.select_item_update), color = peacockBlue.copy(0.7f)) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDropdownExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = titleBackgroundBlue, unfocusedBorderColor = peacockBlue.copy(0.5f)))
                            ExposedDropdownMenu(expanded = isDropdownExpanded, onDismissRequest = { viewModel.toggleUpdateDropdown(false) }) {
                                pantryItems.forEach { item -> DropdownMenuItem(text = { Text(item.name, color = peacockBlue) }, onClick = { viewModel.loadItemForUpdate(item) }) }
                            }
                        }
                    }
                }

                selectedItem?.let { item ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.elevatedCardColors(containerColor = Color.White.copy(0.95f)), elevation = CardDefaults.elevatedCardElevation(6.dp), shape = RoundedCornerShape(12.dp)) {
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text("${stringResource(R.string.current_details)} ${item.name}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = peacockBlue)
                            DetailRow(stringResource(R.string.quantity) + ":", "${item.quantity}")
                            DetailRow(stringResource(R.string.header_mrp) + ":", "₹${numberFormat.format(updatedMrp.toDoubleOrNull() ?: item.mrp ?: 0.0)}")
                            DetailRow(stringResource(R.string.expiry_date) + ":", updatedExpiryDate.ifEmpty { item.expiryDate ?: stringResource(R.string.n_a) })

                            val stockValue = (updatedMrp.toDoubleOrNull() ?: item.mrp ?: 0.0) * item.quantity
                            DetailRow(stringResource(R.string.stock_value) + ":", "₹${numberFormat.format(stockValue)}", isHighlight = true)

                            Divider(color = peacockBlue.copy(0.2f), thickness = 1.dp)

                            OutlinedTextField(value = perishedQuantity, onValueChange = { viewModel.onPerishedQuantityChanged(it) }, label = { Text(stringResource(R.string.perished_qty), color = peacockBlue.copy(0.7f)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.error, unfocusedBorderColor = peacockBlue.copy(0.5f)))

                            Divider(color = peacockBlue.copy(0.2f), thickness = 1.dp)

                            OutlinedTextField(value = updatedQuantity, onValueChange = { viewModel.updateUpdatedItemQuantity(it) }, label = { Text(stringResource(R.string.new_total_qty), color = peacockBlue.copy(0.7f)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = titleBackgroundBlue, unfocusedBorderColor = peacockBlue.copy(0.5f)))

                            OutlinedTextField(value = updatedExpiryDate, onValueChange = { viewModel.updateUpdatedItemExpiryDate(it) }, label = { Text(stringResource(R.string.new_expiry_date), color = peacockBlue.copy(0.7f)) }, placeholder = { Text("DD/MM/YYYY") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = titleBackgroundBlue, unfocusedBorderColor = peacockBlue.copy(0.5f)))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { viewModel.saveUpdatedItem() }, modifier = Modifier.weight(1f).height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = titleBackgroundBlue, contentColor = Color.White), shape = RoundedCornerShape(12.dp)) { Text(stringResource(R.string.update)) }
                                OutlinedButton(onClick = { viewModel.clearUpdateStates() }, modifier = Modifier.weight(1f).height(56.dp), shape = RoundedCornerShape(12.dp)) { Text(stringResource(R.string.cancel), color = peacockBlue) }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String, isHighlight: Boolean = false, valueColor: Color = Color(0xFF0891B2)) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = if (isHighlight) FontWeight.SemiBold else FontWeight.Medium), color = Color(0xFF005F73).copy(alpha = 0.8f))
        Text(text = value, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = valueColor)
    }
}