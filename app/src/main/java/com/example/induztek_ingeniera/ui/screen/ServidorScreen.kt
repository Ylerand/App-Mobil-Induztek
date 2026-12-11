package com.example.induztek_ingeniera.ui.screen

import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.Surface
import com.example.induztek_ingeniera.ui.components.InsigniaEquipo
import com.example.induztek_ingeniera.ui.components.TituloSeccion
import com.example.induztek_ingeniera.ui.components.TarjetaSeccion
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.induztek_ingeniera.ui.components.EstadoMensaje
import com.example.induztek_ingeniera.data.network.RetrofitProvider
import com.example.induztek_ingeniera.data.network.dto.EquipoDto
import com.example.induztek_ingeniera.model.EquiposUiState
import com.example.induztek_ingeniera.model.Prueba
import com.example.induztek_ingeniera.model.SincronizacionUiState
import com.example.induztek_ingeniera.viewmodel.ServidorViewModel

/**
 * Servidor: envía las pruebas de Room al backend (POST /api/protocolos/sync)
 * y muestra el catálogo de equipos del servidor (GET /api/equipos) usando Retrofit.
 */
@Composable
fun ServidorScreen(viewModel: ServidorViewModel, pruebas: List<Prueba>) {
    val equipos by viewModel.equipos.collectAsStateWithLifecycle()
    val sincronizacion by viewModel.sincronizacion.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ----------------- SINCRONIZAR PRUEBAS -----------------
        item {
            EncabezadoPantalla(
                titulo = "Microservicios Induztek",
                subtitulo = "Servidor: ${RetrofitProvider.BASE_URL}",
                icono = Icons.Filled.Refresh
            )
        }
        item {
            TarjetaSeccion(titulo = "Enviar pruebas al servidor", icono = Icons.AutoMirrored.Filled.Send) {
                Column {
                    Text(
                        "${pruebas.size} pruebas guardadas en el teléfono. Si no hay señal, quedan en Room y puedes reenviarlas después sin duplicarlas.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.sincronizar(pruebas) },
                        enabled = pruebas.isNotEmpty() && sincronizacion != SincronizacionUiState.Enviando,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Sincronizar")
                    }
                    // Resultado del envío
                    when (val s = sincronizacion) {
                        SincronizacionUiState.Inactivo -> Unit
                        SincronizacionUiState.Enviando -> FilaCargando("Enviando pruebas...")
                        is SincronizacionUiState.Exito -> AvisoResultado(
                            "Listo: el servidor confirmó ${s.confirmadas} pruebas.",
                            esError = false
                        )
                        is SincronizacionUiState.Error -> AvisoResultado(s.mensaje, esError = true)
                    }
                }
            }
        }

        // ----------------- EQUIPOS DEL SERVIDOR -----------------
        item {
            TituloSeccion("Equipos en el servidor", icono = Icons.Filled.Build) {
                OutlinedButton(onClick = viewModel::cargarEquipos) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Recargar")
                }
            }
        }
        when (val e = equipos) {
            EquiposUiState.Loading -> item { FilaCargando("Consultando el servidor...") }
            is EquiposUiState.Error -> item {
                Box(Modifier.fillMaxWidth().height(220.dp)) {
                    EstadoMensaje(
                        titulo = "Sin conexión con el servidor",
                        detalle = e.mensaje + "\nRevisa que el backend esté encendido.",
                        textoBoton = "Reintentar",
                        onBoton = viewModel::cargarEquipos,
                        esError = true
                    )
                }
            }
            is EquiposUiState.Success -> {
                if (e.equipos.isEmpty()) {
                    item {
                        Text(
                            "El servidor no tiene equipos registrados.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(e.equipos, key = { it.codigo }) { equipo -> TarjetaEquipo(equipo) }
                }
            }
        }
    }
}

/** Tarjeta con los datos de un equipo del servidor. */
@Composable
private fun TarjetaEquipo(equipo: EquipoDto) {
    ElevatedCard(Modifier.fillMaxWidth()) {
      Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        InsigniaEquipo(equipo.codigo)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(equipo.codigo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            equipo.tipo?.let {
                Text(it.replace('_', ' '), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
            }
            Text(
                listOfNotNull(equipo.marca, equipo.modelo).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                listOfNotNull(equipo.instalacion, equipo.cliente).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
      }
    }
}

/** Resultado del envío en una franja de color (turquesa = correcto, rojo = error). */
@Composable
private fun AvisoResultado(texto: String, esError: Boolean) {
    val esquema = MaterialTheme.colorScheme
    Surface(
        color = if (esError) esquema.errorContainer else esquema.tertiaryContainer,
        contentColor = if (esError) esquema.onErrorContainer else esquema.onTertiaryContainer,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(if (esError) Icons.Filled.Warning else Icons.Filled.CheckCircle, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text(texto, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Indicador pequeño de carga con un texto al lado. */
@Composable
private fun FilaCargando(texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
        Spacer(Modifier.width(12.dp))
        Text(texto, style = MaterialTheme.typography.bodyMedium)
    }
}
