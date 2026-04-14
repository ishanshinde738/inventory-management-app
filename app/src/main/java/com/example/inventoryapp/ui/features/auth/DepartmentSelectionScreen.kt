package com.example.inventoryapp.ui.features.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.inventoryapp.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DepartmentSelectionScreen(
    onNavigateToPantryLogin: () -> Unit,
    onNavigateToEIMLogin: () -> Unit,
    onNavigateToHousekeepingLogin: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val peacockBlue = Color(0xFF005F73)
    val lightSkyBlue = Color(0xFFE0F7FF)
    val titleBackgroundBlue = Color(0xFF0891B2)
    val titleGradientBlue = Color(0xFF0284C7)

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
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            stringResource(R.string.select_department),
                            color = peacockBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                Icons.Default.ArrowBack,
                                stringResource(R.string.back),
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
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Title Card - REDUCED HEIGHT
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
                            .padding(16.dp), // REDUCED from 24.dp to 16.dp
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            // LOGO - PERFECT SIZE
                            Image(
                                painter = painterResource(id = R.drawable.anand_logo),
                                contentDescription = "ANAND Logo",
                                modifier = Modifier.height(44.dp), // Balanced size (was 40.dp originally)
                                contentScale = ContentScale.FillHeight,
                                colorFilter = ColorFilter.tint(Color.White)
                            )

                            Spacer(modifier = Modifier.height(10.dp)) // REDUCED from 16.dp to 10.dp

                            // COMPANY NAME - SINGLE LINE
                            Text(
                                text = stringResource(R.string.company_name),
                                fontSize = 20.sp, // Fixed size instead of headlineMedium
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                maxLines = 1, // ENSURES SINGLE LINE
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(4.dp)) // REDUCED spacing

                            Text(
                                text = stringResource(R.string.inventory_management_system),
                                fontSize = 13.sp, // Slightly smaller
                                color = Color.White.copy(alpha = 0.9f),
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Pantry Button
                DepartmentCard(
                    title = stringResource(R.string.menu_pantry),
                    description = stringResource(R.string.desc_pantry),
                    icon = Icons.Default.Restaurant,
                    color = Color(0xFF4CAF50), // Green
                    onClick = onNavigateToPantryLogin
                )

                // EIM Button
                DepartmentCard(
                    title = stringResource(R.string.menu_eim),
                    description = stringResource(R.string.desc_eim),
                    icon = Icons.Default.Inventory,
                    color = Color(0xFF2196F3), // Blue
                    onClick = onNavigateToEIMLogin
                )

                // Housekeeping Button
                DepartmentCard(
                    title = stringResource(R.string.menu_housekeeping),
                    description = stringResource(R.string.desc_housekeeping),
                    icon = Icons.Default.CleaningServices,
                    color = Color(0xFFFF9800), // Orange
                    onClick = onNavigateToHousekeepingLogin
                )
            }
        }
    }
}

@Composable
private fun DepartmentCard(
    title: String,
    description: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = Color.White.copy(alpha = 0.95f)
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = color.copy(alpha = 0.1f),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = color
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF005F73)
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF005F73).copy(alpha = 0.7f)
                )
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color.Gray.copy(alpha = 0.5f)
            )
        }
    }
}