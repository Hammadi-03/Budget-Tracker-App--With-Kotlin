package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.ui.MainViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*
import java.math.BigDecimal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToAdd: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToAiChat: () -> Unit
) {
    val transactions by viewModel.transactions.collectAsState()
    val authViewModel: com.example.ui.AuthViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    val userEmail by authViewModel.userEmail.collectAsState()
    
    val (totalIncome, totalExpense, balance) = androidx.compose.runtime.remember(transactions) {
        val income = transactions.filter { it.type == TransactionType.INCOME }.fold(BigDecimal.ZERO) { acc, tx -> acc + (try { BigDecimal(tx.amount) } catch (e: Exception) { BigDecimal.ZERO }) }
        val expense = transactions.filter { it.type == TransactionType.EXPENSE }.fold(BigDecimal.ZERO) { acc, tx -> acc + (try { BigDecimal(tx.amount) } catch (e: Exception) { BigDecimal.ZERO }) }
        Triple(income, expense, income - expense)
    }

    Scaffold(
        containerColor = SoftCream,
        bottomBar = {
            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 24.dp)) {
                NavigationBar(
                    containerColor = DeepForestGreen,
                    modifier = Modifier.clip(RoundedCornerShape(50)).shadow(24.dp, RoundedCornerShape(50)),
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets(0, 0, 0, 0)
                ) {
                    NavigationBarItem(
                        selected = true,
                        onClick = { },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = DeepForestGreen, unselectedIconColor = LightGrey, indicatorColor = WarmYellow)
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = { },
                        icon = { Icon(Icons.Default.Menu, contentDescription = "Transactions") },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = DeepForestGreen, unselectedIconColor = LightGrey, indicatorColor = WarmYellow)
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onNavigateToReports,
                        icon = { Icon(Icons.Default.PieChart, contentDescription = "Reports") },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = DeepForestGreen, unselectedIconColor = LightGrey, indicatorColor = WarmYellow)
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onNavigateToProfile,
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = DeepForestGreen, unselectedIconColor = LightGrey, indicatorColor = WarmYellow)
                    )
                }
                FloatingActionButton(
                    onClick = onNavigateToAdd,
                    containerColor = WarmYellow,
                    shape = CircleShape,
                    modifier = Modifier.align(Alignment.TopEnd).offset(y = (-32).dp, x = (-16).dp).shadow(8.dp, CircleShape, spotColor = WarmYellow),
                    elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Transaction", tint = DeepForestGreen, modifier = Modifier.size(32.dp))
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding())
        ) {
            item {
                Box {
                    TopHeader(balance, totalIncome, userEmail ?: "User", onNavigateToAiChat)
                    Box(modifier = Modifier.padding(top = 220.dp)) {
                        SummaryCards(totalIncome, totalExpense)
                    }
                }
            }
            item { 
                Spacer(modifier = Modifier.height(8.dp))
                GoalsSection()
                Spacer(modifier = Modifier.height(16.dp))
                TransactionsSection(transactions) 
            }
        }
    }
}

