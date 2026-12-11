package com.example.induztek_ingeniera.ui.screen

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.induztek_ingeniera.model.ComparacionPruebas
import com.example.induztek_ingeniera.model.Prueba
import com.example.induztek_ingeniera.model.PruebaValidador
import com.example.induztek_ingeniera.model.Usuario
import com.example.induztek_ingeniera.model.fechaTexto
import com.example.induztek_ingeniera.model.valorTexto
import com.example.induztek_ingeniera.ui.components.CampoFormulario
import com.example.induztek_ingeniera.ui.components.EncabezadoPantalla
import com.example.induztek_ingeniera.ui.components.Espacio
import com.example.induztek_ingeniera.ui.components.TarjetaSeccion
import com.example.induztek_ingeniera.viewmodel.PruebaViewModel

// Sugerencias tomadas del caso (equipos primarios y secundarios que prueba Induztek)
private val equiposSugeridos = listOf("Transformador", "Relé de protección", "Celda", "Cable", "Interruptor")

// Ensayo sugerido -> unidad habitual de esa medición
private val ensayosSugeridos = listOf(
    "Resistencia de aislamiento" to "MΩ",
    "Resistencia de devanados" to "mΩ",
    "Resistencia de contacto" to "µΩ",
    "Relación de transformación" to "%",
    "Tiempo de operación" to "ms"
)

/**
 * Formulario de una prueba eléctrica (se guarda en Room, sin internet).
 * El mismo formulario sirve para REGISTRAR una prueba nueva y para EDITAR una ya guardada
 * (modo edición = estado.editandoId distinto de null).
 */
