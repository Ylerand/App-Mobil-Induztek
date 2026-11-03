package com.example.induztek_ingeniera.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas unitarias de las reglas de cuenta y de la protección de contraseñas. */
class UsuarioValidadorTest {

    private val registroValido = UsuarioUiState(
        nombre = "Técnico Prueba",
        email = "tecnico@ejemplo.cl",
        password = "Medicion2024",
        confirmarPassword = "Medicion2024",
        preguntaSeguridad = UsuarioValidador.preguntas.first(),
        respuestaSeguridad = "Rex",
        rol = Rol.TECNICO
    )

    @Test
    fun registroCompleto_noTieneErrores() {
        assertFalse(UsuarioValidador.validarRegistro(registroValido).hayErrores())
    }

    @Test
    fun email_invalido_tieneError() {
        assertNotNull(UsuarioValidador.validarEmail("tecnico@"))
        assertNotNull(UsuarioValidador.validarEmail(""))
        assertNull(UsuarioValidador.validarEmail("  tecnico@ejemplo.cl "))
    }

    @Test
    fun password_debeTenerLetrasNumerosYLargo() {
        assertNotNull(UsuarioValidador.validarPasswordNueva("abc123"))        // Corta
        assertNotNull(UsuarioValidador.validarPasswordNueva("solamenteletras"))
        assertNotNull(UsuarioValidador.validarPasswordNueva("12345678"))
        assertNotNull(UsuarioValidador.validarPasswordNueva("clave 1234"))   // Con espacio
        assertNull(UsuarioValidador.validarPasswordNueva("Medicion2024"))
    }

    @Test
    fun confirmacion_distinta_tieneError() {
        val errores = UsuarioValidador.validarRegistro(registroValido.copy(confirmarPassword = "Otra2024"))
        assertEquals("Las contraseñas no coinciden", errores.confirmarPassword)
    }

    @Test
    fun nombre_conNumeros_tieneError() {
        assertNotNull(UsuarioValidador.validarNombre("Juan 2"))
        assertNotNull(UsuarioValidador.validarNombre("Jo"))
    }

    @Test
    fun hash_coincideSoloConLaMismaClave() {
        val sal = UsuarioValidador.generarSal()
        val hash = UsuarioValidador.hashear("Medicion2024", sal)
        assertNotEquals("Medicion2024", hash)                               // No se guarda en texto plano
        assertTrue(UsuarioValidador.coincide("Medicion2024", sal, hash))
        assertFalse(UsuarioValidador.coincide("medicion2024", sal, hash))
    }

    @Test
    fun sal_distinta_daHashDistinto() {
        val sal1 = UsuarioValidador.generarSal()
        val sal2 = UsuarioValidador.generarSal()
        assertNotEquals(sal1, sal2)
        assertNotEquals(UsuarioValidador.hashear("Medicion2024", sal1), UsuarioValidador.hashear("Medicion2024", sal2))
    }

    @Test
    fun normalizacion_deCorreoYRespuesta() {
        assertEquals("tecnico@ejemplo.cl", UsuarioValidador.normalizarEmail("  Tecnico@Ejemplo.CL "))
        assertEquals("san pedro", UsuarioValidador.normalizarRespuesta("  San   PEDRO "))
    }

    @Test
    fun crearPrueba_guardaQuienLaRegistro() {
        val estado = PruebaUiState(
            tipoEquipo = "Transformador", codigoEquipo = "tr-01", tipoPrueba = "Resistencia de aislamiento",
            instalacion = "Subestación Norte", valorMedicion = "1200", unidadMedicion = "MΩ"
        )
        val prueba = PruebaValidador.crearPrueba(estado, registradoPor = "Técnico Prueba", fechaHora = 1L)!!
        assertEquals("Técnico Prueba", prueba.registradoPor)
    }
}
