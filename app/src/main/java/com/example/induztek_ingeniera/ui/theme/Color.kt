package com.example.induztek_ingeniera.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ----------------- PALETA INDUZTEK -----------------
// Azul ingeniería (marca) + cobre (conductores eléctricos) + turquesa (aislación) + grises acero.

// Azul (primario)
val AzulInduztek = Color(0xFF1D4F91)          // Primario modo claro y barra superior
val AzulInduztekClaro = Color(0xFFA8C8FF)     // Primario en modo oscuro
val AzulProfundo = Color(0xFF0B2A55)          // Inicio de los degradados
val AzulNoche = Color(0xFF071B38)             // Barra superior en modo oscuro
val AzulContenedor = Color(0xFFD7E3FF)

// Cobre (secundario: acción principal y diferencias)
val Cobre = Color(0xFF9A5418)
val CobreClaro = Color(0xFFFFB77C)
val CobreContenedor = Color(0xFFFFDCC4)

// Turquesa (terciario: estados correctos y técnico)
val Turquesa = Color(0xFF00687A)
val TurquesaClara = Color(0xFF54D7F0)
val TurquesaContenedor = Color(0xFFA9EDFF)

// Grises acero (textos secundarios y bordes)
val GrisAcero = Color(0xFF5B6670)
val GrisAceroClaro = Color(0xFFBFC8D0)

// Fondos y superficies modo claro (levemente azulados, se ven más "limpios" que el blanco puro)
val FondoClaro = Color(0xFFF4F6FB)
val SuperficieClara = Color(0xFFFFFFFF)

// Fondos y superficies modo oscuro (azul grafito, no negro puro)
val FondoOscuro = Color(0xFF0E131B)
val SuperficieOscura = Color(0xFF151B24)

// Colores de estado (avisos de clima, servidor, eliminar)
val RojoAlerta = Color(0xFFBA1A1A)
val AmbarAviso = Color(0xFFB26A00)
val VerdeOk = Color(0xFF1B7F4C)

/** Degradado de marca: encabezados, tarjeta principal y pantallas de acceso. */
val DegradadoInduztek = Brush.linearGradient(listOf(AzulProfundo, AzulInduztek, Turquesa))

/** Degradado cobre para resaltar la acción principal. */
val DegradadoCobre = Brush.linearGradient(listOf(Cobre, Color(0xFFD9822B)))
