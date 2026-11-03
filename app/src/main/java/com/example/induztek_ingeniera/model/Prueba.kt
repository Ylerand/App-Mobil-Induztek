package com.example.induztek_ingeniera.model

/**
 * Representa un ensayo sencillo registrado para un equipo.
 * La app guarda los datos ingresados; no declara si el equipo cumple una norma eléctrica.
 */
data class Prueba(
    val id: Long = 0,
    val tipoEquipo: String,
    val codigoEquipo: String,
    val tipoPrueba: String,
    val instalacion: String,
    val valorMedicion: Double,
    val unidadMedicion: String,
    val fechaHora: Long = System.currentTimeMillis(),
    val observaciones: String = "",
    val registradoPor: String = "",          // Nombre del usuario con sesión iniciada
    val registradoPorEmail: String = "",     // Correo de quien la registró (filtra "mis pruebas")
    val rolRegistro: String = ""             // Rol de quien la registró (TECNICO, SUPERVISOR, ADMIN)
)

/** "Nombre (Rol)" de quien registró la prueba, o vacío en pruebas antiguas. */
fun Prueba.autorTexto(): String = when {
    registradoPor.isBlank() -> ""
    rolRegistro.isBlank() -> registradoPor
    else -> "$registradoPor (${Rol.desde(rolRegistro).etiqueta})"
}

/** Fecha y hora legible, ej: 15-10-2026 14:32. */
fun Prueba.fechaTexto(): String =
    java.text.SimpleDateFormat("dd-MM-yyyy HH:mm", java.util.Locale("es", "CL"))
        .format(java.util.Date(fechaHora))

/** Valor con su unidad, ej: 1.250,5 MΩ. */
fun Prueba.valorTexto(): String = "${formatearValor(valorMedicion)} $unidadMedicion"

/** Número con formato chileno (coma decimal, hasta 3 decimales). */
fun formatearValor(valor: Double): String =
    java.text.DecimalFormat("#,##0.###", java.text.DecimalFormatSymbols(java.util.Locale("es", "CL")))
        .format(valor)
