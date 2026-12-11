package com.example.induztek_ingeniera.data.external

import com.example.induztek_ingeniera.data.external.dto.ClimaRespuestaDto
import retrofit2.http.GET
import retrofit2.http.Query

/** API EXTERNA (no es nuestra): pronóstico Open-Meteo. Separada de los microservicios propios. */
interface OpenMeteoApi {

    // GET https://api.open-meteo.com/v1/forecast?latitude=..&longitude=..&current=..&timezone=auto
    @GET("v1/forecast")
    suspend fun climaActual(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") campos: String = "temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code",
        @Query("timezone") zonaHoraria: String = "auto"
    ): ClimaRespuestaDto
}
