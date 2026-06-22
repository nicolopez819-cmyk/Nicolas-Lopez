package com.example.data.repository

import com.example.data.local.SavingsGoalDao
import com.example.data.local.TransactionDao
import com.example.data.model.SavingsGoal
import com.example.data.model.Transaction
import com.example.data.remote.FirebaseManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class FinanceRepository(
    private val transactionDao: TransactionDao,
    private val savingsGoalDao: SavingsGoalDao,
    private val firebaseManager: FirebaseManager
) {
    val allTransactions: Flow<List<Transaction>> = transactionDao.getAllTransactions()
    val allGoals: Flow<List<SavingsGoal>> = savingsGoalDao.getAllGoals()

    fun getFirebaseManager(): FirebaseManager = firebaseManager

    suspend fun insertTransaction(transaction: Transaction): Long {
        val localId = transactionDao.insertTransaction(transaction)
        val insertedTransaction = transaction.copy(id = localId.toInt())
        
        // Try background sync to Firestore
        if (firebaseManager.isUserSignedIn()) {
            firebaseManager.syncTransactionToFirestore(insertedTransaction)
        }
        return localId
    }

    suspend fun updateTransaction(transaction: Transaction) {
        transactionDao.updateTransaction(transaction)
        if (firebaseManager.isUserSignedIn()) {
            firebaseManager.syncTransactionToFirestore(transaction)
        }
    }

    suspend fun deleteTransaction(transaction: Transaction) {
        transactionDao.deleteTransaction(transaction)
        // Future firestore delete support could go here
    }

    suspend fun deleteTransactionById(id: Int) {
        transactionDao.deleteTransactionById(id)
    }

    suspend fun confirmTransaction(id: Int) {
        transactionDao.confirmTransaction(id)
        val transaction = transactionDao.getTransactionById(id)
        if (transaction != null && firebaseManager.isUserSignedIn()) {
            firebaseManager.syncTransactionToFirestore(transaction)
        }
    }

    suspend fun insertGoal(goal: SavingsGoal): Long {
        return savingsGoalDao.insertGoal(goal)
    }

    suspend fun updateGoal(goal: SavingsGoal) {
        savingsGoalDao.updateGoal(goal)
    }

    suspend fun deleteGoal(goal: SavingsGoal) {
        savingsGoalDao.deleteGoal(goal)
    }

    // High fidelity Firestore-Room Sync Procedure
    suspend fun syncWithFirestore() {
        if (!firebaseManager.isUserSignedIn()) return
        
        // 1. Fetch remote changes
        val remoteTransactions = firebaseManager.fetchTransactionsFromFirestore()
        
        // 2. Fetch local transactions
        val localTransactions = allTransactions.first()
        
        // 3. Upsert records that exist remotely but not locally
        for (remote in remoteTransactions) {
            val localMatch = localTransactions.find { 
                it.title == remote.title && 
                Math.abs(it.amount - remote.amount) < 0.001 && 
                it.date == remote.date 
            }
            if (localMatch == null) {
                transactionDao.insertTransaction(remote.copy(id = 0))
            }
        }

        // 4. Send local records that don't exist remotely
        for (local in localTransactions) {
            val remoteMatch = remoteTransactions.find {
                it.title == local.title &&
                Math.abs(it.amount - local.amount) < 0.001 &&
                it.date == local.date
            }
            if (remoteMatch == null) {
                firebaseManager.syncTransactionToFirestore(local)
            }
        }
    }
}
