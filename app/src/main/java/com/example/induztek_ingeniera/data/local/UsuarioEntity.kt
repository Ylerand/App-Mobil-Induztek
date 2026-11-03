package com.example.induztek_ingeniera.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.induztek_ingeniera.model.Rol
import com.example.induztek_ingeniera.model.Usuario

/** Tabla "usuarios". Guarda hashes, nunca contraseñas ni respuestas en texto plano. */
@Entity(
    tableName = "usuarios",
    indices = [Index(value = ["email"], unique = true)]     // Un correo = una cuenta
)
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nombre: String,
    val email: String,                    // Guardado en minúsculas
    val passwordHash: String,             // PBKDF2(contraseña, sal)
    val sal: String,                      // Sal aleatoria de este usuario
    val preguntaSeguridad: String,
    val respuestaHash: String,            // PBKDF2(respuesta normalizada, sal)
    val creadoEn: Long,
    @ColumnInfo(defaultValue = "'TECNICO'")
    val rol: String = Rol.TECNICO.name,   // TECNICO, SUPERVISOR o ADMIN (v3)
    val fotoPath: String? = null          // Ruta de la foto de perfil (v4)
)

fun UsuarioEntity.toModel() = Usuario(
    id = id,
    nombre = nombre,
    email = email,
    preguntaSeguridad = preguntaSeguridad,
    rol = Rol.desde(rol),
    fotoPath = fotoPath
)
