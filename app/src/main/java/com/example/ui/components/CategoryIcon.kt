package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun CategoryIcon(
    category: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconSize: Dp = 24.dp,
    customColor: Color? = null
) {
    val config = getCategoryConfig(category, customColor)
    Box(
        modifier = modifier
            .size(size)
            .background(config.bgColor, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = config.icon,
            contentDescription = category,
            tint = config.tintColor,
            modifier = Modifier.size(iconSize)
        )
    }
}

data class CategoryIconConfig(
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val bgColor: Color,
    val tintColor: Color
)

@Composable
fun getCategoryConfig(category: String, customColor: Color? = null): CategoryIconConfig {
    val emerald = MaterialTheme.colorScheme.primary
    val cobalt = MaterialTheme.colorScheme.secondary
    val rose = MaterialTheme.colorScheme.error

    return when (category.lowercase()) {
        "comida", "alimentación", "cena" -> CategoryIconConfig(
            icon = Icons.Default.ShoppingCart, // Core icon guaranteed
            bgColor = customColor?.copy(alpha = 0.15f) ?: rose.copy(alpha = 0.15f),
            tintColor = customColor ?: rose
        )
        "salud" -> CategoryIconConfig(
            icon = Icons.Default.Favorite,
            bgColor = customColor?.copy(alpha = 0.15f) ?: rose.copy(alpha = 0.15f),
            tintColor = customColor ?: rose
        )
        "auto", "transporte" -> CategoryIconConfig(
            icon = Icons.Default.Star,
            bgColor = customColor?.copy(alpha = 0.15f) ?: cobalt.copy(alpha = 0.15f),
            tintColor = customColor ?: cobalt
        )
        "compras", "shopping" -> CategoryIconConfig(
            icon = Icons.Default.ShoppingCart,
            bgColor = customColor?.copy(alpha = 0.15f) ?: rose.copy(alpha = 0.15f),
            tintColor = customColor ?: rose
        )
        "ocio", "ocio/diversión", "viajes" -> CategoryIconConfig(
            icon = Icons.Default.Share,
            bgColor = customColor?.copy(alpha = 0.15f) ?: cobalt.copy(alpha = 0.15f),
            tintColor = customColor ?: cobalt
        )
        "hogar", "vivienda" -> CategoryIconConfig(
            icon = Icons.Default.Home,
            bgColor = customColor?.copy(alpha = 0.15f) ?: emerald.copy(alpha = 0.15f),
            tintColor = customColor ?: emerald
        )
        "ingresos", "salario", "inversión", "inversiones", "regalo", "extra", "bonos", "reembolso", "trabajo" -> CategoryIconConfig(
            icon = Icons.Default.PlayArrow,
            bgColor = customColor?.copy(alpha = 0.15f) ?: emerald.copy(alpha = 0.15f),
            tintColor = customColor ?: emerald
        )
        else -> CategoryIconConfig(
            icon = Icons.Default.MoreVert,
            bgColor = customColor?.copy(alpha = 0.15f) ?: MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
            tintColor = customColor ?: MaterialTheme.colorScheme.outline
        )
    }
}
