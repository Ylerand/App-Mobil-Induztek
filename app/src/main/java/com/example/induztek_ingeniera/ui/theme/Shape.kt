package com.example.induztek_ingeniera.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Formas de Material 3: esquinas redondeadas parejas en campos, tarjetas y diálogos. */
val FormasInduztek = Shapes(
    extraSmall = RoundedCornerShape(6.dp),     // Chips pequeños, menús
    small = RoundedCornerShape(10.dp),         // Campos de texto, botones con borde
    medium = RoundedCornerShape(16.dp),        // Tarjetas (ElevatedCard, Card)
    large = RoundedCornerShape(22.dp),         // Hojas inferiores, menú lateral
    extraLarge = RoundedCornerShape(28.dp)     // Diálogos
)
