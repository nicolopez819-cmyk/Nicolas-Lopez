package com.example.data.remote

import android.content.Context
import android.util.Log
import com.example.data.model.Transaction
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await

class FirebaseManager(private val context: Context) {

    private var auth: FirebaseAuth? = null
    private var firestore: FirebaseFirestore? = null
    
    val isAvailable: Boolean
        get() = auth != null && firestore != null

    private val _authState = MutableStateFlow<FirebaseUser?>(null)
    val authState: StateFlow<FirebaseUser?> = _authState

    // Mock states for simulation when real Firebase is not yet fully configured in credentials or google-services.json
    private val _mockUserEmail = MutableStateFlow<String?>(null)
    val mockUserEmail: StateFlow<String?> = _mockUserEmail

    init {
        try {
            // Check or initialize FirebaseApp
            val app = try {
                FirebaseApp.getInstance()
            } catch (e: Exception) {
                FirebaseApp.initializeApp(context)
            }
            if (app != null) {
                auth = FirebaseAuth.getInstance()
                firestore = FirebaseFirestore.getInstance()
                
                // Set initial auth state
                _authState.value = auth?.currentUser
                auth?.addAuthStateListener { firebaseAuth ->
                    _authState.value = firebaseAuth.currentUser
                }
                Log.d("FirebaseManager", "Firebase initialized successfully.")
            } else {
                Log.w("FirebaseManager", "FirebaseApp is null.")
            }
        } catch (e: Exception) {
            Log.e("FirebaseManager", "Firebase failed to initialize: ${e.message}. Fallback to simulated local mode is active.")
        }
    }

    fun isUserSignedIn(): Boolean {
        return if (isAvailable) {
            auth?.currentUser != null
        } else {
            _mockUserEmail.value != null
        }
    }

    fun getUserEmail(): String {
        return if (isAvailable) {
            auth?.currentUser?.email ?: "nicolopez819@gmail.com"
        } else {
            _mockUserEmail.value ?: "nicolopez819@gmail.com"
        }
    }

    fun getDisplayName(): String {
        return if (isAvailable) {
            auth?.currentUser?.displayName ?: "Nico López"
        } else {
            "Nico López"
        }
    }

    fun getAvatarUrl(): String {
        return if (isAvailable) {
            auth?.currentUser?.photoUrl?.toString() ?: "https://lh3.googleusercontent.com/aida-public/AB6AXuDj0Musfb0WyK3KItoYIvVy7dy_uKnMOwLokaL9ksnIB4CxkSdp8wSZ2QToCJGQS7ssrQbSzD_B-NAKSDkCc2VzJrEq9iifnsTHnLk4Eej2S85saEkxKUX-vRP3hx3RgjY1B-6CQr-_44FV2hBXd3iZURXG2e_fVoqc7CPjI-pPMw5ul4wff3B2I6Gj53MR6Qg84l-fRKVl51ySGYygSlT2lpSPOGaggK58XAGM2iHHcuJ3dFAMHZO62wZzmvmYMHSeEFA48zroa1A"
        } else {
            "https://lh3.googleusercontent.com/aida-public/AB6AXuDj0Musfb0WyK3KItoYIvVy7dy_uKnMOwLokaL9ksnIB4CxkSdp8wSZ2QToCJGQS7ssrQbSzD_B-NAKSDkCc2VzJrEq9iifnsTHnLk4Eej2S85saEkxKUX-vRP3hx3RgjY1B-6CQr-_44FV2hBXd3iZURXG2e_fVoqc7CPjI-pPMw5ul4wff3B2I6Gj53MR6Qg84l-fRKVl51ySGYygSlT2lpSPOGaggK58XAGM2iHHcuJ3dFAMHZO62wZzmvmYMHSeEFA48zroa1A"
        }
    }

    suspend fun signInWithGoogleSimulated(email: String = "nicolopez819@gmail.com") {
        // Sign-in simulation
        _mockUserEmail.value = email
        Log.d("FirebaseManager", "Simulated sign-in for email: $email")
    }

    fun signOut() {
        if (isAvailable) {
            auth?.signOut()
        } else {
            _mockUserEmail.value = null
        }
        Log.d("FirebaseManager", "User signed out.")
    }

    suspend fun syncTransactionToFirestore(transaction: Transaction) {
        if (!isAvailable || !isUserSignedIn()) return
        try {
            val db = firestore ?: return
            val userEmail = getUserEmail()
            val docRef = if (transaction.firebaseId.isNotEmpty()) {
                db.collection("users").document(userEmail).collection("transactions").document(transaction.firebaseId)
            } else {
                db.collection("users").document(userEmail).collection("transactions").document()
            }

            val data = hashMapOf(
                "title" to transaction.title,
                "amount" to transaction.amount,
                "category" to transaction.category,
                "date" to transaction.date,
                "notes" to transaction.notes,
                "type" to transaction.type,
                "isReal" to transaction.isReal,
                "accountType" to transaction.accountType,
                "timestamp" to transaction.timestamp
            )

            docRef.set(data).await()
            Log.d("FirebaseManager", "Synced transaction ${transaction.title} to Firestore.")
        } catch (e: Exception) {
            Log.e("FirebaseManager", "Error syncing transaction: ${e.message}")
        }
    }

    suspend fun fetchTransactionsFromFirestore(): List<Transaction> {
        if (!isAvailable || !isUserSignedIn()) return emptyList()
        return try {
            val db = firestore ?: return emptyList()
            val userEmail = getUserEmail()
            val querySnapshot = db.collection("users").document(userEmail)
                .collection("transactions")
                .orderBy("timestamp")
                .get()
                .await()

            querySnapshot.map { doc ->
                Transaction(
                    title = doc.getString("title") ?: "",
                    amount = doc.getDouble("amount") ?: 0.0,
                    category = doc.getString("category") ?: "",
                    date = doc.getString("date") ?: "",
                    notes = doc.getString("notes") ?: "",
                    type = doc.getString("type") ?: "expense",
                    isReal = doc.getBoolean("isReal") ?: true,
                    accountType = doc.getString("accountType") ?: "EFECTIVO",
                    timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis(),
                    firebaseId = doc.id
                )
            }
        } catch (e: Exception) {
            Log.e("FirebaseManager", "Error fetching from Firestore: ${e.message}")
            emptyList()
        }
    }
}
