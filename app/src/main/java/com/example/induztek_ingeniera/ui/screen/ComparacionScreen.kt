package com.example.induztek_ingeniera.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.induztek_ingeniera.ui.components.EstadoCargando
import com.example.induztek_ingeniera.ui.components.EstadoMensaje
import com.example.induztek_ingeniera.model.ComparacionPruebas
import com.example.induztek_ingeniera.model.Prueba
import com.example.induztek_ingeniera.model.fechaTexto
import com.example.induztek_ingeniera.model.formatearValor
import com.example.induztek_ingeniera.model.valorTexto
import com.example.induztek_ingeniera.viewmodel.PruebaViewModel

/**
 * Comparación: elige una prueba guardada y otra anterior del mismo equipo, ensayo y unidad,
 * y muestra los dos valores y su diferencia (la app no declara si el equipo cumple una norma).
 */
@Composable
fun ComparacionScreen(
    viewModel: PruebaViewModel,
    pruebaIdInicial: Long?,                       // Llega desde el Resumen (o null desde el menú)
    onVerPrueba: (Long) -> Unit,
    onIrRegistro: () -> Unit
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    // Ids elegidos (sobreviven a la rotación)
    var actualId by rememberSaveable { mutableStateOf(pruebaIdInicial) }
    var anteriorId by rememberSaveable { mutableStateOf<Long?>(null) }

    when {
        estado.cargando -> { EstadoCargando(); return }
        estado.error != null -> {
            EstadoMensaje("Ocurrió un problema", estado.error!!, "Reintentar", viewModel::cargarPruebas, esError = true)
            return
        }
        estado.pruebas.size < 2 -> {
            EstadoMensaje(
                titulo = "Se necesitan al menos 2 pruebas",
                detalle = "Para comparar, registra dos pruebas del mismo equipo y ensayo en fechas distintas.",
                textoBoton = "Registrar prueba",
                onBoton = onIrRegistro
            )
            return
        }
    }

    // Solo sirven como "actual" las pruebas que tienen al menos una anterior comparable
    val candidatas = estado.pruebas.filter { viewModel.opcionesAnteriores(it).isNotEmpty() }
    val actual: Prueba? = actualId?.let { viewModel.buscarPrueba(it) }
    val opciones = actual?.let { viewModel.opcionesAnteriores(it) }.orEmpty()
    // Si no hay anterior elegida, se usa la más reciente
    val anterior: Prueba? = anteriorId?.let { id -> opciones.firstOrNull { it.id == id } } ?: opciones.firstOrNull()
    val comparacion = if (actual != null && anterior != null) viewModel.comparar(actual.id, anterior.id) else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (candidatas.isEmpty()) {
            Text(
                "Todavía no hay pruebas repetidas del mismo equipo, ensayo y unidad. " +
                        "Registra otra medición de un equipo ya probado para poder compararla.",
                style = MaterialTheme.typography.bodyMedium
            )
            OutlinedButton(onClick = onIrRegistro) { Text("Registrar prueba") }
            return@Column
        }

        SelectorPrueba(
            etiqueta = "Prueba a comparar",
            opciones = candidatas,
            seleccionada = actual,
            onElegir = { actualId = it.id; anteriorId = null }    // Cambia la actual: reinicia la anterior
        )
        if (actual != null && opciones.isEmpty()) {
            Text(
                "Esta prueba no tiene una prueba anterior del mismo equipo, ensayo y unidad.",
                color = MaterialTheme.colorScheme.error
            )
        }
        if (actual != null && opciones.isNotEmpty()) {
            SelectorPrueba(
                etiqueta = "Prueba anterior",
                opciones = opciones,
                seleccionada = anterior,
                onElegir = { anteriorId = it.id }
            )
        }

        if (comparacion != null) {
            TablaComparacion(comparacion)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onVerPrueba(comparacion.actual.id) }, modifier = Modifier.weight(1f)) {
                    Text("Ver actual")
                }
                OutlinedButton(onClick = { onVerPrueba(comparacion.anterior.id) }, modifier = Modifier.weight(1f)) {
                    Text("Ver anterior")
                }
            }
        } else if (actual == null) {
            Text("Elige una prueba para ver su comparación.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Lista desplegable para elegir una prueba guardada. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorPrueba(
    etiqueta: String,
    opciones: List<Prueba>,
    seleccionada: Prueba?,
    onElegir: (Prueba) -> Unit
) {
    var abierto by rememberSaveable { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = abierto, onExpandedChange = { abierto = it }) {
        OutlinedTextField(
            value = seleccionada?.let { "${it.codigoEquipo} · ${it.fechaTexto()}" } ?: "Seleccionar...",
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            supportingText = { seleccionada?.let { Text("${it.tipoPrueba} · ${it.valorTexto()}") } },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = abierto) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            opciones.forEach { prueba ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text("${prueba.codigoEquipo} · ${prueba.tipoPrueba}")
                            Text(
                                "${prueba.valorTexto()} · ${prueba.fechaTexto()}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    },
                    onClick = { onElegir(prueba); abierto = false }
                )
            }
        }
    }
}

