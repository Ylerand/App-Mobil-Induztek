package com.example.induztek_ingeniera.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.induztek_ingeniera.model.Rol
import com.example.induztek_ingeniera.model.pruebasVisibles
import com.example.induztek_ingeniera.ui.components.TituloSeccion
import com.example.induztek_ingeniera.ui.theme.DegradadoInduztek
import com.example.induztek_ingeniera.viewmodel.PruebaViewModel

/** Inicio: saludo al técnico, resumen de lo guardado y acceso a las funciones principales. */
@Composable
fun InicioScreen(
    viewModel: PruebaViewModel,
    nombreUsuario: String,
    rol: Rol,
    onIrRegistro: () -> Unit,
    onIrHistorial: () -> Unit,
    onIrComparacion: () -> Unit,
    onIrRecursos: () -> Unit,
    onIrUsuarios: () -> Unit,
    onVerPrueba: (Long) -> Unit
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val pruebas = estado.pruebasVisibles()                    // Técnico: solo las suyas

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Tarjeta principal de color: saludo, propósito y cifras reales de Room
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(DegradadoInduztek)
                .padding(20.dp)
        ) {
            Text(
                if (nombreUsuario.isBlank()) "Hola" else "Hola, ${nombreUsuario.substringBefore(' ')}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(Modifier.height(6.dp))
            EtiquetaRol(rol)
            Spacer(Modifier.height(8.dp))
            Text(
                "Registra en terreno las mediciones de transformadores, relés, celdas y cables, " +
                        "consulta el historial de cada equipo y compara con resultados anteriores. " +
                        "Así se evita la doble digitación y el protocolo queda listo al terminar la visita.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
            Spacer(Modifier.height(16.dp))
            when {
                estado.cargando -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("Cargando pruebas guardadas...", color = Color.White)
                }
                estado.error != null -> Text(estado.error!!, color = Color.White)
                else -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Cifra(pruebas.size.toString(), if (estado.verTodas) "pruebas" else "mis pruebas", Modifier.weight(1f))
                    Cifra(pruebas.map { it.codigoEquipo }.distinct().size.toString(), "equipos", Modifier.weight(1f))
                    Cifra(pruebas.map { it.instalacion }.distinct().size.toString(), "instalaciones", Modifier.weight(1f))
                }
            }
        }

        // Accesos rápidos en cuadrícula de 2 columnas, cada uno con su color
        TituloSeccion("Accesos rápidos")
        val esquema = MaterialTheme.colorScheme
        val accesos = buildList {
            add(DatosAcceso(Icons.Filled.Add, "Registrar", "Nueva prueba", esquema.secondaryContainer, esquema.onSecondaryContainer, onIrRegistro))
            add(DatosAcceso(Icons.AutoMirrored.Filled.List, "Historial", "Editar y eliminar", esquema.primaryContainer, esquema.onPrimaryContainer, onIrHistorial))
            if (rol.puedeComparar) {
                add(DatosAcceso(Icons.Filled.Search, "Comparar", "Con mediciones anteriores", esquema.tertiaryContainer, esquema.onTertiaryContainer, onIrComparacion))
            }
            if (rol.puedeGestionarUsuarios) {
                add(DatosAcceso(Icons.Filled.Person, "Usuarios", "Roles y permisos", esquema.secondaryContainer, esquema.onSecondaryContainer, onIrUsuarios))
            }
            add(DatosAcceso(Icons.Filled.Info, "Recursos", "Contexto del caso", esquema.surfaceContainerHighest, esquema.onSurfaceVariant, onIrRecursos))
        }
        accesos.chunked(2).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                fila.forEach { AccesoRapido(it, Modifier.weight(1f)) }
                if (fila.size == 1) Spacer(Modifier.weight(1f))            // Fila impar: deja el hueco
            }
        }

        // Últimas pruebas guardadas (o invitación a registrar la primera)
        if (!estado.cargando && estado.error == null) {
            TituloSeccion("Últimas pruebas") {
                if (pruebas.isNotEmpty()) TextButton(onClick = onIrHistorial) { Text("Ver todas") }
            }
            if (pruebas.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Aún no hay pruebas guardadas en este teléfono. Empieza registrando la primera.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                pruebas.take(3).forEach { prueba ->
                    TarjetaPrueba(prueba = prueba, onClick = { onVerPrueba(prueba.id) })
                }
            }
        }
    }
}

/** Número destacado dentro de la tarjeta de color. */
@Composable
private fun Cifra(valor: String, etiqueta: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.16f))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(valor, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
        Text(etiqueta, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
    }
}

/** Datos de un acceso rápido de la cuadrícula. */
private data class DatosAcceso(
    val icono: ImageVector,
    val titulo: String,
    val detalle: String,
    val fondo: Color,
    val contenido: Color,
    val onClick: () -> Unit
)

/** Mosaico de acceso a una función: ícono, título y detalle sobre un fondo de color suave. */
@Composable
private fun AccesoRapido(acceso: DatosAcceso, modifier: Modifier = Modifier) {
    Surface(
        onClick = acceso.onClick,
        color = acceso.fondo,
        contentColor = acceso.contenido,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.height(116.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(acceso.contenido.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(acceso.icono, contentDescription = null)
            }
            Column {
                Text(acceso.titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(acceso.detalle, style = MaterialTheme.typography.bodySmall, maxLines = 1)
            }
        }
    }
}
