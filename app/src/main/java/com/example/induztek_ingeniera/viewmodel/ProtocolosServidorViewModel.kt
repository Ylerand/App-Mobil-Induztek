package com.example.induztek_ingeniera.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.induztek_ingeniera.data.network.dto.ProtocoloDto
import com.example.induztek_ingeniera.data.repository.ServidorRepository
import com.example.induztek_ingeniera.model.ProtocoloFormState
import com.example.induztek_ingeniera.model.ProtocoloFormValidador
import com.example.induztek_ingeniera.model.ProtocolosUiState
import com.example.induztek_ingeniera.model.mensajeErrorRed
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * CRUD de protocolos en el microservicio (vía Retrofit): listar, crear, editar y eliminar.
 * [generarId] y [reloj] se pueden reemplazar en las pruebas unitarias.
 */
class ProtocolosServidorViewModel(
    private val repository: ServidorRepository,
    private val generarId: () -> String = { "SRV-" + UUID.randomUUID().toString() },
    private val reloj: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val _protocolos = MutableStateFlow<ProtocolosUiState>(ProtocolosUiState.Loading)
    val protocolos: StateFlow<ProtocolosUiState> = _protocolos.asStateFlow()

    private val _formulario = MutableStateFlow<ProtocoloFormState?>(null)    // null = diálogo cerrado
    val formulario: StateFlow<ProtocoloFormState?> = _formulario.asStateFlow()

    private val _operando = MutableStateFlow(false)                          // Guardando o eliminando
    val operando: StateFlow<Boolean> = _operando.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)                   // Texto para el Snackbar
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    init {
        cargar()
    }

    // ----------------- READ -----------------

    fun cargar() {
        _protocolos.value = ProtocolosUiState.Loading
        viewModelScope.launch {
            try {
                _protocolos.value = ProtocolosUiState.Success(repository.listarProtocolos())
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                _protocolos.value = ProtocolosUiState.Error(mensajeErrorRed(e))
            }
        }
    }

    // ----------------- FORMULARIO -----------------

    /** Abre el formulario vacío para crear un protocolo (el técnico queda prellenado). */
    fun nuevo(tecnico: String) {
        _formulario.value = ProtocoloFormState(tecnico = tecnico)
    }

    /** Abre el formulario con los datos del protocolo a editar. */
    fun editar(protocolo: ProtocoloDto) {
        _formulario.value = ProtocoloFormValidador.desdeProtocolo(protocolo)
    }

    fun cerrarFormulario() {
        _formulario.value = null
    }

    fun onEquipoChange(v: String) = cambiar { it.copy(equipoCodigo = v) }
    fun onTipoPruebaChange(v: String) = cambiar { it.copy(tipoPrueba = v) }
    fun onValorChange(v: String) = cambiar { it.copy(valor = v.filter { c -> c.isDigit() || c == ',' || c == '.' || c == '-' }) }
    fun onUnidadChange(v: String) = cambiar { it.copy(unidad = v) }
    fun onTecnicoChange(v: String) = cambiar { it.copy(tecnico = v) }
    fun onObservacionesChange(v: String) = cambiar { it.copy(observaciones = v) }

    /** Cambia un campo; si ya había errores visibles, los recalcula. */
    private fun cambiar(cambio: (ProtocoloFormState) -> ProtocoloFormState) {
        _formulario.update { actual ->
            actual?.let {
                val nuevo = cambio(it)
                if (it.errores.hayErrores()) nuevo.copy(errores = ProtocoloFormValidador.validar(nuevo)) else nuevo
            }
        }
    }

    // ----------------- CREATE / UPDATE -----------------

    /** Valida y envía: POST si es nuevo, PUT si se está editando. */
    fun guardar() {
        val f = _formulario.value ?: return
        if (_operando.value) return                                          // Evita doble click
        val errores = ProtocoloFormValidador.validar(f)
        if (errores.hayErrores()) {
            _formulario.value = f.copy(errores = errores)
            return
        }
        val protocolo = ProtocoloFormValidador.aProtocolo(f, generarId(), reloj()) ?: return
        ejecutar(if (f.esEdicion) "Protocolo actualizado en el servidor" else "Protocolo creado en el servidor") {
            if (f.esEdicion) repository.actualizarProtocolo(protocolo) else repository.crearProtocolo(protocolo)
            _formulario.value = null                                         // Cierra el diálogo
        }
    }

    // ----------------- DELETE -----------------

    fun eliminar(id: String) {
        if (_operando.value) return
        ejecutar("Protocolo eliminado del servidor") { repository.eliminarProtocolo(id) }
    }

    /** Ejecuta una operación de red, muestra el resultado y recarga la lista. */
    private fun ejecutar(textoExito: String, accion: suspend () -> Unit) {
        _operando.value = true
        viewModelScope.launch {
            try {
                accion()
                _mensaje.value = textoExito
                _operando.value = false
                cargar()                                                     // Refresca con los datos del servidor
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                _operando.value = false
                _mensaje.value = mensajeErrorRed(e)
            }
        }
    }

    fun mensajeMostrado() {
        _mensaje.value = null
    }
}
