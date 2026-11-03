package com.example.induztek_ingeniera.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Paleta Induztek: azul ingeniería + cobre (conductores eléctricos) + turquesa (aislación)
val AzulInduztek = Color(0xFF1D4F91)          // Primario
val AzulInduztekClaro = Color(0xFF9EC3FF)     // Primario en modo oscuro
val AzulProfundo = Color(0xFF0B2A55)          // Fondo de degradados
val AzulContenedor = Color(0xFFD6E3FF)
val Cobre = Color(0xFFA35A1F)                 // Secundario
val CobreClaro = Color(0xFFFFB77C)            // Secundario en modo oscuro
val CobreContenedor = Color(0xFFFFDCC4)
val Turquesa = Color(0xFF00687A)              // Terciario
val TurquesaClara = Color(0xFF54D7F0)
val TurquesaContenedor = Color(0xFFA9EDFF)
val GrisAcero = Color(0xFF5B6670)
val GrisAceroClaro = Color(0xFFBFC8D0)
val FondoClaro = Color(0xFFF2F5FB)            // Fondo levemente azulado

/** Degradado de marca: encabezados, tarjeta principal y pantallas de acceso. */
val DegradadoInduztek = Brush.linearGradient(listOf(AzulProfundo, AzulInduztek, Turquesa))

/** Degradado cobre para resaltar la acción principal. */
val DegradadoCobre = Brush.linearGradient(listOf(Cobre, Color(0xFFD9822B)))
