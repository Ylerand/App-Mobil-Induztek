package com.example.induztek_ingeniera.ui.screen

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.induztek_ingeniera.model.Prueba
import com.example.induztek_ingeniera.model.fechaTexto
import com.example.induztek_ingeniera.model.pruebasVisibles
import com.example.induztek_ingeniera.model.valorTexto
import com.example.induztek_ingeniera.viewmodel.PruebaViewModel

/** Historial: pruebas guardadas en Room (el técnico ve las suyas), con búsqueda por equipo, ensayo o instalación. */
@Composable
fun HistorialScreen(
    viewModel: PruebaViewModel,
    onVerPrueba: (Long) -> Unit,
    onIrRegistro: () -> Unit
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var filtro by rememberSaveable { mutableStateOf("") }          // Texto de búsqueda
    val pruebas = estado.pruebasVisibles()                         // Técnico: solo las suyas

    when {
        estado.cargando -> EstadoCargando()
        estado.error != null -> EstadoMensaje(
            titulo = "Ocurrió un problema",
            detalle = estado.error!!,
            textoBoton = "Reintentar",
            onBoton = viewModel::cargarPruebas
        )
        pruebas.isEmpty() -> EstadoMensaje(
            titulo = if (estado.verTodas) "Aún no hay pruebas guardadas" else "Aún no registras pruebas",
            detalle = if (estado.verTodas) "Registra la primera prueba en terreno y aparecerá aquí."
            else "Como técnico ves las pruebas que registras tú. Registra la primera y aparecerá aquí.",
            textoBoton = "Registrar prueba",
            onBoton = onIrRegistro
        )
        else -> {
            // Filtra por código, tipo de equipo, ensayo o instalación (sin distinguir mayúsculas)
            val visibles = pruebas.filter { p ->
                filtro.isBlank() || listOf(p.codigoEquipo, p.tipoEquipo, p.tipoPrueba, p.instalacion)
                    .any { it.contains(filtro.trim(), ignoreCase = true) }
            }
            Column(Modifier.fillMaxSize()) {
                OutlinedTextField(
                    value = filtro,
                    onValueChange = { filtro = it },
                    label = { Text("Buscar equipo, ensayo o instalación") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (filtro.isNotEmpty()) {
                            IconButton(onClick = { filtro = "" }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Borrar búsqueda")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
                Text(
                    "${visibles.size} de ${pruebas.size} pruebas",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                if (visibles.isEmpty()) {
                    EstadoMensaje(
                        titulo = "Sin resultados",
                        detalle = "Ninguna prueba coincide con \"$filtro\".",
                        textoBoton = "Limpiar búsqueda",
                        onBoton = { filtro = "" }
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(visibles, key = { it.id }) { prueba ->
                            TarjetaPrueba(prueba = prueba, onClick = { onVerPrueba(prueba.id) })
                        }
                    }
                }
            }
        }
    }
}

/** Tarjeta de una prueba en la lista. */
@Composable
fun TarjetaPrueba(prueba: Prueba, onClick: () -> Unit) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    prueba.codigoEquipo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                // Valor medido en una etiqueta de color
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        prueba.valorTexto(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
            Text(prueba.tipoPrueba, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
            Text(
                "${prueba.tipoEquipo} · ${prueba.instalacion}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                if (prueba.registradoPor.isBlank()) prueba.fechaTexto() else "${prueba.fechaTexto()} · ${prueba.registradoPor}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ----------------- ESTADOS DE PANTALLA (reutilizados por las otras pantallas) -----------------

/** Estado de carga: mientras Room entrega los datos. */
@Composable
fun EstadoCargando() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

/** Estado vacío o de error, con un botón que lleva a la acción útil. */
@Composable
fun EstadoMensaje(
    titulo: String,
    detalle: String,
    textoBoton: String? = null,
    onBoton: () -> Unit = {}
) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(titulo, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(
                detalle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (textoBoton != null) {
                Spacer(Modifier.height(16.dp))
                Button(onClick = onBoton) { Text(textoBoton) }
            }
        }
    }
}
