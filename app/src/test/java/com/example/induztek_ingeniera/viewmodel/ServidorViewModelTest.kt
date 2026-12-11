package com.example.induztek_ingeniera.viewmodel

import com.example.induztek_ingeniera.Datos
import com.example.induztek_ingeniera.MainDispatcherRule
import com.example.induztek_ingeniera.data.network.dto.EquipoDto
import com.example.induztek_ingeniera.data.repository.ServidorRepository
import com.example.induztek_ingeniera.model.EquiposUiState
import com.example.induztek_ingeniera.model.SincronizacionUiState
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class ServidorViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<ServidorRepository>()
    private val equipo = EquipoDto(1, "TR-0142", "TRANSFORMADOR", "Marca", "M1", "S1", "Cliente", "Subestación")

    @Test
    fun al_abrir_carga_los_equipos() {
        coEvery { repo.obtenerEquipos() } returns listOf(equipo)
        val vm = ServidorViewModel(repo)
        assertEquals(EquiposUiState.Success(listOf(equipo)), vm.equipos.value)
    }

    @Test
    fun sin_conexion_muestra_error_y_reintentar_funciona() {
        coEvery { repo.obtenerEquipos() } throws IOException("sin red") andThen listOf(equipo)
        val vm = ServidorViewModel(repo)
        assertTrue(vm.equipos.value is EquiposUiState.Error)

        vm.cargarEquipos()
        assertTrue(vm.equipos.value is EquiposUiState.Success)
    }

    @Test
    fun sincronizar_muestra_las_confirmadas() {
        coEvery { repo.obtenerEquipos() } returns emptyList()
        coEvery { repo.sincronizar(any()) } returns 2
        val vm = ServidorViewModel(repo)

        vm.sincronizar(listOf(Datos.prueba(1), Datos.prueba(2)))

        assertEquals(SincronizacionUiState.Exito(2), vm.sincronizacion.value)
        coVerify { repo.sincronizar(match { it.size == 2 }) }
    }

    @Test
    fun sincronizar_con_error_http_muestra_mensaje() {
        coEvery { repo.obtenerEquipos() } returns emptyList()
        coEvery { repo.sincronizar(any()) } throws Datos.errorHttp(500)
        val vm = ServidorViewModel(repo)

        vm.sincronizar(listOf(Datos.prueba()))

        val estado = vm.sincronizacion.value as SincronizacionUiState.Error
        assertTrue(estado.mensaje.contains("500"))
    }
}
