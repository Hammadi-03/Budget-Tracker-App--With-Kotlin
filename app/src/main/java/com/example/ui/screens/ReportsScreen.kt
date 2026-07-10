package com.example.ui.screens
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: MainViewModel,
    aiViewModel: com.example.ui.AiViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = com.example.ui.AiViewModel.provideFactory(
            androidx.compose.ui.platform.LocalContext.current.applicationContext as com.example.BudgetKuApplication,
            viewModel
        )
    ),
    onBack: () -> Unit
) {
    val recap by aiViewModel.monthlyRecap.collectAsState()
    val isLoading by aiViewModel.isLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("BudgetKu Budget") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SoftCream, titleContentColor = DarkGreenText)
            )
        }
    ) { padding ->
        androidx.compose.foundation.lazy.LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(SoftCream)
                .padding(padding)
                .padding(24.dp)
        ) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    DonutChart()
                }
                Spacer(modifier = Modifier.height(32.dp))
                
                // Legend
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    LegendItem(color = WarmYellow, text = "School fees")
                    Spacer(modifier = Modifier.width(16.dp))
                    LegendItem(color = DeepForestGreen, text = "Food")
                    Spacer(modifier = Modifier.width(16.dp))
                    LegendItem(color = SkyBlue, text = "Car")
                }
                
                Spacer(modifier = Modifier.height(32.dp))
            }

            item {
                Button(
                    onClick = { aiViewModel.generateMonthlyRecap() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Generate AI Monthly Recap", color = PureWhite)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (recap != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("AI Insights", style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(recap ?: "", color = DarkGreenText, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }

            item {
                // Category Cards
                CategoryCard(color = WarmYellow, title = "School fees", subtitle = "Academics session school fees", amount = "$350.00", onDark = false)
                Spacer(modifier = Modifier.height(12.dp))
                CategoryCard(color = DeepForestGreen, title = "Food", subtitle = "Food expenses on vacation", amount = "$500.00", onDark = true)
                Spacer(modifier = Modifier.height(12.dp))
                CategoryCard(color = SkyBlue, title = "Car", subtitle = "Meal expenses at the university", amount = "$150.00", onDark = false)
            }
        }
    }
}

@Composable
fun DonutChart() {
    Canvas(modifier = Modifier.size(160.dp)) {
        val strokeWidth = 32.dp.toPx()
        // Food (Dark Green)
        drawArc(
            color = DeepForestGreen,
            startAngle = -90f,
            sweepAngle = 180f,
            useCenter = false,
            style = Stroke(width = strokeWidth)
        )
        // Car (Sky Blue)
        drawArc(
            color = SkyBlue,
            startAngle = 90f,
            sweepAngle = 60f,
            useCenter = false,
            style = Stroke(width = strokeWidth)
        )
        // School fees (Yellow)
        drawArc(
            color = WarmYellow,
            startAngle = 150f,
            sweepAngle = 120f,
            useCenter = false,
            style = Stroke(width = strokeWidth)
        )
    }
}

@Composable
fun LegendItem(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(12.dp).background(color, RoundedCornerShape(50)))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, color = DarkGreenText, fontSize = 14.sp)
    }
}

@Composable
fun CategoryCard(color: Color, title: String, subtitle: String, amount: String, onDark: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = color),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(title, color = if(onDark) PureWhite else DarkGreenText, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(subtitle, color = if(onDark) LightGrey else DarkGreenText.copy(alpha=0.7f), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Surface(color = if(onDark) Color.White.copy(alpha=0.1f) else Color.Black.copy(alpha=0.1f), shape = RoundedCornerShape(12.dp)) {
                    Text("Expenses", color = if(onDark) PureWhite else DarkGreenText, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            }
            Text(amount, color = if(onDark) PureWhite else DarkGreenText, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}
