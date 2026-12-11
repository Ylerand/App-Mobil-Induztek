package com.example.induztek_ingeniera.model

import com.example.induztek_ingeniera.Datos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProtocoloFormValidadorTest {

    private val valido = ProtocoloFormState(
        equipoCodigo = "TR-0142", tipoPrueba = "Resistencia de aislamiento",
        valor = "1.250,5", unidad = "MΩ", tecnico = "Ana Rojas"
    )

    @Test
    fun lee_numeros_con_coma_o_punto() {
        assertEquals(1250.5, ProtocoloFormValidador.leerNumero("1.250,5")!!, 0.0)
        assertEquals(1250.5, ProtocoloFormValidador.leerNumero("1250.5")!!, 0.0)
        assertEquals(-3.0, ProtocoloFormValidador.leerNumero(" -3 ")!!, 0.0)
        assertNull(ProtocoloFormValidador.leerNumero(""))
        assertNull(ProtocoloFormValidador.leerNumero("abc"))
    }

    @Test
    fun formulario_completo_no_tiene_errores() {
        assertFalse(ProtocoloFormValidador.validar(valido).hayErrores())
    }

    @Test
    fun detecta_cada_campo_invalido() {
        val e = ProtocoloFormValidador.validar(
            ProtocoloFormState(equipoCodigo = "TR142", valor = "x", observaciones = "o".repeat(301))
        )
        assertEquals("Formato: TR-0142", e.equipoCodigo)
        assertNotNull(e.tipoPrueba)
        assertEquals("Debe ser un número", e.valor)
        assertNotNull(e.unidad)
        assertNotNull(e.tecnico)
        assertNotNull(e.observaciones)
        assertTrue(e.hayErrores())
    }

    @Test
    fun crear_protocolo_nuevo_usa_id_y_fecha_dados() {
        val p = ProtocoloFormValidador.aProtocolo(valido, "SRV-abcdef", 77L)!!
        assertEquals("SRV-abcdef", p.id)
        assertEquals("SRV-ABCDEF", p.folio)
        assertEquals(77L, p.fechaHora)
        assertEquals("Resistencia de aislamiento", p.mediciones.single().parametro)
        assertEquals("REGISTRADO", p.resultado)
    }

    @Test
    fun valor_invalido_no_crea_protocolo() {
        assertNull(ProtocoloFormValidador.aProtocolo(valido.copy(valor = "x"), "id", 1L))
    }

    @Test
    fun editar_ida_y_vuelta_conserva_el_protocolo() {
        val original = Datos.protocolo()
        val f = ProtocoloFormValidador.desdeProtocolo(original)
        assertEquals("1.250,5", f.valor)
        assertEquals(original, ProtocoloFormValidador.aProtocolo(f, "otro-id", 999L))
    }

    @Test
    fun protocolo_sin_mediciones() {
        val p = Datos.protocolo().copy(mediciones = emptyList(), observaciones = "")
        assertEquals("Sin mediciones", p.valorPrincipal())
        assertEquals("", ProtocoloFormValidador.desdeProtocolo(p).valor)
        assertEquals("1.250,5 MΩ", Datos.protocolo().valorPrincipal())
    }
}
