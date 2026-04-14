package com.example.inventoryapp.ui.features.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.inventoryapp.R
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DepartmentLoginScreen(
    department: String,
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateToRegistration: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val departmentTitle = when (department) {
        "Pantry" -> stringResource(R.string.menu_pantry)
        "EIM" -> stringResource(R.string.menu_eim)
        "Housekeeping" -> stringResource(R.string.menu_housekeeping)
        else -> department
    }

    val username by viewModel.username.collectAsState()
    val password by viewModel.password.collectAsState()
    val message by viewModel.message.collectAsState()
    val isPasswordVisible by viewModel.isPasswordVisible.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val peacockBlue = Color(0xFF005F73)
    val lightSkyBlue = Color(0xFFE0F7FF)
    val titleBackgroundBlue = Color(0xFF0891B2)

    val deptIcon = when (department) {
        "Pantry" -> Icons.Default.Restaurant
        "EIM" -> Icons.Default.Inventory
        "Housekeeping" -> Icons.Default.CleaningServices
        else -> Icons.Default.Business
    }

    val deptColor = when (department) {
        "Pantry" -> Color(0xFF4CAF50)
        "EIM" -> Color(0xFF2196F3)
        "Housekeeping" -> Color(0xFFFF9800)
        else -> peacockBlue
    }

    LaunchedEffect(message) {
        message?.let {
            if (it.contains("Success", ignoreCase = true)) {
                onLoginSuccess()
            } else {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(it)
                    viewModel.clearMessage()
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        lightSkyBlue,
                        lightSkyBlue.copy(0.9f),
                        lightSkyBlue.copy(0.8f),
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
                            "$departmentTitle Login",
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
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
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
                verticalArrangement = Arrangement.Center
            ) {
                // --- UPDATED HEADER CARD ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = titleBackgroundBlue),
                    elevation = CardDefaults.cardElevation(8.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        titleBackgroundBlue,
                                        Color(0xFF0284C7),
                                        titleBackgroundBlue
                                    )
                                )
                            )
                            .padding(16.dp), // REDUCED from 24.dp
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            // LOGO - PERFECT SIZE (44dp)
                            Image(
                                painter = painterResource(id = R.drawable.anand_logo),
                                contentDescription = "ANAND Logo",
                                modifier = Modifier.height(44.dp), // INCREASED from 40.dp
                                contentScale = ContentScale.FillHeight,
                                colorFilter = ColorFilter.tint(Color.White)
                            )

                            Spacer(modifier = Modifier.height(10.dp)) // REDUCED from 16.dp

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
                                color = Color.White.copy(0.9f),
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }
                // --- END UPDATED HEADER ---

                Spacer(modifier = Modifier.height(32.dp))

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = Color.White.copy(0.95f)
                    ),
                    elevation = CardDefaults.elevatedCardElevation(8.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        // === ICON REMOVED - STARTS DIRECTLY WITH DEPARTMENT TITLE ===

                        Text(
                            departmentTitle,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = peacockBlue
                        )
                        Text(
                            stringResource(R.string.enter_credentials),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                        )

                        OutlinedTextField(
                            value = username,
                            onValueChange = { viewModel.onUsernameChange(it) },
                            label = { Text(stringResource(R.string.username)) },
                            leadingIcon = {
                                Icon(Icons.Default.Person, null, tint = peacockBlue)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = titleBackgroundBlue,
                                unfocusedBorderColor = peacockBlue.copy(0.5f)
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = { viewModel.onPasswordChange(it) },
                            label = { Text(stringResource(R.string.password)) },
                            leadingIcon = {
                                Icon(Icons.Default.Lock, null, tint = peacockBlue)
                            },
                            trailingIcon = {
                                IconButton(onClick = { viewModel.togglePasswordVisibility() }) {
                                    Icon(
                                        if (isPasswordVisible) Icons.Default.VisibilityOff
                                        else Icons.Default.Visibility,
                                        null,
                                        tint = peacockBlue
                                    )
                                }
                            },
                            visualTransformation = if (isPasswordVisible)
                                VisualTransformation.None
                            else
                                PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = titleBackgroundBlue,
                                unfocusedBorderColor = peacockBlue.copy(0.5f)
                            )
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { viewModel.login(department) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = titleBackgroundBlue
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                stringResource(R.string.login_btn),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedButton(
                            onClick = onNavigateToRegistration,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                stringResource(R.string.register_link),
                                color = peacockBlue
                            )
                        }
                    }
                }
            }
        }
    }
}