package com.example.inventoryapp.ui.features.shared

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
// --- FIX 1: Import the original Room models ---
import com.example.inventoryapp.data.model.EIMLogEntry
import com.example.inventoryapp.data.model.HousekeepingLogEntry
import com.example.inventoryapp.data.model.PantryLogEntry
// --- END FIX 1 ---
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

// Data class to represent unified log entry
data class UnifiedLogEntry(
    val id: String,
    val module: String,
    val itemName: String,
    val fieldName: String,
    val oldValue: String?,
    val newValue: String?,
    val timestamp: String,
    val action: String,
    val recordId: String // Changed to String to support all modules
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewLogScreen(
    // --- FIX 2: Change parameters back to Room models ---
    pantryLogEntries: List<PantryLogEntry>,
    eimLogEntries: List<EIMLogEntry>,
    housekeepingLogEntries: List<HousekeepingLogEntry>,
    // --- END FIX 2 ---
    onNavigateBack: () -> Unit
) {
    val peacockBlue = Color(0xFF005F73)
    val lightSkyBlue = Color(0xFFE0F7FF)
    val titleBackgroundBlue = Color(0xFF0891B2)
    val titleGradientBlue = Color(0xFF0284C7)
    val alternateRowColor = Color(0xFFF0F9FF)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var isGeneratingPdf by remember { mutableStateOf(false) }

    // Convert all log entries to unified format
    val allLogs = remember(pantryLogEntries, eimLogEntries, housekeepingLogEntries) {
        val unified = mutableListOf<UnifiedLogEntry>()

        // --- FIX 3: Revert Pantry mapping to use Room model properties ---
        pantryLogEntries.forEach { entry ->
            unified.add(
                UnifiedLogEntry(
                    id = "P${entry.log_id}",
                    module = "Pantry",
                    itemName = entry.item_name,
                    fieldName = entry.field_name,
                    oldValue = entry.old_value,
                    newValue = entry.new_value,
                    timestamp = entry.timestamp,
                    action = determineAction(entry.old_value, entry.new_value),
                    recordId = entry.record_id.toString() // Convert Int to String
                )
            )
        }
        // --- END FIX 3 ---

        // --- FIX 4: Revert EIM mapping to use Room model properties ---
        eimLogEntries.forEach { entry ->
            unified.add(
                UnifiedLogEntry(
                    id = "E${entry.log_id}",
                    module = "EIM",
                    itemName = entry.item_name,
                    fieldName = entry.field_name,
                    oldValue = entry.old_value,
                    newValue = entry.new_value,
                    timestamp = entry.timestamp,
                    action = determineAction(entry.old_value, entry.new_value),
                    recordId = entry.record_id.toString() // Convert Int to String
                )
            )
        }
        // --- END FIX 4 ---

        // Add housekeeping logs (this was already correct)
        housekeepingLogEntries.forEach { entry ->
            unified.add(
                UnifiedLogEntry(
                    id = "H${entry.id}",
                    module = "Housekeeping",
                    itemName = entry.item_name,
                    fieldName = entry.field_name,
                    oldValue = entry.old_value,
                    newValue = entry.new_value,
                    timestamp = entry.timestamp,
                    action = determineAction(entry.old_value, entry.new_value),
                    recordId = entry.record_id.toString() // Convert Int to String
                )
            )
        }

        // Sort by timestamp (newest first)
        unified.sortedByDescending {
            try {
                SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).parse(it.timestamp)
            } catch (e: Exception) {
                Date(0)
            }
        }
    }

    // State for selected module
    var selectedModule by remember { mutableStateOf<String?>(null) }

    // Filter logs based on selected module
    val displayedLogs = remember(allLogs, selectedModule) {
        if (selectedModule == null) {
            emptyList()
        } else {
            allLogs.filter { it.module == selectedModule }
        }
    }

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
                    title = { Text("Activity Logs", color = peacockBlue) },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.Default.ArrowBack, "Back", tint = peacockBlue)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                // Header Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = titleBackgroundBlue),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(titleBackgroundBlue, titleGradientBlue, titleBackgroundBlue)
                                )
                            )
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.History,
                                contentDescription = "Logs",
                                modifier = Modifier.size(48.dp),
                                tint = Color.White
                            )
                            Text(
                                text = "Office Inventory Activity Logs",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (selectedModule != null)
                                    "${displayedLogs.size} activities recorded"
                                else
                                    "Select a module to view logs",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.9f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Module Selection Buttons
                if (selectedModule == null) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Select Module to View Logs",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = peacockBlue,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        // Pantry Log Button
                        ElevatedCard(
                            onClick = { selectedModule = "Pantry" },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = Color.White.copy(alpha = 0.95f)
                            ),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .background(
                                            Color(0xFF4CAF50).copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(28.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Restaurant,
                                        contentDescription = null,
                                        modifier = Modifier.size(28.dp),
                                        tint = Color(0xFF2E7D32)
                                    )
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Pantry Log",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = peacockBlue
                                    )
                                    Text(
                                        text = "${allLogs.count { it.module == "Pantry" }} activities",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = peacockBlue.copy(alpha = 0.7f)
                                    )
                                }

                                Icon(
                                    Icons.Default.ArrowForwardIos,
                                    contentDescription = "Navigate",
                                    modifier = Modifier.size(16.dp),
                                    tint = peacockBlue.copy(alpha = 0.5f)
                                )
                            }
                        }

                        // EIM Log Button
                        ElevatedCard(
                            onClick = { selectedModule = "EIM" },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = Color.White.copy(alpha = 0.95f)
                            ),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .background(
                                            Color(0xFF2196F3).copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(28.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Inventory,
                                        contentDescription = null,
                                        modifier = Modifier.size(28.dp),
                                        tint = Color(0xFF1565C0)
                                    )
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "EIM Log",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = peacockBlue
                                    )
                                    Text(
                                        text = "${allLogs.count { it.module == "EIM" }} activities",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = peacockBlue.copy(alpha = 0.7f)
                                    )
                                }

                                Icon(
                                    Icons.Default.ArrowForwardIos,
                                    contentDescription = "Navigate",
                                    modifier = Modifier.size(16.dp),
                                    tint = peacockBlue.copy(alpha = 0.5f)
                                )
                            }
                        }

                        // Housekeeping Log Button
                        ElevatedCard(
                            onClick = { selectedModule = "Housekeeping" },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = Color.White.copy(alpha = 0.95f)
                            ),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .background(
                                            Color(0xFFFF9800).copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(28.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CleaningServices,
                                        contentDescription = null,
                                        modifier = Modifier.size(28.dp),
                                        tint = Color(0xFFE65100)
                                    )
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Housekeeping Log",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = peacockBlue
                                    )
                                    Text(
                                        text = "${allLogs.count { it.module == "Housekeeping" }} activities",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = peacockBlue.copy(alpha = 0.7f)
                                    )
                                }

                                Icon(
                                    Icons.Default.ArrowForwardIos,
                                    contentDescription = "Navigate",
                                    modifier = Modifier.size(16.dp),
                                    tint = peacockBlue.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                } else {
                    // Back to Module Selection Button
                    OutlinedButton(
                        onClick = { selectedModule = null },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = peacockBlue
                        )
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Back to Module Selection")
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Share PDF Button (for all modules)
                    if (displayedLogs.isNotEmpty()) {
                        Button(
                            onClick = {
                                scope.launch {
                                    isGeneratingPdf = true
                                    try {
                                        val pdfFile = generateLogPdf(context, displayedLogs, selectedModule ?: "")
                                        sharePdfViaEmail(context, pdfFile, selectedModule ?: "")
                                        snackbarHostState.showSnackbar("PDF report generated successfully!")
                                    } catch (e: Exception) {
                                        snackbarHostState.showSnackbar("Error generating PDF: ${e.message}")
                                    } finally {
                                        isGeneratingPdf = false
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isGeneratingPdf,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = titleBackgroundBlue
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (isGeneratingPdf) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generating PDF...")
                            } else {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF", modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Share PDF Report via Email")
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Logs Display
                    if (displayedLogs.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Icon(
                                        Icons.Default.EventNote,
                                        contentDescription = "No Logs",
                                        modifier = Modifier.size(64.dp),
                                        tint = peacockBlue.copy(alpha = 0.5f)
                                    )
                                    Text(
                                        text = "No activity logs found",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = peacockBlue.copy(alpha = 0.7f)
                                    )
                                    Text(
                                        text = "$selectedModule activities will appear here",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = peacockBlue.copy(alpha = 0.5f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        // Table Header
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 0.dp, bottomEnd = 0.dp),
                            colors = CardDefaults.cardColors(containerColor = titleBackgroundBlue)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Time",
                                    modifier = Modifier.weight(1.5f),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Item",
                                    modifier = Modifier.weight(2f),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Action",
                                    modifier = Modifier.weight(1f),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        // Table Content
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = 12.dp, bottomEnd = 12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            LazyColumn(modifier = Modifier.heightIn(max = 500.dp)) {
                                items(displayedLogs) { log ->
                                    LogRowItem(
                                        log = log,
                                        peacockBlue = peacockBlue,
                                        alternateRowColor = alternateRowColor,
                                        isEvenRow = displayedLogs.indexOf(log) % 2 == 0
                                    )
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
private fun LogRowItem(
    log: UnifiedLogEntry,
    peacockBlue: Color,
    alternateRowColor: Color,
    isEvenRow: Boolean
) {
    val rowColor = if (isEvenRow) Color.White else alternateRowColor

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowColor)
            .border(
                width = 0.5.dp,
                color = peacockBlue.copy(alpha = 0.1f)
            )
            .padding(vertical = 8.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Timestamp
        Column(
            modifier = Modifier.weight(1.5f)
        ) {
            Text(
                text = formatTimestamp(log.timestamp),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = peacockBlue,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Item
        Column(
            modifier = Modifier.weight(2f)
        ) {
            Text(
                text = log.itemName,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = peacockBlue,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = log.fieldName,
                style = MaterialTheme.typography.bodySmall,
                color = peacockBlue.copy(alpha = 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Action
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = log.action,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = when (log.action) {
                    "Created" -> Color(0xFF10B981)
                    "Updated" -> Color(0xFF3B82F6)
                    "Deleted" -> Color(0xFFEF4444)
                    else -> peacockBlue
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun determineAction(oldValue: String?, newValue: String?): String {
    return when {
        oldValue == null && newValue != null -> "Created"
        oldValue != null && newValue == null -> "Deleted"
        oldValue != newValue -> "Updated"
        else -> "Modified"
    }
}

private fun formatTimestamp(timestamp: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val outputFormat = SimpleDateFormat("MMM dd\nHH:mm", Locale.getDefault())
        val date = inputFormat.parse(timestamp)
        outputFormat.format(date ?: Date())
    } catch (e: Exception) {
        timestamp.take(16)
    }
}

private suspend fun generateLogPdf(context: Context, logs: List<UnifiedLogEntry>, moduleName: String): File = withContext(Dispatchers.IO) {
    val pdfDocument = PdfDocument()
    val pageWidth = 595
    val pageHeight = 842

    val paint = Paint().apply {
        textSize = 10f
        color = android.graphics.Color.BLACK
    }

    val titlePaint = Paint().apply {
        textSize = 18f
        color = android.graphics.Color.parseColor("#005F73")
        isFakeBoldText = true
    }

    val headerPaint = Paint().apply {
        textSize = 10f
        color = android.graphics.Color.WHITE
        isFakeBoldText = true
    }

    var pageNumber = 1
    var yPosition = 80f
    val lineHeight = 25f
    val margin = 40f

    var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
    var page = pdfDocument.startPage(pageInfo)
    var canvas = page.canvas

    canvas.drawText("ANAND Automotive Pvt Ltd", margin, 50f, titlePaint)
    canvas.drawText("$moduleName Activity Log Report", margin, 75f, paint)
    canvas.drawText("Generated: ${SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(Date())}", margin, 95f, paint)

    yPosition = 130f

    val headerBgPaint = Paint().apply {
        color = android.graphics.Color.parseColor("#0891B2")
        style = Paint.Style.FILL
    }

    fun drawHeader() {
        canvas.drawRect(margin, yPosition - 20, pageWidth - margin, yPosition + 5, headerBgPaint)
        canvas.drawText("Timestamp", margin + 5, yPosition, headerPaint)
        canvas.drawText("Item Name", margin + 120, yPosition, headerPaint)
        canvas.drawText("Field", margin + 250, yPosition, headerPaint)
        canvas.drawText("Old Value", margin + 320, yPosition, headerPaint)
        canvas.drawText("New Value", margin + 400, yPosition, headerPaint)
        canvas.drawText("Action", margin + 480, yPosition, headerPaint)
        yPosition += lineHeight
    }

    drawHeader()

    logs.forEach { log ->
        if (yPosition > pageHeight - 80) {
            pdfDocument.finishPage(page)
            pageNumber++
            pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            page = pdfDocument.startPage(pageInfo)
            canvas = page.canvas
            yPosition = 80f
            drawHeader()
        }

        val timestamp = try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
            val date = inputFormat.parse(log.timestamp)
            outputFormat.format(date ?: Date())
        } catch (e: Exception) {
            log.timestamp.take(16)
        }

        canvas.drawText(timestamp, margin + 5, yPosition, paint)
        canvas.drawText(log.itemName.take(18), margin + 120, yPosition, paint)
        canvas.drawText(log.fieldName.take(10), margin + 250, yPosition, paint)
        canvas.drawText((log.oldValue ?: "N/A").take(10), margin + 320, yPosition, paint)
        canvas.drawText((log.newValue ?: "N/A").take(10), margin + 400, yPosition, paint)
        canvas.drawText(log.action, margin + 480, yPosition, paint)

        yPosition += lineHeight
    }

    val footerPaint = Paint().apply {
        textSize = 9f
        color = android.graphics.Color.GRAY
    }
    canvas.drawText("Total Activities: ${logs.size}", margin, pageHeight - 40f, footerPaint)
    canvas.drawText("Page $pageNumber", pageWidth - 100f, pageHeight - 40f, footerPaint)

    pdfDocument.finishPage(page)

    val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "${moduleName}_Log_Report_${System.currentTimeMillis()}.pdf")
    pdfDocument.writeTo(FileOutputStream(file))
    pdfDocument.close()

    file
}

private fun sharePdfViaEmail(context: Context, pdfFile: File, moduleName: String) {
    val uri = FileProvider.getUriForFile(
        context,
        "com.example.inventoryapp.fileprovider",
        pdfFile
    )

    val emailIntent = Intent(Intent.ACTION_SEND).apply {
        type = "message/rfc822"
        putExtra(Intent.EXTRA_EMAIL, arrayOf("ishanshinde738@gmail.com"))
        putExtra(Intent.EXTRA_SUBJECT, "$moduleName Activity Log Report - ${SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())}")
        putExtra(Intent.EXTRA_TEXT, "Please find attached the $moduleName Activity Log Report from ANAND Automotive Inventory Management System.")
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    try {
        context.startActivity(Intent.createChooser(emailIntent, "Send Email"))
    } catch (e: Exception) {
        val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(fallbackIntent, "Share PDF Report"))
    }
}