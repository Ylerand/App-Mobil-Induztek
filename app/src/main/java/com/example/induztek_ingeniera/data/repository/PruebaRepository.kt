package com.example.induztek_ingeniera.data.repository

import com.example.induztek_ingeniera.data.local.PruebaDao
import com.example.induztek_ingeniera.data.local.toEntity
import com.example.induztek_ingeniera.data.local.toModel
import com.example.induztek_ingeniera.model.Prueba
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Única puerta de entrada a los datos: el ViewModel no conoce Room directamente. */
class PruebaRepository(private val pruebaDao: PruebaDao) {

    /** Historial completo, actualizado automáticamente cuando se guarda una prueba. */
    fun observarPruebas(): Flow<List<Prueba>> =
        pruebaDao.observarTodas().map { lista -> lista.map { it.toModel() } }

    /** Guarda la prueba en SQLite y devuelve su id. */
    suspend fun guardar(prueba: Prueba): Long =
        pruebaDao.insertar(prueba.toEntity())

    /** Busca una prueba por id. */
    suspend fun obtener(id: Long): Prueba? =
        pruebaDao.obtenerPorId(id)?.toModel()

    /** Guarda los cambios de una prueba editada. true = se encontró y se actualizó. */
    suspend fun actualizar(prueba: Prueba): Boolean =
        pruebaDao.actualizar(prueba.toEntity()) > 0

    /** Elimina la prueba del teléfono. true = se borró. */
    suspend fun eliminar(prueba: Prueba): Boolean =
        pruebaDao.eliminar(prueba.toEntity()) > 0
}
