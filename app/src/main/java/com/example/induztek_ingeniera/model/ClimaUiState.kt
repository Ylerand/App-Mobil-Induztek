package com.example.induztek_ingeniera.model

/** Sitio de trabajo ficticio con sus coordenadas (para consultar el clima). */
data class SitioTerreno(val nombre: String, val latitud: Double, val longitud: Double)

/** Sitios de ejemplo donde Induztek hace pruebas (datos ficticios, coordenadas de ciudades reales). */
val sitiosTerreno = listOf(
    SitioTerreno("Subestación Norte · Antofagasta", -23.65, -70.40),
    SitioTerreno("Subestación Centro · Santiago", -33.45, -70.66),
    SitioTerreno("Planta Puerto · Valparaíso", -33.05, -71.62),
    SitioTerreno("Subestación Sur · Concepción", -36.83, -73.05),
    SitioTerreno("Sala eléctrica · Puerto Montt", -41.47, -72.94)
)

/** Clima del momento en un sitio (modelo propio, independiente del JSON de la API). */
data class Clima(
    val sitio: SitioTerreno,
    val temperatura: Double,      // °C
    val humedad: Int,             // %
    val viento: Double,           // km/h
    val codigoClima: Int,         // Código WMO
    val hora: String
)

/** Estado de la pantalla de clima (Loading / Success / Error). */
sealed class ClimaUiState {
    data object Loading : ClimaUiState()
    data class Success(val clima: Clima) : ClimaUiState()
    data class Error(val mensaje: String) : ClimaUiState()
}

/** Descripción en español del código WMO que entrega Open-Meteo. */
fun descripcionClima(codigo: Int): String = when (codigo) {
    0 -> "Despejado"
    1, 2 -> "Parcialmente nublado"
    3 -> "Nublado"
    45, 48 -> "Niebla"
    in 51..57 -> "Llovizna"
    in 61..67 -> "Lluvia"
    in 71..77 -> "Nieve"
    in 80..82 -> "Chubascos"
    85, 86 -> "Chubascos de nieve"
    in 95..99 -> "Tormenta eléctrica"
    else -> "Sin información"
}

/**
 * Recomendaciones para el técnico antes de medir: la humedad y la temperatura
 * influyen en la resistencia de aislamiento, y con tormenta no se trabaja en patio.
 */
fun recomendacionesTerreno(clima: Clima): List<String> {
    val avisos = mutableListOf<String>()
    if (clima.codigoClima in 95..99) avisos += "Tormenta eléctrica: suspender trabajos en patio de alta tensión."
    if (clima.humedad >= 80) avisos += "Humedad alta (${clima.humedad} %): la resistencia de aislamiento puede salir más baja. Anótalo en observaciones."
    if (clima.codigoClima in 51..67 || clima.codigoClima in 80..82) avisos += "Lluvia: proteger el instrumento y los terminales del equipo."
    if (clima.viento >= 40) avisos += "Viento fuerte (${formatearValor(clima.viento)} km/h): precaución con escalas y trabajos en altura."
    if (clima.temperatura <= 5) avisos += "Temperatura baja: registrar la temperatura para corregir la medición a 20 °C."
    if (clima.temperatura >= 35) avisos += "Temperatura alta: registrar la temperatura para corregir la medición a 20 °C."
    if (avisos.isEmpty()) avisos += "Condiciones adecuadas para realizar pruebas en terreno."
    return avisos
}
