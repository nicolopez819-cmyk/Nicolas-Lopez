package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val amount: Double,
    val category: String,
    val date: String, // e.g. "2023-10-27"
    val notes: String = "",
    val type: String, // "expense" or "income"
    val isReal: Boolean = true, // true = Gastos Reales (Confirmados), false = Gastos Proyectados (Planned)
    val accountType: String = "EFECTIVO", // "DÉBITO", "CRÉDITO", "EFECTIVO", "AHORRO"
    val timestamp: Long = System.currentTimeMillis(),
    val firebaseId: String = "" // To match Firestore document id
)
