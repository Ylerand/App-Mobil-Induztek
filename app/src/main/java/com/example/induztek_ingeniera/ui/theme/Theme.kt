package com.example.induztek_ingeniera.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Esquema de color claro: cada "rol" de Material 3 tiene su color Induztek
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
    error = RojoAlerta,
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = FondoClaro,
    onBackground = Color(0xFF191C20),
    surface = SuperficieClara,
    onSurface = Color(0xFF191C20),
    surfaceVariant = Color(0xFFE0E6F0),
    onSurfaceVariant = Color(0xFF44505C),
    outline = Color(0xFF74808C),
    outlineVariant = Color(0xFFC6CDD6),
    // Niveles de superficie (tarjetas, menús, diálogos)
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAFE),
    surfaceContainer = Color(0xFFEFF2F8),
    surfaceContainerHigh = Color(0xFFE9EDF4),
    surfaceContainerHighest = Color(0xFFE3E8F0)
)

// Esquema de color oscuro: mismos roles, tonos claros sobre fondo azul grafito
private val DarkColorScheme = darkColorScheme(
    primary = AzulInduztekClaro,
    onPrimary = Color(0xFF002F65),
    primaryContainer = Color(0xFF0E4486),
    onPrimaryContainer = AzulContenedor,
    secondary = CobreClaro,
    onSecondary = Color(0xFF4F2500),
    secondaryContainer = Color(0xFF713A06),
    onSecondaryContainer = CobreContenedor,
    tertiary = TurquesaClara,
    onTertiary = Color(0xFF003641),
    tertiaryContainer = Color(0xFF004E5C),
    onTertiaryContainer = TurquesaContenedor,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = FondoOscuro,
    onBackground = Color(0xFFE1E2E8),
    surface = SuperficieOscura,
    onSurface = Color(0xFFE1E2E8),
    surfaceVariant = Color(0xFF2B323D),
    onSurfaceVariant = GrisAceroClaro,
    outline = Color(0xFF8B95A0),
    outlineVariant = Color(0xFF3A424D),
    surfaceContainerLowest = Color(0xFF0A0F16),
    surfaceContainerLow = Color(0xFF141A22),
    surfaceContainer = Color(0xFF18202A),
    surfaceContainerHigh = Color(0xFF1F2733),
    surfaceContainerHighest = Color(0xFF29323E)
)

/**
 * Tema Material 3 de la app: colores, tipografía y formas de Induztek.
 * Sin color dinámico (Android 12+) para que la marca se vea igual en todos los teléfonos.
 */
@Composable
fun InduztekIngenieriaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        shapes = FormasInduztek,
        content = content
    )
}
