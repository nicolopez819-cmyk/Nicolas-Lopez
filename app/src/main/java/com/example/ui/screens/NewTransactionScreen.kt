package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CategoryIcon
import com.example.ui.theme.*
import com.example.ui.viewmodel.FinanceViewModel

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun NewTransactionScreen(
    viewModel: FinanceViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var type by remember { mutableStateOf("expense") } // "expense" or "income"
    var amountStr by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("2023-10-27") } // Mock date default consistent from mockup
    var notes by remember { mutableStateOf("") }
    var isReal by remember { mutableStateOf(true) } // Gasto Real vs Proyectado
    
    var isSubmitted by remember { mutableStateOf(false) }

    // Dynamic categories list
    val categories = if (type == "expense") {
        listOf(
            CategoryItem("Comida", "restaurant"),
            CategoryItem("Salud", "medical_services"),
            CategoryItem("Auto", "directions_car"),
            CategoryItem("Compras", "shopping_bag"),
            CategoryItem("Ocio", "theater_comedy"),
            CategoryItem("Hogar", "home"),
            CategoryItem("Viajes", "flight"),
            CategoryItem("Otros", "more_horiz")
        )
    } else {
        listOf(
            CategoryItem("Salario", "payments"),
            CategoryItem("Inversión", "trending_up"),
            CategoryItem("Regalo", "redeem"),
            CategoryItem("Extra", "add_card"),
            CategoryItem("Bonos", "account_balance"),
            CategoryItem("Reembolso", "currency_exchange"),
            CategoryItem("Venta", "sell"),
            CategoryItem("Otros", "more_horiz")
        )
    }

    // Set default category on type load
    LaunchedEffect(type) {
        selectedCategory = if (type == "expense") "Comida" else "Salario"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceDim)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp) // Save room for fixed footer
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cancelar",
                        tint = OnSurface
                    )
                }
                Text(
                    text = "Nueva Transacción",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Primary
                    )
                )
                Box(modifier = Modifier.size(48.dp)) // Spacer for balance alignment
            }

            // Scrollable fields container
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Toggle selector: GASTO vs INGRESO
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceContainer)
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (type == "expense") Primary else Color.Transparent)
                            .clickable { type = "expense" }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "GASTO",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (type == "expense") OnPrimary else OnSurfaceVariant
                            )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (type == "income") SecondaryContainer else Color.Transparent)
                            .clickable { type = "income" }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "INGRESO",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (type == "income") OnSecondaryContainer else OnSurfaceVariant
                            )
                        )
                    }
                }

                // Amount Centered input
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "MONTO",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = OnSurfaceVariant,
                            letterSpacing = 0.2.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "$",
                            style = MaterialTheme.typography.displayLarge.copy(
                                color = Primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 42.sp
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        
                        // Transparent frameless input
                        BasicTextFieldShim(
                            value = amountStr,
                            onValueChange = { amountStr = it },
                            placeholder = "0.00",
                            modifier = Modifier.width(180.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .width(96.dp)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(Primary.copy(alpha = 0.3f))
                    )
                }

                // Real vs Planned selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Gasto Real y Confirmado",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = OnSurface
                        )
                    )
                    Switch(
                        checked = isReal,
                        onCheckedChange = { isReal = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OnPrimary,
                            checkedTrackColor = Primary,
                            uncheckedThumbColor = OnSurfaceVariant,
                            uncheckedTrackColor = SurfaceContainer
                        )
                    )
                }

                // Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Concepto o Título (ej. Supermercado semanal)") },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Primary,
                        unfocusedBorderColor = OutlineVariant.copy(alpha = 0.4f),
                        focusedLabelColor = Primary,
                        unfocusedLabelColor = OnSurfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Category Grid list
                Column {
                    Text(
                        text = "CATEGORÍA",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = OnSurfaceVariant,
                            letterSpacing = 0.15.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                    )
                    
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    ) {
                        items(categories) { cat ->
                            val isSelected = selectedCategory == cat.title
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) (if (type == "expense") Primary else SecondaryContainer) else SurfaceContainerLow)
                                    .border(
                                        1.dp,
                                        if (isSelected) (if (type == "expense") Primary else SecondaryContainer) else OutlineVariant.copy(
                                            alpha = 0.2f
                                        ),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedCategory = cat.title }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CategoryIcon(
                                        category = cat.title,
                                        size = 28.dp,
                                        iconSize = 16.dp,
                                        customColor = if (isSelected) (if (type == "expense") OnPrimary else OnSecondaryContainer) else null
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = cat.title,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) (if (type == "expense") OnPrimary else OnSecondaryContainer) else OnSurface
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // Date and Notes Optional
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Fecha") },
                        leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = "") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = OutlineVariant.copy(alpha = 0.4f)
                        )
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notas (Opcional)") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = OutlineVariant.copy(alpha = 0.4f)
                        )
                    )
                }

                // Advising glass card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainer.copy(alpha = 0.6f)),
                    border = BorderStroke(1.dp, Outline.copy(alpha = 0.15f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "",
                                tint = Primary,
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(Primary.copy(alpha = 0.1f), CircleShape)
                                    .padding(6.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Control Inteligente",
                                    color = Primary,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Esta transacción se guardará localmente.",
                                    color = OnSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Fixed Footer button
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = SurfaceDim,
            tonalElevation = 8.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .navigationBarsPadding()
            ) {
                Button(
                    onClick = {
                        val amt = amountStr.toDoubleOrNull() ?: 0.0
                        if (amt > 0.0 && title.isNotEmpty()) {
                            viewModel.addTransaction(
                                title = title,
                                amount = amt,
                                category = selectedCategory,
                                date = date,
                                notes = notes,
                                type = type,
                                isReal = isReal,
                                accountType = if (type == "expense") "EFECTIVO" else "AHORRO"
                            )
                            isSubmitted = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = OnPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = "Guardar")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Guardar Transacción",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }

        // Success Overlay popup
        AnimatedVisibility(
            visible = isSubmitted,
            enter = fadeIn() + scaleIn(spring()),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SurfaceDim.copy(alpha = 0.98f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Success",
                        tint = OnPrimary,
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(Primary)
                            .padding(20.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "¡Listo!",
                        style = MaterialTheme.typography.displayMedium.copy(
                            color = OnSurface,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tu transacción ha sido registrada con éxito.",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = OnSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    Text(
                        text = "Volver al Dashboard",
                        color = Primary,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .clickable {
                                isSubmitted = false
                                onBack()
                            }
                            .padding(12.dp)
                    )
                }
            }
        }
    }
}

data class CategoryItem(val title: String, val iconName: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasicTextFieldShim(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                color = OnSurfaceVariant.copy(alpha = 0.3f),
                textAlign = TextAlign.Start
            )
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        textStyle = TextStyle(
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = OnSurface,
            textAlign = TextAlign.Start
        ),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        modifier = modifier
    )
}
