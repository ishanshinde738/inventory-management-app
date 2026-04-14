package com.example.inventoryapp.ui.features.admin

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.inventoryapp.MainActivity
import com.example.inventoryapp.data.local.AppDatabase
import com.example.inventoryapp.data.model.EIMLogEntry
import com.example.inventoryapp.data.model.HousekeepingLogEntry
import com.example.inventoryapp.data.model.PantryLogEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

// Unified log entry for display
data class UnifiedLogEntry(
    val id: String,
    val department: String,
    val itemName: String,
    val fieldName: String,
    val oldValue: String?,
    val newValue: String?,
    val timestamp: String,
    val action: String,
    val recordId: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminViewLogScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var allLogs by remember { mutableStateOf<List<UnifiedLogEntry>>(emptyList()) }
    var filteredLogs by remember { mutableStateOf<List<UnifiedLogEntry>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isGeneratingPdf by remember { mutableStateOf(false) }

    // Filter states
    var selectedDepartment by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var isDepartmentDropdownExpanded by remember { mutableStateOf(false) }

    val peacockBlue = Color(0xFF005F73)
    val lightSkyBlue = Color(0xFFE0F7FF)
    val titleBackgroundBlue = Color(0xFF0891B2)
    val titleGradientBlue = Color(0xFF0284C7)

    val calendar = Calendar.getInstance()
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH)
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    val startDatePickerDialog = DatePickerDialog(
        context,
        { _: DatePicker, sYear: Int, sMonth: Int, sDay: Int ->
            startDate = "$sDay/${sMonth + 1}/$sYear"
        },
        year,
        month,
        day
    )

    val endDatePickerDialog = DatePickerDialog(
        context,
        { _: DatePicker, eYear: Int, eMonth: Int, eDay: Int ->
            endDate = "$eDay/${eMonth + 1}/$eYear"
        },
        year,
        month,
        day
    )

    // Load logs on first composition
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                isLoading = true
                val database = AppDatabase.getDatabase(context)

                // Fetch all logs from all departments
                val pantryLogs = database.pantryLogDao().getAllLogs().first()
                val eimLogs = database.eimLogDao().getAllLogs().first()
                val housekeepingLogs = database.housekeepingLogDao().getAllLogs().first()

                // Convert to unified format
                val unified = mutableListOf<UnifiedLogEntry>()

                pantryLogs.forEach { log ->
                    unified.add(
                        UnifiedLogEntry(
                            id = "P${log.log_id}",
                            department = "Pantry",
                            itemName = log.item_name,
                            fieldName = log.field_name,
                            oldValue = log.old_value,
                            newValue = log.new_value,
                            timestamp = log.timestamp,
                            action = determineAction(log.old_value, log.new_value),
                            recordId = log.record_id.toString()
                        )
                    )
                }

                eimLogs.forEach { log ->
                    unified.add(
                        UnifiedLogEntry(
                            id = "E${log.log_id}",
                            department = "EIM",
                            itemName = log.item_name,
                            fieldName = log.field_name,
                            oldValue = log.old_value,
                            newValue = log.new_value,
                            timestamp = log.timestamp,
                            action = determineAction(log.old_value, log.new_value),
                            recordId = log.record_id.toString()
                        )
                    )
                }

                housekeepingLogs.forEach { log ->
                    unified.add(
                        UnifiedLogEntry(
                            id = "H${log.id}",
                            department = "Housekeeping",
                            itemName = log.item_name,
                            fieldName = log.field_name,
                            oldValue = log.old_value,
                            newValue = log.new_value,
                            timestamp = log.timestamp,
                            action = determineAction(log.old_value, log.new_value),
                            recordId = log.record_id.toString()
                        )
                    )
                }

                // Sort by timestamp descending (newest first)
                allLogs = unified.sortedByDescending { it.timestamp }
                filteredLogs = allLogs
                isLoading = false
            } catch (e: Exception) {
                isLoading = false
                snackbarHostState.showSnackbar("Error loading logs: ${e.message}")
            }
        }
    }

    // Apply filters whenever filter states change
    LaunchedEffect(selectedDepartment, searchQuery, startDate, endDate) {
        filteredLogs = allLogs.filter { log ->
            val matchesDepartment = selectedDepartment == "All" || log.department == selectedDepartment
            val matchesSearch = searchQuery.isEmpty() || log.itemName.contains(searchQuery, ignoreCase = true)
            val matchesDateRange = isLogWithinDateRange(log.timestamp, startDate, endDate)

            matchesDepartment && matchesSearch && matchesDateRange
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
                    title = {
                        Text(
                            "Activity Logs",
                            color = peacockBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                Icons.Default.ArrowBack,
                                "Back",
                                tint = peacockBlue
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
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
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.History,
                                contentDescription = "Activity Logs",
                                modifier = Modifier.size(48.dp),
                                tint = Color.White
                            )
                            Text(
                                text = "System Activity Logs",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "${filteredLogs.size} entries found",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                // Filters Card
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = Color.White.copy(alpha = 0.95f)
                    ),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Filters",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = peacockBlue
                        )

                        // Department Filter
                        ExposedDropdownMenuBox(
                            expanded = isDepartmentDropdownExpanded,
                            onExpandedChange = { isDepartmentDropdownExpanded = !isDepartmentDropdownExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedDepartment,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Department") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDepartmentDropdownExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                colors = OutlinedTextFieldDefaults.colors()
                            )
                            ExposedDropdownMenu(
                                expanded = isDepartmentDropdownExpanded,
                                onDismissRequest = { isDepartmentDropdownExpanded = false }
                            ) {
                                listOf("All", "Pantry", "EIM", "Housekeeping").forEach { dept ->
                                    DropdownMenuItem(
                                        text = { Text(dept) },
                                        onClick = {
                                            selectedDepartment = dept
                                            isDepartmentDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // Item Search
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Search Item Name") },
                            leadingIcon = { Icon(Icons.Default.Search, "Search") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        // Date Range
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { startDatePickerDialog.show() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (startDate.isEmpty()) "Start Date" else startDate)
                            }
                            OutlinedButton(
                                onClick = { endDatePickerDialog.show() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (endDate.isEmpty()) "End Date" else endDate)
                            }
                        }

                        // Clear Filters Button
                        Button(
                            onClick = {
                                selectedDepartment = "All"
                                searchQuery = ""
                                startDate = ""
                                endDate = ""
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = peacockBlue.copy(alpha = 0.7f)
                            )
                        ) {
                            Icon(Icons.Default.Clear, "Clear Filters")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Clear Filters")
                        }
                    }
                }

                // Logs Table
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.padding(32.dp))
                } else if (filteredLogs.isEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.95f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.Info,
                                "No Logs",
                                modifier = Modifier.size(64.dp),
                                tint = peacockBlue.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "No activity logs found",
                                style = MaterialTheme.typography.titleLarge,
                                color = peacockBlue
                            )
                            Text(
                                "Adjust your filters to see more results",
                                style = MaterialTheme.typography.bodyMedium,
                                color = peacockBlue.copy(alpha = 0.7f)
                            )
                        }
                    }
                } else {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = Color.White.copy(alpha = 0.95f)
                        ),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Table Header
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
                                TableCell("Date", 1.2f, true, peacockBlue)
                                TableCell("Dept", 0.8f, true, peacockBlue)
                                TableCell("Item", 1.5f, true, peacockBlue)
                                TableCell("Action", 1.0f, true, peacockBlue)
                                TableCell("Field", 1.0f, true, peacockBlue)
                            }

                            // Table Rows
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 400.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                itemsIndexed(filteredLogs.take(50)) { index, log ->
                                    val formattedDate = try {
                                        val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                                        val outputFormat = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
                                        val date = inputFormat.parse(log.timestamp)
                                        outputFormat.format(date ?: Date())
                                    } catch (e: Exception) {
                                        log.timestamp.take(16)
                                    }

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
                                        TableCell(formattedDate, 1.2f, false, peacockBlue)
                                        TableCell(log.department.take(3), 0.8f, false, peacockBlue)
                                        TableCell(log.itemName.take(12), 1.5f, false, peacockBlue, align = TextAlign.Start)
                                        TableCell(log.action, 1.0f, false, peacockBlue)
                                        TableCell(log.fieldName.take(8), 1.0f, false, peacockBlue)
                                    }
                                }
                            }

                            if (filteredLogs.size > 50) {
                                Text(
                                    "Showing first 50 of ${filteredLogs.size} entries. Use filters to narrow results.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = peacockBlue.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Export PDF Button
                            Button(
                                onClick = {
                                    isGeneratingPdf = true
                                    scope.launch {
                                        try {
                                            val pdfFile = createActivityLogPdf(context, filteredLogs)
                                            sharePdfViaEmail(context, pdfFile)
                                            snackbarHostState.showSnackbar("PDF report generated successfully!")
                                        } catch (e: Exception) {
                                            snackbarHostState.showSnackbar("Error generating PDF: ${e.message}")
                                        } finally {
                                            isGeneratingPdf = false
                                        }
                                    }
                                },
                                enabled = filteredLogs.isNotEmpty() && !isGeneratingPdf,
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
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = Color.White
                                    )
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
    }
}

