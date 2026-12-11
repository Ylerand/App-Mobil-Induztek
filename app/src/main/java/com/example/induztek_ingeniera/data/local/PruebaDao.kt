package com.example.induztek_ingeniera.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Consultas SQL sobre la tabla "pruebas". */
@Dao
interface PruebaDao {

    /** Guarda una prueba y devuelve el id generado. */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(prueba: PruebaEntity): Long

    /** Todas las pruebas, la más reciente primero. El Flow avisa cuando cambia la tabla. */
    @Query("SELECT * FROM pruebas ORDER BY fechaHora DESC")
    fun observarTodas(): Flow<List<PruebaEntity>>

    /** Una prueba por su id (null si no existe). */
    @Query("SELECT * FROM pruebas WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Long): PruebaEntity?

    /** Reemplaza los datos de una prueba existente (busca la fila por su id). Devuelve las filas cambiadas. */
    @Update
    suspend fun actualizar(prueba: PruebaEntity): Int

    /** Borra la prueba (busca la fila por su id). Devuelve las filas borradas. */
    @Delete
    suspend fun eliminar(prueba: PruebaEntity): Int
}
