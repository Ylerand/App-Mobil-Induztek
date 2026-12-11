package com.example.induztek_ingeniera.data.repository

import com.example.induztek_ingeniera.data.network.InduztekApiService
import com.example.induztek_ingeniera.data.network.dto.EquipoDto
import com.example.induztek_ingeniera.data.network.dto.ProtocoloDto
import com.example.induztek_ingeniera.data.network.dto.SyncRequest
import com.example.induztek_ingeniera.data.network.dto.toProtocoloDto
import com.example.induztek_ingeniera.model.Prueba
import retrofit2.HttpException

/**
 * Datos remotos (microservicios Spring Boot). El ViewModel no conoce Retrofit directamente.
 * Las pruebas siguen guardándose primero en Room: el servidor es una copia que se envía cuando hay señal.
 */
class ServidorRepository(private val api: InduztekApiService) {

    /** Catálogo de equipos del servidor. */
    suspend fun obtenerEquipos(): List<EquipoDto> = api.obtenerEquipos()

    /** Envía las pruebas y devuelve cuántas confirmó el servidor. */
    suspend fun sincronizar(pruebas: List<Prueba>): Int {
        if (pruebas.isEmpty()) return 0                              // Nada que enviar: no se llama al servidor
        val respuesta = api.sincronizar(SyncRequest(pruebas.map { it.toProtocoloDto() }))
        return respuesta.idsConfirmados?.size ?: 0
    }

    // ----------------- CRUD -----------------

    /** Lista todos los protocolos guardados en el servidor. */
    suspend fun listarProtocolos(): List<ProtocoloDto> = api.obtenerProtocolos()

    /** Crea un protocolo nuevo en el servidor. */
    suspend fun crearProtocolo(protocolo: ProtocoloDto): ProtocoloDto = api.crearProtocolo(protocolo)

    /** Actualiza un protocolo existente (el id viaja en la URL). */
    suspend fun actualizarProtocolo(protocolo: ProtocoloDto): ProtocoloDto =
        api.actualizarProtocolo(protocolo.id, protocolo)

    /** Elimina un protocolo. Si el servidor responde con error se lanza HttpException. */
    suspend fun eliminarProtocolo(id: String) {
        val respuesta = api.eliminarProtocolo(id)
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }
}
