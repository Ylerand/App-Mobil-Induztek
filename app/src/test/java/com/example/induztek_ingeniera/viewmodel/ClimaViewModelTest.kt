package com.example.induztek_ingeniera.viewmodel

import com.example.induztek_ingeniera.MainDispatcherRule
import com.example.induztek_ingeniera.data.repository.ClimaRepository
import com.example.induztek_ingeniera.model.Clima
import com.example.induztek_ingeniera.model.ClimaUiState
import com.example.induztek_ingeniera.model.sitiosTerreno
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

/** API externa de clima: el repositorio se simula con MockK. */
class ClimaViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<ClimaRepository>()
    private fun clima(i: Int) = Clima(sitiosTerreno[i], 20.0, 50, 10.0, 0, "2026-11-26T12:00")

    @Test
    fun al_abrir_consulta_el_primer_sitio() {
        coEvery { repo.climaEn(sitiosTerreno[0]) } returns clima(0)
        val vm = ClimaViewModel(repo)
        assertEquals(ClimaUiState.Success(clima(0)), vm.uiState.value)
    }

    @Test
    fun elegir_sitio_consulta_ese_sitio() {
        coEvery { repo.climaEn(any()) } answers { clima(sitiosTerreno.indexOf(firstArg())) }
        val vm = ClimaViewModel(repo)

        vm.elegirSitio(sitiosTerreno[3])

        assertEquals(sitiosTerreno[3], vm.sitio.value)
        assertEquals(ClimaUiState.Success(clima(3)), vm.uiState.value)
        coVerify { repo.climaEn(sitiosTerreno[3]) }
    }

    @Test
    fun sin_internet_muestra_error_claro() {
        coEvery { repo.climaEn(any()) } throws IOException("sin red")
        val vm = ClimaViewModel(repo)
        assertEquals(ClimaUiState.Error("Sin internet: no se pudo consultar el clima."), vm.uiState.value)
    }

    @Test
    fun respuesta_invalida_muestra_error() {
        coEvery { repo.climaEn(any()) } throws IllegalStateException("La API de clima no devolvió datos")
        val vm = ClimaViewModel(repo)
        assertTrue((vm.uiState.value as ClimaUiState.Error).mensaje.contains("no devolvió datos"))
    }
}
