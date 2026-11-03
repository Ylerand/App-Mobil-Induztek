package com.example.induztek_ingeniera.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = AzulInduztek,
    onPrimary = Color.White,
    primaryContainer = AzulContenedor,
    onPrimaryContainer = Color(0xFF001B3E),
    secondary = Cobre,
    onSecondary = Color.White,
    secondaryContainer = CobreContenedor,
    onSecondaryContainer = Color(0xFF321200),
    tertiary = Turquesa,
    onTertiary = Color.White,
    tertiaryContainer = TurquesaContenedor,
    onTertiaryContainer = Color(0xFF001F26),
    background = FondoClaro,
    onBackground = Color(0xFF191C20),
    surface = Color.White,
    onSurface = Color(0xFF191C20),
    surfaceVariant = Color(0xFFE0E6F0),
    onSurfaceVariant = Color(0xFF43474E)
)

private val DarkColorScheme = darkColorScheme(
    primary = AzulInduztekClaro,
    onPrimary = Color(0xFF003063),
    primaryContainer = Color(0xFF0A4689),
    onPrimaryContainer = AzulContenedor,
    secondary = CobreClaro,
    onSecondary = Color(0xFF512400),
    secondaryContainer = Color(0xFF7D420A),
    onSecondaryContainer = CobreContenedor,
    tertiary = TurquesaClara,
    onTertiary = Color(0xFF003641),
    tertiaryContainer = Color(0xFF004E5C),
    onTertiaryContainer = TurquesaContenedor,
    background = Color(0xFF10141B),
    surface = Color(0xFF181C23),
    surfaceVariant = Color(0xFF2B313B),
    onSurfaceVariant = GrisAceroClaro
)

/** Tema Material 3 de la app (sin color dinámico, para mantener los colores de Induztek). */
@Composable
fun InduztekIngenieriaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
