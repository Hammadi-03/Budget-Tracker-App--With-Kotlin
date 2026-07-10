package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AuthViewModel
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarmYellow
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onNavigateToOnboarding: () -> Unit, onNavigateToHome: () -> Unit) {
    val authViewModel: AuthViewModel = viewModel()

    LaunchedEffect(Unit) {
        delay(1500)
        if (authViewModel.isUserLoggedIn()) {
            onNavigateToHome()
        } else {
            onNavigateToOnboarding()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepForestGreen),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("BudgetKu", color = WarmYellow, fontSize = 48.sp, fontWeight = FontWeight.Bold)
            Text("Your personal finance tracker", color = PureWhite, fontSize = 16.sp)
        }
    }
}
