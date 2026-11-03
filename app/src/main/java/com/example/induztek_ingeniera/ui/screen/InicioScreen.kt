package com.example.induztek_ingeniera.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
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

        // Última prueba guardada (o invitación a registrar la primera)
        if (!estado.cargando && estado.error == null) {
            if (pruebas.isEmpty()) {
                Text(
                    "Aún no hay pruebas guardadas en este teléfono. Empieza registrando la primera.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text("Última prueba registrada", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                TarjetaPrueba(prueba = pruebas.first(), onClick = { onVerPrueba(pruebas.first().id) })
            }
        }

        // Accesos a las funciones principales, cada uno con su color
        Text("¿Qué quieres hacer?", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        Acceso(Icons.Filled.Add, "Registrar prueba", "Ingresa los datos y la medición de un ensayo",
            MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.secondary, onIrRegistro)
        Acceso(Icons.AutoMirrored.Filled.List, "Historial", "Consulta las pruebas guardadas por equipo",
            MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, onIrHistorial)
        if (rol.puedeComparar) {
            Acceso(Icons.Filled.Search, "Comparar pruebas", "Compara una prueba con otra anterior del mismo equipo",
                MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.tertiary, onIrComparacion)
        }
        if (rol.puedeGestionarUsuarios) {
            Acceso(Icons.Filled.Person, "Usuarios y roles", "Asigna el rol de técnico, supervisor o administrador",
                MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.secondary, onIrUsuarios)
        }
        Acceso(Icons.Filled.Info, "Recursos del caso", "Contexto, datos necesarios y referencia de ensayos",
            MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, onIrRecursos)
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

/** Tarjeta de acceso a una función, con su ícono sobre un círculo de color. */
@Composable
private fun Acceso(
    icono: ImageVector,
    titulo: String,
    detalle: String,
    fondoIcono: Color,
    colorIcono: Color,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(fondoIcono),
                contentAlignment = Alignment.Center
            ) {
                Icon(icono, contentDescription = null, tint = colorIcono)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(detalle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = colorIcono)
        }
    }
}
