package com.example.induztek_ingeniera.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.induztek_ingeniera.data.repository.ServidorRepository
import com.example.induztek_ingeniera.model.EquiposUiState
import com.example.induztek_ingeniera.model.Prueba
import com.example.induztek_ingeniera.model.SincronizacionUiState
import com.example.induztek_ingeniera.model.mensajeErrorRed
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** PASO 4 (Retrofit): llama al servidor dentro de corrutinas (viewModelScope) y expone el estado a la pantalla. */
class ServidorViewModel(private val repository: ServidorRepository) : ViewModel() {

    private val _equipos = MutableStateFlow<EquiposUiState>(EquiposUiState.Loading)
    val equipos: StateFlow<EquiposUiState> = _equipos.asStateFlow()

    private val _sincronizacion = MutableStateFlow<SincronizacionUiState>(SincronizacionUiState.Inactivo)
    val sincronizacion: StateFlow<SincronizacionUiState> = _sincronizacion.asStateFlow()

    init {
        cargarEquipos()                                           // Al abrir la pantalla se consulta el servidor
    }

    /** GET /api/equipos */
    fun cargarEquipos() {
        _equipos.value = EquiposUiState.Loading
        viewModelScope.launch {
            try {
                _equipos.value = EquiposUiState.Success(repository.obtenerEquipos())
            } catch (ce: CancellationException) {
                throw ce                                          // La corrutina se canceló: no es un error
            } catch (e: Exception) {
                _equipos.value = EquiposUiState.Error(mensajeErrorRed(e))
            }
        }
    }

    /** POST /api/protocolos/sync con las pruebas guardadas en Room. */
    fun sincronizar(pruebas: List<Prueba>) {
        if (_sincronizacion.value == SincronizacionUiState.Enviando) return   // Evita doble click
        _sincronizacion.value = SincronizacionUiState.Enviando
        viewModelScope.launch {
            try {
                _sincronizacion.value = SincronizacionUiState.Exito(repository.sincronizar(pruebas))
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                _sincronizacion.value = SincronizacionUiState.Error(mensajeErrorRed(e))
            }
        }
    }
}
