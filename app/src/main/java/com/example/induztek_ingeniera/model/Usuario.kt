package com.example.induztek_ingeniera.model

/** Técnico, supervisor o administrador que usa la app. La contraseña nunca se guarda en texto plano. */
data class Usuario(
    val id: Long = 0,
    val nombre: String,
    val email: String,
    val preguntaSeguridad: String,
    val rol: Rol = Rol.TECNICO,
    val fotoPath: String? = null           // Foto o logo de perfil guardado en el teléfono (opcional)
)
