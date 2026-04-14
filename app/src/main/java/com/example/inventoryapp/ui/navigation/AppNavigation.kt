package com.example.inventoryapp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

// Import all screens from your project files
import com.example.inventoryapp.UserReportScreen
import com.example.inventoryapp.ui.features.admin.*
import com.example.inventoryapp.ui.features.auth.*
import com.example.inventoryapp.ui.features.eim.*
import com.example.inventoryapp.ui.features.housekeeping.*
import com.example.inventoryapp.ui.features.pantry.*
// --- START: Request 2 (Help Screen) ---
import com.example.inventoryapp.ui.features.shared.HelpScreen
// --- END: Request 2 ---

@OptIn(ExperimentalMaterial3Api::class)
object Routes {
    // === AUTH ===
    const val LOGIN = "login"
    const val DEPARTMENT_SELECTION = "department_selection"
    const val DEPARTMENT_LOGIN = "department_login"
    const val USER_REGISTRATION = "user_registration"
    const val HELP = "help"

    // === ADMIN ===
    const val ADMIN_LOGIN = "admin_login"
    const val ADMIN_REGISTRATION = "admin_registration"
    const val ADMIN_MENU = "admin_menu"
    const val ADMIN_USER_STATUS = "admin_user_status"
    const val ADMIN_MODIFY_USER = "admin_modify_user"
    const val ADMIN_DELETE_USER = "admin_delete_user"
    const val ADMIN_USER_REPORT = "admin_user_report"
    const val ADMIN_VIEW_LOG = "admin_view_log"
    const val ADMIN_GENERATE_REPORT = "admin_generate_report"

    // === PANTRY ===
    const val PANTRY_MENU = "pantry_menu"
    const val PANTRY_REGISTRATION_MENU = "pantry_registration_menu"
    const val PANTRY_ADD_ITEM = "pantry_add_item"
    const val PANTRY_MODIFY_ITEM = "pantry_modify_item"
    const val PANTRY_REMOVE_ITEM = "pantry_remove_item"
    const val PANTRY_UPDATE_QUANTITY = "pantry_update_quantity"
    const val PANTRY_STATUS = "pantry_status"
    const val PANTRY_TRACKING = "pantry_tracking"
    const val PANTRY_UTILITY_USAGE = "pantry_utility_usage"
    const val PANTRY_REPORT = "pantry_report"
    const val PANTRY_VIEW_ITEMS = "pantry_view_items"
    const val BARCODE_SCANNER = "barcode_scanner"

    // === EIM ===
    const val EIM_MENU = "eim_menu"
    const val EIM_REGISTRATION_MENU = "eim_registration_menu"
    const val EIM_ADD_ITEM = "eim_add_item"
    const val EIM_MODIFY_ITEM = "eim_modify_item"
    const val EIM_REMOVE_ITEM = "eim_remove_item"
    const val EIM_UPDATE_QUANTITY = "eim_update_quantity"
    const val EIM_STATUS = "eim_status"
    const val EIM_TRACKING = "eim_tracking"
    const val EIM_UTILITY_USAGE = "eim_utility_usage"
    const val EIM_REPORT = "eim_report"
    const val EIM_VIEW_ITEMS = "eim_view_items"

