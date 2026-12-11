package com.example.induztek_ingeniera.model

import com.example.induztek_ingeniera.data.network.dto.EquipoDto
import retrofit2.HttpException
import java.io.IOException

/** Estado de la lista de equipos que llega del servidor (patrón Loading / Success / Error del Ejemplo 9). */
sealed class EquiposUiState {
    data object Loading : EquiposUiState()                                  // Esperando respuesta
    data class Success(val equipos: List<EquipoDto>) : EquiposUiState()     // Llegó la lista
    data class Error(val mensaje: String) : EquiposUiState()                // Sin conexión o error del servidor
}

/** Estado del envío de pruebas al servidor. */
sealed class SincronizacionUiState {
    data object Inactivo : SincronizacionUiState()                          // Aún no se envía nada
    data object Enviando : SincronizacionUiState()
    data class Exito(val confirmadas: Int) : SincronizacionUiState()
    data class Error(val mensaje: String) : SincronizacionUiState()
}

/** Traduce el error de red a un mensaje claro para el técnico. */
fun mensajeErrorRed(e: Throwable): String = when (e) {
    is HttpException -> when (e.code()) {
        404 -> "El registro ya no existe en el servidor."
        409 -> "Ya existe un registro con ese identificador."
        400 -> "El servidor rechazó los datos: revisa los campos."
        else -> "El servidor respondió con un error (${e.code()})."
    }
    is IOException -> "No hay conexión con el servidor. Tus pruebas siguen guardadas en el teléfono."
    else -> "Ocurrió un error inesperado: ${e.message ?: e.javaClass.simpleName}"
}
