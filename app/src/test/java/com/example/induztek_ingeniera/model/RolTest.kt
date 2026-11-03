package com.example.induztek_ingeniera.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas unitarias de los roles: quién puede hacer qué y cómo se asigna el rol. */
class RolTest {

    @Test
    fun codigoAdmin_correcto_creaAdmin() {
        assertTrue(UsuarioValidador.esCodigoAdmin("induztek-2026 "))      // Sin importar mayúsculas ni espacios
        assertEquals(Rol.ADMIN, UsuarioValidador.rolParaNuevaCuenta("INDUZTEK-2026", null))
    }

    @Test
    fun sinCodigo_nadiePuedeSerAdmin() {
        assertEquals(Rol.SUPERVISOR, UsuarioValidador.rolParaNuevaCuenta("", Rol.SUPERVISOR))
        assertEquals(Rol.TECNICO, UsuarioValidador.rolParaNuevaCuenta("", Rol.ADMIN))
        assertEquals(Rol.TECNICO, UsuarioValidador.rolParaNuevaCuenta("CODIGO-FALSO", Rol.ADMIN))
        assertNotNull(UsuarioValidador.validarCodigoAdmin("CODIGO-FALSO"))
        assertNull(UsuarioValidador.validarCodigoAdmin(""))
    }

    @Test
    fun registro_exigeRol_salvoConCodigoAdmin() {
        val base = UsuarioUiState()
        assertNotNull(UsuarioValidador.validarRol(base))
        assertNull(UsuarioValidador.validarRol(base.copy(rol = Rol.TECNICO)))
        assertNotNull(UsuarioValidador.validarRol(base.copy(rol = Rol.ADMIN)))
        assertNull(UsuarioValidador.validarRol(base.copy(codigoAdmin = "INDUZTEK-2026")))
    }

    @Test
    fun permisos_porRol() {
        assertFalse(Rol.TECNICO.puedeComparar)
        assertFalse(Rol.TECNICO.puedeVerTodasLasPruebas)
        assertTrue(Rol.SUPERVISOR.puedeComparar)
        assertFalse(Rol.SUPERVISOR.puedeGestionarUsuarios)
        assertTrue(Rol.ADMIN.puedeGestionarUsuarios)
        assertEquals(Rol.TECNICO, Rol.desde("desconocido"))
    }

    @Test
    fun tecnico_veSoloSusPruebas_supervisorVeTodas() {
        fun prueba(id: Long, email: String) = Prueba(
            id = id, tipoEquipo = "Transformador", codigoEquipo = "TR-01", tipoPrueba = "Aislamiento",
            instalacion = "Subestación Norte", valorMedicion = 1.0, unidadMedicion = "MΩ", registradoPorEmail = email
        )
        val lista = listOf(prueba(1, "tecnico@ejemplo.cl"), prueba(2, "otro@ejemplo.cl"))
        val tecnico = PruebaUiState(pruebas = lista, emailUsuario = "tecnico@ejemplo.cl", verTodas = false)
        assertEquals(listOf(1L), tecnico.pruebasVisibles().map { it.id })
        assertEquals(2, tecnico.copy(verTodas = true).pruebasVisibles().size)
    }

    @Test
    fun autorTexto_incluyeRol() {
        val p = Prueba(tipoEquipo = "Relé", codigoEquipo = "RP-01", tipoPrueba = "Tiempo", instalacion = "Planta",
            valorMedicion = 20.0, unidadMedicion = "ms", registradoPor = "Técnico Prueba", rolRegistro = "SUPERVISOR")
        assertEquals("Técnico Prueba (Supervisor)", p.autorTexto())
        assertEquals("", p.copy(registradoPor = "").autorTexto())
    }
}
