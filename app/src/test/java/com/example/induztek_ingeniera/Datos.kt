package com.example.induztek_ingeniera

import com.example.induztek_ingeniera.data.network.dto.MedicionDto
import com.example.induztek_ingeniera.data.network.dto.ProtocoloDto
import com.example.induztek_ingeniera.model.Prueba
import okhttp3.ResponseBody
import retrofit2.HttpException
import retrofit2.Response

/** Datos ficticios compartidos por las pruebas unitarias. */
object Datos {

    fun protocolo(id: String = "SRV-1", valor: Double = 1250.5) = ProtocoloDto(
        id = id, folio = "PRB-00001", equipoCodigo = "TR-0142", tipoPrueba = "Resistencia de aislamiento",
        fechaHora = 1_790_000_000_000, tecnico = "Ana Rojas", instrumento = "MG-5000", temperatura = 18.0,
        observaciones = "Sin novedad", resultado = "APROBADO",
        mediciones = listOf(
            MedicionDto("AT - Tierra", valor, "MΩ", 100.0, null),
            MedicionDto("BT - Tierra", 900.0, "MΩ", 100.0, null)
        )
    )

    fun prueba(id: Long = 1, valor: Double = 4.8, fecha: Long = 1_000L) = Prueba(
        id = id, tipoEquipo = "Transformador", codigoEquipo = "TR-0142", tipoPrueba = "Resistencia de aislamiento",
        instalacion = "Subestación Norte", valorMedicion = valor, unidadMedicion = "MΩ", fechaHora = fecha,
        registradoPor = "Ana Rojas", registradoPorEmail = "ana@induztek.cl", rolRegistro = "TECNICO"
    )

    /** Error HTTP como el que lanza Retrofit (ej: 404, 409). */
    fun errorHttp(codigo: Int): HttpException =
        HttpException(Response.error<Any>(codigo, ResponseBody.create(null, "{}")))
}
