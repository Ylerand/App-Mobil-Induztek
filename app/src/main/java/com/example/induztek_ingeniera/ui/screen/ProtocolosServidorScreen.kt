package com.example.induztek_ingeniera.ui.screen

import androidx.compose.foundation.layout.width
import com.example.induztek_ingeniera.ui.components.InsigniaEquipo
import com.example.induztek_ingeniera.ui.components.DialogoConfirmacion
import com.example.induztek_ingeniera.ui.components.EncabezadoPantalla
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.induztek_ingeniera.ui.components.EstadoCargando
import com.example.induztek_ingeniera.ui.components.EstadoMensaje
import com.example.induztek_ingeniera.data.network.dto.ProtocoloDto
import com.example.induztek_ingeniera.model.ProtocoloFormState
import com.example.induztek_ingeniera.model.ProtocoloFormValidador
import com.example.induztek_ingeniera.model.ProtocolosUiState
import com.example.induztek_ingeniera.model.valorPrincipal
import com.example.induztek_ingeniera.ui.components.CampoFormulario
import com.example.induztek_ingeniera.viewmodel.ProtocolosServidorViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** CRUD de protocolos en el microservicio: lista (GET), crear (POST), editar (PUT) y eliminar (DELETE). */
@Composable
fun ProtocolosServidorScreen(
    viewModel: ProtocolosServidorViewModel,
    snackbarHostState: SnackbarHostState,
    nombreUsuario: String
) {
    val estado by viewModel.protocolos.collectAsStateWithLifecycle()
    val formulario by viewModel.formulario.collectAsStateWithLifecycle()
    val operando by viewModel.operando.collectAsStateWithLifecycle()
    val mensaje by viewModel.mensaje.collectAsStateWithLifecycle()
    var aEliminar by remember { mutableStateOf<ProtocoloDto?>(null) }      // Pide confirmación antes de borrar

    // Resultado de crear / editar / eliminar en un Snackbar
    LaunchedEffect(mensaje) {
        mensaje?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.mensajeMostrado()
        }
    }

    Box(Modifier.fillMaxSize()) {
        when (val e = estado) {
            ProtocolosUiState.Loading -> EstadoCargando()
            is ProtocolosUiState.Error -> EstadoMensaje(
                titulo = "Sin conexión con el servidor",
                detalle = e.mensaje + "\nRevisa que el backend esté encendido.",
                textoBoton = "Reintentar",
                onBoton = viewModel::cargar,
                esError = true
            )
            is ProtocolosUiState.Success -> {
                if (e.protocolos.isEmpty()) {
                    EstadoMensaje(
                        titulo = "El servidor no tiene protocolos",
                        detalle = "Crea uno con el botón \"Nuevo\" o sincroniza tus pruebas desde \"Servidor y sincronización\".",
                        textoBoton = "Recargar",
                        onBoton = viewModel::cargar
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            EncabezadoPantalla(
                                titulo = "${e.protocolos.size} protocolos",
                                subtitulo = "CRUD en protocolos-service: crear, editar y eliminar",
                                icono = Icons.Filled.Edit
                            )
                        }
                        items(e.protocolos, key = { it.id }) { p ->
                            TarjetaProtocolo(
                                protocolo = p,
                                habilitado = !operando,
                                onEditar = { viewModel.editar(p) },
                                onEliminar = { aEliminar = p }
                            )
                        }
                    }
                }
            }
        }
        if (operando) {
            LinearProgressIndicator(Modifier.fillMaxWidth().align(Alignment.TopCenter))
        }
        ExtendedFloatingActionButton(
            onClick = { viewModel.nuevo(nombreUsuario) },
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("Nuevo") },
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }

    // Diálogo de crear / editar
    formulario?.let { f ->
        DialogoProtocolo(
            formulario = f,
            operando = operando,
            viewModel = viewModel
        )
    }

    // Confirmación de eliminar
    aEliminar?.let { p ->
        DialogoConfirmacion(
            titulo = "¿Eliminar protocolo?",
            texto = "Se eliminará ${p.folio} (${p.equipoCodigo}) del servidor. Las pruebas del teléfono no se borran.",
            textoConfirmar = "Eliminar",
            icono = Icons.Filled.Delete,
            peligroso = true,
            onConfirmar = {
                viewModel.eliminar(p.id)
                aEliminar = null
            },
            onCancelar = { aEliminar = null }
        )
    }
}

/** Tarjeta de un protocolo con botones Editar y Eliminar. */
@Composable
private fun TarjetaProtocolo(
    protocolo: ProtocoloDto,
    habilitado: Boolean,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            InsigniaEquipo(protocolo.equipoCodigo)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "${protocolo.equipoCodigo} · ${protocolo.valorPrincipal()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(protocolo.tipoPrueba, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                Text(
                    "${protocolo.folio} · ${fechaCorta(protocolo.fechaHora)} · ${protocolo.tecnico}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onEditar, enabled = habilitado) {
                Icon(Icons.Filled.Edit, contentDescription = "Editar")
            }
            IconButton(onClick = onEliminar, enabled = habilitado) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

/** Formulario en un diálogo: los errores aparecen bajo cada campo. */
@Composable
private fun DialogoProtocolo(
    formulario: ProtocoloFormState,
    operando: Boolean,
    viewModel: ProtocolosServidorViewModel
) {
    val err = formulario.errores
    AlertDialog(
        onDismissRequest = { if (!operando) viewModel.cerrarFormulario() },
        title = { Text(if (formulario.esEdicion) "Editar protocolo" else "Nuevo protocolo") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                CampoFormulario(formulario.equipoCodigo, viewModel::onEquipoChange, "Código del equipo", err.equipoCodigo, ayuda = "Ej: TR-0142")
                CampoFormulario(formulario.tipoPrueba, viewModel::onTipoPruebaChange, "Tipo de prueba", err.tipoPrueba)
                CampoFormulario(formulario.valor, viewModel::onValorChange, "Valor medido", err.valor, tipoTeclado = KeyboardType.Decimal)
                CampoFormulario(formulario.unidad, viewModel::onUnidadChange, "Unidad", err.unidad, ayuda = "Ej: MΩ")
                CampoFormulario(formulario.tecnico, viewModel::onTecnicoChange, "Técnico", err.tecnico)
                CampoFormulario(
                    formulario.observaciones, viewModel::onObservacionesChange, "Observaciones", err.observaciones,
                    ayuda = "${formulario.observaciones.length}/${ProtocoloFormValidador.MAX_OBSERVACIONES}",
                    unaLinea = false, lineasMinimas = 2
                )
                Spacer(Modifier.height(4.dp))
            }
        },
        confirmButton = {
            TextButton(onClick = viewModel::guardar, enabled = !operando) {
                Text(if (operando) "Guardando..." else "Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = viewModel::cerrarFormulario, enabled = !operando) { Text("Cancelar") }
        }
    )
}

/** Fecha corta, ej: 26-11-2026. */
private fun fechaCorta(millis: Long): String =
    SimpleDateFormat("dd-MM-yyyy", Locale("es", "CL")).format(Date(millis))
