package com.example.induztek_ingeniera.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.induztek_ingeniera.data.repository.UsuarioRepository
import com.example.induztek_ingeniera.model.PasoRecuperacion
import com.example.induztek_ingeniera.model.Rol
import com.example.induztek_ingeniera.model.Usuario
import com.example.induztek_ingeniera.model.UsuarioErrores
import com.example.induztek_ingeniera.model.UsuarioUiState
import com.example.induztek_ingeniera.model.UsuarioValidador
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Lógica de las pantallas de usuario: iniciar sesión, crear cuenta, recuperar contraseña y cerrar sesión. */
class UsuarioViewModel(private val repository: UsuarioRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(UsuarioUiState())
    val uiState: StateFlow<UsuarioUiState> = _uiState.asStateFlow()

    init {
        verificarSesion()
    }

    /** Al abrir la app revisa si quedó una sesión guardada (DataStore) para entrar directo. */
    private fun verificarSesion() {
        viewModelScope.launch {
            val usuario = try {
                repository.asegurarAdminDemo()                   // Cuenta Admin de demostración (README)
                repository.usuarioConSesion()
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                null                                             // Si falla la lectura, se pide iniciar sesión
            }
            _uiState.update { it.copy(verificandoSesion = false, usuarioActual = usuario) }
        }
    }

    // ----------------- CAMPOS -----------------
    // Al escribir se borra el error general y se revalida el campo solo si ya mostraba un error.

    fun onNombreChange(valor: String) = _uiState.update {
        it.copy(nombre = valor, error = null,
            errores = it.errores.copy(nombre = it.errores.nombre?.let { _ -> UsuarioValidador.validarNombre(valor) }))
    }

    fun onEmailChange(valor: String) = _uiState.update {
        it.copy(email = valor.trim(), error = null,
            errores = it.errores.copy(email = it.errores.email?.let { _ -> UsuarioValidador.validarEmail(valor) }))
    }

    fun onPasswordChange(valor: String) = _uiState.update {
        it.copy(
            password = valor, error = null,
            errores = it.errores.copy(
                password = it.errores.password?.let { _ ->
                    // En el login no se exigen las reglas de contraseña nueva
                    if (valor.isBlank()) "Escribe tu contraseña" else null
                },
                confirmarPassword = it.errores.confirmarPassword?.let { _ ->
                    UsuarioValidador.validarConfirmacion(valor, it.confirmarPassword)
                }
            )
        )
    }

    fun onConfirmarPasswordChange(valor: String) = _uiState.update {
        it.copy(confirmarPassword = valor, error = null,
            errores = it.errores.copy(confirmarPassword = it.errores.confirmarPassword?.let { _ ->
                UsuarioValidador.validarConfirmacion(it.password, valor)
            }))
    }

    fun onPreguntaChange(valor: String) = _uiState.update {
        it.copy(preguntaSeguridad = valor, error = null,
            errores = it.errores.copy(preguntaSeguridad = UsuarioValidador.validarPregunta(valor)))
    }

    fun onRolChange(valor: Rol) = _uiState.update {
        it.copy(rol = valor, error = null, errores = it.errores.copy(rol = null))
    }

    fun onCodigoAdminChange(valor: String) = _uiState.update {
        it.copy(codigoAdmin = valor.trim(), error = null,
            errores = it.errores.copy(codigoAdmin = null, rol = null))
    }

    fun onRespuestaChange(valor: String) = _uiState.update {
        it.copy(respuestaSeguridad = valor, error = null,
            errores = it.errores.copy(respuestaSeguridad = it.errores.respuestaSeguridad?.let { _ ->
                UsuarioValidador.validarRespuesta(valor)
            }))
    }

    // ----------------- ACCIONES -----------------


    /** Inicia sesión con correo y contraseña guardados en Room. */
    fun iniciarSesion() {
        val estado = _uiState.value
        if (estado.procesando) return
        val errores = UsuarioValidador.validarLogin(estado)
        if (errores.hayErrores()) { _uiState.update { it.copy(errores = errores) }; return }
        ejecutar {
            repository.login(estado.email, estado.password).fold(
                onSuccess = { usuario ->
                    _uiState.update {
                        UsuarioUiState(verificandoSesion = false, usuarioActual = usuario,
                            mensaje = "Hola, ${usuario.nombre}")
                    }
                },
                onFailure = { e -> _uiState.update { it.copy(procesando = false, password = "", error = e.message) } }
            )
        }
    }

    /** Crea la cuenta (contraseña y respuesta protegidas con hash) y deja la sesión iniciada. */
    fun registrarUsuario() {
        val estado = _uiState.value
        if (estado.procesando) return
        val errores = UsuarioValidador.validarRegistro(estado)
        if (errores.hayErrores()) { _uiState.update { it.copy(errores = errores) }; return }
        ejecutar {
            repository.registrar(
                nombre = estado.nombre,
                email = estado.email,
                password = estado.password,
                pregunta = estado.preguntaSeguridad,
                respuesta = estado.respuestaSeguridad,
                rolElegido = estado.rol,
                codigoAdmin = estado.codigoAdmin
            ).fold(
                onSuccess = { usuario ->
                    _uiState.update {
                        UsuarioUiState(verificandoSesion = false, usuarioActual = usuario,
                            mensaje = "Cuenta creada como ${usuario.rol.etiqueta}. Bienvenido, ${usuario.nombre}")
                    }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(procesando = false, errores = it.errores.copy(email = e.message))
                    }
                }
            )
        }
    }

    /** Recuperar, paso 1: busca la cuenta por correo y muestra su pregunta de seguridad. */
    fun buscarPregunta() {
        val estado = _uiState.value
        if (estado.procesando) return
        val errorEmail = UsuarioValidador.validarEmail(estado.email)
        if (errorEmail != null) { _uiState.update { it.copy(errores = UsuarioErrores(email = errorEmail)) }; return }
        ejecutar {
            val pregunta = repository.preguntaDe(estado.email)
            _uiState.update {
                if (pregunta == null) {
                    it.copy(procesando = false, error = "No existe una cuenta con ese correo")
                } else {
                    it.copy(procesando = false, preguntaEncontrada = pregunta,
                        pasoRecuperacion = PasoRecuperacion.RESPUESTA, errores = UsuarioErrores())
                }
            }
        }
    }

    /** Recuperar, paso 2: si la respuesta coincide, guarda la contraseña nueva. */
    fun restablecerPassword() {
        val estado = _uiState.value
        if (estado.procesando) return
        val errores = UsuarioValidador.validarNuevaPassword(estado)
        if (errores.hayErrores()) { _uiState.update { it.copy(errores = errores) }; return }
        ejecutar {
            repository.restablecerPassword(estado.email, estado.respuestaSeguridad, estado.password).fold(
                onSuccess = {
                    _uiState.update {
                        // Conserva el correo para que el Login ya lo tenga escrito
                        UsuarioUiState(verificandoSesion = false, email = it.email,
                            passwordActualizada = true)
                    }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(procesando = false, errores = it.errores.copy(respuestaSeguridad = e.message))
                    }
                }
            )
        }
    }

    /** Vuelve al paso 1 para escribir otro correo. */
    fun cambiarCorreoRecuperacion() = _uiState.update {
        it.copy(pasoRecuperacion = PasoRecuperacion.CORREO, preguntaEncontrada = null,
            respuestaSeguridad = "", password = "", confirmarPassword = "",
            errores = UsuarioErrores(), error = null)
    }

    // ----------------- FOTO DE PERFIL -----------------

    /** Guarda la foto o logo elegido en la galería como foto de perfil. */
    fun cambiarFoto(uri: Uri) {
        val usuario = _uiState.value.usuarioActual ?: return
        actualizarFoto("Foto de perfil actualizada") { repository.cambiarFoto(usuario, uri) }
    }

    /** Dirección donde la cámara guardará la foto (null si no se pudo preparar). */
    fun uriParaCamara(): Uri? = try {
        repository.uriParaCamara()
    } catch (e: Exception) {
        _uiState.update { it.copy(mensaje = "No se pudo preparar la cámara: ${e.message}") }
        null
    }

    fun quitarFoto() {
        val usuario = _uiState.value.usuarioActual ?: return
        actualizarFoto("Foto de perfil eliminada") { repository.quitarFoto(usuario) }
    }

    private fun actualizarFoto(exito: String, accion: suspend () -> Usuario) {
        if (_uiState.value.procesando) return
        _uiState.update { it.copy(procesando = true) }
        viewModelScope.launch {
            try {
                val actualizado = accion()
                _uiState.update { it.copy(procesando = false, usuarioActual = actualizado, mensaje = exito) }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                _uiState.update { it.copy(procesando = false, mensaje = "No se pudo cambiar la foto: ${e.message}") }
            }
        }
    }

    // ----------------- ADMINISTRACIÓN DE ROLES -----------------

    /** Usuarios registrados (solo se muestra al Admin). */
    val usuarios: StateFlow<List<Usuario>> = repository.observarUsuarios()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** El Admin cambia el rol de otro usuario. */
    fun cambiarRol(usuario: Usuario, nuevoRol: Rol) {
        val admin = _uiState.value.usuarioActual ?: return
        if (usuario.rol == nuevoRol) return
        viewModelScope.launch {
            val resultado = try {
                repository.cambiarRol(admin, usuario.id, nuevoRol)
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                Result.failure(e)
            }
            _uiState.update {
                it.copy(mensaje = resultado.fold(
                    onSuccess = { "${usuario.nombre} ahora es ${nuevoRol.etiqueta}" },
                    onFailure = { e -> e.message ?: "No se pudo cambiar el rol" }
                ))
            }
        }
    }

    /** Borra la sesión guardada y vuelve al estado inicial. */
    fun cerrarSesion() {
        viewModelScope.launch {
            try {
                repository.cerrarSesion()
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                // Aunque falle DataStore, en pantalla se cierra la sesión igual
            }
            _uiState.update { UsuarioUiState(verificandoSesion = false, mensaje = "Sesión cerrada") }
        }
    }

    /** Limpia los formularios al cambiar de pantalla (el correo se puede conservar). */
    fun limpiarFormulario(conservarEmail: Boolean = true) = _uiState.update {
        UsuarioUiState(
            verificandoSesion = it.verificandoSesion,
            usuarioActual = it.usuarioActual,
            email = if (conservarEmail) it.email else ""
        )
    }

    /** El Login ya mostró que la contraseña se cambió. */
    fun passwordActualizadaVista() = _uiState.update { it.copy(passwordActualizada = false) }

    fun mensajeMostrado() = _uiState.update { it.copy(mensaje = null) }

    /** Marca "procesando" y atrapa errores inesperados de la base de datos. */
    private fun ejecutar(accion: suspend () -> Unit) {
        _uiState.update { it.copy(procesando = true, error = null) }
        viewModelScope.launch {
            try {
                accion()
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                _uiState.update { it.copy(procesando = false, error = "Ocurrió un error: ${e.message}") }
            }
        }
    }
}