@Composable
fun TopHeader(balance: BigDecimal, totalIncome: BigDecimal, displayName: String, onNavigateToAiChat: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
            .background(DeepForestGreen, RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
            .padding(start = 24.dp, end = 24.dp, top = 48.dp, bottom = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("GOOD MORNING,", color = LightGrey, fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.sp)
                Text("${displayName.substringBefore("@")} 👋", color = PureWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier.size(40.dp).background(DarkGreenCard, CircleShape).border(1.dp, LightGrey.copy(alpha = 0.2f), CircleShape).clickable(onClick = onNavigateToAiChat),
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.size(8.dp).background(WarmYellow, CircleShape).border(1.dp, DeepForestGreen, CircleShape).align(Alignment.TopEnd).offset(x = (-4).dp, y = 4.dp))
                    Icon(Icons.Default.AutoAwesome, contentDescription = "AI Advisor", tint = WarmYellow, modifier = Modifier.size(20.dp))
                }
                Box(
                    modifier = Modifier.size(40.dp).border(2.dp, WarmYellow, CircleShape).padding(2.dp).background(SkyBlue, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(displayName.take(2).uppercase(), color = DeepForestGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        Text("Total Balance", color = LightGrey, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Text("$%,.2f".format(balance.toDouble()), color = PureWhite, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1).sp)
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            color = IncomeGreen.copy(alpha = 0.2f),
            shape = RoundedCornerShape(50),
            border = androidx.compose.foundation.BorderStroke(1.dp, IncomeGreen.copy(alpha = 0.3f))
        ) {
            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ArrowDownward, contentDescription = "Income", tint = IncomeGreen, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("+$%,.2f".format(totalIncome.toDouble()) + " (24%)", color = IncomeGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SummaryCards(income: BigDecimal, expense: BigDecimal) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(containerColor = WarmYellow),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("INCOME", color = DeepForestGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                    Box(modifier = Modifier.size(24.dp).background(Color.White.copy(alpha=0.3f), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.ArrowDownward, contentDescription = "Income", tint = DeepForestGreen, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("$%,.0f".format(income.toDouble()), color = DeepForestGreen, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth().height(4.dp).background(Color.White.copy(alpha=0.2f), RoundedCornerShape(50))) {
                    Box(modifier = Modifier.fillMaxWidth(0.66f).fillMaxHeight().background(DeepForestGreen, RoundedCornerShape(50)))
                }
            }
        }
        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(2.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, DeepForestGreen.copy(alpha = 0.05f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("SPENT", color = DeepForestGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                    Box(modifier = Modifier.size(24.dp).background(ExpenseRed.copy(alpha=0.1f), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = "Spendings", tint = ExpenseRed, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("$%,.0f".format(expense.toDouble()), color = DeepForestGreen, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth().height(4.dp).background(SoftCream, RoundedCornerShape(50))) {
                    Box(modifier = Modifier.fillMaxWidth(0.33f).fillMaxHeight().background(ExpenseRed, RoundedCornerShape(50)))
                }
            }
        }
    }
}

@Composable
fun TransactionsSection(transactions: List<TransactionEntity>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Recent Transactions", color = DeepForestGreen, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("See all", color = DeepForestGreen.copy(alpha=0.6f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        if (transactions.isEmpty()) {
            Text("No transactions yet.", color = LightGrey, modifier = Modifier.padding(vertical = 16.dp))
        } else {
            transactions.take(10).forEach { transaction ->
                val isIncome = transaction.type == TransactionType.INCOME
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).background(PureWhite, RoundedCornerShape(16.dp)).border(1.dp, DeepForestGreen.copy(alpha = 0.05f), RoundedCornerShape(16.dp)).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(48.dp).background(if (isIncome) IncomeGreen.copy(alpha=0.2f) else SkyBlue.copy(alpha=0.2f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (isIncome) Icons.Default.ArrowDownward else Icons.Default.ShoppingCart, 
                                contentDescription = "Type", 
                                tint = if (isIncome) IncomeGreen else SkyBlue,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(transaction.description, color = DeepForestGreen, fontSize = 14.sp, fontWeight = FontWeight.Bold, lineHeight = 18.sp)
                            Text(if (isIncome) "Freelance" else "Dining & Food", color = LightGrey, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "${if(isIncome) "+" else "-"}${transaction.currency.symbol}${transaction.amount}",
                            color = if (isIncome) DeepForestGreen else ExpenseRed,
                            fontWeight = FontWeight.Bold, 
                            fontSize = 14.sp
                        )
                        val dateStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(transaction.date))
                        Text(dateStr, color = LightGrey, fontSize = 10.sp, modifier = Modifier.padding(top = 2.dp))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun GoalsSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Goals", color = DeepForestGreen, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("See all", color = DeepForestGreen.copy(alpha=0.6f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, DeepForestGreen.copy(alpha = 0.05f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(48.dp).background(SkyBlue.copy(alpha=0.2f), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.DirectionsCar, contentDescription = "Car", tint = SkyBlue, modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Car", color = DeepForestGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Ongoing", color = LightGrey, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("$20.00 / $150.00", color = DeepForestGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Box(modifier = Modifier.fillMaxWidth().height(6.dp).background(SoftCream, RoundedCornerShape(50))) {
                    Box(modifier = Modifier.fillMaxWidth(0.13f).fillMaxHeight().background(SkyBlue, RoundedCornerShape(50)))
                }
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = { },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepForestGreen),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DeepForestGreen.copy(alpha = 0.2f))
                ) {
                    Text("+ Create new goal", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
