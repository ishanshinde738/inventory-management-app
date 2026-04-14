// com.example.inventoryapp/UserReportScreen.kt
package com.example.inventoryapp

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.inventoryapp.data.model.User
import com.example.inventoryapp.ui.features.admin.AdminViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserReportScreen(viewModel: AdminViewModel, onNavigateBack: () -> Unit) {
    val users by viewModel.allUsers.collectAsState()
    val peacockBlue = Color(0xFF005F73)
    val lightSkyBlue = Color(0xFFE0F7FF)
    val tableHeaderColor = Color(0xFF0891B2)
    val alternateRowColor = Color(0xFFF0F9FF)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var isGeneratingPdf by remember { mutableStateOf(false) }

    // State to track password visibility for each user
    val passwordVisibilityMap = remember { mutableStateMapOf<Int, Boolean>() }

    Scaffold(
        containerColor = lightSkyBlue,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("User Report", color = peacockBlue) },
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
            // Export PDF Button
            if (users.isNotEmpty()) {
                Button(
                    onClick = {
                        scope.launch {
                            isGeneratingPdf = true
                            try {
                                val pdfFile = generateUserReportPdf(context, users)
                                shareUserReportPdfViaEmail(context, pdfFile)
                                snackbarHostState.showSnackbar("User report PDF generated successfully!")
                            } catch (e: Exception) {
                                snackbarHostState.showSnackbar("Error generating PDF: ${e.message}")
                            } finally {
                                isGeneratingPdf = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isGeneratingPdf,
                    colors = ButtonDefaults.buttonColors(containerColor = tableHeaderColor),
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
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "Export PDF", modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Export Report as PDF")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Table Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 0.dp, bottomEnd = 0.dp),
                colors = CardDefaults.cardColors(containerColor = tableHeaderColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "ID",
                        modifier = Modifier.weight(0.8f),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Name",
                        modifier = Modifier.weight(2f),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Start
                    )
                    Text(
                        text = "Username",
                        modifier = Modifier.weight(2f),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Start
                    )
                    Text(
                        text = "Password",
                        modifier = Modifier.weight(2.5f),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Start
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
                if (users.isEmpty()) {
                    // Empty state
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No users found",
                            color = peacockBlue.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                } else {
                    LazyColumn {
                        itemsIndexed(users) { index, user ->
                            val isEvenRow = index % 2 == 0
                            val rowColor = if (isEvenRow) Color.White else alternateRowColor
                            val isPasswordVisible = passwordVisibilityMap[user.id] ?: false

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(rowColor)
                                    .border(
                                        width = 0.5.dp,
                                        color = peacockBlue.copy(alpha = 0.2f)
                                    )
                                    .padding(vertical = 12.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = user.id.toString(),
                                    modifier = Modifier.weight(0.8f),
                                    color = peacockBlue,
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = user.fullName,
                                    modifier = Modifier.weight(2f),
                                    color = peacockBlue,
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Start
                                )
                                Text(
                                    text = user.username,
                                    modifier = Modifier.weight(2f),
                                    color = peacockBlue,
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Start
                                )

                                // Password with visibility toggle
                                Row(
                                    modifier = Modifier.weight(2.5f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isPasswordVisible) user.password else "••••••",
                                        modifier = Modifier.weight(1f),
                                        color = peacockBlue.copy(alpha = 0.8f),
                                        style = MaterialTheme.typography.bodyMedium,
                                        textAlign = TextAlign.Start
                                    )
                                    IconButton(
                                        onClick = {
                                            passwordVisibilityMap[user.id] = !isPasswordVisible
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = if (isPasswordVisible) "Hide password" else "Show password",
                                            tint = peacockBlue.copy(alpha = 0.6f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Table Summary
            if (users.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.8f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Users:",
                            color = peacockBlue,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = users.size.toString(),
                            color = tableHeaderColor,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}

private suspend fun generateUserReportPdf(context: Context, users: List<User>): File = withContext(Dispatchers.IO) {
    val pdfDocument = PdfDocument()
    val pageWidth = 595
    val pageHeight = 842

    val paint = Paint().apply {
        textSize = 12f
        color = android.graphics.Color.BLACK
    }

    val titlePaint = Paint().apply {
        textSize = 20f
        color = android.graphics.Color.parseColor("#005F73")
        isFakeBoldText = true
    }

    val headerPaint = Paint().apply {
        textSize = 11f
        color = android.graphics.Color.WHITE
        isFakeBoldText = true
    }

    var pageNumber = 1
    var yPosition = 80f
    val lineHeight = 30f
    val margin = 40f

    var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
    var page = pdfDocument.startPage(pageInfo)
    var canvas = page.canvas

    // Title
    canvas.drawText("ANAND Automotive Pvt Ltd", margin, 50f, titlePaint)
    canvas.drawText("User Report", margin, 80f, titlePaint)
    canvas.drawText("Generated: ${SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(Date())}", margin, 105f, paint)

    yPosition = 140f

    // Table Header Background
    val headerBgPaint = Paint().apply {
        color = android.graphics.Color.parseColor("#0891B2")
        style = Paint.Style.FILL
    }
    canvas.drawRect(margin, yPosition - 20, pageWidth - margin, yPosition + 5, headerBgPaint)

    // Table Headers (ID, Name, Username only - no password)
    canvas.drawText("ID", margin + 10, yPosition, headerPaint)
    canvas.drawText("Name", margin + 80, yPosition, headerPaint)
    canvas.drawText("Username", margin + 280, yPosition, headerPaint)

    yPosition += lineHeight

    // Table Data
    users.forEach { user ->
        if (yPosition > pageHeight - 80) {
            pdfDocument.finishPage(page)
            pageNumber++
            pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            page = pdfDocument.startPage(pageInfo)
            canvas = page.canvas
            yPosition = 80f

            // Repeat header on new page
            canvas.drawRect(margin, yPosition - 20, pageWidth - margin, yPosition + 5, headerBgPaint)
            canvas.drawText("ID", margin + 10, yPosition, headerPaint)
            canvas.drawText("Name", margin + 80, yPosition, headerPaint)
            canvas.drawText("Username", margin + 280, yPosition, headerPaint)
            yPosition += lineHeight
        }

        canvas.drawText(user.id.toString(), margin + 10, yPosition, paint)
        canvas.drawText(user.fullName.take(25), margin + 80, yPosition, paint)
        canvas.drawText(user.username.take(25), margin + 280, yPosition, paint)

        yPosition += lineHeight
    }

    // Footer
    val footerPaint = Paint().apply {
        textSize = 9f
        color = android.graphics.Color.GRAY
    }
    canvas.drawText("Total Users: ${users.size}", margin, pageHeight - 40f, footerPaint)
    canvas.drawText("Page $pageNumber", pageWidth - 100f, pageHeight - 40f, footerPaint)

    pdfDocument.finishPage(page)

    // Save PDF
    val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
        "User_Report_${System.currentTimeMillis()}.pdf")
    pdfDocument.writeTo(FileOutputStream(file))
    pdfDocument.close()

    file
}

private fun shareUserReportPdfViaEmail(context: Context, pdfFile: File) {
    val uri = FileProvider.getUriForFile(
        context,
        "com.example.inventoryapp.fileprovider",
        pdfFile
    )

    val emailIntent = Intent(Intent.ACTION_SEND).apply {
        // --- FIX 1 ---
        type = "message/rfc822"
        // --- END FIX ---
        putExtra(Intent.EXTRA_EMAIL, arrayOf("ishanshinde738@gmail.com"))
        putExtra(Intent.EXTRA_SUBJECT, "User Report - ${SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())}")
        putExtra(Intent.EXTRA_TEXT, "Please find attached the User Report from ANAND Automotive Inventory Management System.\n\nThis report contains user ID, name, and username information.")
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    try {
        context.startActivity(Intent.createChooser(emailIntent, "Send Email"))
    } catch (e: Exception) {
        val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
            // --- FIX 2 ---
            type = "application/pdf"
            // --- END FIX ---
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(fallbackIntent, "Share User Report PDF"))
    }
}