package com.example.induztek_ingeniera.data.repository

import com.example.induztek_ingeniera.data.external.OpenMeteoApi
import com.example.induztek_ingeniera.model.Clima
import com.example.induztek_ingeniera.model.SitioTerreno

/** Consulta el clima del sitio de trabajo en la API externa Open-Meteo. */
class ClimaRepository(private val api: OpenMeteoApi) {

    /** Clima actual del sitio. Lanza IllegalStateException si la respuesta viene incompleta. */
    suspend fun climaEn(sitio: SitioTerreno): Clima {
        val actual = api.climaActual(sitio.latitud, sitio.longitud).actual
            ?: throw IllegalStateException("La API de clima no devolvió datos")
        return Clima(
            sitio = sitio,
            temperatura = actual.temperatura ?: throw IllegalStateException("Sin temperatura"),
            humedad = actual.humedad ?: 0,
            viento = actual.viento ?: 0.0,
            codigoClima = actual.codigoClima ?: -1,
            hora = actual.hora.orEmpty()
        )
    }
}
