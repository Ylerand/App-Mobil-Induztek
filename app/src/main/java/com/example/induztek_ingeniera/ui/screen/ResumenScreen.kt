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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.induztek_ingeniera.model.ComparacionPruebas
import com.example.induztek_ingeniera.model.Prueba
import com.example.induztek_ingeniera.model.autorTexto
import com.example.induztek_ingeniera.model.fechaTexto
import com.example.induztek_ingeniera.model.puedeModificar
import com.example.induztek_ingeniera.model.valorTexto
import com.example.induztek_ingeniera.ui.components.DialogoConfirmacion
import com.example.induztek_ingeniera.ui.components.Espacio
import com.example.induztek_ingeniera.ui.components.EstadoCargando
import com.example.induztek_ingeniera.ui.components.EstadoMensaje
import com.example.induztek_ingeniera.ui.components.FilaDato
import com.example.induztek_ingeniera.ui.components.TarjetaSeccion
import com.example.induztek_ingeniera.ui.theme.DegradadoInduztek
import com.example.induztek_ingeniera.viewmodel.PruebaViewModel

/** Resumen ordenado de una prueba guardada (recibe el id por la navegación), con Editar y Eliminar. */
@Composable
fun ResumenScreen(
    viewModel: PruebaViewModel,
    pruebaId: Long,
    onComparar: ((Long) -> Unit)?,                   // null = el rol no puede comparar (Técnico)
    onEditar: (Long) -> Unit,                        // Abre el formulario en modo edición
    onEliminada: () -> Unit,                         // Después de eliminar: vuelve a la pantalla anterior
    onIrHistorial: () -> Unit,
    onRegistrarOtra: () -> Unit
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var confirmarEliminar by remember { mutableStateOf(false) }
    var eliminada by remember { mutableStateOf(false) }               // Evita mostrar "no encontrada" al salir

    // ---------- ANIMACIONES (igual que Ejemplo 5) ----------
    var mostrar by remember(pruebaId) { mutableStateOf(false) }      // Dispara la entrada animada
    LaunchedEffect(pruebaId) { mostrar = true }
    val colorValor by animateColorAsState(                            // Blanco tenue -> blanco
        targetValue = if (mostrar) Color.White else Color.White.copy(alpha = 0.4f),
        animationSpec = tween(durationMillis = 800),
        label = "colorValor"
    )

    if (eliminada) return                                             // Pantalla en salida tras eliminar
    if (estado.cargando) { EstadoCargando(); return }
    estado.error?.let {
        EstadoMensaje("Ocurrió un problema", it, "Reintentar", viewModel::cargarPruebas, esError = true)
        return
    }

    // La prueba se busca en la lista que entrega Room (si se guardó, ya está aquí)
    val prueba = estado.pruebas.firstOrNull { it.id == pruebaId }
    if (prueba == null) {
        EstadoMensaje(
            titulo = "Prueba no encontrada",
            detalle = "La prueba solicitada no existe en el teléfono (pudo ser eliminada).",
            textoBoton = "Ir al historial",
            onBoton = onIrHistorial,
            icono = Icons.Filled.Search
        )
        return
    }
    val comparacion = ComparacionPruebas.buscar(estado.pruebas, prueba)
    val editable = estado.puedeModificar(prueba)

    if (confirmarEliminar) {
        DialogoConfirmacion(
            titulo = "¿Eliminar prueba?",
            texto = "Se eliminará el registro N° ${prueba.id} de ${prueba.codigoEquipo}. " +
                    "Podrás deshacerlo desde el aviso inferior.",
            textoConfirmar = "Eliminar",
            icono = Icons.Filled.Delete,
            peligroso = true,
            onConfirmar = {
                confirmarEliminar = false
                eliminada = true
                viewModel.eliminarPrueba(prueba)
                onEliminada()
            },
            onCancelar = { confirmarEliminar = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Espacio.pantalla),
        verticalArrangement = Arrangement.spacedBy(Espacio.entreTarjetas)
    ) {
        // Tarjeta principal de color: el ícono aparece con escala + fade y el valor se ilumina
        Column(
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .background(DegradadoInduztek)
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AnimatedVisibility(
                    visible = mostrar,
                    enter = scaleIn(animationSpec = tween(600)) + fadeIn(animationSpec = tween(600))
                ) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(prueba.tipoPrueba, style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(
                        "${prueba.tipoEquipo} ${prueba.codigoEquipo}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                prueba.valorTexto(),
                style = MaterialTheme.typography.headlineLarge,
                color = colorValor,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Registro N° ${prueba.id} · ${prueba.fechaTexto()}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f)
            )
        }

        // Editar / Eliminar (solo si el usuario puede modificar esta prueba)
        if (editable) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = { onEditar(prueba.id) }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Editar")
                }
                OutlinedButton(
                    onClick = { confirmarEliminar = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Eliminar")
                }
            }
        }

        // Datos y comparación entran desde abajo
        AnimatedVisibility(
            visible = mostrar,
            enter = slideInVertically(animationSpec = tween(700)) { it / 2 } + fadeIn(tween(700))
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Espacio.entreTarjetas)) {
                // Datos del equipo y la prueba
                TarjetaSeccion(titulo = "Datos del protocolo", icono = Icons.Filled.Info) {
                    FilaDato("N° de registro", prueba.id.toString())
                    FilaDato("Equipo", prueba.tipoEquipo)
                    FilaDato("Código", prueba.codigoEquipo)
                    FilaDato("Instalación", prueba.instalacion)
                    FilaDato("Ensayo", prueba.tipoPrueba)
                    FilaDato("Medición", prueba.valorTexto(), colorValor = MaterialTheme.colorScheme.primary)
                    FilaDato("Fecha y hora", prueba.fechaTexto())
                    FilaDato("Registrado por", prueba.autorTexto().ifBlank { "Sin dato (registro anterior)" })
                    HorizontalDivider(Modifier.padding(vertical = 4.dp))
                    Text("Observaciones", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(prueba.observaciones.ifBlank { "Sin observaciones" }, style = MaterialTheme.typography.bodyMedium)
                }

                // Comparación con la prueba anterior del mismo equipo (si existe)
                if (comparacion != null) {
                    TablaComparacion(comparacion)
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Es la primera prueba de este equipo con este ensayo y unidad: aún no hay valores anteriores para comparar.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(Espacio.interno)
                        )
                    }
                }
            }
        }

        // Acciones
        Button(
            onClick = { compartirResumen(context, prueba, comparacion) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(Icons.Filled.Share, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Compartir resumen")
        }
        if (comparacion != null && onComparar != null) {
            OutlinedButton(onClick = { onComparar(prueba.id) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Comparar con otra prueba anterior")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onIrHistorial, modifier = Modifier.weight(1f)) { Text("Ver historial") }
            TextButton(onClick = onRegistrarOtra, modifier = Modifier.weight(1f)) { Text("Registrar otra") }
        }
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
