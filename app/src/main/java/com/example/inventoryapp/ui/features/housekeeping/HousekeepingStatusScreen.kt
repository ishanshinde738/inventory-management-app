package com.example.inventoryapp.ui.features.housekeeping

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HousekeepingStatusScreen(
    viewModel: HousekeepingItemViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val housekeepingItems by viewModel.housekeepingItems.collectAsState()

    val peacockBlue = Color(0xFF005F73)
    val lightSkyBlue = Color(0xFFE0F7FF)
    val titleBackgroundBlue = Color(0xFF0891B2)
    val titleGradientBlue = Color(0xFF0284C7)

    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(lightSkyBlue, lightSkyBlue.copy(0.9f), lightSkyBlue.copy(0.8f), lightSkyBlue)))) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.housekeeping_status), color = peacockBlue, fontWeight = FontWeight.SemiBold) },
                    navigationIcon = { Row { IconButton(onClick = onNavigateBack) { Icon(Icons.Default.ArrowBack, stringResource(R.string.back), tint = peacockBlue) }; IconButton(onClick = onNavigateToHome) { Icon(Icons.Default.Home, stringResource(R.string.home), tint = peacockBlue) } } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { paddingValues ->
            Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {

                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = titleBackgroundBlue), elevation = CardDefaults.cardElevation(8.dp), shape = RoundedCornerShape(16.dp)) {
                    Box(modifier = Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(titleBackgroundBlue, titleGradientBlue, titleBackgroundBlue))).padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.housekeeping_inventory), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = Color.White, textAlign = TextAlign.Center)
                    }
                }

                ElevatedCard(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.elevatedCardColors(containerColor = Color.White.copy(0.95f)), elevation = CardDefaults.elevatedCardElevation(6.dp), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(stringResource(R.string.executive_summary), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = peacockBlue, modifier = Modifier.padding(bottom = 16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(stringResource(R.string.report_header_total), style = MaterialTheme.typography.bodyLarge, color = peacockBlue.copy(0.8f))
                            Text("${housekeepingItems.size}", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = titleBackgroundBlue)
                        }
                    }
                }

                ElevatedCard(modifier = Modifier.weight(1f), colors = CardDefaults.elevatedCardColors(containerColor = Color.White.copy(0.95f)), elevation = CardDefaults.elevatedCardElevation(6.dp), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().background(titleBackgroundBlue.copy(0.1f), RoundedCornerShape(8.dp)).padding(vertical = 12.dp, horizontal = 8.dp)) {
                            TableCell(stringResource(R.string.report_header_sr), 0.15f, true, peacockBlue)
                            TableCell(stringResource(R.string.item_name), 0.4f, true, peacockBlue)
                            TableCell(stringResource(R.string.quantity), 0.2f, true, peacockBlue)
                            TableCell(stringResource(R.string.header_mrp), 0.25f, true, peacockBlue)
                        }
                        LazyColumn {
                            items(housekeepingItems) { item ->
                                Row(modifier = Modifier.fillMaxWidth().border(0.5.dp, peacockBlue.copy(0.2f), RoundedCornerShape(4.dp)).padding(vertical = 8.dp, horizontal = 8.dp)) {
                                    TableCell(item.id.toString(), 0.15f, false, peacockBlue)
                                    TableCell(item.name, 0.4f, false, peacockBlue)
                                    TableCell(item.quantity.toString(), 0.2f, false, peacockBlue)
                                    TableCell(String.format("%.2f", item.mrp ?: 0.0), 0.25f, false, peacockBlue)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.TableCell(text: String, weight: Float, isHeader: Boolean = false, textColor: Color) {
    Text(text = text, modifier = Modifier.weight(weight).padding(8.dp), fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal, textAlign = TextAlign.Center, fontSize = if (isHeader) 14.sp else 12.sp, color = if (isHeader) textColor else textColor.copy(alpha = 0.8f))
}