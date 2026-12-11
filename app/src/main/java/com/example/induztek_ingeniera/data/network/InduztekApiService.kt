package com.example.induztek_ingeniera.data.network

import com.example.induztek_ingeniera.data.network.dto.EquipoDto
import com.example.induztek_ingeniera.data.network.dto.ProtocoloDto
import com.example.induztek_ingeniera.data.network.dto.SyncRequest
import com.example.induztek_ingeniera.data.network.dto.SyncResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * PASO 3 (Retrofit): interfaz con los endpoints del API Gateway (puerto 8080).
 * Retrofit genera el código que hace las llamadas HTTP; las funciones "suspend" se llaman desde corrutinas.
 */
interface InduztekApiService {

    // GET /api/equipos -> catálogo de equipos ficticios del servidor (equipos-service)
    @GET("api/equipos")
    suspend fun obtenerEquipos(): List<EquipoDto>

    // POST /api/protocolos/sync -> envía las pruebas del teléfono (protocolos-service)
    @POST("api/protocolos/sync")
    suspend fun sincronizar(@Body request: SyncRequest): SyncResponse

    // ----------------- CRUD de protocolos en el servidor -----------------

    // GET /api/protocolos -> todos los protocolos (Read)
    @GET("api/protocolos")
    suspend fun obtenerProtocolos(): List<ProtocoloDto>

    // POST /api/protocolos -> crea un protocolo (Create)
    @POST("api/protocolos")
    suspend fun crearProtocolo(@Body protocolo: ProtocoloDto): ProtocoloDto

    // PUT /api/protocolos/{id} -> actualiza un protocolo (Update)
    @PUT("api/protocolos/{id}")
    suspend fun actualizarProtocolo(@Path("id") id: String, @Body protocolo: ProtocoloDto): ProtocoloDto

    // DELETE /api/protocolos/{id} -> elimina un protocolo (Delete). Responde 204 sin cuerpo
    @DELETE("api/protocolos/{id}")
    suspend fun eliminarProtocolo(@Path("id") id: String): Response<Unit>
}
