package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.*
import com.example.ui.viewmodel.FinanceViewModel

@Composable
fun ProfileScreen(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    val firebaseManager = viewModel.firebaseManager
    
    // Auth statuses
    val mockEmail by firebaseManager.mockUserEmail.collectAsState()
    val authUser by firebaseManager.authState.collectAsState()
    
    val isUserSignedIn = firebaseManager.isUserSignedIn()
    val userEmail = firebaseManager.getUserEmail()
    val displayName = firebaseManager.getDisplayName()
    val avatarUrl = firebaseManager.getAvatarUrl()

    val syncingState by viewModel.syncingState.collectAsState()

    var showSimulatedLoginDialog by remember { mutableStateOf(false) }
    var inputEmail by remember { mutableStateOf("nicolopez819@gmail.com") }

    Scaffold(
        containerColor = Background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Profile Card Header representation
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerHigh),
                    border = BorderStroke(1.dp, Primary.copy(alpha = 0.15f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Avatar portrait from stylesheet mockup 1:1!
                        AsyncImage(
                            model = avatarUrl,
                            contentDescription = "Portrait",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(96.dp)
                                .clip(CircleShape)
                                .border(2.dp, Primary, CircleShape)
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnSurface
                            )
                        )
                        Text(
                            text = userEmail,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = OnSurfaceVariant,
                                fontSize = 14.sp
                            )
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Primary.copy(alpha = 0.15f))
                                .padding(horizontal = 14.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "PLAN PRO ACTIVO",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Primary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }
                }
            }

            // Firebase authentication and Firestore sync card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainer)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Share, // cloud / sync
                                contentDescription = "Firebase Sync",
                                tint = Primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Sincronización Cloud",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurface,
                                    fontSize = 16.sp
                                )
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        if (isUserSignedIn) {
                            Text(
                                text = "Identificado de forma segura. Tus egresos, ingresos e historial se están sincronizando continuamente en tu cuenta cloud de Google Firebase (Cloud Firestore & Auth).",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = OnSurfaceVariant,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            )
                            
                            Spacer(modifier = Modifier.height(14.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.syncDataManual() },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnPrimary),
                                    enabled = !syncingState
                                ) {
                                    if (syncingState) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = OnPrimary, strokeWidth = 2.dp)
                                    } else {
                                        Text("Sincronizar Firestore", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                
                                OutlinedButton(
                                    onClick = { viewModel.signOutUser() },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TertiaryContainer),
                                    border = BorderStroke(1.dp, TertiaryContainer.copy(alpha = 0.5f))
                                ) {
                                    Text("Cerrar Sesión", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Text(
                                text = "Inicia sesión con tu cuenta de Google para respaldar tus datos financieros en la nube de forma segura y acceder desde cualquier dispositivo.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = OnSurfaceVariant,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            )
                            
                            Spacer(modifier = Modifier.height(14.dp))
                            
                            Button(
                                onClick = { showSimulatedLoginDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnPrimary)
                            ) {
                                Icon(Icons.Default.Person, contentDescription = "")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Iniciar Sesión con Google (Firebase)", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Application general preferences lists
            item {
                Text(
                    text = "Preferencias",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnSurfaceVariant
                    ),
                    modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                )
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(SurfaceContainer)
                ) {
                    PreferenceItem(
                        icon = Icons.Default.Info,
                        title = "Moneda Principal",
                        value = "USD ($)"
                    )
                    Divider(color = OutlineVariant.copy(alpha = 0.2f))
                    PreferenceItem(
                        icon = Icons.Default.Notifications,
                        title = "Notificaciones de Gasto",
                        value = "Filtro activo"
                    )
                    Divider(color = OutlineVariant.copy(alpha = 0.2f))
                    PreferenceItem(
                        icon = Icons.Default.Lock,
                        title = "Privacidad y Seguridad",
                        value = "Huella habilitada"
                    )
                    Divider(color = OutlineVariant.copy(alpha = 0.2f))
                    PreferenceItem(
                        icon = Icons.Default.Star,
                        title = "Acerca de Balance Global",
                        value = "v1.2.0"
                    )
                }
            }
        }
    }

    // Interactive simulated/mock email sign in dialog
    if (showSimulatedLoginDialog) {
        AlertDialog(
            onDismissRequest = { showSimulatedLoginDialog = false },
            title = {
                Text(
                    "Iniciar Sesión Google (Simulado)",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 18.sp, color = OnSurface)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Ingresa tu correo para simular el flujo Google Sign-in Firebase Auth e importar tus datos desde Cloud Firestore:",
                        style = MaterialTheme.typography.bodySmall.copy(color = OnSurfaceVariant)
                    )
                    OutlinedTextField(
                        value = inputEmail,
                        onValueChange = { inputEmail = it },
                        label = { Text("Correo Electrónico") },
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Primary)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (inputEmail.isNotEmpty()) {
                            viewModel.signInUserSimulated(inputEmail)
                            showSimulatedLoginDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnPrimary)
                ) {
                    Text("Autenticar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSimulatedLoginDialog = false }) {
                    Text("Cancelar", color = OnSurfaceVariant)
                }
            },
            containerColor = SurfaceContainerHigh
        )
    }
}

@Composable
fun PreferenceItem(
    icon: ImageVector,
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = OnSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )
            )
        }
        
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                color = Primary,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
