package com.example.induztek_ingeniera.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PruebaValidadorTest {

    private val valido = PruebaUiState(
        tipoEquipo = "Transformador",
        codigoEquipo = "tr-0142",
        tipoPrueba = "Resistencia de aislamiento",
        instalacion = "Subestación Norte",
        valorMedicion = "1250,5",
        unidadMedicion = "MΩ"
    )

    @Test
    fun formularioCompleto_noTieneErrores() {
        assertFalse(PruebaValidador.validar(valido).hayErrores())
    }

    @Test
    fun formularioVacio_marcaTodosLosCamposObligatorios() {
        val e = PruebaValidador.validar(PruebaUiState())
        assertNotNull(e.tipoEquipo)
        assertNotNull(e.codigoEquipo)
        assertNotNull(e.tipoPrueba)
        assertNotNull(e.instalacion)
        assertNotNull(e.valorMedicion)
        assertNotNull(e.unidadMedicion)
        assertNull(e.observaciones)                          // Observaciones son opcionales
    }

    @Test
    fun medicion_aceptaComaYPunto_rechazaTexto() {
        assertEquals(4.8, PruebaValidador.convertirMedicion("4,8")!!, 0.0001)
        assertEquals(4.8, PruebaValidador.convertirMedicion(" 4.8 ")!!, 0.0001)
        assertNull(PruebaValidador.convertirMedicion("abc"))
        assertNotNull(PruebaValidador.validar(valido.copy(valorMedicion = "1,2,3")).valorMedicion)
    }

    @Test
    fun codigoMuyCorto_esError() {
        assertNotNull(PruebaValidador.validar(valido.copy(codigoEquipo = "T1")).codigoEquipo)
    }

    @Test
    fun observacionesLargas_esError() {
        val largo = "x".repeat(PruebaValidador.MAX_OBSERVACIONES + 1)
        assertTrue(PruebaValidador.validar(valido.copy(observaciones = largo)).hayErrores())
    }

    @Test
    fun crearPrueba_normalizaCodigoYConvierteValor() {
        val p = PruebaValidador.crearPrueba(valido, fechaHora = 1000L)!!
        assertEquals("TR-0142", p.codigoEquipo)
        assertEquals(1250.5, p.valorMedicion, 0.0001)
        assertEquals(1000L, p.fechaHora)
    }

    @Test
    fun crearPrueba_conErrores_devuelveNull() {
        assertNull(PruebaValidador.crearPrueba(valido.copy(unidadMedicion = "")))
    }
}
