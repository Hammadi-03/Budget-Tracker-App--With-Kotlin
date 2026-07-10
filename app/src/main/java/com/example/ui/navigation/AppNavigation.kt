package com.example.ui.navigation
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.BudgetKuApplication
import com.example.ui.MainViewModel
import com.example.ui.screens.*

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val app = context.applicationContext as BudgetKuApplication
    val viewModel: MainViewModel = viewModel(factory = MainViewModel.provideFactory(app))
    
    NavHost(navController = navController, startDestination = "splash", modifier = modifier) {
        composable("splash") {
            SplashScreen(
                onNavigateToOnboarding = {
                    navController.navigate("onboarding") {
                        popUpTo("splash") { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate("home") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }
        composable("onboarding") {
            OnboardingScreen(onNavigateToHome = {
                navController.navigate("home") {
                    popUpTo("onboarding") { inclusive = true }
                }
            })
        }
        composable("story_onboarding") {
            StoryOnboardingScreen(onFinish = {
                viewModel.completeOnboarding()
                navController.navigate("home") {
                    popUpTo("story_onboarding") { inclusive = true }
                }
            })
        }
        composable("home") {
            val onboardingCompleted by viewModel.onboardingCompleted.collectAsState()
            val authViewModel: com.example.ui.AuthViewModel = viewModel()
            val authState by authViewModel.authState.collectAsState()

            // Wait a moment for firestore data to load, if we are logged in and onboarding is not complete, redirect
            LaunchedEffect(onboardingCompleted) {
                if (authViewModel.isUserLoggedIn() && !onboardingCompleted) {
                    // Small delay to ensure we are actually not onboarded vs just initial state
                    kotlinx.coroutines.delay(500)
                    if (!viewModel.onboardingCompleted.value) {
                        navController.navigate("story_onboarding") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                }
            }
            
            DashboardScreen(
                viewModel = viewModel,
                onNavigateToAdd = { navController.navigate("add_transaction") },
                onNavigateToReports = { navController.navigate("reports") },
                onNavigateToProfile = { navController.navigate("profile") },
                onNavigateToAiChat = { navController.navigate("ai_chat") }
            )
        }
        composable("ai_chat") {
            val aiViewModel: com.example.ui.AiViewModel = viewModel(
                factory = com.example.ui.AiViewModel.provideFactory(
                    app, viewModel
                )
            )
            AiChatScreen(
                viewModel = aiViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("add_transaction") {
            AddTransactionScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("reports") {
            ReportsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("profile") {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate("onboarding") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
