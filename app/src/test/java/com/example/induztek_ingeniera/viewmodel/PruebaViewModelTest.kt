package com.example.induztek_ingeniera.viewmodel

import com.example.induztek_ingeniera.Datos
import com.example.induztek_ingeniera.MainDispatcherRule
import com.example.induztek_ingeniera.data.repository.PruebaRepository
import com.example.induztek_ingeniera.model.Prueba
import com.example.induztek_ingeniera.model.Rol
import com.example.induztek_ingeniera.model.Usuario
import com.example.induztek_ingeniera.model.pruebasVisibles
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Formulario, historial y comparación de pruebas locales (Room simulado con MockK). */
class PruebaViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<PruebaRepository>()
    private val tabla = MutableStateFlow<List<Prueba>>(emptyList())        // Simula la tabla de Room
    private val tecnico = Usuario(1, "Ana Rojas", "ana@induztek.cl", "p", Rol.TECNICO)

    private fun crearVm(): PruebaViewModel {
        every { repo.observarPruebas() } returns tabla
        return PruebaViewModel(repo)
    }

    private fun PruebaViewModel.llenar() {
        onTipoEquipoChange("Transformador")
        onCodigoEquipoChange("tr-0142")
        onTipoPruebaChange("Resistencia de aislamiento")
        onInstalacionChange("Subestación Norte")
        onValorMedicionChange("4,8")
        onUnidadMedicionChange("MΩ")
        onObservacionesChange("Sin novedad")
    }

    @Test
    fun carga_el_historial_y_se_actualiza_solo() {
        val vm = crearVm()
        assertFalse(vm.uiState.value.cargando)
        tabla.value = listOf(Datos.prueba(1))
        assertEquals(1, vm.uiState.value.pruebas.size)
        assertEquals(1L, vm.buscarPrueba(1)?.id)
        assertNull(vm.buscarPrueba(99))
    }

    @Test
    fun error_al_leer_room_muestra_mensaje() {
        every { repo.observarPruebas() } returns flow { throw IllegalStateException("disco lleno") }
        val vm = PruebaViewModel(repo)
        assertTrue(vm.uiState.value.error!!.contains("disco lleno"))
        assertFalse(vm.uiState.value.cargando)
    }

    @Test
    fun tecnico_ve_solo_sus_pruebas_y_supervisor_todas() {
        val vm = crearVm()
        tabla.value = listOf(Datos.prueba(1), Datos.prueba(2).copy(registradoPorEmail = "otro@induztek.cl"))
        vm.establecerUsuario(tecnico)
        assertEquals(1, vm.uiState.value.pruebasVisibles().size)
        vm.establecerUsuario(tecnico.copy(rol = Rol.SUPERVISOR))
        assertEquals(2, vm.uiState.value.pruebasVisibles().size)
    }

    @Test
    fun valor_filtra_letras_y_errores_aparecen_solo_en_campos_tocados() {
        val vm = crearVm()
        vm.onValorMedicionChange("4a,8")
        assertEquals("4,8", vm.uiState.value.valorMedicion)
        vm.onCodigoEquipoChange("T")
        assertNotNull(vm.uiState.value.errores.codigoEquipo)        // Campo tocado y corto
        assertNull(vm.uiState.value.errores.instalacion)            // Aún no se toca
    }

    @Test
    fun guardar_incompleto_marca_errores_y_no_guarda() {
        val vm = crearVm()
        vm.guardarPrueba(tecnico)
        assertEquals("Revisa los campos marcados en rojo", vm.uiState.value.mensaje)
        assertTrue(vm.uiState.value.errores.hayErrores())
        coVerify(exactly = 0) { repo.guardar(any()) }
        vm.mensajeMostrado()
        assertNull(vm.uiState.value.mensaje)
    }

    @Test
    fun guardar_valido_guarda_a_nombre_del_tecnico_y_limpia() {
        val vm = crearVm()
        val guardada = slot<Prueba>()
        coEvery { repo.guardar(capture(guardada)) } returns 10L
        vm.establecerUsuario(tecnico)
        vm.llenar()

        vm.guardarPrueba(tecnico)

        assertEquals("TR-0142", guardada.captured.codigoEquipo)
        assertEquals(4.8, guardada.captured.valorMedicion, 0.0)
        assertEquals("Ana Rojas", guardada.captured.registradoPor)
        assertEquals("TECNICO", guardada.captured.rolRegistro)
        assertEquals(10L, vm.uiState.value.registroIdGuardado)
        assertEquals("", vm.uiState.value.codigoEquipo)              // Formulario limpio
        assertEquals("ana@induztek.cl", vm.uiState.value.emailUsuario)

        vm.registroNavegado()
        assertNull(vm.uiState.value.registroIdGuardado)
    }

    @Test
    fun error_al_guardar_muestra_mensaje() {
        val vm = crearVm()
        coEvery { repo.guardar(any()) } throws IllegalStateException("BD bloqueada")
        vm.llenar()
        vm.guardarPrueba(null)
        // El fallo se avisa en el Snackbar (mensaje) y no reemplaza la lista por la pantalla de error
        assertTrue(vm.uiState.value.mensaje!!.contains("BD bloqueada"))
        assertNull(vm.uiState.value.error)
        assertFalse(vm.uiState.value.guardando)
    }

    @Test
    fun limpiar_formulario_conserva_la_lista() {
        val vm = crearVm()
        tabla.value = listOf(Datos.prueba(1))
        vm.llenar()
        vm.limpiarFormulario()
        assertEquals("", vm.uiState.value.tipoEquipo)
        assertEquals(1, vm.uiState.value.pruebas.size)
    }

    @Test
    fun compara_con_la_prueba_anterior_del_mismo_equipo() {
        val vm = crearVm()
        val anterior = Datos.prueba(1, valor = 5.0, fecha = 1_000)
        val actual = Datos.prueba(2, valor = 4.0, fecha = 2_000)
        val otroEquipo = Datos.prueba(3, fecha = 500).copy(codigoEquipo = "RP-0031")
        tabla.value = listOf(actual, anterior, otroEquipo)

        assertEquals(listOf(anterior), vm.opcionesAnteriores(actual))
        val c = vm.comparar(2, 1)!!
        assertEquals(-1.0, c.diferencia, 0.0)
        assertNull(vm.comparar(2, 3))                                // Distinto equipo
        assertNull(vm.comparar(2, 99))                               // No existe
    }

    // ----------------- EDITAR -----------------

    @Test
    fun editar_llena_el_formulario_y_guarda_conservando_id_fecha_y_autor() {
        val vm = crearVm()
        val original = Datos.prueba(5, valor = 1250.5, fecha = 7_000)
        tabla.value = listOf(original)
        vm.establecerUsuario(tecnico)
        val editada = slot<Prueba>()
        coEvery { repo.actualizar(capture(editada)) } returns true

        vm.cargarParaEditar(5)
        assertTrue(vm.uiState.value.esEdicion)
        assertEquals("TR-0142", vm.uiState.value.codigoEquipo)
        assertEquals("1250,5", vm.uiState.value.valorMedicion)        // Sin separador de miles

        vm.onValorMedicionChange("1300,2")
        vm.onObservacionesChange("Corregido")
        vm.guardarPrueba(tecnico.copy(nombre = "Otra persona"))       // El autor NO cambia al editar

        assertEquals(5L, editada.captured.id)
        assertEquals(1300.2, editada.captured.valorMedicion, 0.0)
        assertEquals(7_000L, editada.captured.fechaHora)
        assertEquals("Ana Rojas", editada.captured.registradoPor)
        assertEquals("Corregido", editada.captured.observaciones)
        coVerify(exactly = 0) { repo.guardar(any()) }                 // Actualiza, no inserta otra
        assertEquals(5L, vm.uiState.value.registroIdGuardado)
        assertEquals("Cambios guardados", vm.uiState.value.mensaje)
        assertFalse(vm.uiState.value.esEdicion)                        // Formulario limpio
    }

    @Test
    fun editar_con_errores_no_actualiza() {
        val vm = crearVm()
        tabla.value = listOf(Datos.prueba(5))
        vm.cargarParaEditar(5)
        vm.onValorMedicionChange("")
        vm.guardarPrueba(tecnico)
        assertNotNull(vm.uiState.value.errores.valorMedicion)
        assertTrue(vm.uiState.value.esEdicion)                         // Sigue editando
        coVerify(exactly = 0) { repo.actualizar(any()) }
    }

    @Test
    fun editar_una_prueba_que_ya_no_existe_avisa() {
        val vm = crearVm()
        tabla.value = listOf(Datos.prueba(5))
        coEvery { repo.actualizar(any()) } returns false
        vm.cargarParaEditar(5)
        vm.guardarPrueba(tecnico)
        assertEquals("La prueba ya no existe en el teléfono", vm.uiState.value.mensaje)
        assertNull(vm.uiState.value.registroIdGuardado)
    }

    @Test
    fun error_al_actualizar_mantiene_la_edicion() {
        val vm = crearVm()
        tabla.value = listOf(Datos.prueba(5))
        coEvery { repo.actualizar(any()) } throws IllegalStateException("BD bloqueada")
        vm.cargarParaEditar(5)
        vm.guardarPrueba(tecnico)
        assertTrue(vm.uiState.value.mensaje!!.contains("BD bloqueada"))
        assertTrue(vm.uiState.value.esEdicion)                         // No pierde lo escrito
        assertFalse(vm.uiState.value.guardando)
    }

    @Test
    fun tecnico_no_puede_editar_pruebas_de_otro() {
        val vm = crearVm()
        tabla.value = listOf(Datos.prueba(8).copy(registradoPorEmail = "otro@induztek.cl"))
        vm.establecerUsuario(tecnico)
        vm.cargarParaEditar(8)
        assertFalse(vm.uiState.value.esEdicion)
        assertEquals("Solo puedes editar tus propias pruebas", vm.uiState.value.mensaje)
        vm.cargarParaEditar(99)                                        // No existe
        assertEquals("No se encontró la prueba a editar", vm.uiState.value.mensaje)
    }

    @Test
    fun cargar_para_editar_dos_veces_no_borra_lo_escrito() {
        val vm = crearVm()
        tabla.value = listOf(Datos.prueba(5))
        vm.cargarParaEditar(5)
        vm.onInstalacionChange("Subestación Sur")
        vm.cargarParaEditar(5)                                         // Ej: al girar el teléfono
        assertEquals("Subestación Sur", vm.uiState.value.instalacion)
    }

    @Test
    fun registrar_nueva_sale_del_modo_edicion() {
        val vm = crearVm()
        tabla.value = listOf(Datos.prueba(5))
        vm.cargarParaEditar(5)
        vm.prepararNuevaPrueba()
        assertFalse(vm.uiState.value.esEdicion)
        assertEquals("", vm.uiState.value.codigoEquipo)
        // Si NO estaba editando, conserva el borrador de la prueba nueva
        vm.onCodigoEquipoChange("CB-0055")
        vm.prepararNuevaPrueba()
        assertEquals("CB-0055", vm.uiState.value.codigoEquipo)
    }

    // ----------------- ELIMINAR -----------------

    @Test
    fun eliminar_borra_y_deshacer_la_restaura() {
        val vm = crearVm()
        val prueba = Datos.prueba(3)
        tabla.value = listOf(prueba)
        vm.establecerUsuario(tecnico)
        coEvery { repo.eliminar(prueba) } returns true
        coEvery { repo.guardar(prueba) } returns 3L

        vm.eliminarPrueba(prueba)
        assertEquals("Prueba TR-0142 eliminada", vm.uiState.value.mensaje)
        assertEquals(prueba, vm.uiState.value.ultimaEliminada)        // El Snackbar ofrece "Deshacer"

        vm.deshacerEliminacion()
        coVerify(exactly = 1) { repo.guardar(prueba) }                // Vuelve con el mismo id
        assertNull(vm.uiState.value.ultimaEliminada)
        assertEquals("Prueba restaurada", vm.uiState.value.mensaje)
    }

    @Test
    fun al_cerrar_el_aviso_ya_no_se_puede_deshacer() {
        val vm = crearVm()
        val prueba = Datos.prueba(3)
        coEvery { repo.eliminar(prueba) } returns true
        vm.eliminarPrueba(prueba)
        vm.mensajeMostrado()
        assertNull(vm.uiState.value.ultimaEliminada)
        vm.deshacerEliminacion()                                       // No hace nada
        coVerify(exactly = 0) { repo.guardar(any()) }
    }

    @Test
    fun eliminar_la_prueba_en_edicion_limpia_el_formulario() {
        val vm = crearVm()
        val prueba = Datos.prueba(4)
        tabla.value = listOf(prueba)
        coEvery { repo.eliminar(prueba) } returns true
        vm.cargarParaEditar(4)
        vm.eliminarPrueba(prueba)
        assertFalse(vm.uiState.value.esEdicion)
    }

    @Test
    fun tecnico_no_puede_eliminar_pruebas_de_otro() {
        val vm = crearVm()
        val ajena = Datos.prueba(9).copy(registradoPorEmail = "otro@induztek.cl")
        vm.establecerUsuario(tecnico)
        vm.eliminarPrueba(ajena)
        assertEquals("Solo puedes eliminar tus propias pruebas", vm.uiState.value.mensaje)
        coVerify(exactly = 0) { repo.eliminar(any()) }
        // El supervisor sí puede
        coEvery { repo.eliminar(ajena) } returns true
        vm.establecerUsuario(tecnico.copy(rol = Rol.SUPERVISOR))
        vm.eliminarPrueba(ajena)
        coVerify(exactly = 1) { repo.eliminar(ajena) }
    }

    @Test
    fun errores_al_eliminar_se_avisan() {
        val vm = crearVm()
        val prueba = Datos.prueba(3)
        coEvery { repo.eliminar(prueba) } returns false
        vm.eliminarPrueba(prueba)
        assertEquals("La prueba ya no existe en el teléfono", vm.uiState.value.mensaje)
        assertNull(vm.uiState.value.ultimaEliminada)

        coEvery { repo.eliminar(prueba) } throws IllegalStateException("disco lleno")
        vm.eliminarPrueba(prueba)
        assertTrue(vm.uiState.value.mensaje!!.contains("disco lleno"))
    }

    @Test
    fun error_al_deshacer_se_avisa() {
        val vm = crearVm()
        val prueba = Datos.prueba(3)
        coEvery { repo.eliminar(prueba) } returns true
        coEvery { repo.guardar(prueba) } throws IllegalStateException("id repetido")
        vm.eliminarPrueba(prueba)
        vm.deshacerEliminacion()
        assertTrue(vm.uiState.value.mensaje!!.contains("id repetido"))
    }
}
