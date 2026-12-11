package com.example.induztek_ingeniera.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.induztek_ingeniera.data.repository.PruebaRepository
import com.example.induztek_ingeniera.model.ComparacionPruebas
import com.example.induztek_ingeniera.model.Prueba
import com.example.induztek_ingeniera.model.PruebaUiState
import com.example.induztek_ingeniera.model.PruebaValidador
import com.example.induztek_ingeniera.model.Usuario
import com.example.induztek_ingeniera.model.puedeModificar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Lógica de presentación: formulario (crear y editar), historial, eliminar y comparación de pruebas. */
class PruebaViewModel(private val repository: PruebaRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(PruebaUiState())
    val uiState: StateFlow<PruebaUiState> = _uiState.asStateFlow()

    private var cargaJob: Job? = null                 // Lectura activa de Room

    init {
        cargarPruebas()
    }

    // ----------------- LECTURA (Room) -----------------

    /** Escucha la tabla de pruebas: cada vez que se guarda una, la lista se actualiza sola. */
    fun cargarPruebas() {
        cargaJob?.cancel()                                     // Evita dos lecturas a la vez (Reintentar)
        _uiState.update { it.copy(cargando = true, error = null) }
        cargaJob = viewModelScope.launch {
            repository.observarPruebas()
                .catch { e ->
                    _uiState.update {
                        it.copy(cargando = false, error = "No se pudo leer el historial: ${e.message}")
                    }
                }
                .collect { lista ->
                    _uiState.update { it.copy(pruebas = lista, cargando = false, error = null) }
                }
        }
    }

    /** Usuario con sesión: el técnico ve solo sus pruebas; supervisor y admin, todas. */
    fun establecerUsuario(usuario: Usuario?) {
        _uiState.update {
            it.copy(emailUsuario = usuario?.email, verTodas = usuario?.rol?.puedeVerTodasLasPruebas ?: false)
        }
    }

    /** Busca una prueba ya cargada por su id. */
    fun buscarPrueba(id: Long): Prueba? = _uiState.value.pruebas.firstOrNull { it.id == id }

    // ----------------- FORMULARIO -----------------

    fun onTipoEquipoChange(valor: String) = actualizar { it.copy(tipoEquipo = valor) }
    fun onCodigoEquipoChange(valor: String) = actualizar { it.copy(codigoEquipo = valor) }
    fun onTipoPruebaChange(valor: String) = actualizar { it.copy(tipoPrueba = valor) }
    fun onInstalacionChange(valor: String) = actualizar { it.copy(instalacion = valor) }
    fun onUnidadMedicionChange(valor: String) = actualizar { it.copy(unidadMedicion = valor) }
    fun onObservacionesChange(valor: String) = actualizar { it.copy(observaciones = valor) }

    /** Solo deja escribir números, coma, punto y signo menos. */
    fun onValorMedicionChange(valor: String) =
        actualizar { it.copy(valorMedicion = valor.filter { c -> c.isDigit() || c == ',' || c == '.' || c == '-' }) }

    /**
     * Cambia un campo y vuelve a validar SOLO los campos que el usuario ya escribió,
     * para no mostrar errores en campos que todavía no tocó.
     */
    private fun actualizar(cambio: (PruebaUiState) -> PruebaUiState) {
        _uiState.update { anterior ->
            val nuevo = cambio(anterior)
            val e = PruebaValidador.validar(nuevo)              // Errores de todo el formulario
            val p = anterior.errores                            // Errores que ya se mostraban
            nuevo.copy(
                errores = p.copy(
                    tipoEquipo = elegir(nuevo.tipoEquipo != anterior.tipoEquipo, p.tipoEquipo, e.tipoEquipo),
                    codigoEquipo = elegir(nuevo.codigoEquipo != anterior.codigoEquipo, p.codigoEquipo, e.codigoEquipo),
                    tipoPrueba = elegir(nuevo.tipoPrueba != anterior.tipoPrueba, p.tipoPrueba, e.tipoPrueba),
                    instalacion = elegir(nuevo.instalacion != anterior.instalacion, p.instalacion, e.instalacion),
                    valorMedicion = elegir(nuevo.valorMedicion != anterior.valorMedicion, p.valorMedicion, e.valorMedicion),
                    unidadMedicion = elegir(nuevo.unidadMedicion != anterior.unidadMedicion, p.unidadMedicion, e.unidadMedicion),
                    observaciones = e.observaciones
                ),
                mensaje = null,
                ultimaEliminada = null
            )
        }
    }

    /** Si el campo cambió (o ya mostraba error) se usa el error nuevo; si no, se deja como estaba. */
    private fun elegir(cambio: Boolean, previo: String?, nuevo: String?): String? =
        if (cambio || previo != null) nuevo else previo

    /**
     * Valida todo el formulario y, si está correcto, lo guarda en Room:
     * - prueba nueva: se inserta a nombre del usuario con sesión;
     * - edición: se actualiza la misma fila (conserva id, fecha y autor originales).
     */
    fun guardarPrueba(autor: Usuario?) {
        val estado = _uiState.value
        if (estado.guardando) return                                   // Evita doble click
        val errores = PruebaValidador.validar(estado)
        if (errores.hayErrores()) {
            _uiState.update { it.copy(errores = errores, mensaje = "Revisa los campos marcados en rojo", ultimaEliminada = null) }
            return
        }
        val editandoId = estado.editandoId
        if (editandoId != null) {
            guardarEdicion(estado, editandoId)
            return
        }
        val prueba = PruebaValidador.crearPrueba(
            estado,
            registradoPor = autor?.nombre.orEmpty(),
            registradoPorEmail = autor?.email.orEmpty(),
            rolRegistro = autor?.rol?.name.orEmpty()
        ) ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, error = null, mensaje = null) }
            try {
                val id = repository.guardar(prueba)
                // Limpia el formulario pero conserva la lista y avisa el id para navegar al resumen
                _uiState.update { it.sinFormulario().copy(registroIdGuardado = id, mensaje = "Prueba guardada en el teléfono") }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                _uiState.update { it.copy(guardando = false, mensaje = "No se pudo guardar la prueba: ${e.message}", ultimaEliminada = null) }
            }
        }
    }

    /** Guarda los cambios de la prueba que se está editando. */
    private fun guardarEdicion(estado: PruebaUiState, id: Long) {
        val original = buscarPrueba(id)
        val editada = original?.let { PruebaValidador.aplicarCambios(estado, it) }
        if (editada == null) {
            _uiState.update { it.sinFormulario().copy(mensaje = "La prueba ya no existe en el teléfono") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, mensaje = null) }
            try {
                val ok = repository.actualizar(editada)
                _uiState.update {
                    if (ok) it.sinFormulario().copy(registroIdGuardado = id, mensaje = "Cambios guardados")
                    else it.sinFormulario().copy(mensaje = "La prueba ya no existe en el teléfono")
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                _uiState.update { it.copy(guardando = false, mensaje = "No se pudieron guardar los cambios: ${e.message}", ultimaEliminada = null) }
            }
        }
    }

    // ----------------- EDITAR Y ELIMINAR -----------------

    /** Llena el formulario con una prueba guardada para editarla (no hace nada si ya se está editando). */
    fun cargarParaEditar(id: Long) {
        val estado = _uiState.value
        if (estado.editandoId == id) return                          // Rotación: conserva lo ya escrito
        val prueba = buscarPrueba(id)
        when {
            prueba == null -> _uiState.update { it.copy(mensaje = "No se encontró la prueba a editar", ultimaEliminada = null) }
            !estado.puedeModificar(prueba) -> _uiState.update { it.copy(mensaje = "Solo puedes editar tus propias pruebas", ultimaEliminada = null) }
            else -> _uiState.update { PruebaValidador.llenarFormulario(it.sinFormulario(), prueba) }
        }
    }

    /** Pantalla "Registrar prueba": si quedó una edición a medias, empieza con el formulario vacío. */
    fun prepararNuevaPrueba() {
        if (_uiState.value.esEdicion) limpiarFormulario()
    }

    /** Elimina la prueba de Room. El Snackbar ofrece "Deshacer" mientras se muestra. */
    fun eliminarPrueba(prueba: Prueba) {
        if (!_uiState.value.puedeModificar(prueba)) {
            _uiState.update { it.copy(mensaje = "Solo puedes eliminar tus propias pruebas", ultimaEliminada = null) }
            return
        }
        viewModelScope.launch {
            try {
                if (repository.eliminar(prueba)) {
                    _uiState.update {
                        val base = if (it.editandoId == prueba.id) it.sinFormulario() else it   // Ya no se puede editar
                        base.copy(mensaje = "Prueba ${prueba.codigoEquipo} eliminada", ultimaEliminada = prueba)
                    }
                } else {
                    _uiState.update { it.copy(mensaje = "La prueba ya no existe en el teléfono", ultimaEliminada = null) }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = "No se pudo eliminar la prueba: ${e.message}", ultimaEliminada = null) }
            }
        }
    }

    /** "Deshacer": vuelve a insertar la prueba eliminada con su mismo id. */
    fun deshacerEliminacion() {
        val prueba = _uiState.value.ultimaEliminada ?: return
        _uiState.update { it.copy(ultimaEliminada = null) }
        viewModelScope.launch {
            try {
                repository.guardar(prueba)
                _uiState.update { it.copy(mensaje = "Prueba restaurada", ultimaEliminada = null) }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = "No se pudo restaurar la prueba: ${e.message}", ultimaEliminada = null) }
            }
        }
    }

    /** La pantalla ya navegó al resumen: se borra el aviso para no navegar dos veces. */
    fun registroNavegado() {
        _uiState.update { it.copy(registroIdGuardado = null) }
    }

    /** Oculta el mensaje (Snackbar) ya mostrado; después ya no se puede deshacer. */
    fun mensajeMostrado() {
        _uiState.update { it.copy(mensaje = null, ultimaEliminada = null) }
    }

    /** Limpia el formulario manualmente (también sale del modo edición). */
    fun limpiarFormulario() {
        _uiState.update { it.sinFormulario() }
    }

    /** Estado con el formulario vacío, conservando la lista y el usuario con sesión. */
    private fun PruebaUiState.sinFormulario(): PruebaUiState =
        PruebaUiState(pruebas = pruebas, cargando = cargando, error = error, emailUsuario = emailUsuario, verTodas = verTodas)

    // ----------------- COMPARACIÓN -----------------

    /** Pruebas anteriores del mismo equipo, ensayo y unidad que la prueba indicada. */
    fun opcionesAnteriores(actual: Prueba): List<Prueba> =
        ComparacionPruebas.opcionesAnteriores(_uiState.value.pruebas, actual)

    /** Arma la comparación entre dos pruebas guardadas (null si no son comparables). */
    fun comparar(actualId: Long, anteriorId: Long): ComparacionPruebas? {
        val actual = buscarPrueba(actualId) ?: return null
        val anterior = buscarPrueba(anteriorId) ?: return null
        if (!ComparacionPruebas.sonComparables(actual, anterior)) return null
        return ComparacionPruebas(actual = actual, anterior = anterior)
    }
}
