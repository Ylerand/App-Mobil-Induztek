package com.example.induztek_ingeniera.ui.screen

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Surface
import com.example.induztek_ingeniera.ui.theme.AmbarAviso
import com.example.induztek_ingeniera.ui.components.TituloSeccion
import com.example.induztek_ingeniera.ui.components.EncabezadoPantalla
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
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
import com.example.induztek_ingeniera.ui.components.EstadoCargando
import com.example.induztek_ingeniera.ui.components.EstadoMensaje
import com.example.induztek_ingeniera.data.external.OpenMeteoProvider
import com.example.induztek_ingeniera.model.Clima
import com.example.induztek_ingeniera.model.ClimaUiState
import com.example.induztek_ingeniera.model.descripcionClima
import com.example.induztek_ingeniera.model.formatearValor
import com.example.induztek_ingeniera.model.recomendacionesTerreno
import com.example.induztek_ingeniera.model.sitiosTerreno
import com.example.induztek_ingeniera.viewmodel.ClimaViewModel

/** Clima del sitio de trabajo (API externa Open-Meteo) con recomendaciones antes de medir. */
@Composable
fun ClimaScreen(viewModel: ClimaViewModel) {
    val sitio by viewModel.sitio.collectAsStateWithLifecycle()
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        EncabezadoPantalla(
            titulo = "Clima en terreno",
            subtitulo = "Revisa las condiciones antes de medir (API externa Open-Meteo)",
            icono = Icons.Filled.Place
        )
        TituloSeccion("Sitio de trabajo", icono = Icons.Filled.LocationOn)
        // Chips desplazables con los sitios ficticios
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sitiosTerreno.forEach { s ->
                FilterChip(
                    selected = s == sitio,
                    onClick = { viewModel.elegirSitio(s) },
                    label = { Text(s.nombre) }
                )
            }
        }

        when (val e = estado) {
            ClimaUiState.Loading -> Box(Modifier.fillMaxWidth().height(200.dp)) { EstadoCargando() }
            is ClimaUiState.Error -> Box(Modifier.fillMaxWidth().height(240.dp)) {
                EstadoMensaje(
                    titulo = "Clima no disponible",
                    detalle = e.mensaje + "\nPuedes seguir registrando pruebas sin conexión.",
                    textoBoton = "Reintentar",
                    onBoton = viewModel::cargar,
                    esError = true
                )
            }
            is ClimaUiState.Success -> TarjetaClima(e.clima, onRecargar = viewModel::cargar)
        }

        Text(
            "Datos: Open-Meteo (${OpenMeteoProvider.BASE_URL}), API pública externa. No se guardan en el teléfono ni en el servidor.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Datos del clima y avisos para el técnico. */
@Composable
private fun TarjetaClima(clima: Clima, onRecargar: () -> Unit) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(clima.sitio.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                "${descripcionClima(clima.codigoClima)} · ${clima.hora.replace('T', ' ')}",
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                DatoClima("${formatearValor(clima.temperatura)} °C", "Temperatura", Modifier.weight(1f))
                DatoClima("${clima.humedad} %", "Humedad", Modifier.weight(1f))
                DatoClima("${formatearValor(clima.viento)} km/h", "Viento", Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))
            Text("Antes de medir", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            recomendacionesTerreno(clima).forEach { aviso ->
                Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = AmbarAviso, modifier = Modifier.size(20.dp))
                    Text(aviso, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = 8.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onRecargar) {
                Icon(Icons.Filled.Refresh, contentDescription = null)
                Text("Actualizar", modifier = Modifier.padding(start = 6.dp))
            }
        }
    }
}

@Composable
private fun DatoClima(valor: String, etiqueta: String, modifier: Modifier = Modifier) {
    // Mosaico con fondo suave: el número grande se lee de un vistazo en terreno
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = MaterialTheme.shapes.small,
        modifier = modifier
    ) {
        Column(Modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(valor, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(etiqueta, style = MaterialTheme.typography.bodySmall)
        }
    }
}
