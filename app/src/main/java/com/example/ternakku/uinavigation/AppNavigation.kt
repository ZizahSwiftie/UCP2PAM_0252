package com.example.ternakku.uinavigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.uiscreen.*
import com.example.ternakku.uiviewmodel.AuthViewModel
import com.example.ternakku.uiviewmodel.HewanViewModel

@Composable
fun AppNavigation(
    startDestination: String,
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("register")
                }
            )
        }

        composable("register") {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable("home") {
            HomeScreen(
                hewanViewModel = hewanViewModel,
                onNavigateToDetail = { hewanId ->
                    navController.navigate("detail/$hewanId")
                },
                onNavigateToAdd = {
                    navController.navigate("form_add")
                },
                onLogout = {
                    authViewModel.logout {
                        navController.navigate("login") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(
            route = "detail/{hewanId}",
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: 0
            DetailScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    navController.navigate("form_edit/$id")
                }
            )
        }

        composable("form_add") {
            FormHewanScreen(
                hewanId = null,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "form_edit/{hewanId}",
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: 0
            FormHewanScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onNavigateBack = {
                    hewanViewModel.loadHewanById(hewanId)
                    navController.popBackStack()
                }
            )
        }
    }
}