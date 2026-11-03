package com.example.induztek_ingeniera.ui.screen

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.induztek_ingeniera.model.ComparacionPruebas
import com.example.induztek_ingeniera.model.Prueba
import com.example.induztek_ingeniera.model.autorTexto
import com.example.induztek_ingeniera.model.fechaTexto
import com.example.induztek_ingeniera.model.valorTexto
import com.example.induztek_ingeniera.viewmodel.PruebaViewModel

/** Resumen ordenado de una prueba guardada (recibe el id por la navegación). */
@Composable
fun ResumenScreen(
    viewModel: PruebaViewModel,
    pruebaId: Long,
    onComparar: ((Long) -> Unit)?,                   // null = el rol no puede comparar (Técnico)
    onIrHistorial: () -> Unit,
    onRegistrarOtra: () -> Unit
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // ---------- ANIMACIONES (igual que Ejemplo 5) ----------
    var mostrar by remember(pruebaId) { mutableStateOf(false) }      // Dispara la entrada animada
    LaunchedEffect(pruebaId) { mostrar = true }
    val colorValor by animateColorAsState(                            // Gris -> azul Induztek
        targetValue = if (mostrar) MaterialTheme.colorScheme.primary else Color(0xFFB0BEC5),
        animationSpec = tween(durationMillis = 800),
        label = "colorValor"
    )

    if (estado.cargando) { EstadoCargando(); return }
    estado.error?.let { EstadoMensaje("Ocurrió un problema", it, "Reintentar", viewModel::cargarPruebas); return }

    // La prueba se busca en la lista que entrega Room (si se guardó, ya está aquí)
    val prueba = estado.pruebas.firstOrNull { it.id == pruebaId }
    if (prueba == null) {
        EstadoMensaje(
            titulo = "Prueba no encontrada",
            detalle = "La prueba solicitada no existe en el teléfono.",
            textoBoton = "Ir al historial",
            onBoton = onIrHistorial
        )
        return
    }
    val comparacion = ComparacionPruebas.buscar(estado.pruebas, prueba)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Valor principal: el ícono aparece con escala + fade y el valor cambia de color
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnimatedVisibility(
                        visible = mostrar,
                        enter = scaleIn(animationSpec = tween(600)) + fadeIn(animationSpec = tween(600))
                    ) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(prueba.tipoPrueba, style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    prueba.valorTexto(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colorValor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Guardada en el teléfono · ${prueba.fechaTexto()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Datos y comparación entran desde abajo
        AnimatedVisibility(
            visible = mostrar,
            enter = slideInVertically(animationSpec = tween(700)) { it / 2 } + fadeIn(tween(700))
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Datos del equipo y la prueba
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Datos del protocolo", style = MaterialTheme.typography.titleMedium)
                        Dato("N° de registro", prueba.id.toString())
                        Dato("Equipo", prueba.tipoEquipo)
                        Dato("Código", prueba.codigoEquipo)
                        Dato("Instalación", prueba.instalacion)
                        Dato("Ensayo", prueba.tipoPrueba)
                        Dato("Medición", prueba.valorTexto())
                        Dato("Fecha y hora", prueba.fechaTexto())
                        Dato("Registrado por", prueba.autorTexto().ifBlank { "Sin dato (registro anterior)" })
                        Dato("Observaciones", prueba.observaciones.ifBlank { "Sin observaciones" })
                    }
                }

                // Comparación con la prueba anterior del mismo equipo (si existe)
                if (comparacion != null) {
                    TablaComparacion(comparacion)
                } else {
                    Text(
                        "Es la primera prueba de este equipo con este ensayo y unidad: aún no hay valores anteriores para comparar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Acciones
        Button(
            onClick = { compartirResumen(context, prueba, comparacion) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Share, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Compartir resumen")
        }
        if (comparacion != null && onComparar != null) {
            OutlinedButton(onClick = { onComparar(prueba.id) }, modifier = Modifier.fillMaxWidth()) {
                Text("Comparar con otra prueba anterior")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onIrHistorial, modifier = Modifier.weight(1f)) { Text("Historial") }
            OutlinedButton(onClick = onRegistrarOtra, modifier = Modifier.weight(1f)) { Text("Registrar otra") }
        }
    }
}

@Composable
private fun Dato(etiqueta: String, valor: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(etiqueta, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(0.4f))
        Text(valor, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(0.6f))
    }
}

/** Abre el menú de Android para enviar el resumen (correo, WhatsApp, etc.): recurso nativo del teléfono. */
private fun compartirResumen(context: Context, prueba: Prueba, comparacion: ComparacionPruebas?) {
    val texto = buildString {
        appendLine("Induztek Ingeniería SpA - Protocolo de prueba")
        appendLine("Registro N° ${prueba.id} · ${prueba.fechaTexto()}")
        appendLine("Equipo: ${prueba.tipoEquipo} ${prueba.codigoEquipo}")
        appendLine("Instalación: ${prueba.instalacion}")
        appendLine("Ensayo: ${prueba.tipoPrueba}")
        appendLine("Medición: ${prueba.valorTexto()}")
        if (prueba.registradoPor.isNotBlank()) appendLine("Registrado por: ${prueba.autorTexto()}")
        if (prueba.observaciones.isNotBlank()) appendLine("Observaciones: ${prueba.observaciones}")
        if (comparacion != null) {
            appendLine("Anterior (${comparacion.anterior.fechaTexto()}): ${comparacion.anterior.valorTexto()}")
            appendLine("Diferencia: ${textoDiferencia(comparacion)}")
        }
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Protocolo ${prueba.codigoEquipo} - ${prueba.tipoPrueba}")
        putExtra(Intent.EXTRA_TEXT, texto)
    }
    try {
        context.startActivity(Intent.createChooser(intent, "Compartir resumen"))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No hay apps para compartir", Toast.LENGTH_SHORT).show()
    }
}
