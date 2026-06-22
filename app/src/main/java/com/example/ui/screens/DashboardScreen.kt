package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Transaction
import com.example.data.model.SavingsGoal
import com.example.ui.components.CategoryIcon
import com.example.ui.components.DonutChart
import com.example.ui.components.DonutSlice
import com.example.ui.theme.*
import com.example.ui.viewmodel.FinanceViewModel

@Composable
fun DashboardScreen(
    viewModel: FinanceViewModel,
    onNavigateToAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transactions by viewModel.allTransactions.collectAsState()
    val goals by viewModel.allGoals.collectAsState()

    // Filter confirmed/real transactions
    val realTransactions = transactions.filter { it.isReal }.sortedByDescending { it.date + it.timestamp }
    val recentTransactions = realTransactions.take(3)

    // Calculate core statistics based on actual SQLite database transactions!
    val totalIncome = realTransactions.filter { it.type == "income" }.sumOf { it.amount }
    val totalExpenses = realTransactions.filter { it.type == "expense" }.sumOf { it.amount }
    
    // Balance starting constant or computed
    val totalBalance = 12450.0 + totalIncome - totalExpenses

    // Breakdown for Donut Chart (August or dynamic)
    val expensesByCategory = realTransactions.filter { it.type == "expense" }
        .groupBy { it.category }
        .mapValues { it.value.sumOf { it.amount } }
        .toList()
        .sortedByDescending { it.second }

    val donutSlices = expensesByCategory.mapIndexed { idx, entry ->
        val color = when (idx % 3) {
            0 -> Primary
            1 -> Secondary
            else -> Tertiary
        }
        DonutSlice(entry.first, entry.second, color)
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAdd,
                containerColor = Primary,
                contentColor = OnPrimary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Nueva Transacción",
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        containerColor = Background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Summary Highlight Section
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainer)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "SALDO TOTAL",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = OnSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.15.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${'$'}${String.format("%,.2f", totalBalance)}",
                            style = MaterialTheme.typography.displayMedium.copy(
                                color = OnSurface,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Income item
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(OnSurface.copy(alpha = 0.04f))
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowUp,
                                            contentDescription = "Ingresos",
                                            tint = Primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "INGRESOS",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = OnSurfaceVariant,
                                                fontSize = 10.sp
                                            )
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${'$'}${String.format("%,.0f", totalIncome)}",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            color = OnSurface,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                            // Expenses item
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(OnSurface.copy(alpha = 0.04f))
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = "Gastos",
                                            tint = Secondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "GASTOS",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = OnSurfaceVariant,
                                                fontSize = 10.sp
                                            )
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${'$'}${String.format("%,.0f", totalExpenses)}",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            color = OnSurface,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Donut Chart card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainer),
                    border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Gastos por Categoría",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurface
                                )
                            )
                            TextButton(onClick = { viewModel.selectTab("calendario") }) {
                                Text(
                                    text = "Ver todo",
                                    color = Primary,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Donut visualization on left
                            DonutChart(
                                slices = if (donutSlices.isEmpty()) listOf(DonutSlice("Vacio", 1.0, Outline)) else donutSlices,
                                centerAmountStr = "${'$'}${String.format("%,.0f", totalExpenses)}",
                                centerTitle = "Agosto",
                                modifier = Modifier.size(130.dp)
                            )
                            
                            // Legend lists on right
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (donutSlices.isEmpty()) {
                                    Text(
                                        text = "Sin gastos registrados este mes.",
                                        style = MaterialTheme.typography.bodySmall.copy(color = OnSurfaceVariant)
                                    )
                                } else {
                                    donutSlices.take(3).forEach { slice ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(slice.color)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = slice.label,
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        color = OnSurface,
                                                        fontWeight = FontWeight.Medium
                                                    ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.widthIn(max = 80.dp)
                                                )
                                            }
                                            Text(
                                                text = "${'$'}${String.format("%.0f", slice.weight)}",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = OnSurfaceVariant,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Recent Movements header
            item {
                Text(
                    text = "Movimientos Recientes",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnSurface
                    )
                )
            }

            // Recent Movements list
            if (recentTransactions.isEmpty()) {
                item {
                    Text(
                        text = "No hay transacciones registradas.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = OnSurfaceVariant),
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            } else {
                items(recentTransactions) { trx ->
                    RecentTransactionItem(transaction = trx, onConfirm = { viewModel.confirmPlannedExpense(trx.id) })
                }
                
                item {
                    OutlinedButton(
                        onClick = { viewModel.selectTab("calendario") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary),
                        border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "Ver Historial Completo",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Savings goal details card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerHigh),
                    border = BorderStroke(1.dp, Primary.copy(alpha = 0.1f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Ahorros",
                                    tint = Primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Objetivo: Vacaciones 2024",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = OnSurface
                                    )
                                )
                            }
                            
                            val goal = goals.firstOrNull() ?: SavingsGoal(title = "Vacaciones 2024", targetAmount = 5000.0, currentAmount = 3750.0)
                            val pct = (goal.currentAmount / goal.targetAmount * 100).toInt()
                            Text(
                                text = "$pct% completado",
                                color = Primary,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        val goal = goals.firstOrNull() ?: SavingsGoal(title = "Vacaciones 2024", targetAmount = 5000.0, currentAmount = 3750.0)
                        val progress = (goal.currentAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f)
                        
                        LinearProgressIndicator(
                            progress = { progress },
                            color = Primary,
                            trackColor = SurfaceContainerLow,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        val rem = (goal.targetAmount - goal.currentAmount).coerceAtLeast(0.0)
                        Text(
                            text = "Faltan \$${String.format("%,.0f", rem)} para llegar a la meta de \$${String.format("%,.0f", goal.targetAmount)}.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = OnSurfaceVariant,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun RecentTransactionItem(
    transaction: Transaction,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLow),
        border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                CategoryIcon(category = transaction.category)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = transaction.title,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = OnSurface
                        )
                    )
                    Text(
                        text = transaction.notes.ifEmpty { transaction.category },
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = OnSurfaceVariant,
                            fontSize = 11.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            
            Text(
                text = "${if (transaction.type == "expense") "-" else "+"}${'$'}${String.format("%,.2f", transaction.amount)}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (transaction.type == "expense") TertiaryContainer else Primary
                )
            )
        }
    }
}