@Composable
private fun RowScope.TableCell(
    text: String,
    weight: Float,
    isHeader: Boolean = false,
    textColor: Color,
    align: TextAlign = TextAlign.Center
) {
    Text(
        text = text,
        modifier = Modifier
            .weight(weight)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
        textAlign = align,
        fontSize = if (isHeader) 13.sp else 11.sp,
        color = if (isHeader) textColor else textColor.copy(alpha = 0.8f),
        maxLines = if (isHeader) 1 else 2
    )
}

private fun determineAction(oldValue: String?, newValue: String?): String {
    return when {
        oldValue == null && newValue != null -> "Created"
        oldValue != null && newValue == null -> "Deleted"
        oldValue != newValue -> "Updated"
        else -> "Modified"
    }
}

private fun isLogWithinDateRange(timestamp: String, startDate: String, endDate: String): Boolean {
    if (startDate.isEmpty() && endDate.isEmpty()) return true

    return try {
        val inputFormat = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
        val dbFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

        val logDate = dbFormat.parse(timestamp) ?: return false

        val matchesStart = if (startDate.isNotEmpty()) {
            val start = inputFormat.parse(startDate)
            !logDate.before(start)
        } else true

        val matchesEnd = if (endDate.isNotEmpty()) {
            val endCalendar = Calendar.getInstance().apply {
                time = inputFormat.parse(endDate)!!
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
            }
            !logDate.after(endCalendar.time)
        } else true

        matchesStart && matchesEnd
    } catch (e: Exception) {
        true
    }
}

