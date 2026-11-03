package com.example.induztek_ingeniera.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Consultas SQL sobre la tabla "usuarios". */
@Dao
interface UsuarioDao {

    /** ABORT: si el correo ya existe, Room lanza una excepción (índice único). */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(usuario: UsuarioEntity): Long

    @Query("SELECT * FROM usuarios WHERE email = :email LIMIT 1")
    suspend fun buscarPorEmail(email: String): UsuarioEntity?

    @Query("UPDATE usuarios SET passwordHash = :passwordHash WHERE id = :id")
    suspend fun actualizarPassword(id: Long, passwordHash: String)

    /** Todos los usuarios para la pantalla de roles (se actualiza sola). */
    @Query("SELECT * FROM usuarios ORDER BY nombre COLLATE NOCASE")
    fun observarTodos(): Flow<List<UsuarioEntity>>

    @Query("UPDATE usuarios SET fotoPath = :fotoPath WHERE id = :id")
    suspend fun actualizarFoto(id: Long, fotoPath: String?)

    @Query("UPDATE usuarios SET rol = :rol WHERE id = :id")
    suspend fun actualizarRol(id: Long, rol: String)
}
