package com.ajklaw.casemanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.ajklaw.casemanager.ui.CaseListScreen
import com.ajklaw.casemanager.ui.CaseUpdateScreen
import com.ajklaw.casemanager.ui.viewmodel.CaseEntryViewModel
import com.ajklaw.casemanager.ui.viewmodel.CaseListViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

import com.ajklaw.casemanager.ui.theme.AJKLawTheme

import com.ajklaw.casemanager.notifications.NotificationHelper
import com.ajklaw.casemanager.sync.SyncManager
import com.ajklaw.casemanager.ui.LoginScreen
import com.ajklaw.casemanager.ui.RegisterScreen
import com.ajklaw.casemanager.ui.PasswordResetScreen
import com.ajklaw.casemanager.ui.viewmodel.AuthViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val notificationHelper = NotificationHelper(this)
        notificationHelper.createNotificationChannel()

        setContent {
            AJKLawTheme {
                CaseManagerNavHost(notificationHelper)
            }
        }
    }
}

@Composable
fun CaseManagerNavHost(notificationHelper: NotificationHelper) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val app = context.applicationContext as CaseApp
    val repository = app.repository
    val database = app.database
    val syncManager = SyncManager(context)

    val authViewModel: AuthViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AuthViewModel(database.userDao()) as T
            }
        }
    )
    
    val currentUser by authViewModel.currentUser.collectAsState()

    NavHost(
        navController = navController,
        startDestination = if (currentUser == null) "login" else "dashboard"
    ) {
        composable("login") {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = { navController.navigate("dashboard") { popUpTo("login") { inclusive = true } } },
                onNavigateToRegister = { navController.navigate("register") },
                onNavigateToReset = { navController.navigate("resetPassword") }
            )
        }
        composable("register") {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = { navController.navigate("dashboard") { popUpTo("register") { inclusive = true } } },
                onNavigateToLogin = { navController.navigate("login") }
            )
        }
        composable("resetPassword") {
            PasswordResetScreen(
                viewModel = authViewModel,
                onSuccess = { navController.navigate("login") { popUpTo("resetPassword") { inclusive = true } } },
                onBack = { navController.popBackStack() }
            )
        }
        composable("dashboard") {
            val user = currentUser
            if (user == null) {
                navController.navigate("login") { popUpTo("dashboard") { inclusive = true } }
            } else {
                val viewModel: CaseListViewModel = viewModel(
                    key = user.email,
                    factory = object : ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return CaseListViewModel(repository, user.email, syncManager) as T
                        }
                    }
                )
                CaseListScreen(
                    viewModel = viewModel,
                    onAddCase = { navController.navigate("updateCase") },
                    onCaseClick = { id -> navController.navigate("updateCase?caseId=$id") }
                )
            }
        }
        composable(
            route = "updateCase?caseId={caseId}",
            arguments = listOf(navArgument("caseId") { type = NavType.LongType; defaultValue = -1L })
        ) { backStackEntry ->
            val user = currentUser
            if (user == null) {
                navController.navigate("login") { popUpTo("updateCase") { inclusive = true } }
            } else {
                val caseId = backStackEntry.arguments?.getLong("caseId")?.takeIf { it != -1L }
                val viewModel: CaseEntryViewModel = viewModel(
                    key = "${user.email}_$caseId",
                    factory = object : ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return CaseEntryViewModel(repository, user.email, notificationHelper) as T
                        }
                    }
                )
                CaseUpdateScreen(
                    viewModel = viewModel,
                    caseId = caseId,
                    userRole = user.role,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
