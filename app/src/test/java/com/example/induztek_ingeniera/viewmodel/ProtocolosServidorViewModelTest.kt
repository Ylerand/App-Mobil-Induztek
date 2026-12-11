package com.example.induztek_ingeniera.viewmodel

import com.example.induztek_ingeniera.Datos
import com.example.induztek_ingeniera.MainDispatcherRule
import com.example.induztek_ingeniera.data.network.dto.ProtocoloDto
import com.example.induztek_ingeniera.data.repository.ServidorRepository
import com.example.induztek_ingeniera.model.ProtocolosUiState
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.slot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

/** CRUD contra el microservicio: el repositorio se simula con MockK. */
class ProtocolosServidorViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<ServidorRepository>()
    private val existente = Datos.protocolo()

    private fun crearVm(): ProtocolosServidorViewModel {
        coEvery { repo.listarProtocolos() } returns listOf(existente)
        return ProtocolosServidorViewModel(repo, generarId = { "SRV-abc123" }, reloj = { 5_000L })
    }

    /** Llena el formulario abierto con datos válidos. */
    private fun ProtocolosServidorViewModel.llenar() {
        onEquipoChange("tr-0187")
        onTipoPruebaChange("Resistencia de contacto")
        onValorChange("35,5")
        onUnidadChange("µΩ")
        onObservacionesChange("Medición de prueba")
    }

    @Test
    fun al_abrir_lista_los_protocolos_del_servidor() {
        val vm = crearVm()
        assertEquals(ProtocolosUiState.Success(listOf(existente)), vm.protocolos.value)
    }

    @Test
    fun sin_conexion_muestra_error() {
        coEvery { repo.listarProtocolos() } throws IOException("sin red")
        val vm = ProtocolosServidorViewModel(repo)
        assertTrue(vm.protocolos.value is ProtocolosUiState.Error)
    }

    @Test
    fun nuevo_abre_el_formulario_con_el_tecnico_y_cerrar_lo_oculta() {
        val vm = crearVm()
        vm.nuevo("Ana Rojas")
        assertEquals("Ana Rojas", vm.formulario.value?.tecnico)
        assertFalse(vm.formulario.value!!.esEdicion)
        vm.cerrarFormulario()
        assertNull(vm.formulario.value)
    }

    @Test
    fun guardar_con_campos_vacios_muestra_errores_y_no_llama_al_servidor() {
        val vm = crearVm()
        vm.nuevo("")
        vm.guardar()
        val errores = vm.formulario.value!!.errores
        assertNotNull(errores.equipoCodigo)
        assertNotNull(errores.valor)
        assertNotNull(errores.tecnico)
        coVerify(exactly = 0) { repo.crearProtocolo(any()) }
    }

    @Test
    fun con_errores_visibles_se_revalida_al_escribir() {
        val vm = crearVm()
        vm.nuevo("Ana")
        vm.guardar()                                                 // Muestra errores
        vm.onEquipoChange("TR-0142")
        assertNull(vm.formulario.value!!.errores.equipoCodigo)       // Se corrigió al escribir
        assertNotNull(vm.formulario.value!!.errores.valor)           // Los demás siguen
    }

    @Test
    fun valor_solo_acepta_numeros() {
        val vm = crearVm()
        vm.nuevo("Ana")
        vm.onValorChange("12a,5")
        assertEquals("12,5", vm.formulario.value!!.valor)
    }

    @Test
    fun crear_envia_post_cierra_el_formulario_y_recarga() {
        val vm = crearVm()
        val enviado = slot<ProtocoloDto>()
        coEvery { repo.crearProtocolo(capture(enviado)) } answers { enviado.captured }

        vm.nuevo("Ana Rojas")
        vm.llenar()
        vm.guardar()

        assertEquals("SRV-abc123", enviado.captured.id)
        assertEquals("TR-0187", enviado.captured.equipoCodigo)       // Se guarda en mayúsculas
        assertEquals(35.5, enviado.captured.mediciones.single().valor, 0.0)
        assertEquals(5_000L, enviado.captured.fechaHora)
        assertNull(vm.formulario.value)
        assertEquals("Protocolo creado en el servidor", vm.mensaje.value)
        assertFalse(vm.operando.value)
        coVerify(exactly = 2) { repo.listarProtocolos() }            // Al abrir y después de crear
    }

    @Test
    fun editar_envia_put_conservando_id_y_datos_ocultos() {
        val vm = crearVm()
        val enviado = slot<ProtocoloDto>()
        coEvery { repo.actualizarProtocolo(capture(enviado)) } answers { enviado.captured }

        vm.editar(existente)
        assertTrue(vm.formulario.value!!.esEdicion)
        vm.onValorChange("1300")
        vm.guardar()

        with(enviado.captured) {
            assertEquals(existente.id, id)
            assertEquals(existente.folio, folio)
            assertEquals(existente.instrumento, instrumento)
            assertEquals(1300.0, mediciones[0].valor, 0.0)
            assertEquals(2, mediciones.size)                          // La segunda medición no se pierde
        }
        assertEquals("Protocolo actualizado en el servidor", vm.mensaje.value)
    }

    @Test
    fun si_falla_al_guardar_el_formulario_sigue_abierto() {
        val vm = crearVm()
        coEvery { repo.crearProtocolo(any()) } throws Datos.errorHttp(409)
        vm.nuevo("Ana")
        vm.llenar()
        vm.guardar()

        assertNotNull(vm.formulario.value)
        assertEquals("Ya existe un registro con ese identificador.", vm.mensaje.value)
        assertFalse(vm.operando.value)
    }

    @Test
    fun eliminar_llama_delete_y_recarga() {
        val vm = crearVm()
        coEvery { repo.eliminarProtocolo("SRV-1") } just runs
        coEvery { repo.listarProtocolos() } returns emptyList()

        vm.eliminar("SRV-1")

        coVerify { repo.eliminarProtocolo("SRV-1") }
        assertEquals(ProtocolosUiState.Success(emptyList()), vm.protocolos.value)
        assertEquals("Protocolo eliminado del servidor", vm.mensaje.value)
        vm.mensajeMostrado()
        assertNull(vm.mensaje.value)
    }

    @Test
    fun eliminar_inexistente_muestra_mensaje() {
        val vm = crearVm()
        coEvery { repo.eliminarProtocolo("x") } throws Datos.errorHttp(404)
        vm.eliminar("x")
        assertEquals("El registro ya no existe en el servidor.", vm.mensaje.value)
    }

    @Test
    fun guardar_sin_formulario_abierto_no_hace_nada() {
        val vm = crearVm()
        vm.guardar()
        coVerify(exactly = 0) { repo.crearProtocolo(any()) }
    }
}
