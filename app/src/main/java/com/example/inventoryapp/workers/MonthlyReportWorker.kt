package com.example.inventoryapp.workers

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import androidx.core.content.FileProvider
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.inventoryapp.data.local.AppDatabase
import com.example.inventoryapp.data.model.EIMLogEntry
import com.example.inventoryapp.data.model.HousekeepingLogEntry
import com.example.inventoryapp.data.model.PantryLogEntry
// --- FIX 1: Import the UnifiedLogEntry data class from its correct location ---
import com.example.inventoryapp.ui.features.shared.UnifiedLogEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MonthlyReportWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val database = AppDatabase.Companion.getDatabase(applicationContext)

            // Get last month's data
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.MONTH, -1)
            val lastMonthStart = SimpleDateFormat("yyyy-MM-01 00:00:00", Locale.getDefault()).format(calendar.time)

            calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
            val lastMonthEnd = SimpleDateFormat("yyyy-MM-dd 23:59:59", Locale.getDefault()).format(calendar.time)

            // Get logs for each module from last month
            val pantryLogs = database.pantryLogDao().getLogsByDateRange(lastMonthStart, lastMonthEnd)
            val eimLogs = database.eimLogDao().getLogsByDateRange(lastMonthStart, lastMonthEnd)
            val housekeepingLogs = database.housekeepingLogDao().getLogsByDateRange(lastMonthStart, lastMonthEnd)

            // Generate consolidated monthly report
            val pdfFile = generateMonthlyConsolidatedReport(
                applicationContext,
                pantryLogs,
                eimLogs,
                housekeepingLogs,
                lastMonthStart,
                lastMonthEnd
            )

            // Send email automatically
            sendMonthlyReportEmail(applicationContext, pdfFile)

            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }

    private suspend fun generateMonthlyConsolidatedReport(
        context: Context,
        pantryLogs: List<PantryLogEntry>,
        eimLogs: List<EIMLogEntry>,
        housekeepingLogs: List<HousekeepingLogEntry>,
        startDate: String,
        endDate: String
    ): File = withContext(Dispatchers.IO) {
        val pdfDocument = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842

        val paint = Paint().apply {
            textSize = 12f
            color = Color.BLACK
        }

        val titlePaint = Paint().apply {
            textSize = 20f
            color = Color.parseColor("#005F73")
            isFakeBoldText = true
        }

        val sectionPaint = Paint().apply {
            textSize = 16f
            color = Color.parseColor("#0891B2")
            isFakeBoldText = true
        }

        val headerPaint = Paint().apply {
            textSize = 10f
            color = Color.WHITE
            isFakeBoldText = true
        }

        var pageNumber = 1
        var yPosition = 80f
        val lineHeight = 25f
        val margin = 40f

        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas

        // Title Page
        canvas.drawText("ANAND Automotive Pvt Ltd", margin, 50f, titlePaint)
        canvas.drawText("Monthly Inventory Activity Report", margin, 80f, titlePaint)

        val monthYear = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).parse(startDate) ?: Date()
        )
        canvas.drawText("Period: $monthYear", margin, 110f, paint)
        canvas.drawText(
            "Generated: ${
                SimpleDateFormat(
                    "dd MMM yyyy HH:mm",
                    Locale.getDefault()
                ).format(Date())
            }", margin, 130f, paint
        )

        yPosition = 180f

        // Summary Section
        canvas.drawText("EXECUTIVE SUMMARY", margin, yPosition, sectionPaint)
        yPosition += 30f

        canvas.drawText(
            "Total Activities: ${pantryLogs.size + eimLogs.size + housekeepingLogs.size}",
            margin,
            yPosition,
            paint
        )
        yPosition += lineHeight
        canvas.drawText("• Pantry Activities: ${pantryLogs.size}", margin + 20, yPosition, paint)
        yPosition += lineHeight
        canvas.drawText("• EIM Activities: ${eimLogs.size}", margin + 20, yPosition, paint)
        yPosition += lineHeight
        canvas.drawText(
            "• Housekeeping Activities: ${housekeepingLogs.size}",
            margin + 20,
            yPosition,
            paint
        )
        yPosition += 40f

        // Helper function to add module section
        fun addModuleSection(logs: List<UnifiedLogEntry>, moduleName: String) {
            if (yPosition > pageHeight - 200) {
                pdfDocument.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                page = pdfDocument.startPage(pageInfo)
                canvas = page.canvas
                yPosition = 80f
            }

            canvas.drawText("$moduleName MODULE", margin, yPosition, sectionPaint)
            yPosition += 30f

            if (logs.isEmpty()) {
                canvas.drawText("No activities recorded for this module.", margin, yPosition, paint)
                yPosition += 40f
                return
            }

            // Table header
            val headerBgPaint = Paint().apply {
                color = Color.parseColor("#0891B2")
                style = Paint.Style.FILL
            }
            canvas.drawRect(
                margin,
                yPosition - 15,
                pageWidth - margin,
                yPosition + 10,
                headerBgPaint
            )

            canvas.drawText("Date", margin + 5, yPosition, headerPaint)
            canvas.drawText("Item", margin + 100, yPosition, headerPaint)
            canvas.drawText("Action", margin + 300, yPosition, headerPaint)
            canvas.drawText("Field", margin + 400, yPosition, headerPaint)

            yPosition += lineHeight

            logs.take(20).forEach { log -> // Limit to 20 entries per module
                if (yPosition > pageHeight - 80) {
                    pdfDocument.finishPage(page)
                    pageNumber++
                    pageInfo =
                        PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    yPosition = 80f
                }

                val date = try {
                    val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                    val outputFormat = SimpleDateFormat("dd/MM", Locale.getDefault())
                    inputFormat.parse(log.timestamp)?.let { outputFormat.format(it) } ?: ""
                } catch (e: Exception) {
                    ""
                }

                canvas.drawText(date, margin + 5, yPosition, paint)
                canvas.drawText(log.itemName.take(15), margin + 100, yPosition, paint)
                canvas.drawText(log.action, margin + 300, yPosition, paint)
                canvas.drawText(log.fieldName.take(12), margin + 400, yPosition, paint)

                yPosition += lineHeight
            }

            if (logs.size > 20) {
                canvas.drawText(
                    "... and ${logs.size - 20} more activities",
                    margin,
                    yPosition,
                    paint
                )
                yPosition += lineHeight
            }

            yPosition += 30f
        }

        // Convert logs to unified format
        val pantryUnified = pantryLogs.map {
            UnifiedLogEntry(
                "P${it.log_id}", "Pantry", it.item_name, it.field_name,
                it.old_value, it.new_value, it.timestamp,
                determineAction(it.old_value, it.new_value),
                // --- FIX 2: Convert Int to String ---
                it.record_id.toString()
            )
        }
        val eimUnified = eimLogs.map {
            UnifiedLogEntry(
                "E${it.log_id}", "EIM", it.item_name, it.field_name,
                it.old_value, it.new_value, it.timestamp,
                determineAction(it.old_value, it.new_value),
                // --- FIX 3: Convert Int to String ---
                it.record_id.toString()
            )
        }
        val housekeepingUnified = housekeepingLogs.map {
            UnifiedLogEntry(
                "H${it.id}", "Housekeeping", it.item_name, it.field_name,
                it.old_value, it.new_value, it.timestamp,
                determineAction(it.old_value, it.new_value),
                // --- FIX 4: Convert Int to String ---
                it.record_id.toString()
            )
        }

        // Add each module section
        addModuleSection(pantryUnified, "PANTRY")
        addModuleSection(eimUnified, "EIM")
        addModuleSection(housekeepingUnified, "HOUSEKEEPING")

        // Footer
        val footerPaint = Paint().apply {
            textSize = 9f
            color = Color.GRAY
        }
        canvas.drawText("Monthly Report - $monthYear", margin, pageHeight - 40f, footerPaint)
        canvas.drawText("Page $pageNumber", pageWidth - 100f, pageHeight - 40f, footerPaint)

        pdfDocument.finishPage(page)

        // Save PDF
        val monthYearFile = SimpleDateFormat("MMM_yyyy", Locale.getDefault()).format(
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).parse(startDate) ?: Date()
        )
        val file = File(
            context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
            "Monthly_Inventory_Report_${monthYearFile}.pdf"
        )
        pdfDocument.writeTo(FileOutputStream(file))
        pdfDocument.close()

        file
    }

    private fun sendMonthlyReportEmail(context: Context, pdfFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "com.example.inventoryapp.fileprovider",
            pdfFile
        )

        val monthYear = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(
            Calendar.getInstance().apply { add(Calendar.MONTH, -1) }.time
        )

        val emailIntent = Intent(Intent.ACTION_SEND).apply {
            Intent.ACTION_SEND
            type = "message/rfc822"
            putExtra(Intent.EXTRA_EMAIL, arrayOf("ishanshinde738@gmail.com"))
            putExtra(Intent.EXTRA_SUBJECT, "Monthly Inventory Report - $monthYear")
            putExtra(
                Intent.EXTRA_TEXT, """
                Dear Team,
                
                Please find attached the monthly inventory activity report for $monthYear.
                
                This automated report includes activities from all modules:
                - Pantry Management
                - EIM (Equipment & Stationary)
                - Housekeeping
                
                Best regards,
                ANAND Automotive Inventory Management System
            """.trimIndent())
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(Intent.createChooser(emailIntent, "Send Monthly Report").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        } catch (e: Exception) {
            // Log error - email couldn't be sent automatically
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
}