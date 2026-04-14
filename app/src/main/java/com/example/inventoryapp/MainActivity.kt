package com.example.inventoryapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import androidx.work.*
import com.example.inventoryapp.data.firestore.FirestoreRepository
import com.example.inventoryapp.data.local.AppDatabase
import com.example.inventoryapp.data.sync.SyncRepository
import com.example.inventoryapp.data.utils.LocaleHelper
import com.example.inventoryapp.data.utils.SessionManager
import com.example.inventoryapp.ui.features.admin.AdminViewModel
import com.example.inventoryapp.ui.features.admin.AdminViewModelFactory
import com.example.inventoryapp.ui.features.auth.AuthViewModel
import com.example.inventoryapp.ui.features.auth.AuthViewModelFactory
import com.example.inventoryapp.ui.features.eim.EIMStationaryItemViewModel
import com.example.inventoryapp.ui.features.eim.EIMStationaryItemViewModelFactory
import com.example.inventoryapp.ui.features.eim.EIMUtilityUsageViewModel
import com.example.inventoryapp.ui.features.housekeeping.HousekeepingItemViewModel
import com.example.inventoryapp.ui.features.housekeeping.HousekeepingItemViewModelFactory
import com.example.inventoryapp.ui.features.housekeeping.HousekeepingUtilityUsageViewModel
import com.example.inventoryapp.ui.features.pantry.PantryItemViewModel
import com.example.inventoryapp.ui.features.pantry.PantryItemViewModelFactory
import com.example.inventoryapp.ui.features.pantry.PantryUtilityUsageViewModel
import com.example.inventoryapp.ui.navigation.AppNavigation
import com.example.inventoryapp.ui.theme.InventoryappTheme
import com.example.inventoryapp.workers.MonthlyReportWorker
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.onAttach(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val context = applicationContext
        val database = AppDatabase.getDatabase(context)
        val firestoreRepo = FirestoreRepository()
        val sessionManager = SessionManager(context)

        val syncRepo = SyncRepository(
            firestoreRepo = firestoreRepo,
            pantryItemDao = database.pantryItemDao(),
            pantryLogDao = database.pantryLogDao(),
            eimItemDao = database.eimStationaryItemDao(),
            eimLogDao = database.eimLogDao(),
            housekeepingItemDao = database.housekeepingItemDao(),
            housekeepingLogDao = database.housekeepingLogDao(),
            userDao = database.userDao(),
            adminDao = database.adminDao()
        )

        val authViewModelFactory = AuthViewModelFactory(
            userDao = database.userDao(),
            syncRepository = syncRepo,
            firestoreRepository = firestoreRepo,
            sessionManager = sessionManager
        )

        // --- FIX: Added adminDao as first parameter ---
        val adminViewModelFactory = AdminViewModelFactory(
            adminDao = database.adminDao(),
            userDao = database.userDao(),
            syncRepository = syncRepo,
            firestoreRepository = firestoreRepo,
            sessionManager = sessionManager
        )

        val pantryViewModelFactory = PantryItemViewModelFactory(
            pantryItemDao = database.pantryItemDao(),
            pantryLogDao = database.pantryLogDao(),
            syncRepository = syncRepo,
            firestoreRepository = firestoreRepo
        )

        val eimViewModelFactory = EIMStationaryItemViewModelFactory(
            dao = database.eimStationaryItemDao(),
            logDao = database.eimLogDao(),
            syncRepository = syncRepo,
            firestoreRepository = firestoreRepo
        )

        val housekeepingViewModelFactory = HousekeepingItemViewModelFactory(
            dao = database.housekeepingItemDao(),
            logDao = database.housekeepingLogDao(),
            syncRepository = syncRepo,
            firestoreRepository = firestoreRepo
        )

        scheduleMonthlyReports()

        setContent {
            InventoryappTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()

                    val authViewModel: AuthViewModel = viewModel(factory = authViewModelFactory)
                    val adminViewModel: AdminViewModel = viewModel(factory = adminViewModelFactory)
                    val pantryViewModel: PantryItemViewModel = viewModel(factory = pantryViewModelFactory)
                    val eimViewModel: EIMStationaryItemViewModel = viewModel(factory = eimViewModelFactory)
                    val housekeepingViewModel: HousekeepingItemViewModel = viewModel(factory = housekeepingViewModelFactory)

                    val pantryUtilityViewModel: PantryUtilityUsageViewModel = viewModel()
                    val housekeepingUtilityViewModel: HousekeepingUtilityUsageViewModel = viewModel()
                    val eimUtilityViewModel: EIMUtilityUsageViewModel = viewModel()

                    AppNavigation(
                        navController = navController,
                        authViewModel = authViewModel,
                        adminViewModel = adminViewModel,
                        pantryViewModel = pantryViewModel,
                        pantryUtilityViewModel = pantryUtilityViewModel,
                        eimViewModel = eimViewModel,
                        eimUtilityViewModel = eimUtilityViewModel,
                        housekeepingViewModel = housekeepingViewModel,
                        housekeepingUtilityViewModel = housekeepingUtilityViewModel
                    )
                }
            }
        }
    }

    private fun scheduleMonthlyReports() {
        val monthlyReportRequest = PeriodicWorkRequestBuilder<MonthlyReportWorker>(
            30, TimeUnit.DAYS
        ).setConstraints(
            Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
        ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "monthly_report",
            ExistingPeriodicWorkPolicy.KEEP,
            monthlyReportRequest
        )
    }
}