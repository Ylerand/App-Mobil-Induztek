package com.example.induztek_ingeniera.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Una sección de recursos: título y puntos. */
private data class SeccionRecurso(val titulo: String, val puntos: List<String>)

// Contenido tomado del caso DSY1105 "Digitalización del protocolo de pruebas eléctricas en terreno"
private val secciones = listOf(
    SeccionRecurso(
        "Contexto del caso",
        listOf(
            "Induztek Ingeniería SpA presta servicios de pruebas y mantenimiento de equipos eléctricos primarios y secundarios: transformadores, relés de protección, celdas y cables.",
            "Las pruebas se ejecutan en terreno, en las instalaciones de cada cliente."
        )
    ),
    SeccionRecurso(
        "Problema actual",
        listOf(
            "Los resultados se anotan en papel o libreta y luego se traspasan a Excel o Word en la oficina.",
            "Esto produce doble digitación, errores de traspaso y demora en la entrega del protocolo al cliente."
        )
    ),
    SeccionRecurso(
        "Mejora esperada",
        listOf(
            "Reducir el tiempo entre la ejecución de la prueba y la entrega del protocolo.",
            "Comparar fácilmente los resultados de un equipo con sus mediciones anteriores.",
            "Mayor trazabilidad: historial de pruebas por equipo."
        )
    ),
    SeccionRecurso(
        "Datos que registra cada prueba",
        listOf(
            "Tipo de equipo y código del equipo.",
            "Ubicación o instalación del cliente.",
            "Tipo de ensayo, valor medido y unidad.",
            "Fecha y hora (se guarda automáticamente).",
            "Resultados anteriores del mismo equipo, para comparar."
        )
    ),
    SeccionRecurso(
        "Ensayos de referencia y unidades habituales",
        listOf(
            "Resistencia de aislamiento: MΩ (megaóhmetro).",
            "Resistencia de devanados: mΩ (microóhmetro / puente).",
            "Resistencia de contacto de interruptores: µΩ.",
            "Relación de transformación (TTR): error en %.",
            "Tiempos de operación de interruptores o relés: ms."
        )
    ),
    SeccionRecurso(
        "Condiciones de uso",
        listOf(
            "Celular o tablet Android estándar, en instalaciones industriales.",
            "Conectividad limitada o inestable: la app guarda todo en el teléfono (Room/SQLite) y no necesita internet.",
            "La app registra y compara valores; la evaluación técnica final la hace el profesional a cargo."
        )
    ),
    SeccionRecurso(
        "Restricciones del MVP",
        listOf(
            "Es una propuesta (MVP), no una aplicación productiva publicada.",
            "Solo se usan datos ficticios o anonimizados: no se ingresan protocolos reales de clientes ni credenciales."
        )
    ),
    SeccionRecurso(
        "Cómo usar la app",
        listOf(
            "1. Registrar prueba: completa el formulario; los campos con error se marcan en rojo.",
            "2. Al guardar se abre el Resumen, que puedes compartir con el botón Compartir.",
            "3. Historial: busca por código, ensayo o instalación; toca una prueba para ver su resumen o usa el menú ⋮ para editarla o eliminarla (con opción Deshacer).",
            "4. Comparar: elige una prueba y otra anterior del mismo equipo, ensayo y unidad."
        )
    )
)

/** Recursos del caso: información de apoyo organizada en secciones que se pueden abrir y cerrar. */
@Composable
fun RecursosScreen(onIrRegistro: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Material de apoyo del caso", style = MaterialTheme.typography.headlineSmall)
        secciones.forEachIndexed { index, seccion ->
            TarjetaRecurso(seccion = seccion, abiertaInicial = index == 0)
        }
        Button(onClick = onIrRegistro, modifier = Modifier.fillMaxWidth()) {
            Text("Registrar una prueba")
        }
    }
}

@Composable
private fun TarjetaRecurso(seccion: SeccionRecurso, abiertaInicial: Boolean) {
    var abierta by rememberSaveable(seccion.titulo) { mutableStateOf(abiertaInicial) }
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row {
                Text(
                    seccion.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { abierta = !abierta }) {
                    Text(if (abierta) "Ocultar" else "Ver")
                }
            }
            if (abierta) {
                seccion.puntos.forEach { punto ->
                    Text(
                        text = if (punto.first().isDigit()) punto else "• $punto",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }
    }
}
