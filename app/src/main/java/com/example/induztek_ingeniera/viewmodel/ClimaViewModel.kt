package com.example.induztek_ingeniera.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.induztek_ingeniera.data.repository.ClimaRepository
import com.example.induztek_ingeniera.model.ClimaUiState
import com.example.induztek_ingeniera.model.SitioTerreno
import com.example.induztek_ingeniera.model.sitiosTerreno
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

/** Consulta la API externa de clima para el sitio elegido. No toca Room ni los microservicios. */
class ClimaViewModel(private val repository: ClimaRepository) : ViewModel() {

    private val _sitio = MutableStateFlow(sitiosTerreno.first())
    val sitio: StateFlow<SitioTerreno> = _sitio.asStateFlow()

    private val _uiState = MutableStateFlow<ClimaUiState>(ClimaUiState.Loading)
    val uiState: StateFlow<ClimaUiState> = _uiState.asStateFlow()

    private var consulta: Job? = null

    init {
        cargar()
    }

    /** Cambia de sitio y consulta su clima. */
    fun elegirSitio(nuevo: SitioTerreno) {
        _sitio.value = nuevo
        cargar()
    }

    fun cargar() {
        consulta?.cancel()                                     // Si cambia de sitio rápido, solo vale la última
        _uiState.value = ClimaUiState.Loading
        consulta = viewModelScope.launch {
            try {
                _uiState.value = ClimaUiState.Success(repository.climaEn(_sitio.value))
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: IOException) {
                _uiState.value = ClimaUiState.Error("Sin internet: no se pudo consultar el clima.")
            } catch (e: Exception) {
                _uiState.value = ClimaUiState.Error("No se pudo obtener el clima: ${e.message ?: "error desconocido"}")
            }
        }
    }
}
