package com.example.induztek_ingeniera.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.induztek_ingeniera.ui.theme.DegradadoInduztek

// =====================================================================
// Componentes visuales comunes: todas las pantallas los reutilizan para
// que la app se vea pareja (mismos márgenes, colores, íconos y estados).
// =====================================================================

/** Márgenes estándar de la app (un solo lugar para cambiarlos). */
object Espacio {
    val pantalla = 16.dp          // Borde de cada pantalla
    val entreTarjetas = 12.dp     // Separación entre tarjetas
    val interno = 16.dp           // Relleno dentro de una tarjeta
}

/** Banner de color con ícono, título y subtítulo: encabeza las pantallas principales. */
@Composable
fun EncabezadoPantalla(
    titulo: String,
    subtitulo: String,
    icono: ImageVector,
    modifier: Modifier = Modifier,
    contenidoExtra: @Composable ColumnScope.() -> Unit = {}     // Ej: cifras o chips dentro del banner
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(DegradadoInduztek)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoEnCirculo(icono, fondo = Color.White.copy(alpha = 0.18f), tinte = Color.White, tamano = 48.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.88f))
            }
        }
        contenidoExtra()
    }
}

/** Título de una sección dentro de la pantalla, con ícono opcional y una acción a la derecha. */
@Composable
fun TituloSeccion(
    texto: String,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    accion: @Composable () -> Unit = {}
) {
    Row(modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        if (icono != null) {
            Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            texto,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        accion()
    }
}

/** Tarjeta con encabezado (ícono + título) y contenido libre: agrupa datos relacionados. */
@Composable
fun TarjetaSeccion(
    titulo: String,
    icono: ImageVector,
    modifier: Modifier = Modifier,
    colorIcono: Color = MaterialTheme.colorScheme.primary,
    contenido: @Composable ColumnScope.() -> Unit
) {
    ElevatedCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(Espacio.interno), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoEnCirculo(icono, fondo = colorIcono.copy(alpha = 0.12f), tinte = colorIcono, tamano = 36.dp)
                Spacer(Modifier.width(12.dp))
                Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            contenido()
        }
    }
}

/** Ícono dentro de un círculo de color suave (accesos, encabezados, estados). */
@Composable
fun IconoEnCirculo(icono: ImageVector, fondo: Color, tinte: Color, tamano: Dp = 44.dp) {
    Box(
        Modifier
            .size(tamano)
            .clip(CircleShape)
            .background(fondo),
        contentAlignment = Alignment.Center
    ) {
        Icon(icono, contentDescription = null, tint = tinte, modifier = Modifier.size(tamano * 0.55f))
    }
}

/**
 * Insignia del equipo con las letras de su código (TR, RP, CM...).
 * El color depende del tipo para reconocerlo de un vistazo en las listas.
 */
@Composable
fun InsigniaEquipo(codigoEquipo: String, tamano: Dp = 48.dp) {
    val prefijo = codigoEquipo.substringBefore('-').take(3).uppercase().ifBlank { "EQ" }
    val esquema = MaterialTheme.colorScheme
    val (fondo, texto) = when (prefijo.sumOf { it.code } % 3) {           // Mismo prefijo = mismo color
        0 -> esquema.primaryContainer to esquema.onPrimaryContainer
        1 -> esquema.secondaryContainer to esquema.onSecondaryContainer
        else -> esquema.tertiaryContainer to esquema.onTertiaryContainer
    }
    Box(
        Modifier
            .size(tamano)
            .clip(RoundedCornerShape(14.dp))
            .background(fondo),
        contentAlignment = Alignment.Center
    ) {
        Text(prefijo, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = texto)
    }
}

/** Etiqueta redondeada (pastilla) para destacar un valor o estado. */
@Composable
fun Etiqueta(
    texto: String,
    fondo: Color = MaterialTheme.colorScheme.primaryContainer,
    colorTexto: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    Surface(color = fondo, contentColor = colorTexto, shape = RoundedCornerShape(50)) {
        Text(
            texto,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

/** Fila "Etiqueta ...... Valor" usada en resúmenes y detalles. */
@Composable
fun FilaDato(etiqueta: String, valor: String, colorValor: Color = Color.Unspecified) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(
            etiqueta,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            valor,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = colorValor,
            modifier = Modifier.weight(0.58f)
        )
    }
}

// ----------------- ESTADOS DE PANTALLA (carga, vacío, error) -----------------

/** Estado de carga: indicador circular y un texto opcional. */
@Composable
fun EstadoCargando(texto: String? = null) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            if (texto != null) {
                Spacer(Modifier.height(12.dp))
                Text(texto, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/**
 * Estado vacío o de error: ícono grande, título, detalle y un botón que lleva a la acción útil.
 * Con [esError] usa el color de error y el ícono de advertencia.
 */
@Composable
fun EstadoMensaje(
    titulo: String,
    detalle: String,
    textoBoton: String? = null,
    onBoton: () -> Unit = {},
    icono: ImageVector = Icons.Filled.Info,
    esError: Boolean = false
) {
    val color = if (esError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    Box(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconoEnCirculo(
                icono = if (esError) Icons.Filled.Warning else icono,
                fondo = color.copy(alpha = 0.12f),
                tinte = color,
                tamano = 80.dp
            )
            Spacer(Modifier.height(16.dp))
            Text(titulo, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(
                detalle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (textoBoton != null) {
                Spacer(Modifier.height(20.dp))
                Button(onClick = onBoton) { Text(textoBoton) }
            }
        }
    }
}

/**
 * Diálogo de confirmación reutilizable (eliminar, cerrar sesión...).
 * Con [peligroso] el botón de confirmar se pinta con el color de error.
 */
@Composable
fun DialogoConfirmacion(
    titulo: String,
    texto: String,
    textoConfirmar: String,
    icono: ImageVector,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit,
    peligroso: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        icon = {
            Icon(
                icono,
                contentDescription = null,
                tint = if (peligroso) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        },
        title = { Text(titulo, textAlign = TextAlign.Center) },
        text = { Text(texto) },
        confirmButton = {
            Button(
                onClick = onConfirmar,
                colors = if (peligroso) ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ) else ButtonDefaults.buttonColors()
            ) { Text(textoConfirmar) }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}
