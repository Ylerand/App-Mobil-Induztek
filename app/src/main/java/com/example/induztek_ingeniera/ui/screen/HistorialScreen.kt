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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.induztek_ingeniera.model.Prueba
import com.example.induztek_ingeniera.model.fechaTexto
import com.example.induztek_ingeniera.model.pruebasVisibles
import com.example.induztek_ingeniera.model.puedeModificar
import com.example.induztek_ingeniera.model.valorTexto
import com.example.induztek_ingeniera.ui.components.DialogoConfirmacion
import com.example.induztek_ingeniera.ui.components.Espacio
import com.example.induztek_ingeniera.ui.components.EstadoCargando
import com.example.induztek_ingeniera.ui.components.EstadoMensaje
import com.example.induztek_ingeniera.ui.components.Etiqueta
import com.example.induztek_ingeniera.ui.components.InsigniaEquipo
import com.example.induztek_ingeniera.viewmodel.PruebaViewModel

/**
 * Historial: pruebas guardadas en Room (el técnico ve las suyas), con búsqueda
 * por equipo, ensayo o instalación. Cada tarjeta tiene un menú para Editar o Eliminar.
 */
@Composable
fun HistorialScreen(
    viewModel: PruebaViewModel,
    onVerPrueba: (Long) -> Unit,
    onEditarPrueba: (Long) -> Unit,
    onIrRegistro: () -> Unit
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var filtro by rememberSaveable { mutableStateOf("") }          // Texto de búsqueda
    var aEliminar by remember { mutableStateOf<Prueba?>(null) }   // Prueba que espera confirmación
    val pruebas = estado.pruebasVisibles()                         // Técnico: solo las suyas

    // Confirmación antes de borrar (no se borra con un solo toque)
    aEliminar?.let { p ->
        DialogoConfirmacion(
            titulo = "¿Eliminar prueba?",
            texto = "Se eliminará ${p.tipoPrueba} de ${p.codigoEquipo} (${p.fechaTexto()}). " +
                    "Podrás deshacerlo desde el aviso inferior.",
            textoConfirmar = "Eliminar",
            icono = Icons.Filled.Delete,
            peligroso = true,
            onConfirmar = {
                viewModel.eliminarPrueba(p)
                aEliminar = null
            },
            onCancelar = { aEliminar = null }
        )
    }

    when {
        estado.cargando -> EstadoCargando("Cargando historial...")
        estado.error != null -> EstadoMensaje(
            titulo = "Ocurrió un problema",
            detalle = estado.error!!,
            textoBoton = "Reintentar",
            onBoton = viewModel::cargarPruebas,
            esError = true
        )
        pruebas.isEmpty() -> EstadoMensaje(
            titulo = if (estado.verTodas) "Aún no hay pruebas guardadas" else "Aún no registras pruebas",
            detalle = if (estado.verTodas) "Registra la primera prueba en terreno y aparecerá aquí."
            else "Como técnico ves las pruebas que registras tú. Registra la primera y aparecerá aquí.",
            textoBoton = "Registrar prueba",
            onBoton = onIrRegistro,
            icono = Icons.AutoMirrored.Filled.List
        )
        else -> {
            // Filtra por código, tipo de equipo, ensayo o instalación (sin distinguir mayúsculas)
            val visibles = pruebas.filter { p ->
                filtro.isBlank() || listOf(p.codigoEquipo, p.tipoEquipo, p.tipoPrueba, p.instalacion)
                    .any { it.contains(filtro.trim(), ignoreCase = true) }
            }
            Box(Modifier.fillMaxSize()) {
                Column(Modifier.fillMaxSize()) {
                    OutlinedTextField(
                        value = filtro,
                        onValueChange = { filtro = it },
                        placeholder = { Text("Buscar equipo, ensayo o instalación") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (filtro.isNotEmpty()) {
                                IconButton(onClick = { filtro = "" }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Borrar búsqueda")
                                }
                            }
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.extraLarge,               // Buscador tipo "píldora"
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = Espacio.pantalla, end = Espacio.pantalla, top = Espacio.pantalla)
                    )
                    Text(
                        if (filtro.isBlank()) "${pruebas.size} pruebas guardadas" else "${visibles.size} de ${pruebas.size} pruebas",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = Espacio.pantalla + 4.dp, vertical = 8.dp)
                    )
                    if (visibles.isEmpty()) {
                        EstadoMensaje(
                            titulo = "Sin resultados",
                            detalle = "Ninguna prueba coincide con \"$filtro\".",
                            textoBoton = "Limpiar búsqueda",
                            onBoton = { filtro = "" },
                            icono = Icons.Filled.Search
                        )
                    } else {
                        LazyColumn(
                            // Espacio abajo para que el botón flotante no tape la última tarjeta
                            contentPadding = PaddingValues(start = Espacio.pantalla, end = Espacio.pantalla, bottom = 96.dp),
                            verticalArrangement = Arrangement.spacedBy(Espacio.entreTarjetas)
                        ) {
                            items(visibles, key = { it.id }) { prueba ->
                                val editable = estado.puedeModificar(prueba)
                                TarjetaPrueba(
                                    prueba = prueba,
                                    modifier = Modifier.animateItem(),          // Anima al eliminar, deshacer o filtrar
                                    onClick = { onVerPrueba(prueba.id) },
                                    onEditar = if (editable) ({ onEditarPrueba(prueba.id) }) else null,
                                    onEliminar = if (editable) ({ aEliminar = prueba }) else null
                                )
                            }
                        }
                    }
                }
                // Botón flotante: registrar una prueba nueva
                ExtendedFloatingActionButton(
                    onClick = onIrRegistro,
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Nueva prueba") },
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(Espacio.pantalla)
                )
            }
        }
    }
}

/**
 * Tarjeta de una prueba en la lista: insignia del equipo, datos principales y valor medido.
 * Si se entregan [onEditar] / [onEliminar], aparece el menú de tres puntos con esas opciones.
 */
@Composable
fun TarjetaPrueba(
    prueba: Prueba,
    onClick: () -> Unit,
    onEditar: (() -> Unit)? = null,
    onEliminar: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var menuAbierto by remember { mutableStateOf(false) }
    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            Modifier.padding(start = 14.dp, top = 14.dp, bottom = 14.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InsigniaEquipo(prueba.codigoEquipo)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        prueba.codigoEquipo,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Etiqueta(prueba.valorTexto())                       // Valor medido destacado
                }
                Text(
                    prueba.tipoPrueba,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    "${prueba.tipoEquipo} · ${prueba.instalacion}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    if (prueba.registradoPor.isBlank()) prueba.fechaTexto() else "${prueba.fechaTexto()} · ${prueba.registradoPor}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (onEditar != null || onEliminar != null) {
                Box {
                    IconButton(onClick = { menuAbierto = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Opciones de la prueba")
                    }
                    DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                        if (onEditar != null) {
                            DropdownMenuItem(
                                text = { Text("Editar") },
                                leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null) },
                                onClick = { menuAbierto = false; onEditar() }
                            )
                        }
                        if (onEliminar != null) {
                            DropdownMenuItem(
                                text = { Text("Eliminar", color = MaterialTheme.colorScheme.error) },
                                leadingIcon = {
                                    Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                },
                                onClick = { menuAbierto = false; onEliminar() }
                            )
                        }
                    }
                }
            } else {
                Spacer(Modifier.width(10.dp))
            }
        }
    }
}
