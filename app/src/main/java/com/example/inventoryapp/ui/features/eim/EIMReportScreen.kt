package com.example.inventoryapp.ui.features.eim

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.widget.DatePicker
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.inventoryapp.data.model.EIMStationaryItem
import kotlinx.coroutines.launch
// --- START: Added Missing Imports ---
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
// --- END: Added Missing Imports ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EimReportScreen(
    viewModel: EIMStationaryItemViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var itemsForReport by remember { mutableStateOf<List<EIMStationaryItem>>(emptyList()) }
    var showReport by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var isGeneratingPdf by remember { mutableStateOf(false) }

    val calendar = Calendar.getInstance()
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH)
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    val peacockBlue = Color(0xFF005F73)
    val lightSkyBlue = Color(0xFFE0F7FF)
    val titleBackgroundBlue = Color(0xFF0891B2)
    val titleGradientBlue = Color(0xFF0284C7)

    val startDatePickerDialog = DatePickerDialog(context, { _: DatePicker, sYear: Int, sMonth: Int, sDay: Int ->
        startDate = "$sDay/${sMonth + 1}/$sYear"
        showReport = false
    }, year, month, day)

    val endDatePickerDialog = DatePickerDialog(context, { _: DatePicker, eYear: Int, eMonth: Int, eDay: Int ->
        endDate = "$eDay/${eMonth + 1}/$eYear"
        showReport = false
    }, year, month, day)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        lightSkyBlue,
                        lightSkyBlue.copy(alpha = 0.9f),
                        lightSkyBlue.copy(alpha = 0.8f),
                        lightSkyBlue
                    )
                )
            )
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "EIM Status & Reports",
                            color = peacockBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    navigationIcon = {
                        Row {
                            IconButton(onClick = onNavigateBack) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    "Back",
                                    tint = peacockBlue
                                )
                            }
                            IconButton(onClick = onNavigateToHome) {
                                Icon(
                                    Icons.Default.Home,
                                    "Home",
                                    tint = peacockBlue
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            content = { paddingValues ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = titleBackgroundBlue
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            titleBackgroundBlue,
                                            titleGradientBlue,
                                            titleBackgroundBlue
                                        )
                                    )
                                )
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "EIM Status & Reports",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = Color.White.copy(alpha = 0.95f)
                        ),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            Text(
                                "Please select a date range",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = peacockBlue,
                                textAlign = TextAlign.Center
                            )

                            Button(
                                onClick = { startDatePickerDialog.show() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (startDate.isEmpty())
                                        peacockBlue.copy(alpha = 0.7f)
                                    else
                                        titleBackgroundBlue,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    if (startDate.isEmpty()) "Select Start Date" else "Start Date: $startDate",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }

                            Button(
                                onClick = { endDatePickerDialog.show() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (endDate.isEmpty())
                                        peacockBlue.copy(alpha = 0.7f)
                                    else
                                        titleBackgroundBlue,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    if (endDate.isEmpty()) "Select End Date" else "End Date: $endDate",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Button(
                                onClick = {
                                    itemsForReport = viewModel.getItemsWithinDateRange(startDate, endDate)
                                    showReport = true
                                },
                                enabled = startDate.isNotEmpty() && endDate.isNotEmpty(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF2196F3),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    "View Report",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }

                    if (showReport) {
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = Color.White.copy(alpha = 0.95f)
                            ),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Report for $startDate to $endDate",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = peacockBlue,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )

                                // --- CHANGE: UPDATED TABLE HEADERS ---
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            titleBackgroundBlue.copy(alpha = 0.1f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(vertical = 12.dp, horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TableCell(text = "Sr", weight = 0.8f, isHeader = true, peacockBlue)
                                    TableCell(text = "Item Name", weight = 2.5f, isHeader = true, peacockBlue)
                                    TableCell(text = "Qty", weight = 1.0f, isHeader = true, peacockBlue)
                                    TableCell(text = "MRP", weight = 1.2f, isHeader = true, peacockBlue)
                                    TableCell(text = "Total", weight = 1.5f, isHeader = true, peacockBlue)
                                }
                                // --- END CHANGE ---

                                if (itemsForReport.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "No items found for this date range.",
                                            color = peacockBlue.copy(alpha = 0.7f)
                                        )
                                    }
                                } else {
                                    LazyColumn(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(max = 300.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        // --- CHANGE: UPDATED TABLE ROWS ---
                                        itemsIndexed(itemsForReport) { index, item ->
                                            val totalValue = (item.mrp ?: 0.0) * item.quantity
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .border(
                                                        width = 0.5.dp,
                                                        color = peacockBlue.copy(alpha = 0.2f),
                                                        shape = RoundedCornerShape(4.dp)
                                                    )
                                                    .padding(vertical = 8.dp, horizontal = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                TableCell(text = (index + 1).toString(), weight = 0.8f, isHeader = false, peacockBlue)
                                                TableCell(text = item.name, weight = 2.5f, isHeader = false, peacockBlue, align = TextAlign.Start)
                                                TableCell(text = item.quantity.toString(), weight = 1.0f, isHeader = false, peacockBlue)
                                                TableCell(text = item.mrp?.let { String.format(Locale.getDefault(), "%.2f", it) } ?: "N/A", weight = 1.2f, isHeader = false, peacockBlue)
                                                TableCell(text = String.format(Locale.getDefault(), "%.2f", totalValue), weight = 1.5f, isHeader = false, peacockBlue)
                                            }
                                        }
                                        // --- END CHANGE ---
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                Button(
                                    onClick = {
                                        isGeneratingPdf = true
                                        scope.launch {
                                            try {
                                                val pdfFile = createAndShareEimPdf(context, itemsForReport, startDate, endDate)
                                                sharePdfViaEmail(context, pdfFile)
                                                snackbarHostState.showSnackbar("PDF report generated successfully!")
                                            } catch (e: Exception) {
                                                snackbarHostState.showSnackbar("Error generating PDF: ${e.message}")
                                            } finally {
                                                isGeneratingPdf = false
                                            }
                                        }
                                    },
                                    enabled = itemsForReport.isNotEmpty() && !isGeneratingPdf,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF4CAF50),
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    if (isGeneratingPdf) {
                                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                                    } else {
                                        Icon(Icons.Default.PictureAsPdf, "Generate PDF")
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            "Generate PDF Report",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        )
    }
}

@Composable
private fun RowScope.TableCell(
    text: String,
    weight: Float,
    isHeader: Boolean = false,
    textColor: Color,
    align: TextAlign = TextAlign.Center // Added alignment parameter
) {
    Text(
        text = text,
        modifier = Modifier
            .weight(weight)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
        textAlign = align, // Use the passed alignment
        fontSize = if (isHeader) 14.sp else 12.sp,
        color = if (isHeader) textColor else textColor.copy(alpha = 0.8f)
    )
}

private suspend fun createAndShareEimPdf(
    context: Context,
    items: List<EIMStationaryItem>,
    startDate: String,
    endDate: String
): File = withContext(kotlinx.coroutines.Dispatchers.IO) { // --- FIX: Added import ---
    val pdfDocument = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
    var page = pdfDocument.startPage(pageInfo)
    var canvas = page.canvas
    val paint = Paint()

    var yPosition = 40f
    paint.textSize = 16f
    paint.isFakeBoldText = true
    paint.color = Color(0xFF005F73).hashCode()
    canvas.drawText("EIM Stationary Report", (pageInfo.pageWidth / 2f) - 80, yPosition, paint)
    yPosition += 20f
    paint.textSize = 10f
    paint.isFakeBoldText = false
    paint.color = Color.Black.hashCode()
    canvas.drawText("Date Range: $startDate - $endDate", (pageInfo.pageWidth / 2f) - 60, yPosition, paint)
    yPosition += 40f

    paint.isFakeBoldText = true
    paint.color = Color.Black.hashCode()
    // --- CHANGE: UPDATED PDF HEADERS ---
    var xPosition = 40f
    canvas.drawText("Sr", xPosition, yPosition, paint)
    xPosition += 30f // 70
    canvas.drawText("Item Name", xPosition, yPosition, paint)
    xPosition += 250f // 320
    canvas.drawText("Qty", xPosition, yPosition, paint)
    xPosition += 70f // 390
    canvas.drawText("MRP", xPosition, yPosition, paint)
    xPosition += 70f // 460
    canvas.drawText("Total Value", xPosition, yPosition, paint)
    // --- END CHANGE ---

    yPosition += 20f
    canvas.drawLine(30f, yPosition - 15, pageInfo.pageWidth - 30f, yPosition - 15, paint)
    paint.isFakeBoldText = false

    var totalStockValue = 0.0

    // --- CHANGE: UPDATED PDF ROW DATA ---
    items.forEachIndexed { index, item ->
        if (yPosition > pageInfo.pageHeight - 50) {
            pdfDocument.finishPage(page)
            page = pdfDocument.startPage(pageInfo)
            canvas = page.canvas
            yPosition = 40f

            paint.isFakeBoldText = true
            xPosition = 40f
            canvas.drawText("Sr", xPosition, yPosition, paint)
            xPosition += 30f // 70
            canvas.drawText("Item Name", xPosition, yPosition, paint)
            xPosition += 250f // 320
            canvas.drawText("Qty", xPosition, yPosition, paint)
            xPosition += 70f // 390
            canvas.drawText("MRP", xPosition, yPosition, paint)
            xPosition += 70f // 460
            canvas.drawText("Total Value", xPosition, yPosition, paint)
            yPosition += 20f
            canvas.drawLine(30f, yPosition - 15, pageInfo.pageWidth - 30f, yPosition - 15, paint)
            paint.isFakeBoldText = false
        }

        val itemStockValue = (item.mrp ?: 0.0) * item.quantity
        totalStockValue += itemStockValue

        xPosition = 40f
        canvas.drawText((index + 1).toString(), xPosition, yPosition, paint)
        xPosition += 30f // 70
        canvas.drawText(item.name.take(35), xPosition, yPosition, paint) // Truncate long names
        xPosition += 250f // 320
        canvas.drawText(item.quantity.toString(), xPosition + 10, yPosition, paint) // Center align
        xPosition += 70f // 390
        canvas.drawText(String.format(Locale.getDefault(), "%.2f", item.mrp ?: 0.0), xPosition, yPosition, paint)
        xPosition += 70f // 460
        canvas.drawText(String.format(Locale.getDefault(), "%.2f", itemStockValue), xPosition, yPosition, paint)

        yPosition += 20f
    }
    // --- END CHANGE ---

    yPosition += 10f
    canvas.drawLine(30f, yPosition, pageInfo.pageWidth - 30f, yPosition, paint)
    yPosition += 20f
    paint.isFakeBoldText = true
    canvas.drawText("Total Stock Value:", 380f, yPosition, paint) // Adjusted position
    canvas.drawText(String.format(Locale.getDefault(), "%.2f", totalStockValue), 460f, yPosition, paint) // Adjusted position

    pdfDocument.finishPage(page)

    val file = File(context.cacheDir, "eim_report.pdf")
    pdfDocument.writeTo(FileOutputStream(file))
    pdfDocument.close()

    // --- FIX: Removed explicit 'return' ---
    file
}

private fun sharePdfViaEmail(context: Context, pdfFile: File) {
    val fileUri = FileProvider.getUriForFile(
        context,
        "com.example.inventoryapp.fileprovider",
        pdfFile
    )

    val shareIntent = Intent().apply {
        action = Intent.ACTION_SEND
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, fileUri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        putExtra(Intent.EXTRA_EMAIL, arrayOf("ishanshinde738@gmail.com"))
        // --- FIX: Added import for Date ---
        putExtra(Intent.EXTRA_SUBJECT, "EIM Report - ${SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())}")
        putExtra(Intent.EXTRA_TEXT, "Please find attached the generated EIM stationary report.")
    }
    context.startActivity(Intent.createChooser(shareIntent, "Share EIM Report Via"))
}