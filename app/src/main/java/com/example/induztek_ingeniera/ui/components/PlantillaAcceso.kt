package com.example.induztek_ingeniera.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.induztek_ingeniera.ui.theme.AzulInduztek
import com.example.induztek_ingeniera.ui.theme.AzulProfundo
import com.example.induztek_ingeniera.ui.theme.Cobre
import com.example.induztek_ingeniera.ui.theme.CobreClaro
import com.example.induztek_ingeniera.ui.theme.DegradadoCobre
import com.example.induztek_ingeniera.ui.theme.Turquesa
import com.example.induztek_ingeniera.ui.theme.TurquesaClara

/** Diseño común de Login, Crear cuenta y Recuperar contraseña: fondo degradado + tarjeta blanca. */
@Composable
fun PlantillaAcceso(
    titulo: String,
    subtitulo: String,
    onVolver: (() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    // ---------- ANIMACIONES (igual que Ejemplo 5) ----------
    var mostrar by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { mostrar = true }

    // Fondo con colores que cambian suavemente sin parar (azul -> turquesa -> cobre)
    val transicion = rememberInfiniteTransition(label = "fondoAcceso")
    val colorArriba by transicion.animateColor(
        initialValue = AzulProfundo, targetValue = AzulInduztek,
        animationSpec = infiniteRepeatable(tween(4000), RepeatMode.Reverse), label = "colorArriba"
    )
    val colorMedio by transicion.animateColor(
        initialValue = AzulInduztek, targetValue = Turquesa,
        animationSpec = infiniteRepeatable(tween(5000), RepeatMode.Reverse), label = "colorMedio"
    )
    val colorAbajo by transicion.animateColor(
        initialValue = Turquesa, targetValue = Cobre,
        animationSpec = infiniteRepeatable(tween(6000), RepeatMode.Reverse), label = "colorAbajo"
    )
    // Color del título y de la franja de la tarjeta: va rotando entre los colores de la marca
    val colorTitulo by transicion.animateColor(
        initialValue = MaterialTheme.colorScheme.primary, targetValue = MaterialTheme.colorScheme.tertiary,
        animationSpec = infiniteRepeatable(tween(3000), RepeatMode.Reverse), label = "colorTitulo"
    )
    val colorFranja by transicion.animateColor(
        initialValue = MaterialTheme.colorScheme.secondary, targetValue = MaterialTheme.colorScheme.tertiary,
        animationSpec = infiniteRepeatable(tween(2500), RepeatMode.Reverse), label = "colorFranja"
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(colorArriba, colorMedio, colorAbajo)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()                       // No queda debajo de la barra de estado
                .imePadding()                              // El teclado no tapa los campos
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth().height(48.dp)) {
                if (onVolver != null) {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
                    }
                }
            }
            // El logo aparece creciendo
            AnimatedVisibility(
                visible = mostrar,
                enter = scaleIn(animationSpec = tween(600)) + fadeIn(animationSpec = tween(600))
            ) {
                LogoInduztek()
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Induztek Ingeniería",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                "Protocolos de pruebas eléctricas",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
            Spacer(Modifier.height(24.dp))
            // La tarjeta del formulario sube desde abajo
            AnimatedVisibility(
                visible = mostrar,
                enter = slideInVertically(animationSpec = tween(700)) { it / 3 } + fadeIn(tween(700))
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    // Franja superior de color animado
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .background(Brush.horizontalGradient(listOf(colorTitulo, colorFranja, colorTitulo)))
                    )
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            titulo,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colorTitulo
                        )
                        Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(12.dp))
                        contenido()
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Las cuentas y las pruebas se guardan solo en este teléfono",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.75f),
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Logo animado: el anillo de colores gira, el círculo "late" (crece y vuelve)
 * y la herramienta se balancea, como si estuviera trabajando.
 */
@Composable
fun LogoInduztek(tamano: Int = 84) {
    val transicion = rememberInfiniteTransition(label = "logo")
    val giro by transicion.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing)), label = "giroAnillo"
    )
    val latido by transicion.animateFloat(
        initialValue = 1f, targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "latido"
    )
    val balanceo by transicion.animateFloat(
        initialValue = -14f, targetValue = 14f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse), label = "balanceo"
    )
    Box(
        Modifier
            .size(tamano.dp)
            .graphicsLayer { scaleX = latido; scaleY = latido },
        contentAlignment = Alignment.Center
    ) {
        // Anillo de colores que gira
        Box(
            Modifier
                .matchParentSize()
                .graphicsLayer { rotationZ = giro }
                .clip(CircleShape)
                .background(Brush.sweepGradient(listOf(Color.White, TurquesaClara, CobreClaro, Color.White)))
        )
        Box(
            Modifier
                .size((tamano * 0.82f).dp)
                .clip(CircleShape)
                .background(DegradadoCobre),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Build,
                contentDescription = "Logo de Induztek",
                tint = Color.White,
                modifier = Modifier
                    .size((tamano * 0.42f).dp)
                    .graphicsLayer { rotationZ = balanceo }
            )
        }
    }
}

/** Botón principal ancho, con indicador de carga mientras se procesa. */
@Composable
fun BotonAccion(texto: String, cargando: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        enabled = !cargando,                               // Evita doble envío
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        if (cargando) {
            CircularProgressIndicator(
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text("Procesando...")
        } else {
            Text(texto, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Aviso de color dentro de la tarjeta: error (rojo) o confirmación (turquesa). */
@Composable
fun Aviso(texto: String, esError: Boolean = true) {
    Surface(
        color = if (esError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = if (esError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onTertiaryContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(if (esError) Icons.Filled.Warning else Icons.Filled.CheckCircle, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text(texto, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Muestra en vivo qué reglas de la contraseña nueva ya se cumplen. */
@Composable
fun RequisitosPassword(password: String) {
    val reglas = listOf(
        "8 caracteres o más" to (password.length >= 8),
        "Letras" to password.any { it.isLetter() },
        "Números" to password.any { it.isDigit() },
        "Sin espacios" to (password.isNotEmpty() && !password.contains(' '))
    )
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        reglas.forEach { (texto, cumple) ->
            // Cada regla cambia suavemente de gris a turquesa al cumplirse
            val fondo by animateColorAsState(
                targetValue = if (cumple) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                animationSpec = tween(durationMillis = 400),
                label = "regla_$texto"
            )
            Surface(
                color = fondo,
                contentColor = if (cumple) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    (if (cumple) "✓ " else "") + texto,
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                )
            }
        }
    }
}
