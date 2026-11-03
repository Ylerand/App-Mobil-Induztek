package com.example.induztek_ingeniera.ui.screen

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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

/** Formulario para registrar una prueba eléctrica en terreno (se guarda en Room, sin internet). */
@Composable
fun RegistroScreen(
    viewModel: PruebaViewModel,
    snackbarHostState: SnackbarHostState,
    usuario: Usuario?,                                // Usuario con sesión: queda como "Registrado por"
    onGuardada: (Long) -> Unit                        // Recibe el id de la prueba guardada
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    // Al guardar: navega al resumen con el id (una sola vez)
    LaunchedEffect(estado.registroIdGuardado) {
        estado.registroIdGuardado?.let { id ->
            viewModel.registroNavegado()
            onGuardada(id)
        }
    }

    // Mensajes cortos (Snackbar): validación o resultado del guardado
    LaunchedEffect(estado.mensaje, estado.error) {
        val texto = estado.error ?: estado.mensaje
        if (texto != null) {
            snackbarHostState.showSnackbar(texto)
            viewModel.mensajeMostrado()
        }
    }

    // Última prueba del mismo equipo y ensayo: ayuda a detectar errores de digitación en terreno
    val ultimaMismoEquipo: Prueba? = estado.pruebas.firstOrNull {
        estado.codigoEquipo.isNotBlank() && estado.tipoPrueba.isNotBlank() &&
                it.codigoEquipo.equals(estado.codigoEquipo.trim(), ignoreCase = true) &&
                it.tipoPrueba.equals(estado.tipoPrueba.trim(), ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text("Datos del equipo", style = MaterialTheme.typography.titleMedium)
        CampoFormulario(
            valor = estado.tipoEquipo,
            onValorChange = viewModel::onTipoEquipoChange,
            etiqueta = "Tipo de equipo",
            error = estado.errores.tipoEquipo
        )
        Sugerencias(opciones = equiposSugeridos, onElegir = viewModel::onTipoEquipoChange)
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
            ayuda = "Ej: Subestación Norte"
        )

        Text("Prueba y medición", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        CampoFormulario(
            valor = estado.tipoPrueba,
            onValorChange = viewModel::onTipoPruebaChange,
            etiqueta = "Tipo de ensayo",
            error = estado.errores.tipoPrueba
        )
        Sugerencias(
            opciones = ensayosSugeridos.map { it.first },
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
            ElevatedCard(Modifier.fillMaxWidth()) {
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
                            color = colorDiferencia(comp.diferencia)
                        )
                    }
                }
            }
        }

        CampoFormulario(
            valor = estado.observaciones,
            onValorChange = viewModel::onObservacionesChange,
            etiqueta = "Observaciones (opcional)",
            error = estado.errores.observaciones,
            ayuda = "${estado.observaciones.length}/${PruebaValidador.MAX_OBSERVACIONES}",
            unaLinea = false,
            lineasMinimas = 3
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 8.dp)
        ) {
            OutlinedButton(
                onClick = viewModel::limpiarFormulario,
                enabled = !estado.guardando,
                modifier = Modifier.weight(1f)
            ) { Text("Limpiar") }
            Button(
                onClick = { viewModel.guardarPrueba(usuario) },
                enabled = !estado.guardando,                         // Evita doble guardado
                modifier = Modifier.weight(2f)
            ) {
                if (estado.guardando) {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Guardando...")
                } else {
                    Text("Guardar prueba")
                }
            }
        }
        Text(
            "La prueba se guarda en el teléfono (SQLite) y funciona sin conexión.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Fila deslizable de sugerencias: un toque completa el campo. */
@Composable
private fun Sugerencias(opciones: List<String>, onElegir: (String) -> Unit) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        opciones.forEach { opcion ->
            AssistChip(onClick = { onElegir(opcion) }, label = { Text(opcion) })
        }
    }
}