@Composable
fun RegistroScreen(
    viewModel: PruebaViewModel,
    usuario: Usuario?,                                // Usuario con sesión: queda como "Registrado por"
    onGuardada: (Long) -> Unit,                       // Recibe el id de la prueba guardada
    onCancelar: () -> Unit = {}                       // Solo en modo edición: vuelve sin guardar
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    // Al guardar: navega con el id (una sola vez). Los mensajes los muestra el Snackbar de AppNavigation.
    LaunchedEffect(estado.registroIdGuardado) {
        estado.registroIdGuardado?.let { id ->
            viewModel.registroNavegado()
            onGuardada(id)
        }
    }

    // Última prueba del mismo equipo y ensayo: ayuda a detectar errores de digitación en terreno
    // (al editar se excluye la misma prueba que se está editando)
    val ultimaMismoEquipo: Prueba? = estado.pruebas.firstOrNull {
        it.id != estado.editandoId &&
                estado.codigoEquipo.isNotBlank() && estado.tipoPrueba.isNotBlank() &&
                it.codigoEquipo.equals(estado.codigoEquipo.trim(), ignoreCase = true) &&
                it.tipoPrueba.equals(estado.tipoPrueba.trim(), ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Espacio.pantalla),
        verticalArrangement = Arrangement.spacedBy(Espacio.entreTarjetas)
    ) {
        // Encabezado: cambia según sea prueba nueva o edición
        if (estado.esEdicion) {
            EncabezadoPantalla(
                titulo = "Editando prueba N° ${estado.editandoId}",
                subtitulo = "Corrige los datos y guarda. Se conservan la fecha y quién la registró.",
                icono = Icons.Filled.Edit
            )
        } else {
            EncabezadoPantalla(
                titulo = "Nueva prueba en terreno",
                subtitulo = "Completa los datos del ensayo. Funciona sin conexión.",
                icono = Icons.Filled.Add
            )
        }

        // ----------------- EQUIPO E INSTALACIÓN -----------------
        TarjetaSeccion(titulo = "Equipo e instalación", icono = Icons.Filled.Build) {
            CampoFormulario(
                valor = estado.tipoEquipo,
                onValorChange = viewModel::onTipoEquipoChange,
                etiqueta = "Tipo de equipo",
                error = estado.errores.tipoEquipo
            )
            Sugerencias(opciones = equiposSugeridos, seleccion = estado.tipoEquipo, onElegir = viewModel::onTipoEquipoChange)
            CampoFormulario(
                valor = estado.codigoEquipo,
                onValorChange = viewModel::onCodigoEquipoChange,
                etiqueta = "Código del equipo",
                error = estado.errores.codigoEquipo,
                ayuda = "Ej: TR-0142 (identifica el equipo en el historial)"
            )
            CampoFormulario(
                valor = estado.instalacion,
                onValorChange = viewModel::onInstalacionChange,
                etiqueta = "Instalación del cliente",
                error = estado.errores.instalacion,
                ayuda = "Ej: Subestación Norte",
                icono = Icons.Filled.Place
            )
        }

        // ----------------- ENSAYO Y MEDICIÓN -----------------
        TarjetaSeccion(titulo = "Ensayo y medición", icono = Icons.Filled.Settings, colorIcono = MaterialTheme.colorScheme.secondary) {
            CampoFormulario(
                valor = estado.tipoPrueba,
                onValorChange = viewModel::onTipoPruebaChange,
                etiqueta = "Tipo de ensayo",
                error = estado.errores.tipoPrueba
            )
            Sugerencias(
                opciones = ensayosSugeridos.map { it.first },
                seleccion = estado.tipoPrueba,
                onElegir = { ensayo ->
                    viewModel.onTipoPruebaChange(ensayo)
                    // Completa la unidad habitual si el técnico aún no la escribió
                    if (estado.unidadMedicion.isBlank()) {
                        ensayosSugeridos.firstOrNull { it.first == ensayo }?.let { viewModel.onUnidadMedicionChange(it.second) }
                    }
                }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoFormulario(
                    valor = estado.valorMedicion,
                    onValorChange = viewModel::onValorMedicionChange,
                    etiqueta = "Valor medido",
                    error = estado.errores.valorMedicion,
                    tipoTeclado = KeyboardType.Decimal,
                    modifier = Modifier.weight(1.4f)
                )
                CampoFormulario(
                    valor = estado.unidadMedicion,
                    onValorChange = viewModel::onUnidadMedicionChange,
                    etiqueta = "Unidad",
                    error = estado.errores.unidadMedicion,
                    modifier = Modifier.weight(1f)
                )
            }

            // Comparación inmediata con la medición anterior del mismo equipo
            ultimaMismoEquipo?.let { anterior ->
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Medición anterior de este equipo", style = MaterialTheme.typography.labelLarge)
                        Text("${anterior.valorTexto()} · ${anterior.fechaTexto()}", style = MaterialTheme.typography.bodyMedium)
                        val actual = PruebaValidador.convertirMedicion(estado.valorMedicion)
                        if (actual != null && anterior.unidadMedicion.equals(estado.unidadMedicion.trim(), ignoreCase = true)) {
                            val comp = ComparacionPruebas(
                                actual = anterior.copy(id = -1, valorMedicion = actual, fechaHora = System.currentTimeMillis()),
                                anterior = anterior
                            )
                            Text(
                                "Diferencia: ${textoDiferencia(comp)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // ----------------- OBSERVACIONES -----------------
        TarjetaSeccion(titulo = "Observaciones", icono = Icons.Filled.Create, colorIcono = MaterialTheme.colorScheme.tertiary) {
            CampoFormulario(
                valor = estado.observaciones,
                onValorChange = viewModel::onObservacionesChange,
                etiqueta = "Observaciones (opcional)",
                error = estado.errores.observaciones,
                ayuda = "${estado.observaciones.length}/${PruebaValidador.MAX_OBSERVACIONES}",
                unaLinea = false,
                lineasMinimas = 3
            )
        }

        // ----------------- ACCIONES -----------------
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    viewModel.limpiarFormulario()
                    if (estado.esEdicion) onCancelar()                  // Editar: "Cancelar" vuelve atrás
                },
                enabled = !estado.guardando,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) { Text(if (estado.esEdicion) "Cancelar" else "Limpiar") }
            Button(
                onClick = { viewModel.guardarPrueba(usuario) },
                enabled = !estado.guardando,                         // Evita doble guardado
                modifier = Modifier
                    .weight(2f)
                    .height(52.dp)
            ) {
                if (estado.guardando) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Guardando...")
                } else {
                    Icon(Icons.Filled.Check, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (estado.esEdicion) "Guardar cambios" else "Guardar prueba")
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                "Se guarda en el teléfono (Room/SQLite) y funciona sin conexión.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Fila deslizable de sugerencias: un toque completa el campo. */
@Composable
private fun Sugerencias(opciones: List<String>, seleccion: String, onElegir: (String) -> Unit) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        opciones.forEach { opcion ->
            // El chip queda marcado cuando coincide con lo escrito en el campo
            FilterChip(
                selected = opcion.equals(seleccion.trim(), ignoreCase = true),
                onClick = { onElegir(opcion) },
                label = { Text(opcion) }
            )
        }
    }
}
