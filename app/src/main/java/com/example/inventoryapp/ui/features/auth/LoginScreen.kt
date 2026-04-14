package com.example.inventoryapp.ui.features.auth

import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.inventoryapp.R
import com.example.inventoryapp.data.utils.LocaleHelper
import com.example.inventoryapp.data.utils.findActivity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onNavigateToDepartmentSelection: () -> Unit,
    onNavigateToAdminLogin: () -> Unit,
    onNavigateToAdminRegistration: () -> Unit,
    onNavigateToHomeScreen: () -> Unit
) {
    val context = LocalContext.current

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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Company Logo and Title Card - COMPACT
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
                        .padding(16.dp), // KEPT SAME
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.anand_logo),
                            contentDescription = "ANAND Automotive Logo",
                            modifier = Modifier.height(28.dp),
                            contentScale = ContentScale.FillHeight,
                            colorFilter = ColorFilter.tint(Color.White)
                        )

                        Spacer(modifier = Modifier.height(8.dp)) // REDUCED from 12.dp

                        // Company Name - Single Line with adjusted font size
                        Text(
                            text = stringResource(R.string.company_name),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp)) // REDUCED from 32.dp

            // Welcome Card - SMALLER
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = Color.White.copy(alpha = 0.95f)
                ),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp), // REDUCED from 24.dp
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(8.dp)) // REDUCED from 12.dp

                    // Welcome Title - SMALLER
                    Text(
                        text = stringResource(R.string.welcome_title),
                        fontSize = 24.sp, // EXPLICIT SIZE instead of headlineLarge
                        fontWeight = FontWeight.Bold,
                        color = peacockBlue,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp)) // REDUCED from 32.dp

                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp) // REDUCED from 16.dp
                    ) {
                        // Login as User Button - SMALLER
                        Button(
                            onClick = onNavigateToDepartmentSelection,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp), // REDUCED from 64.dp
                            colors = ButtonDefaults.buttonColors(
                                containerColor = titleBackgroundBlue,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Default.People,
                                    contentDescription = "User Login",
                                    modifier = Modifier.size(24.dp) // REDUCED from 28.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Text(
                                        text = stringResource(R.string.login_user),
                                        fontSize = 16.sp, // EXPLICIT SIZE
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = stringResource(R.string.select_department),
                                        fontSize = 12.sp, // EXPLICIT SIZE
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }

                        // Admin Login Button - SMALLER
                        Button(
                            onClick = onNavigateToAdminLogin,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp), // REDUCED from 64.dp
                            colors = ButtonDefaults.buttonColors(
                                containerColor = peacockBlue,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Default.AdminPanelSettings,
                                    contentDescription = "Admin Login",
                                    modifier = Modifier.size(24.dp) // REDUCED from 28.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Text(
                                        text = stringResource(R.string.login_admin),
                                        fontSize = 16.sp, // EXPLICIT SIZE
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = stringResource(R.string.admin_portal),
                                        fontSize = 12.sp, // EXPLICIT SIZE
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp)) // REDUCED from 24.dp

            // --- SWITCH LANGUAGE SECTION - KEPT EXACTLY THE SAME ---
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // "Switch Language" Text Label
                Text(
                    text = "Switch Language",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = peacockBlue.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Language Toggle Button - ALL LOGIC PRESERVED
                Button(
                    onClick = {
                        Log.d("LANGUAGE_DEBUG", "========================================")
                        Log.d("LANGUAGE_DEBUG", "BUTTON CLICKED - START")
                        Log.d("LANGUAGE_DEBUG", "========================================")
                        Toast.makeText(context, "🔥 BUTTON CLICKED! 🔥", Toast.LENGTH_LONG).show()

                        try {
                            // 1. Get current language
                            val currentLang = LocaleHelper.getLanguage(context)
                            Log.d("LANGUAGE_DEBUG", "Current language: $currentLang")
                            Toast.makeText(context, "Current: $currentLang", Toast.LENGTH_SHORT).show()

                            // 2. Determine new language
                            val newLang = if (currentLang == "mr") "en" else "mr"
                            Log.d("LANGUAGE_DEBUG", "New language will be: $newLang")
                            Toast.makeText(context, "Switching to: $newLang", Toast.LENGTH_LONG).show()

                            // 3. Save new language
                            LocaleHelper.setLocale(context, newLang)
                            Log.d("LANGUAGE_DEBUG", "Locale saved successfully")

                            // 4. Find activity
                            val activity = context.findActivity()
                            Log.d("LANGUAGE_DEBUG", "Activity found: ${activity != null}")

                            if (activity != null) {
                                Log.d("LANGUAGE_DEBUG", "Activity class: ${activity::class.java.simpleName}")

                                val intent = activity.intent
                                Log.d("LANGUAGE_DEBUG", "Intent exists: ${intent != null}")

                                if (intent != null) {
                                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    Log.d("LANGUAGE_DEBUG", "Flags set")

                                    activity.finish()
                                    Log.d("LANGUAGE_DEBUG", "Activity finished")

                                    activity.startActivity(intent)
                                    Log.d("LANGUAGE_DEBUG", "Activity restarted")

                                    activity.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                                    Log.d("LANGUAGE_DEBUG", "Transition set")
                                    Log.d("LANGUAGE_DEBUG", "========================================")
                                    Log.d("LANGUAGE_DEBUG", "BUTTON CLICKED - SUCCESS")
                                    Log.d("LANGUAGE_DEBUG", "========================================")
                                } else {
                                    Log.e("LANGUAGE_DEBUG", "ERROR: Intent is NULL!")
                                    Toast.makeText(context, "❌ Error: Intent is null", Toast.LENGTH_LONG).show()
                                }
                            } else {
                                Log.e("LANGUAGE_DEBUG", "ERROR: Activity is NULL!")
                                Toast.makeText(context, "❌ Error: Activity not found", Toast.LENGTH_LONG).show()
                            }
                        } catch (e: Exception) {
                            Log.e("LANGUAGE_DEBUG", "EXCEPTION: ${e.message}", e)
                            Toast.makeText(context, "❌ Error: ${e.message}", Toast.LENGTH_LONG).show()
                            e.printStackTrace()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp), // REDUCED from 56.dp
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = peacockBlue
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = "Change Language",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))

                    val currentLang = try {
                        LocaleHelper.getLanguage(context)
                    } catch (e: Exception) {
                        Log.e("LANGUAGE_DEBUG", "Error getting language: ${e.message}")
                        "mr"
                    }

                    Text(
                        text = if (currentLang == "mr") "English" else "मराठी",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
            // --- END SWITCH LANGUAGE SECTION ---

            Spacer(modifier = Modifier.height(16.dp))

            // Excellence in Manufacturing - NOW AS TEXT (NOT CARD)
            Text(
                text = "Excellence in Manufacturing",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = peacockBlue.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp)) // REDUCED from 24.dp

            // Footer
            Text(
                text = "© 2024 ${stringResource(R.string.company_name)}",
                style = MaterialTheme.typography.bodySmall,
                color = peacockBlue.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
        }
    }
}