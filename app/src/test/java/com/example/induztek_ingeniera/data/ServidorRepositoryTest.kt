package com.example.induztek_ingeniera.data

import com.example.induztek_ingeniera.Datos
import com.example.induztek_ingeniera.data.network.InduztekApiService
import com.example.induztek_ingeniera.data.network.dto.EquipoDto
import com.example.induztek_ingeniera.data.network.dto.SyncRequest
import com.example.induztek_ingeniera.data.network.dto.SyncResponse
import com.example.induztek_ingeniera.data.network.dto.toProtocoloDto
import com.example.induztek_ingeniera.data.repository.ServidorRepository
import com.example.induztek_ingeniera.model.Prueba
import com.example.induztek_ingeniera.model.mensajeErrorRed
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/** Repositorio de los microservicios: la API Retrofit se simula con MockK (sin servidor real). */
class ServidorRepositoryTest {

    private val api = mockk<InduztekApiService>()
    private val repo = ServidorRepository(api)

    private val prueba = Prueba(
        id = 12, tipoEquipo = "Transformador de poder", codigoEquipo = "TR-0142",
        tipoPrueba = "Resistencia de aislamiento", instalacion = "Subestación Norte",
        valorMedicion = 1250.5, unidadMedicion = "MΩ", fechaHora = 1_700_000_000_000,
        observaciones = "x".repeat(400), registradoPor = "Técnico Demo"
    )

    @Test
    fun convierte_prueba_al_json_del_backend() {
        val dto = prueba.toProtocoloDto()
        assertEquals("APP-1700000000000-12", dto.id)
        assertEquals("PRB-00012", dto.folio)
        assertEquals("TR-0142", dto.equipoCodigo)
        assertEquals("Técnico Demo", dto.tecnico)
        assertEquals(300, dto.observaciones.length)              // Recorta al máximo del backend
        assertEquals(1, dto.mediciones.size)
        assertEquals(1250.5, dto.mediciones[0].valor, 0.0)
        assertNull(dto.mediciones[0].limiteMin)
    }

    @Test
    fun prueba_sin_autor_viaja_como_sin_registrar() {
        assertEquals("Sin registrar", prueba.copy(registradoPor = "").toProtocoloDto().tecnico)
    }

    @Test
    fun mismo_id_en_cada_envio_para_no_duplicar() {
        assertEquals(prueba.toProtocoloDto().id, prueba.copy().toProtocoloDto().id)
    }

    @Test
    fun sincronizar_devuelve_las_confirmadas() = runTest {
        val enviado = slot<SyncRequest>()
        coEvery { api.sincronizar(capture(enviado)) } answers { SyncResponse(enviado.captured.protocolos.map { it.id }) }

        assertEquals(2, repo.sincronizar(listOf(prueba, prueba.copy(id = 13))))
        assertEquals(2, enviado.captured.protocolos.size)
    }

    @Test
    fun sincronizar_con_respuesta_sin_ids_devuelve_cero() = runTest {
        coEvery { api.sincronizar(any()) } returns SyncResponse(null)
        assertEquals(0, repo.sincronizar(listOf(prueba)))
    }

    @Test
    fun sin_pruebas_no_llama_al_servidor() = runTest {
        assertEquals(0, repo.sincronizar(emptyList()))
        coVerify(exactly = 0) { api.sincronizar(any()) }
    }

    @Test
    fun obtener_equipos_devuelve_la_lista() = runTest {
        coEvery { api.obtenerEquipos() } returns listOf(EquipoDto(1, "TR-0142", "TRANSFORMADOR", null, null, null, null, null))
        assertEquals("TR-0142", repo.obtenerEquipos().single().codigo)
    }

    @Test
    fun sin_conexion_da_mensaje_claro() = runTest {
        coEvery { api.obtenerEquipos() } throws IOException("sin red")
        val error = runCatching { repo.obtenerEquipos() }.exceptionOrNull()!!
        assertTrue(mensajeErrorRed(error).startsWith("No hay conexión"))
    }

    // ----------------- CRUD -----------------

    @Test
    fun listar_crear_y_actualizar_llaman_al_endpoint_correcto() = runTest {
        val p = Datos.protocolo()
        coEvery { api.obtenerProtocolos() } returns listOf(p)
        coEvery { api.crearProtocolo(p) } returns p
        coEvery { api.actualizarProtocolo("SRV-1", p) } returns p

        assertEquals(listOf(p), repo.listarProtocolos())
        assertEquals(p, repo.crearProtocolo(p))
        assertEquals(p, repo.actualizarProtocolo(p))
        coVerify { api.actualizarProtocolo("SRV-1", p) }               // El id viaja en la URL
    }

    @Test
    fun eliminar_con_204_no_lanza_error() = runTest {
        coEvery { api.eliminarProtocolo("SRV-1") } returns Response.success(204, Unit)
        repo.eliminarProtocolo("SRV-1")
        coVerify { api.eliminarProtocolo("SRV-1") }
    }

    @Test
    fun eliminar_con_404_lanza_http_exception() = runTest {
        coEvery { api.eliminarProtocolo("x") } returns Response.error(404, ResponseBody.create(null, "{}"))
        val e = runCatching { repo.eliminarProtocolo("x") }.exceptionOrNull()
        assertTrue(e is HttpException)
        assertEquals("El registro ya no existe en el servidor.", mensajeErrorRed(e!!))
    }

    @Test
    fun mensajes_de_error_segun_codigo_http() {
        assertEquals("Ya existe un registro con ese identificador.", mensajeErrorRed(Datos.errorHttp(409)))
        assertTrue(mensajeErrorRed(Datos.errorHttp(400)).contains("rechazó"))
        assertTrue(mensajeErrorRed(Datos.errorHttp(500)).contains("500"))
        assertTrue(mensajeErrorRed(IllegalStateException("raro")).contains("raro"))
    }
}
