package com.example.induztek_ingeniera.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClimaTest {

    private fun clima(temp: Double = 20.0, humedad: Int = 50, viento: Double = 10.0, codigo: Int = 0) =
        Clima(sitiosTerreno[0], temp, humedad, viento, codigo, "")

    @Test
    fun describe_los_codigos_wmo() {
        assertEquals("Despejado", descripcionClima(0))
        assertEquals("Parcialmente nublado", descripcionClima(2))
        assertEquals("Nublado", descripcionClima(3))
        assertEquals("Niebla", descripcionClima(45))
        assertEquals("Llovizna", descripcionClima(53))
        assertEquals("Lluvia", descripcionClima(63))
        assertEquals("Nieve", descripcionClima(73))
        assertEquals("Chubascos", descripcionClima(81))
        assertEquals("Chubascos de nieve", descripcionClima(85))
        assertEquals("Tormenta eléctrica", descripcionClima(95))
        assertEquals("Sin información", descripcionClima(-1))
    }

    @Test
    fun buen_clima_sin_avisos() {
        assertEquals(listOf("Condiciones adecuadas para realizar pruebas en terreno."), recomendacionesTerreno(clima()))
    }

    @Test
    fun avisa_tormenta_humedad_lluvia_viento_y_temperatura() {
        val avisos = recomendacionesTerreno(clima(temp = 2.0, humedad = 90, viento = 50.0, codigo = 95))
        assertTrue(avisos.any { it.startsWith("Tormenta") })
        assertTrue(avisos.any { it.startsWith("Humedad alta") })
        assertTrue(avisos.any { it.startsWith("Viento fuerte") })
        assertTrue(avisos.any { it.startsWith("Temperatura baja") })
        assertTrue(recomendacionesTerreno(clima(codigo = 61)).any { it.startsWith("Lluvia") })
        assertTrue(recomendacionesTerreno(clima(temp = 38.0)).any { it.startsWith("Temperatura alta") })
    }

    @Test
    fun hay_cinco_sitios_ficticios() {
        assertEquals(5, sitiosTerreno.size)
    }
}
