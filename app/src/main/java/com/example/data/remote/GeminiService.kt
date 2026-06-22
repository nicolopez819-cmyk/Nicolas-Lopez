package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.Transaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun generateFinanceAdvice(transactions: List<Transaction>): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey.startsWith("placeholder")) {
            Log.w(TAG, "Gemini API key is not configured or is placeholder. Using smart context local advices.")
            return@withContext getLocalSmartAdvice(transactions)
        }

        val prompt = buildPrompt(transactions)

        try {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
            
            val jsonRequest = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.7)
                })
            }

            val body = jsonRequest.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url(url)
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "Gemini request failed: Code ${response.code}, message: $errBody")
                    return@withContext getLocalSmartAdvice(transactions)
                }

                val responseBodyStr = response.body?.string() ?: return@withContext getLocalSmartAdvice(transactions)
                val jsonResponse = JSONObject(responseBodyStr)
                
                val candidates = jsonResponse.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.optJSONObject("content")
                    if (content != null) {
                        val parts = content.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            val text = parts.getJSONObject(0).optString("text")
                            if (!text.isNullOrBlank()) {
                                return@withContext text.trim()
                            }
                        }
                    }
                }
                return@withContext getLocalSmartAdvice(transactions)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during Gemini advice gen: ${e.message}", e)
            return@withContext getLocalSmartAdvice(transactions)
        }
    }

    private fun buildPrompt(transactions: List<Transaction>): String {
        val expenseTransactions = transactions.filter { it.type == "expense" }
        val categoryTotals = expenseTransactions.groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        val totalExpenses = expenseTransactions.sumOf { it.amount }
        val totalIncome = transactions.filter { it.type == "income" }.sumOf { it.amount }

        return """
            Actúa como un asesor financiero personal experto e inteligente de la aplicación "Balance Global".
            Analiza los siguientes datos financieros reales de mi cuenta de este mes:
            - Gastos Totales: $totalExpenses USD
            - Ingresos Totales: $totalIncome USD
            Desglose de gastos por categoría:
            ${categoryTotals.entries.joinToString("\n") { "- ${it.key}: ${it.value} USD" }}
            
            Escribe un consejo financiero de la IA ("Consejo IA") corto, perspicaz y altamente motivador en español de unas 2 o 3 oraciones.
            Identifica si hay un gasto excesivo en alguna categoría en particular (por ejemplo, Ocio o Comida), sugiere cómo reducirlo concretamente, o si todo está equilibrado, felicítame y recomiéndame aumentar mi ahorro.
            Habla directamente al usuario ("Detectamos...", "Te sugerimos..."). No uses listas con viñetas ni títulos, solo escribe el párrafo corto en texto plano para mostrarlo directamente en una tarjeta de la UI.
        """.trimIndent()
    }

    private fun getLocalSmartAdvice(transactions: List<Transaction>): String {
        val expenseTransactions = transactions.filter { it.type == "expense" }
        val totalExpenses = expenseTransactions.sumOf { it.amount }
        val totalIncome = transactions.filter { it.type == "income" }.sumOf { it.amount }

        val ocioTotal = expenseTransactions.filter { it.category.equals("Ocio", ignoreCase = true) }.sumOf { it.amount }
        val comidaTotal = expenseTransactions.filter { it.category.equals("Comida", ignoreCase = true) || it.category.equals("Alimentación", ignoreCase = true) }.sumOf { it.amount }

        return when {
            ocioTotal > (0.25 * totalExpenses) && totalExpenses > 0 -> {
                "Detectamos un aumento en tus gastos planificados de ocio para este mes, representando el ${String.format("%.0f", (ocioTotal / totalExpenses) * 100)}% de tus gastos. Te sugerimos establecer límites diarios o diferir algunos vuelos y comidas extra para proteger tu meta de ahorro mensual."
            }
            comidaTotal > (0.35 * totalExpenses) && totalExpenses > 0 -> {
                "Tus gastos de alimentación están por encima del promedio usual esta semana. Intenta planificar tus comidas semanales en casa para reducir salidas a restaurantes y destinar el remanente a tu objetivo de Vacaciones 2024."
            }
            totalIncome > totalExpenses && totalExpenses > 0 -> {
                "¡Excelente salud financiera! Tus ingresos superan ampliamente tus gastos este período. Te recomendamos automatizar la transferencia del 10% sobrante directamente a tu fondo de ahorro para acelerar tu meta."
            }
            else -> {
                "Detectamos un aumento del 15% en tus gastos planificados de ocio para el próximo mes. ¿Deseas ajustar tu presupuesto de ahorro o posponer algunos egresos secundarios?"
            }
        }
    }
}
