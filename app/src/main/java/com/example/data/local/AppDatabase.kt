package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.SavingsGoal
import com.example.data.model.Transaction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Transaction::class, SavingsGoal::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun savingsGoalDao(): SavingsGoalDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "balance_global_database"
                )
                .addCallback(DatabaseCallback(context))
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val context: Context
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Seed initial high-fidelity data on creation
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        seedDatabase(database)
                    }
                }
            }
        }

        private suspend fun seedDatabase(database: AppDatabase) {
            val transactionDao = database.transactionDao()
            val savingsGoalDao = database.savingsGoalDao()

            // 1. Seed Savings Goal
            savingsGoalDao.insertGoal(
                SavingsGoal(
                    title = "Vacaciones 2024",
                    targetAmount = 5000.0,
                    currentAmount = 3750.0
                )
            )

            // 2. Seed Planned (Proyectados) Expenses (isReal = false)
            transactionDao.insertTransaction(
                Transaction(
                    title = "Alquiler próximo mes",
                    amount = 1200.0,
                    category = "Hogar",
                    date = "2023-10-01",
                    notes = "Pago del alquiler del departamento",
                    type = "expense",
                    isReal = false,
                    accountType = "EFECTIVO"
                )
            )
            transactionDao.insertTransaction(
                Transaction(
                    title = "Viaje planeado (Vuelos)",
                    amount = 450.0,
                    category = "Viajes",
                    date = "2023-10-15",
                    notes = "Vuelos de vacaciones de invierno",
                    type = "expense",
                    isReal = false,
                    accountType = "EFECTIVO"
                )
            )

            // 3. Seed Confirmed (Reales) Transactions
            transactionDao.insertTransaction(
                Transaction(
                    title = "Supermercado Semanal",
                    amount = 82.45,
                    category = "Comida",
                    date = "2023-10-21",
                    notes = "Compras de provisiones semanales",
                    type = "expense",
                    isReal = true,
                    accountType = "DÉBITO"
                )
            )
            transactionDao.insertTransaction(
                Transaction(
                    title = "Suministro Eléctrico",
                    amount = 124.10,
                    category = "Hogar",
                    date = "2023-10-20",
                    notes = "Boleta mensual de luz",
                    type = "expense",
                    isReal = true,
                    accountType = "DÉBITO"
                )
            )

            // 4. Seed Detailed Transactions for the Horizontal Calendar (2023-10-25)
            transactionDao.insertTransaction(
                Transaction(
                    title = "Supermercado Central",
                    amount = 85.20,
                    category = "Comida",
                    date = "2023-10-25",
                    notes = "Despensa y verduras",
                    type = "expense",
                    isReal = true,
                    accountType = "DÉBITO"
                )
            )
            transactionDao.insertTransaction(
                Transaction(
                    title = "Gasolinera Shell",
                    amount = 42.0,
                    category = "Auto",
                    date = "2023-10-25",
                    notes = "Carga de combustible",
                    type = "expense",
                    isReal = true,
                    accountType = "CRÉDITO"
                )
            )
            transactionDao.insertTransaction(
                Transaction(
                    title = "Transferencia Recibida",
                    amount = 1200.0,
                    category = "Ingresos",
                    date = "2023-10-25",
                    notes = "Pago de honorarios freelance",
                    type = "income",
                    isReal = true,
                    accountType = "AHORRO"
                )
            )
            transactionDao.insertTransaction(
                Transaction(
                    title = "La Trattoria",
                    amount = 124.30,
                    category = "Comida",
                    date = "2023-10-25",
                    notes = "Cena de cumpleaños",
                    type = "expense",
                    isReal = true,
                    accountType = "EFECTIVO"
                )
            )

            // 5. Seed Recent Transactions (August 2024 for the main dashboard statistics)
            transactionDao.insertTransaction(
                Transaction(
                    title = "Supermercado El Sol",
                    amount = 120.50,
                    category = "Comida",
                    date = "2024-08-21",
                    notes = "Compras semanales",
                    type = "expense",
                    isReal = true,
                    accountType = "DÉBITO"
                )
            )
            transactionDao.insertTransaction(
                Transaction(
                    title = "Nómina Mensual",
                    amount = 2400.0,
                    category = "Salario",
                    date = "2024-08-20",
                    notes = "Salario neto mensual",
                    type = "income",
                    isReal = true,
                    accountType = "AHORRO"
                )
            )
            transactionDao.insertTransaction(
                Transaction(
                    title = "Gasolinera Shell",
                    amount = 55.0,
                    category = "Auto",
                    date = "2024-08-15",
                    notes = "Gasolina tanque lleno",
                    type = "expense",
                    isReal = true,
                    accountType = "DÉBITO"
                )
            )
        }
    }
}
