package com.example.induztek_ingeniera.model

import com.example.induztek_ingeniera.Datos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Reglas del modo edición: llenar el formulario, aplicar cambios y permisos por rol. */
class PruebaEdicionTest {

    @Test
    fun llenarFormulario_copia_los_datos_y_marca_la_edicion() {
        val prueba = Datos.prueba(id = 12, valor = 4.8).copy(observaciones = "Sin novedad")
        val estado = PruebaValidador.llenarFormulario(PruebaUiState(), prueba)
        assertEquals(12L, estado.editandoId)
        assertTrue(estado.esEdicion)
        assertEquals("Transformador", estado.tipoEquipo)
        assertEquals("4,8", estado.valorMedicion)
        assertEquals("MΩ", estado.unidadMedicion)
        assertEquals("Sin novedad", estado.observaciones)
        assertFalse(estado.errores.hayErrores())
    }

    @Test
    fun textoEditable_no_pierde_decimales_ni_usa_notacion_cientifica() {
        assertEquals("1250,5", PruebaValidador.textoEditable(1250.5))
        assertEquals("0,00012", PruebaValidador.textoEditable(0.00012))
        assertEquals("100", PruebaValidador.textoEditable(100.0))
        assertEquals("-3,25", PruebaValidador.textoEditable(-3.25))
        // Lo que se muestra se vuelve a leer igual al guardar
        assertEquals(1250.5, PruebaValidador.convertirMedicion(PruebaValidador.textoEditable(1250.5))!!, 0.0)
    }

    @Test
    fun aplicarCambios_conserva_id_fecha_y_autor() {
        val original = Datos.prueba(id = 3, valor = 5.0, fecha = 9_000)
        val editado = PruebaValidador.llenarFormulario(PruebaUiState(), original)
            .copy(valorMedicion = "6,5", codigoEquipo = "tr-0142 ")
        val resultado = PruebaValidador.aplicarCambios(editado, original)!!
        assertEquals(3L, resultado.id)
        assertEquals(9_000L, resultado.fechaHora)
        assertEquals("Ana Rojas", resultado.registradoPor)
        assertEquals("ana@induztek.cl", resultado.registradoPorEmail)
        assertEquals("TECNICO", resultado.rolRegistro)
        assertEquals(6.5, resultado.valorMedicion, 0.0)
        assertEquals("TR-0142", resultado.codigoEquipo)               // Se normaliza igual que al crear
    }

    @Test
    fun aplicarCambios_con_errores_devuelve_null() {
        val original = Datos.prueba()
        val editado = PruebaValidador.llenarFormulario(PruebaUiState(), original).copy(valorMedicion = "abc")
        assertNull(PruebaValidador.aplicarCambios(editado, original))
    }

    @Test
    fun puedeModificar_tecnico_solo_las_suyas_supervisor_todas() {
        val mia = Datos.prueba(1)
        val ajena = Datos.prueba(2).copy(registradoPorEmail = "otro@induztek.cl")
        val tecnico = PruebaUiState(emailUsuario = "ANA@induztek.cl", verTodas = false)
        assertTrue(tecnico.puedeModificar(mia))                        // Sin distinguir mayúsculas
        assertFalse(tecnico.puedeModificar(ajena))
        val supervisor = tecnico.copy(verTodas = true)
        assertTrue(supervisor.puedeModificar(ajena))
    }
}
