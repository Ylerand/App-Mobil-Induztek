package com.example.induztek_ingeniera.model

/** Paso de la recuperación de contraseña. */
enum class PasoRecuperacion { CORREO, RESPUESTA }

/**
 * Estado de las pantallas de usuario: Login, Crear cuenta y Recuperar contraseña.
 * Los campos se reutilizan entre pantallas y se limpian al entrar a cada una.
 */
data class UsuarioUiState(
    // Campos de los formularios
    val nombre: String = "",
    val email: String = "",
    val password: String = "",
    val confirmarPassword: String = "",
    val preguntaSeguridad: String = "",
    val respuestaSeguridad: String = "",
    val rol: Rol? = null,                            // Rol elegido al crear la cuenta
    val codigoAdmin: String = "",                    // Código de activación que entrega Induztek (opcional)
    val errores: UsuarioErrores = UsuarioErrores(),

    // Recuperación de contraseña
    val pasoRecuperacion: PasoRecuperacion = PasoRecuperacion.CORREO,
    val preguntaEncontrada: String? = null,          // Pregunta del usuario que pide recuperar

    // Sesión
    val verificandoSesion: Boolean = true,           // Mientras se lee DataStore al abrir la app
    val usuarioActual: Usuario? = null,              // null = nadie ha iniciado sesión
    val procesando: Boolean = false,                 // Loading de los botones
    val mensaje: String? = null,                     // Mensaje de éxito (Snackbar)
    val error: String? = null,                       // Error general (credenciales, correo repetido...)
    val passwordActualizada: Boolean = false         // Para volver al Login tras recuperar
)
