package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.SavingsGoal
import com.example.data.model.Transaction
import com.example.data.remote.FirebaseManager
import com.example.data.remote.GeminiService
import com.example.data.repository.FinanceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FinanceViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FinanceRepository
    val firebaseManager: FirebaseManager

    // UI state states
    val allTransactions: StateFlow<List<Transaction>>
    val allGoals: StateFlow<List<SavingsGoal>>

    // Bottom Navigation destinations
    private val _currentTab = MutableStateFlow("dashboard")
    val currentTab: StateFlow<String> = _currentTab

    // Calendar state
    private val _selectedDateStr = MutableStateFlow("2023-10-25") // Default mockup calendar active date
    val selectedDateStr: StateFlow<String> = _selectedDateStr

    // Gemini Advice status
    private val _geminiAdvice = MutableStateFlow("Recuperando consejo financiero inteligente de la IA...")
    val geminiAdvice: StateFlow<String> = _geminiAdvice

    private val _isGeneratingAdvice = MutableStateFlow(false)
    val isGeneratingAdvice: StateFlow<Boolean> = _isGeneratingAdvice

    // Sync status states
    private val _syncingState = MutableStateFlow(false)
    val syncingState: StateFlow<Boolean> = _syncingState

    init {
        val database = AppDatabase.getDatabase(application)
        firebaseManager = FirebaseManager(application)
        repository = FinanceRepository(
            transactionDao = database.transactionDao(),
            savingsGoalDao = database.savingsGoalDao(),
            firebaseManager = firebaseManager
        )

        allTransactions = repository.allTransactions.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allGoals = repository.allGoals.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Observe transaction changes to automatically trigger Gemini advice update
        viewModelScope.launch {
            allTransactions.collect { list ->
                if (list.isNotEmpty()) {
                    triggerGeminiAdviceUpdate()
                }
            }
        }
    }

    fun selectTab(tab: String) {
        _currentTab.value = tab
    }

    fun selectDate(dateStr: String) {
        _selectedDateStr.value = dateStr
    }

    fun addTransaction(
        title: String,
        amount: Double,
        category: String,
        date: String,
        notes: String = "",
        type: String,
        isReal: Boolean = true,
        accountType: String = "EFECTIVO"
    ) {
        viewModelScope.launch {
            val transaction = Transaction(
                title = title,
                amount = amount,
                category = category,
                date = date,
                notes = notes,
                type = type,
                isReal = isReal,
                accountType = accountType
            )
            repository.insertTransaction(transaction)
            
            // If the transaction affects a savings goal, let's update it dynamically!
            if (type == "income" && accountType == "AHORRO") {
                val goals = allGoals.value
                if (goals.isNotEmpty()) {
                    val goal = goals.first()
                    repository.updateGoal(goal.copy(currentAmount = goal.currentAmount + amount))
                }
            } else if (type == "expense" && category.equals("Ahorro", ignoreCase = true)) {
                // If we put savings into the account
                val goals = allGoals.value
                if (goals.isNotEmpty()) {
                    val goal = goals.first()
                    repository.updateGoal(goal.copy(currentAmount = goal.currentAmount + amount))
                }
            }
        }
    }

    fun confirmPlannedExpense(id: Int) {
        viewModelScope.launch {
            repository.confirmTransaction(id)
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    fun triggerGeminiAdviceUpdate() {
        if (_isGeneratingAdvice.value) return
        viewModelScope.launch {
            _isGeneratingAdvice.value = true
            _geminiAdvice.value = "Kaleb IA está analizando tus gastos en tiempo real..."
            try {
                val advice = GeminiService.generateFinanceAdvice(allTransactions.value)
                _geminiAdvice.value = advice
            } catch (e: Exception) {
                Log.e("FinanceViewModel", "Gemini generation error: ${e.message}")
            } finally {
                _isGeneratingAdvice.value = false
            }
        }
    }

    // Auth Actions
    fun signInUserSimulated(email: String) {
        viewModelScope.launch {
            _syncingState.value = true
            firebaseManager.signInWithGoogleSimulated(email)
            // Trigger synchronization
            repository.syncWithFirestore()
            _syncingState.value = false
        }
    }

    fun signOutUser() {
        firebaseManager.signOut()
    }

    fun syncDataManual() {
        viewModelScope.launch {
            _syncingState.value = true
            try {
                repository.syncWithFirestore()
            } catch (e: Exception) {
                Log.e("FinanceViewModel", "Sync manual error: ${e.message}")
            } finally {
                _syncingState.value = false
            }
        }
    }
}