private suspend fun createActivityLogPdf(
    context: Context,
    logs: List<UnifiedLogEntry>
): File = withContext(Dispatchers.IO) {
    val pdfDocument = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
    var page = pdfDocument.startPage(pageInfo)
    var canvas = page.canvas
    val paint = Paint()

    var yPosition = 40f
    paint.textSize = 18f
    paint.isFakeBoldText = true
    paint.color = android.graphics.Color.parseColor("#005F73")

    canvas.drawText("ANAND Automotive - Activity Logs", 40f, yPosition, paint)
    yPosition += 30f

    paint.textSize = 12f
    paint.isFakeBoldText = false
    paint.color = android.graphics.Color.BLACK
    canvas.drawText(
        "Generated: ${SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(Date())}",
        40f,
        yPosition,
        paint
    )
    yPosition += 10f
    canvas.drawText("Total Entries: ${logs.size}", 40f, yPosition, paint)
    yPosition += 40f

    // Table headers
    paint.isFakeBoldText = true
    var xPosition = 40f
    canvas.drawText("Date", xPosition, yPosition, paint)
    xPosition += 80f
    canvas.drawText("Dept", xPosition, yPosition, paint)
    xPosition += 70f
    canvas.drawText("Item Name", xPosition, yPosition, paint)
    xPosition += 150f
    canvas.drawText("Action", xPosition, yPosition, paint)
    xPosition += 80f
    canvas.drawText("Field", xPosition, yPosition, paint)

    yPosition += 5f
    canvas.drawLine(30f, yPosition, 565f, yPosition, paint)
    yPosition += 15f
    paint.isFakeBoldText = false

    logs.take(100).forEach { log ->
        if (yPosition > 800f) {
            pdfDocument.finishPage(page)
            page = pdfDocument.startPage(pageInfo)
            canvas = page.canvas
            yPosition = 40f
        }

        val formattedDate = try {
            SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(
                SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).parse(log.timestamp) ?: Date()
            )
        } catch (e: Exception) {
            log.timestamp.take(16)
        }

        xPosition = 40f
        canvas.drawText(formattedDate, xPosition, yPosition, paint)
        xPosition += 80f
        canvas.drawText(log.department.take(3), xPosition, yPosition, paint)
        xPosition += 70f
        canvas.drawText(log.itemName.take(20), xPosition, yPosition, paint)
        xPosition += 150f
        canvas.drawText(log.action, xPosition, yPosition, paint)
        xPosition += 80f
        canvas.drawText(log.fieldName.take(12), xPosition, yPosition, paint)

        yPosition += 20f
    }

    pdfDocument.finishPage(page)

    val file = File(context.cacheDir, "activity_logs_${System.currentTimeMillis()}.pdf")
    pdfDocument.writeTo(FileOutputStream(file))
    pdfDocument.close()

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
        putExtra(
            Intent.EXTRA_SUBJECT,
            "Activity Logs Report - ${SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())}"
        )
        putExtra(
            Intent.EXTRA_TEXT,
            "Please find attached the system activity logs report."
        )
    }
    context.startActivity(Intent.createChooser(shareIntent, "Share Activity Logs Via"))
}

// Extension function to get first() from Flow
private suspend fun <T> kotlinx.coroutines.flow.Flow<T>.first(): T {
    var result: T? = null
    this.collect { value ->
        result = value
        return@collect
    }
    return result!!
}