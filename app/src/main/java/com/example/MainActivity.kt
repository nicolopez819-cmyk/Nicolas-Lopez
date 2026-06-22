package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.ui.components.BalanceBottomBar
import com.example.ui.components.BalanceTopBar
import com.example.ui.screens.*
import com.example.ui.theme.Background
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.FinanceViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel = ViewModelProvider(this).get(FinanceViewModel::class.java)
                
                val currentTab by viewModel.currentTab.collectAsState()
                val firebaseManager = viewModel.firebaseManager

                // Auth elements
                val authUser by firebaseManager.authState.collectAsState()
                val mockEmail by firebaseManager.mockUserEmail.collectAsState()
                val avatarUrl = firebaseManager.getAvatarUrl()

                var showNewTransactionScreen by remember { mutableStateOf(false) }

                Box(modifier = Modifier.fillMaxSize()) {
                    Scaffold(
                        topBar = {
                            if (!showNewTransactionScreen) {
                                BalanceTopBar(
                                    avatarUrl = avatarUrl,
                                    onAvatarClick = { viewModel.selectTab("perfil") },
                                    onCalendarClick = { viewModel.selectTab("calendario") }
                                )
                            }
                        },
                        bottomBar = {
                            if (!showNewTransactionScreen) {
                                BalanceBottomBar(
                                    currentTab = currentTab,
                                    onTabSelected = { viewModel.selectTab(it) }
                                )
                            }
                        },
                        containerColor = Background,
                        modifier = Modifier.fillMaxSize()
                    ) { innerPadding ->
                        
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    bottom = if (showNewTransactionScreen) 0.dp else innerPadding.calculateBottomPadding(),
                                    top = if (showNewTransactionScreen) 0.dp else innerPadding.calculateTopPadding()
                                )
                        ) {
                            when (currentTab) {
                                "dashboard" -> DashboardScreen(
                                    viewModel = viewModel,
                                    onNavigateToAdd = { showNewTransactionScreen = true }
                                )
                                "calendario" -> CalendarScreen(
                                    viewModel = viewModel,
                                    onNavigateToAdd = { showNewTransactionScreen = true }
                                )
                                "gastos" -> PlannedExpensesScreen(
                                    viewModel = viewModel,
                                    onNavigateToAdd = { showNewTransactionScreen = true }
                                )
                                "perfil" -> ProfileScreen(
                                    viewModel = viewModel
                                )
                            }
                        }
                    }

                    // Form Animated overlaid modal
                    AnimatedVisibility(
                        visible = showNewTransactionScreen,
                        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                    ) {
                        NewTransactionScreen(
                            viewModel = viewModel,
                            onBack = { showNewTransactionScreen = false }
                        )
                    }
                }
            }
        }
    }
}
