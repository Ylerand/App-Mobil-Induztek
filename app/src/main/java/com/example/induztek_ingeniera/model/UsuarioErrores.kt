package com.example.induztek_ingeniera.model

/** Mensaje de error de cada campo de los formularios de usuario (null = sin error). */
data class UsuarioErrores(
    val nombre: String? = null,
    val email: String? = null,
    val password: String? = null,
    val confirmarPassword: String? = null,
    val preguntaSeguridad: String? = null,
    val respuestaSeguridad: String? = null,
    val rol: String? = null,
    val codigoAdmin: String? = null
) {
    fun hayErrores(): Boolean = listOf(
        nombre, email, password, confirmarPassword, preguntaSeguridad, respuestaSeguridad, rol, codigoAdmin
    ).any { it != null }
}