/** Tabla con ambos valores y la diferencia absoluta y porcentual. */
@Composable
fun TablaComparacion(comparacion: ComparacionPruebas) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "${comparacion.actual.codigoEquipo} · ${comparacion.actual.tipoPrueba}",
                style = MaterialTheme.typography.titleMedium
            )
            FilaComparacion("Anterior (${comparacion.anterior.fechaTexto()})", comparacion.anterior.valorTexto())
            FilaComparacion("Actual (${comparacion.actual.fechaTexto()})", comparacion.actual.valorTexto())
            HorizontalDivider()
            FilaComparacion(
                etiqueta = "Diferencia",
                valor = textoDiferencia(comparacion),
                color = colorDiferencia(comparacion.diferencia)
            )
            AvisoVariacion(comparacion)                                   // Aparece animado si varía más de 20 %
            Text(
                "La diferencia es actual − anterior. La app no evalúa si el valor cumple una norma; " +
                        "esa decisión la toma el profesional a cargo.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Respuesta dinámica: si la variación supera el umbral, el aviso entra deslizándose
 * y el fondo cambia de color suavemente; si vuelve a estar bajo el umbral, se oculta.
 */
@Composable
private fun AvisoVariacion(comparacion: ComparacionPruebas) {
    val alerta = comparacion.superaUmbral
    val fondo by animateColorAsState(                                     // Transición de color
        targetValue = if (alerta) MaterialTheme.colorScheme.errorContainer
        else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = tween(durationMillis = 500),
        label = "fondoAviso"
    )
    AnimatedVisibility(
        visible = alerta,
        enter = expandVertically(tween(400)) + fadeIn(tween(400)),        // Entra desde arriba
        exit = shrinkVertically(tween(300)) + fadeOut(tween(300))         // Sale encogiéndose
    ) {
        Surface(color = fondo, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
                Text(
                    "Variación sobre ${formatearValor(ComparacionPruebas.UMBRAL_ALERTA_PCT)} %: revisar el equipo",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun FilaComparacion(etiqueta: String, valor: String, color: Color = Color.Unspecified) {
    Row(Modifier.fillMaxWidth()) {
        Text(etiqueta, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(valor, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = color)
    }
}

/** Ej: "+12,5 MΩ (+3,2 %)" o "Sin cambio". */
fun textoDiferencia(comparacion: ComparacionPruebas): String {
    val d = comparacion.diferencia
    if (d == 0.0) return "Sin cambio"
    val signo = if (d > 0) "+" else ""
    val pct = comparacion.diferenciaPorcentual?.let { " ($signo${formatearValor(it)} %)" } ?: ""
    return "$signo${formatearValor(d)} ${comparacion.actual.unidadMedicion}$pct"
}

/**
 * Resalta en color cobre cuando el valor cambió. No usa verde/rojo a propósito:
 * que un valor suba o baje no significa por sí solo que esté bien o mal.
 */
@Composable
fun colorDiferencia(diferencia: Double): Color =
    if (diferencia == 0.0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.secondary
