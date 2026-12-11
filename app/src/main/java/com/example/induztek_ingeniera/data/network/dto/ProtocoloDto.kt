package com.example.induztek_ingeniera.data.network.dto

import com.example.induztek_ingeniera.model.Prueba
import com.google.gson.annotations.SerializedName

/*
 * PASO 2 (Retrofit): modelos JSON que viajan hacia protocolos-service (POST /api/protocolos/sync).
 * Los nombres coinciden con los records Java del backend (ProtocoloDto, MedicionDto, SyncRequest, SyncResponse).
 */

/** Una medición dentro del protocolo (la app registra una por prueba). */
data class MedicionDto(
    @SerializedName("parametro") val parametro: String,      // Qué se midió (usamos el tipo de prueba)
    @SerializedName("valor") val valor: Double,              // Valor medido
    @SerializedName("unidad") val unidad: String,            // Ej: MΩ
    @SerializedName("limiteMin") val limiteMin: Double?,     // La app no maneja límites: viaja null
    @SerializedName("limiteMax") val limiteMax: Double?
)

/** Protocolo de prueba tal como lo espera el backend. */
data class ProtocoloDto(
    @SerializedName("id") val id: String,                    // Id único y estable (el servidor no duplica si se reenvía)
    @SerializedName("folio") val folio: String,              // Ej: PRB-00012
    @SerializedName("equipoCodigo") val equipoCodigo: String,
    @SerializedName("tipoPrueba") val tipoPrueba: String,
    @SerializedName("fechaHora") val fechaHora: Long,        // Epoch millis
    @SerializedName("tecnico") val tecnico: String,
    @SerializedName("instrumento") val instrumento: String,
    @SerializedName("temperatura") val temperatura: Double,
    @SerializedName("observaciones") val observaciones: String,
    @SerializedName("resultado") val resultado: String,
    @SerializedName("mediciones") val mediciones: List<MedicionDto>
)

/** Lote de pruebas que la app envía al servidor. */
data class SyncRequest(
    @SerializedName("protocolos") val protocolos: List<ProtocoloDto>
)

/** Respuesta del servidor: ids que quedaron guardados. */
data class SyncResponse(
    @SerializedName("idsConfirmados") val idsConfirmados: List<String>?
)

// Valores fijos para campos que el backend exige pero que la app todavía no registra
const val INSTRUMENTO_NO_INFORMADO = "No informado"
const val TEMPERATURA_NO_INFORMADA = 0.0
const val RESULTADO_REGISTRADO = "REGISTRADO"      // La app no declara si cumple una norma

/** Convierte una prueba guardada en Room al JSON del backend. */
fun Prueba.toProtocoloDto(): ProtocoloDto = ProtocoloDto(
    id = "APP-$fechaHora-$id",                                     // Mismo id en cada envío -> sin duplicados
    folio = "PRB-" + id.toString().padStart(5, '0'),              // Ej: PRB-00012
    equipoCodigo = codigoEquipo,
    tipoPrueba = tipoPrueba,
    fechaHora = fechaHora,
    tecnico = registradoPor.ifBlank { "Sin registrar" },          // El backend no acepta vacío
    instrumento = INSTRUMENTO_NO_INFORMADO,
    temperatura = TEMPERATURA_NO_INFORMADA,
    observaciones = observaciones.take(300),                       // Máximo que acepta el backend
    resultado = RESULTADO_REGISTRADO,
    mediciones = listOf(
        MedicionDto(
            parametro = tipoPrueba,
            valor = valorMedicion,
            unidad = unidadMedicion,
            limiteMin = null,
            limiteMax = null
        )
    )
)