    // === HOUSEKEEPING ===
    const val HOUSEKEEPING_MENU = "housekeeping_menu"
    const val HOUSEKEEPING_REGISTRATION_MENU = "housekeeping_registration_menu"
    const val HOUSEKEEPING_ADD_ITEM = "housekeeping_add_item"
    const val HOUSEKEEPING_MODIFY_ITEM = "housekeeping_modify_item"
    const val HOUSEKEEPING_REMOVE_ITEM = "housekeeping_remove_item"
    const val HOUSEKEEPING_UPDATE_QUANTITY = "housekeeping_update_quantity"
    const val HOUSEKEEPING_STATUS = "housekeeping_status"
    const val HOUSEKEEPING_TRACKING = "housekeeping_tracking"
    const val HOUSEKEEPING_UTILITY_USAGE = "housekeeping_utility_usage"
    const val HOUSEKEEPING_REPORT = "housekeeping_report"
    const val HOUSEKEEPING_VIEW_ITEMS = "housekeeping_view_items"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    adminViewModel: AdminViewModel,
    pantryViewModel: PantryItemViewModel,
    pantryUtilityViewModel: PantryUtilityUsageViewModel,
    eimViewModel: EIMStationaryItemViewModel,
    eimUtilityViewModel: EIMUtilityUsageViewModel,
    housekeepingViewModel: HousekeepingItemViewModel,
    housekeepingUtilityViewModel: HousekeepingUtilityUsageViewModel
) {

    val session by authViewModel.currentSession.collectAsState()

    val startDestination = when (session?.userType) {
        "ADMIN" -> Routes.ADMIN_MENU
        "Pantry" -> Routes.PANTRY_MENU
        "EIM" -> Routes.EIM_MENU
        "Housekeeping" -> Routes.HOUSEKEEPING_MENU
        else -> Routes.LOGIN
    }

    NavHost(navController = navController, startDestination = startDestination) {

        // ==================================================================
        // === AUTHENTICATION & SHARED
        // ==================================================================

        composable(Routes.LOGIN) {
            LoginScreen(
                onNavigateToDepartmentSelection = { navController.navigate(Routes.DEPARTMENT_SELECTION) },
                onNavigateToAdminLogin = { navController.navigate(Routes.ADMIN_LOGIN) },
                onNavigateToAdminRegistration = { navController.navigate(Routes.ADMIN_REGISTRATION) },
                onNavigateToHomeScreen = {}
            )
        }

        composable(Routes.DEPARTMENT_SELECTION) {
            DepartmentSelectionScreen(
                onNavigateToPantryLogin = { navController.navigate("${Routes.DEPARTMENT_LOGIN}/Pantry") },
                onNavigateToEIMLogin = { navController.navigate("${Routes.DEPARTMENT_LOGIN}/EIM") },
                onNavigateToHousekeepingLogin = { navController.navigate("${Routes.DEPARTMENT_LOGIN}/Housekeeping") },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "${Routes.DEPARTMENT_LOGIN}/{deptName}",
            arguments = listOf(navArgument("deptName") { type = NavType.StringType })
        ) { backStackEntry ->
            val deptName = backStackEntry.arguments?.getString("deptName") ?: "Unknown"
            DepartmentLoginScreen(
                department = deptName,
                viewModel = authViewModel,
                onLoginSuccess = {
                    val route = when (deptName) {
                        "Pantry" -> Routes.PANTRY_MENU
                        "EIM" -> Routes.EIM_MENU
                        "Housekeeping" -> Routes.HOUSEKEEPING_MENU
                        else -> Routes.LOGIN
                    }
                    navController.navigate(route) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegistration = { navController.navigate("${Routes.USER_REGISTRATION}/$deptName") },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "${Routes.USER_REGISTRATION}/{deptName}",
            arguments = listOf(navArgument("deptName") { type = NavType.StringType })
        ) { backStackEntry ->
            val deptName = backStackEntry.arguments?.getString("deptName")

            LaunchedEffect(deptName) {
                if (deptName != null && deptName != "Admin") {
                    authViewModel.updateRegDepartment(deptName)
                }
            }

            UserRegistrationScreen(
                viewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        // --- START: Request 2 (Help Screen) ---
        composable(Routes.HELP) {
            HelpScreen(onNavigateBack = { navController.popBackStack() })
        }
        // --- END: Request 2 ---

        // ==================================================================
        // === ADMIN FLOW
        // ==================================================================

        composable(Routes.ADMIN_LOGIN) {
            AdminLoginScreen(
                viewModel = adminViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.ADMIN_MENU) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.ADMIN_REGISTRATION) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.ADMIN_REGISTRATION) {
            AdminRegistrationScreen(
                viewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToLogin = { navController.navigate(Routes.ADMIN_LOGIN) { popUpTo(Routes.LOGIN) } },
                onNavigateToHome = {}
            )
        }

        composable(Routes.ADMIN_MENU) {
            AdminMenuScreen(
                onNavigateToUserStatus = { navController.navigate(Routes.ADMIN_USER_STATUS) },
                onNavigateToViewLog = { navController.navigate(Routes.ADMIN_VIEW_LOG) },
                onNavigateToGenerateReport = { navController.navigate(Routes.ADMIN_GENERATE_REPORT) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.ADMIN_MENU) { inclusive = true }
                    }
                },
                onNavigateBack = {},
                onNavigateToHome = {}
            )
        }

        composable(Routes.ADMIN_USER_STATUS) {
            UserStatusScreen(
                onNavigateToAddUser = { navController.navigate("${Routes.USER_REGISTRATION}/Admin") },
                onNavigateToModifyUser = { navController.navigate(Routes.ADMIN_MODIFY_USER) },
                onNavigateToDeleteUser = { navController.navigate(Routes.ADMIN_DELETE_USER) },
                onNavigateToUserReport = { navController.navigate(Routes.ADMIN_USER_REPORT) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.ADMIN_MODIFY_USER) {
            ModifyUserScreen(
                viewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.ADMIN_DELETE_USER) {
            DeleteUserScreen(
                viewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.ADMIN_USER_REPORT) {
            UserReportScreen(
                viewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // FIXED: Admin View Log now fully functional
        composable(Routes.ADMIN_VIEW_LOG) {
            AdminViewLogScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.ADMIN_GENERATE_REPORT) {
            AdminReportScreen(
                onNavigateToPantryReport = { navController.navigate(Routes.PANTRY_REPORT) },
                onNavigateToEIMReport = { navController.navigate(Routes.EIM_REPORT) },
                onNavigateToHousekeepingReport = { navController.navigate(Routes.HOUSEKEEPING_REPORT) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ==================================================================
        // === PANTRY FLOW
        // ==================================================================

        composable(Routes.PANTRY_MENU) {
            PantryMenu(
                onNavigateToAddItem = { navController.navigate(Routes.PANTRY_REGISTRATION_MENU) },
                onNavigateToUpdateItem = { navController.navigate(Routes.PANTRY_UPDATE_QUANTITY) },
                onNavigateToItemTracking = { navController.navigate(Routes.PANTRY_TRACKING) },
                onNavigateToStatus = { navController.navigate(Routes.PANTRY_STATUS) },
                onNavigateToUtilityUsage = { navController.navigate(Routes.PANTRY_UTILITY_USAGE) },
                onNavigateToReport = { navController.navigate(Routes.PANTRY_STATUS) }, // Points to same as Status
                onNavigateToHelp = { navController.navigate(Routes.HELP) },
                onNavigateBack = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.PANTRY_MENU) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.PANTRY_REGISTRATION_MENU) {
            RegisterItemMenu(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHomeScreen = { navController.popBackStack(Routes.PANTRY_MENU, false) },
                onNavigateToAddItem = { navController.navigate(Routes.PANTRY_ADD_ITEM) },
                onNavigateToModifyItem = { navController.navigate(Routes.PANTRY_MODIFY_ITEM) },
                onNavigateToRemoveItem = { navController.navigate(Routes.PANTRY_REMOVE_ITEM) }
            )
        }

        composable(Routes.PANTRY_ADD_ITEM) {
            AddItemWithMrpScreen(pantryViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.PANTRY_MENU, false) })
        }

        composable(Routes.PANTRY_VIEW_ITEMS) {
            InventoryListScreen(
                viewModel = pantryViewModel,
                onNavigateToScanner = { navController.navigate(Routes.BARCODE_SCANNER) },
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = { navController.popBackStack(Routes.PANTRY_MENU, false) }
            )
        }

        composable(Routes.PANTRY_MODIFY_ITEM) {
            ModifyItemScreen(pantryViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.PANTRY_MENU, false) })
        }

        composable(Routes.PANTRY_REMOVE_ITEM) {
            RemoveItemScreen(pantryViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.PANTRY_MENU, false) })
        }

        composable(Routes.PANTRY_UPDATE_QUANTITY) {
            PantryItemUpdateScreen(pantryViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.PANTRY_MENU, false) })
        }

        composable(Routes.PANTRY_TRACKING) {
            PantryTrackingScreen(pantryViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.PANTRY_MENU, false) })
        }

        composable(Routes.PANTRY_STATUS) {
            PantryReportScreen(pantryViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.PANTRY_MENU, false) })
        }

        composable(Routes.PANTRY_REPORT) {
            PantryReportScreen(pantryViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.ADMIN_MENU, false) })
        }

        composable(Routes.PANTRY_UTILITY_USAGE) {
            PantryUtilityUsageScreen(pantryUtilityViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.PANTRY_MENU, false) })
        }

        // ==================================================================
        // === EIM FLOW
        // ==================================================================

        composable(Routes.EIM_MENU) {
            EIMMenu(
                onNavigateToAddItem = { navController.navigate(Routes.EIM_REGISTRATION_MENU) },
                onNavigateToUpdateItem = { navController.navigate(Routes.EIM_UPDATE_QUANTITY) },
                onNavigateToItemTracking = { navController.navigate(Routes.EIM_TRACKING) },
                onNavigateToStatus = { navController.navigate(Routes.EIM_STATUS) },
                onNavigateToUtilityUsage = { navController.navigate(Routes.EIM_UTILITY_USAGE) },
                onNavigateToReport = { navController.navigate(Routes.EIM_STATUS) }, // Points to same as Status
                onNavigateToHelp = { navController.navigate(Routes.HELP) },
                onNavigateBack = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.EIM_MENU) { inclusive = true }
                    }
                },
                onNavigateToViewItems = {},
                onNavigateToEditItem = {},
                onNavigateToDeleteItem = {}
            )
        }

        composable(Routes.EIM_REGISTRATION_MENU) {
            EIMRegisterItemMenu(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHomeScreen = { navController.popBackStack(Routes.EIM_MENU, false) },
                onNavigateToAddItem = { navController.navigate(Routes.EIM_ADD_ITEM) },
                onNavigateToModifyItem = { navController.navigate(Routes.EIM_MODIFY_ITEM) },
                onNavigateToRemoveItem = { navController.navigate(Routes.EIM_REMOVE_ITEM) }
            )
        }

        composable(Routes.EIM_ADD_ITEM) {
            AddEIMItemScreen(eimViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.EIM_MENU, false) })
        }

        composable(Routes.EIM_VIEW_ITEMS) {
            EIMStatusScreen(eimViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.EIM_MENU, false) })
        }

        composable(Routes.EIM_MODIFY_ITEM) {
            ModifyEIMItemScreen(eimViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.EIM_MENU, false) })
        }

        composable(Routes.EIM_REMOVE_ITEM) {
            RemoveEIMItemScreen(eimViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.EIM_MENU, false) })
        }

        composable(Routes.EIM_UPDATE_QUANTITY) {
            EIMItemUpdateScreen(eimViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.EIM_MENU, false) })
        }

        composable(Routes.EIM_TRACKING) {
            EIMTrackingScreen(eimViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.EIM_MENU, false) })
        }

        composable(Routes.EIM_STATUS) {
            EimReportScreen(eimViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.EIM_MENU, false) })
        }

        composable(Routes.EIM_REPORT) {
            EimReportScreen(eimViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.ADMIN_MENU, false) })
        }

        composable(Routes.EIM_UTILITY_USAGE) {
            EIMUtilityUsageScreen(eimUtilityViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.EIM_MENU, false) })
        }

        // ==================================================================
        // === HOUSEKEEPING FLOW
        // ==================================================================

        composable(Routes.HOUSEKEEPING_MENU) {
            HousekeepingMenu(
                onNavigateToAddItem = { navController.navigate(Routes.HOUSEKEEPING_REGISTRATION_MENU) },
                onNavigateToUpdateItem = { navController.navigate(Routes.HOUSEKEEPING_UPDATE_QUANTITY) },
                onNavigateToItemTracking = { navController.navigate(Routes.HOUSEKEEPING_TRACKING) },
                onNavigateToStatus = { navController.navigate(Routes.HOUSEKEEPING_STATUS) },
                onNavigateToUtilityUsage = { navController.navigate(Routes.HOUSEKEEPING_UTILITY_USAGE) },
                onNavigateToReport = { navController.navigate(Routes.HOUSEKEEPING_STATUS) }, // Points to same as Status
                onNavigateToHelp = { navController.navigate(Routes.HELP) },
                onNavigateBack = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOUSEKEEPING_MENU) { inclusive = true }
                    }
                },
                onNavigateToViewItems = {},
                onNavigateToEditItem = {},
                onNavigateToDeleteItem = {}
            )
        }

        composable(Routes.HOUSEKEEPING_REGISTRATION_MENU) {
            HousekeepingRegisterItemMenu(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHomeScreen = { navController.popBackStack(Routes.HOUSEKEEPING_MENU, false) },
                onNavigateToAddItem = { navController.navigate(Routes.HOUSEKEEPING_ADD_ITEM) },
                onNavigateToModifyItem = { navController.navigate(Routes.HOUSEKEEPING_MODIFY_ITEM) },
                onNavigateToRemoveItem = { navController.navigate(Routes.HOUSEKEEPING_REMOVE_ITEM) }
            )
        }

        composable(Routes.HOUSEKEEPING_ADD_ITEM) {
            AddHousekeepingItemScreen(housekeepingViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.HOUSEKEEPING_MENU, false) })
        }

        composable(Routes.HOUSEKEEPING_VIEW_ITEMS) {
            HousekeepingStatusScreen(housekeepingViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.HOUSEKEEPING_MENU, false) })
        }

        composable(Routes.HOUSEKEEPING_MODIFY_ITEM) {
            ModifyHousekeepingItemScreen(housekeepingViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.HOUSEKEEPING_MENU, false) })
        }

        composable(Routes.HOUSEKEEPING_REMOVE_ITEM) {
            RemoveHousekeepingItemScreen(housekeepingViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.HOUSEKEEPING_MENU, false) })
        }

        composable(Routes.HOUSEKEEPING_UPDATE_QUANTITY) {
            HousekeepingItemUpdateScreen(housekeepingViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.HOUSEKEEPING_MENU, false) })
        }

        composable(Routes.HOUSEKEEPING_TRACKING) {
            HousekeepingTrackingScreen(housekeepingViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.HOUSEKEEPING_MENU, false) })
        }

        composable(Routes.HOUSEKEEPING_STATUS) {
            HousekeepingReportScreen(housekeepingViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.HOUSEKEEPING_MENU, false) })
        }

        composable(Routes.HOUSEKEEPING_REPORT) {
            HousekeepingReportScreen(housekeepingViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.ADMIN_MENU, false) })
        }

        composable(Routes.HOUSEKEEPING_UTILITY_USAGE) {
            HousekeepingUtilityUsageScreen(housekeepingUtilityViewModel, { navController.popBackStack() }, { navController.popBackStack(Routes.HOUSEKEEPING_MENU, false) })
        }

        // ==================================================================
        // === DISABLED SHARED FEATURES
        // ==================================================================

        composable(Routes.BARCODE_SCANNER) {
            Text("Barcode Scanner (Feature Disabled)")
        }
    }
}