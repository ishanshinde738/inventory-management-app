package com.example.inventoryapp.ui.features.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.inventoryapp.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserStatusScreen(
    onNavigateToAddUser: () -> Unit,
    onNavigateToModifyUser: () -> Unit,
    onNavigateToDeleteUser: () -> Unit,
    onNavigateToUserReport: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val peacockBlue = Color(0xFF005F73)
    val lightSkyBlue = Color(0xFFE0F7FF)

    Scaffold(
        containerColor = lightSkyBlue,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.user_status_management), color = peacockBlue) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, stringResource(R.string.back), tint = peacockBlue)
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AdminMenuButton(stringResource(R.string.user_report), Icons.Default.Assessment, onNavigateToUserReport)
            AdminMenuButton(stringResource(R.string.add_user), Icons.Default.PersonAdd, onNavigateToAddUser)
            AdminMenuButton(stringResource(R.string.modify_user), Icons.Default.Edit, onNavigateToModifyUser)
            AdminMenuButton(stringResource(R.string.delete_user), Icons.Default.DeleteForever, onNavigateToDeleteUser)
        }
    }
}

@Composable
private fun AdminMenuButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val peacockBlue = Color(0xFF005F73)

    Card(
        modifier = Modifier.fillMaxWidth().height(80.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Button(
            onClick = onClick,
            modifier = Modifier.fillMaxSize(),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = peacockBlue),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(32.dp), tint = peacockBlue)
                Text(text = text, fontSize = 18.sp, color = peacockBlue)
            }
        }
    }
}