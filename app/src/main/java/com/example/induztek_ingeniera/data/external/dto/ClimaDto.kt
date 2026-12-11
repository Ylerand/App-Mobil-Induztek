package com.example.induztek_ingeniera.data.external.dto

import com.google.gson.annotations.SerializedName

/**
 * Respuesta de la API externa Open-Meteo (https://open-meteo.com, gratuita y sin clave).
 * Solo se mapean los campos que usa la app.
 */
data class ClimaRespuestaDto(
    @SerializedName("latitude") val latitud: Double?,
    @SerializedName("longitude") val longitud: Double?,
    @SerializedName("timezone") val zonaHoraria: String?,
    @SerializedName("current") val actual: ClimaActualDto?
)

/** Condiciones del momento en el sitio consultado. */
data class ClimaActualDto(
    @SerializedName("time") val hora: String?,                          // Ej: 2026-11-26T13:45 (hora local)
    @SerializedName("temperature_2m") val temperatura: Double?,         // °C
    @SerializedName("relative_humidity_2m") val humedad: Int?,          // %
    @SerializedName("wind_speed_10m") val viento: Double?,              // km/h
    @SerializedName("weather_code") val codigoClima: Int?               // Código WMO (0 = despejado...)
)
