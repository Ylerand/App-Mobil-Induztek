package com.example.induztek_ingeniera.data

import com.example.induztek_ingeniera.data.external.OpenMeteoApi
import com.example.induztek_ingeniera.data.external.dto.ClimaActualDto
import com.example.induztek_ingeniera.data.external.dto.ClimaRespuestaDto
import com.example.induztek_ingeniera.data.repository.ClimaRepository
import com.example.induztek_ingeniera.model.sitiosTerreno
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Repositorio de la API externa Open-Meteo, con la API simulada en MockK. */
class ClimaRepositoryTest {

    private val api = mockk<OpenMeteoApi>()
    private val repo = ClimaRepository(api)
    private val sitio = sitiosTerreno[1]

    private fun respuesta(actual: ClimaActualDto?) = ClimaRespuestaDto(-33.45, -70.66, "America/Santiago", actual)

    @Test
    fun convierte_la_respuesta_en_clima() = runTest {
        coEvery { api.climaActual(sitio.latitud, sitio.longitud, any(), any()) } returns
                respuesta(ClimaActualDto("2026-11-26T13:45", 22.5, 40, 12.0, 1))

        val clima = repo.climaEn(sitio)

        assertEquals(22.5, clima.temperatura, 0.0)
        assertEquals(40, clima.humedad)
        assertEquals(1, clima.codigoClima)
        assertEquals(sitio, clima.sitio)
        coVerify { api.climaActual(-33.45, -70.66, any(), any()) }
    }

    @Test
    fun campos_opcionales_vacios_usan_valores_por_defecto() = runTest {
        coEvery { api.climaActual(any(), any(), any(), any()) } returns respuesta(ClimaActualDto(null, 10.0, null, null, null))
        val clima = repo.climaEn(sitio)
        assertEquals(0, clima.humedad)
        assertEquals(-1, clima.codigoClima)
        assertEquals("", clima.hora)
    }

    @Test
    fun respuesta_sin_datos_lanza_error() = runTest {
        coEvery { api.climaActual(any(), any(), any(), any()) } returns respuesta(null)
        assertTrue(runCatching { repo.climaEn(sitio) }.exceptionOrNull() is IllegalStateException)
    }

    @Test
    fun respuesta_sin_temperatura_lanza_error() = runTest {
        coEvery { api.climaActual(any(), any(), any(), any()) } returns respuesta(ClimaActualDto(null, null, 50, 1.0, 0))
        assertTrue(runCatching { repo.climaEn(sitio) }.exceptionOrNull() is IllegalStateException)
    }
}
