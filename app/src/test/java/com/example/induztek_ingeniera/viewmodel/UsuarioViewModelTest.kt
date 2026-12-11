package com.example.induztek_ingeniera.viewmodel

import com.example.induztek_ingeniera.MainDispatcherRule
import com.example.induztek_ingeniera.data.repository.UsuarioRepository
import com.example.induztek_ingeniera.model.PasoRecuperacion
import com.example.induztek_ingeniera.model.Rol
import com.example.induztek_ingeniera.model.Usuario
import com.example.induztek_ingeniera.model.UsuarioValidador
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Cuentas de usuario: el repositorio (Room + DataStore) se simula con MockK. */
class UsuarioViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<UsuarioRepository>(relaxed = true)
    private val ana = Usuario(1, "Ana Rojas", "ana@induztek.cl", UsuarioValidador.preguntas.first(), Rol.TECNICO)
    private val admin = Usuario(9, "Admin", "admin@induztek.cl", "p", Rol.ADMIN)

    private fun crearVm(conSesion: Usuario? = null): UsuarioViewModel {
        coEvery { repo.usuarioConSesion() } returns conSesion
        every { repo.observarUsuarios() } returns flowOf(listOf(ana, admin))
        return UsuarioViewModel(repo)
    }

    @Test
    fun al_abrir_recupera_la_sesion_guardada() {
        val vm = crearVm(conSesion = ana)
        assertFalse(vm.uiState.value.verificandoSesion)
        assertEquals(ana, vm.uiState.value.usuarioActual)
        coVerify { repo.asegurarAdminDemo() }
    }

    @Test
    fun si_falla_la_lectura_pide_iniciar_sesion() {
        coEvery { repo.asegurarAdminDemo() } throws IllegalStateException("BD")
        val vm = crearVm()
        assertNull(vm.uiState.value.usuarioActual)
        assertFalse(vm.uiState.value.verificandoSesion)
    }

    @Test
    fun login_vacio_muestra_errores_sin_llamar_al_repositorio() {
        val vm = crearVm()
        vm.iniciarSesion()
        assertNotNull(vm.uiState.value.errores.email)
        assertNotNull(vm.uiState.value.errores.password)
        coVerify(exactly = 0) { repo.login(any(), any()) }
        vm.onEmailChange("ana@induztek.cl")                       // Al corregir se quita el error
        vm.onPasswordChange("clave")
        assertNull(vm.uiState.value.errores.email)
        assertNull(vm.uiState.value.errores.password)
    }

    @Test
    fun login_correcto_inicia_sesion() {
        val vm = crearVm()
        coEvery { repo.login("ana@induztek.cl", "Medicion2024") } returns Result.success(ana)
        vm.onEmailChange(" ana@induztek.cl ")
        vm.onPasswordChange("Medicion2024")
        vm.iniciarSesion()
        assertEquals(ana, vm.uiState.value.usuarioActual)
        assertEquals("Hola, Ana Rojas", vm.uiState.value.mensaje)
        vm.mensajeMostrado()
        assertNull(vm.uiState.value.mensaje)
    }

    @Test
    fun login_incorrecto_borra_la_contrasena() {
        val vm = crearVm()
        coEvery { repo.login(any(), any()) } returns Result.failure(IllegalArgumentException("Correo o contraseña incorrectos"))
        vm.onEmailChange("ana@induztek.cl")
        vm.onPasswordChange("mala")
        vm.iniciarSesion()
        assertEquals("Correo o contraseña incorrectos", vm.uiState.value.error)
        assertEquals("", vm.uiState.value.password)
        assertFalse(vm.uiState.value.procesando)
    }

    @Test
    fun error_inesperado_en_login_se_muestra() {
        val vm = crearVm()
        coEvery { repo.login(any(), any()) } throws IllegalStateException("BD caída")
        vm.onEmailChange("ana@induztek.cl")
        vm.onPasswordChange("x")
        vm.iniciarSesion()
        assertTrue(vm.uiState.value.error!!.contains("BD caída"))
    }

    private fun UsuarioViewModel.llenarRegistro() {
        onNombreChange("Ana Rojas")
        onEmailChange("ana@induztek.cl")
        onPasswordChange("Medicion2024")
        onConfirmarPasswordChange("Medicion2024")
        onPreguntaChange(UsuarioValidador.preguntas.first())
        onRespuestaChange("Rex")
        onRolChange(Rol.TECNICO)
        onCodigoAdminChange("")
    }

    @Test
    fun registro_incompleto_muestra_errores() {
        val vm = crearVm()
        vm.registrarUsuario()
        assertTrue(vm.uiState.value.errores.hayErrores())
        coVerify(exactly = 0) { repo.registrar(any(), any(), any(), any(), any(), any(), any()) }
    }

    @Test
    fun registro_completo_crea_la_cuenta() {
        val vm = crearVm()
        coEvery { repo.registrar(any(), any(), any(), any(), any(), any(), any()) } returns Result.success(ana)
        vm.llenarRegistro()
        vm.registrarUsuario()
        assertEquals(ana, vm.uiState.value.usuarioActual)
        assertTrue(vm.uiState.value.mensaje!!.startsWith("Cuenta creada como Técnico"))
    }

    @Test
    fun registro_con_correo_repetido_marca_el_correo() {
        val vm = crearVm()
        coEvery { repo.registrar(any(), any(), any(), any(), any(), any(), any()) } returns
                Result.failure(IllegalStateException("Ya existe una cuenta con ese correo"))
        vm.llenarRegistro()
        vm.registrarUsuario()
        assertEquals("Ya existe una cuenta con ese correo", vm.uiState.value.errores.email)
    }

    @Test
    fun recuperar_contrasena_en_dos_pasos() {
        val vm = crearVm()
        vm.buscarPregunta()                                             // Sin correo: error
        assertNotNull(vm.uiState.value.errores.email)

        coEvery { repo.preguntaDe("nadie@induztek.cl") } returns null
        vm.onEmailChange("nadie@induztek.cl")
        vm.buscarPregunta()
        assertEquals("No existe una cuenta con ese correo", vm.uiState.value.error)

        coEvery { repo.preguntaDe("ana@induztek.cl") } returns "¿Mascota?"
        vm.onEmailChange("ana@induztek.cl")
        vm.buscarPregunta()
        assertEquals(PasoRecuperacion.RESPUESTA, vm.uiState.value.pasoRecuperacion)
        assertEquals("¿Mascota?", vm.uiState.value.preguntaEncontrada)

        vm.restablecerPassword()                                        // Campos vacíos
        assertTrue(vm.uiState.value.errores.hayErrores())

        coEvery { repo.restablecerPassword("ana@induztek.cl", "Rex", "Nueva2024") } returns Result.success(Unit)
        vm.onRespuestaChange("Rex")
        vm.onPasswordChange("Nueva2024")
        vm.onConfirmarPasswordChange("Nueva2024")
        vm.restablecerPassword()
        assertTrue(vm.uiState.value.passwordActualizada)
        assertEquals("ana@induztek.cl", vm.uiState.value.email)
        vm.passwordActualizadaVista()
        assertFalse(vm.uiState.value.passwordActualizada)
    }

    @Test
    fun respuesta_incorrecta_y_volver_a_cambiar_correo() {
        val vm = crearVm()
        coEvery { repo.preguntaDe(any()) } returns "¿Mascota?"
        coEvery { repo.restablecerPassword(any(), any(), any()) } returns Result.failure(IllegalArgumentException("La respuesta no es correcta"))
        vm.onEmailChange("ana@induztek.cl")
        vm.buscarPregunta()
        vm.onRespuestaChange("Otra")
        vm.onPasswordChange("Nueva2024")
        vm.onConfirmarPasswordChange("Nueva2024")
        vm.restablecerPassword()
        assertEquals("La respuesta no es correcta", vm.uiState.value.errores.respuestaSeguridad)

        vm.cambiarCorreoRecuperacion()
        assertEquals(PasoRecuperacion.CORREO, vm.uiState.value.pasoRecuperacion)
        assertNull(vm.uiState.value.preguntaEncontrada)
    }

    @Test
    fun admin_cambia_el_rol_de_otro_usuario() {
        val vm = crearVm(conSesion = admin)
        coEvery { repo.cambiarRol(admin, 1, Rol.SUPERVISOR) } returns Result.success(Unit)
        vm.cambiarRol(ana, Rol.SUPERVISOR)
        assertEquals("Ana Rojas ahora es Supervisor", vm.uiState.value.mensaje)

        vm.cambiarRol(ana, Rol.TECNICO)                                 // Mismo rol: no hace nada
        coVerify(exactly = 1) { repo.cambiarRol(any(), any(), any()) }

        coEvery { repo.cambiarRol(admin, 9, Rol.TECNICO) } returns Result.failure(IllegalStateException("No puedes cambiar tu propio rol"))
        vm.cambiarRol(admin, Rol.TECNICO)
        assertEquals("No puedes cambiar tu propio rol", vm.uiState.value.mensaje)
    }

    @Test
    fun cambiar_rol_con_error_inesperado() {
        val vm = crearVm(conSesion = admin)
        coEvery { repo.cambiarRol(any(), any(), any()) } throws IllegalStateException("BD")
        vm.cambiarRol(ana, Rol.SUPERVISOR)
        assertEquals("BD", vm.uiState.value.mensaje)
    }

    @Test
    fun quitar_foto_actualiza_el_usuario() {
        val vm = crearVm(conSesion = ana)
        coEvery { repo.quitarFoto(ana) } returns ana.copy(fotoPath = null)
        vm.quitarFoto()
        assertEquals("Foto de perfil eliminada", vm.uiState.value.mensaje)
        assertFalse(vm.uiState.value.procesando)
    }

    @Test
    fun error_al_quitar_foto_se_informa() {
        val vm = crearVm(conSesion = ana)
        coEvery { repo.quitarFoto(ana) } throws IllegalStateException("sin permiso")
        vm.quitarFoto()
        assertTrue(vm.uiState.value.mensaje!!.contains("sin permiso"))
    }

    @Test
    fun uri_para_camara_con_error_devuelve_null() {
        val vm = crearVm(conSesion = ana)
        every { repo.uriParaCamara() } throws IllegalStateException("sin cámara")
        assertNull(vm.uriParaCamara())
        assertTrue(vm.uiState.value.mensaje!!.contains("sin cámara"))
    }

    @Test
    fun cerrar_sesion_vuelve_al_inicio_aunque_falle_datastore() {
        val vm = crearVm(conSesion = ana)
        coEvery { repo.cerrarSesion() } throws IllegalStateException("DataStore")
        vm.cerrarSesion()
        assertNull(vm.uiState.value.usuarioActual)
        assertEquals("Sesión cerrada", vm.uiState.value.mensaje)
    }

    @Test
    fun cerrar_sesion_normal() {
        val vm = crearVm(conSesion = ana)
        coEvery { repo.cerrarSesion() } just runs
        vm.cerrarSesion()
        assertNull(vm.uiState.value.usuarioActual)
    }

    @Test
    fun limpiar_formulario_conserva_correo_y_sesion() {
        val vm = crearVm(conSesion = ana)
        vm.onNombreChange("x")
        vm.onEmailChange("ana@induztek.cl")
        vm.limpiarFormulario()
        assertEquals("", vm.uiState.value.nombre)
        assertEquals("ana@induztek.cl", vm.uiState.value.email)
        vm.limpiarFormulario(conservarEmail = false)
        assertEquals("", vm.uiState.value.email)
        assertEquals(ana, vm.uiState.value.usuarioActual)
    }
}
