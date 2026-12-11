package com.example.induztek_ingeniera.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Test

class ComparacionPruebasTest {

    private fun prueba(id: Long, valor: Double, fecha: Long, codigo: String = "TR-0142", unidad: String = "MΩ") =
        Prueba(
            id = id, tipoEquipo = "Transformador", codigoEquipo = codigo,
            tipoPrueba = "Resistencia de aislamiento", instalacion = "S/E Norte",
            valorMedicion = valor, unidadMedicion = unidad, fechaHora = fecha
        )

    @Test
    fun buscar_usaLaPruebaAnteriorMasReciente() {
        val p1 = prueba(1, 1000.0, 100)
        val p2 = prueba(2, 1100.0, 200)
        val p3 = prueba(3, 1210.0, 300)
        val c = ComparacionPruebas.buscar(listOf(p3, p2, p1), p3)!!
        assertEquals(2L, c.anterior.id)
        assertEquals(110.0, c.diferencia, 0.0001)
        assertEquals(10.0, c.diferenciaPorcentual!!, 0.0001)
    }

    @Test
    fun buscar_ignoraOtroEquipoOtraUnidadYPruebasPosteriores() {
        val actual = prueba(1, 1000.0, 200)
        val otroEquipo = prueba(2, 900.0, 100, codigo = "TR-0187")
        val otraUnidad = prueba(3, 0.9, 100, unidad = "GΩ")
        val posterior = prueba(4, 1100.0, 300)
        assertNull(ComparacionPruebas.buscar(listOf(actual, otroEquipo, otraUnidad, posterior), actual))
    }


    @Test
    fun buscar_noMezclaMiliohmsConMegaohms() {
        val anterior = prueba(1, 13.0, 100, unidad = "mΩ")
        val actual = prueba(2, 13.0, 200, unidad = "MΩ")
        assertNull(ComparacionPruebas.buscar(listOf(anterior, actual), actual))
    }


    @Test
    fun porcentaje_esNullSiElAnteriorEsCero() {
        val c = ComparacionPruebas(actual = prueba(2, 5.0, 200), anterior = prueba(1, 0.0, 100))
        assertNull(c.diferenciaPorcentual)
        assertEquals(5.0, c.diferencia, 0.0001)
    }

    @Test
    fun formatearValor_usaComaDecimal() {
        assertEquals("1.250,5", formatearValor(1250.5))
    }

    // --- Aviso de variación (umbral 20 %, igual que el backend) ---

    @Test
    fun superaUmbral_alSubirMasDe20PorCiento() {
        val c = ComparacionPruebas(actual = prueba(2, 130.0, 200), anterior = prueba(1, 100.0, 100))   // +30 %
        assertTrue(c.superaUmbral)
    }

    @Test
    fun noSuperaUmbral_conExactamente20PorCiento() {
        val c = ComparacionPruebas(actual = prueba(2, 80.0, 200), anterior = prueba(1, 100.0, 100))    // -20 % justo
        assertFalse(c.superaUmbral)
    }

    @Test
    fun noSuperaUmbral_siElAnteriorEsCero() {
        val c = ComparacionPruebas(actual = prueba(2, 5.0, 200), anterior = prueba(1, 0.0, 100))       // Sin %
        assertFalse(c.superaUmbral)
    }
}
