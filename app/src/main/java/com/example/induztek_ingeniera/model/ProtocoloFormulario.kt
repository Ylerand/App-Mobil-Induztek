package com.example.induztek_ingeniera.model

import com.example.induztek_ingeniera.data.network.dto.INSTRUMENTO_NO_INFORMADO
import com.example.induztek_ingeniera.data.network.dto.MedicionDto
import com.example.induztek_ingeniera.data.network.dto.ProtocoloDto
import com.example.induztek_ingeniera.data.network.dto.RESULTADO_REGISTRADO
import com.example.induztek_ingeniera.data.network.dto.TEMPERATURA_NO_INFORMADA

/** Estado de la lista de protocolos del servidor (Loading / Success / Error). */
sealed class ProtocolosUiState {
    data object Loading : ProtocolosUiState()
    data class Success(val protocolos: List<ProtocoloDto>) : ProtocolosUiState()
    data class Error(val mensaje: String) : ProtocolosUiState()
}

/** Errores del formulario de protocolo (null = campo correcto). */
data class ProtocoloFormErrores(
    val equipoCodigo: String? = null,
    val tipoPrueba: String? = null,
    val valor: String? = null,
    val unidad: String? = null,
    val tecnico: String? = null,
    val observaciones: String? = null
) {
    fun hayErrores(): Boolean =
        listOf(equipoCodigo, tipoPrueba, valor, unidad, tecnico, observaciones).any { it != null }
}

/** Formulario para crear o editar un protocolo en el servidor. [original] != null significa "editar". */
data class ProtocoloFormState(
    val original: ProtocoloDto? = null,
    val equipoCodigo: String = "",
    val tipoPrueba: String = "",
    val valor: String = "",
    val unidad: String = "",
    val tecnico: String = "",
    val observaciones: String = "",
    val errores: ProtocoloFormErrores = ProtocoloFormErrores()
) {
    val esEdicion: Boolean get() = original != null
}

/** Reglas del formulario y conversión a JSON del backend. */
object ProtocoloFormValidador {

    const val MAX_OBSERVACIONES = 300                         // Mismo límite que el backend

    /** Convierte "1.250,5" o "1250.5" a número (null si no es válido). */
    fun leerNumero(texto: String): Double? {
        val limpio = texto.trim()
        if (limpio.isEmpty()) return null
        val normalizado = if (limpio.contains(',')) limpio.replace(".", "").replace(',', '.') else limpio
        return normalizado.toDoubleOrNull()
    }

    fun validar(f: ProtocoloFormState): ProtocoloFormErrores = ProtocoloFormErrores(
        equipoCodigo = when {
            f.equipoCodigo.isBlank() -> "Ingresa el código del equipo"
            !Regex("^[A-Za-z]{2,4}-\\d{3,5}$").matches(f.equipoCodigo.trim()) -> "Formato: TR-0142"
            else -> null
        },
        tipoPrueba = if (f.tipoPrueba.isBlank()) "Ingresa el tipo de prueba" else null,
        valor = when {
            f.valor.isBlank() -> "Ingresa el valor medido"
            leerNumero(f.valor) == null -> "Debe ser un número"
            else -> null
        },
        unidad = if (f.unidad.isBlank()) "Ingresa la unidad (ej: MΩ)" else null,
        tecnico = if (f.tecnico.isBlank()) "Ingresa el nombre del técnico" else null,
        observaciones = if (f.observaciones.length > MAX_OBSERVACIONES) "Máximo $MAX_OBSERVACIONES caracteres" else null
    )

    /** Formulario con los datos de un protocolo existente (para editarlo). */
    fun desdeProtocolo(p: ProtocoloDto): ProtocoloFormState {
        val m = p.mediciones.firstOrNull()
        return ProtocoloFormState(
            original = p,
            equipoCodigo = p.equipoCodigo,
            tipoPrueba = p.tipoPrueba,
            valor = m?.valor?.let { formatearValor(it) }.orEmpty(),
            unidad = m?.unidad.orEmpty(),
            tecnico = p.tecnico,
            observaciones = p.observaciones.orEmpty()
        )
    }

    /**
     * Arma el JSON a enviar. Al editar conserva los datos que el formulario no muestra
     * (folio, fecha, instrumento, otras mediciones); al crear usa [idNuevo] y [ahora].
     */
    fun aProtocolo(f: ProtocoloFormState, idNuevo: String, ahora: Long): ProtocoloDto? {
        val valor = leerNumero(f.valor) ?: return null
        val o = f.original
        val medicion = MedicionDto(
            parametro = o?.mediciones?.firstOrNull()?.parametro ?: f.tipoPrueba.trim(),
            valor = valor,
            unidad = f.unidad.trim(),
            limiteMin = o?.mediciones?.firstOrNull()?.limiteMin,
            limiteMax = o?.mediciones?.firstOrNull()?.limiteMax
        )
        return ProtocoloDto(
            id = o?.id ?: idNuevo,
            folio = o?.folio ?: ("SRV-" + idNuevo.takeLast(6).uppercase()),
            equipoCodigo = f.equipoCodigo.trim().uppercase(),
            tipoPrueba = f.tipoPrueba.trim(),
            fechaHora = o?.fechaHora ?: ahora,
            tecnico = f.tecnico.trim(),
            instrumento = o?.instrumento ?: INSTRUMENTO_NO_INFORMADO,
            temperatura = o?.temperatura ?: TEMPERATURA_NO_INFORMADA,
            observaciones = f.observaciones.trim(),
            resultado = o?.resultado ?: RESULTADO_REGISTRADO,
            mediciones = listOf(medicion) + (o?.mediciones?.drop(1) ?: emptyList())
        )
    }
}

/** Valor principal de un protocolo, ej: "1.250,5 MΩ". */
fun ProtocoloDto.valorPrincipal(): String =
    mediciones.firstOrNull()?.let { "${formatearValor(it.valor)} ${it.unidad}" } ?: "Sin mediciones"
