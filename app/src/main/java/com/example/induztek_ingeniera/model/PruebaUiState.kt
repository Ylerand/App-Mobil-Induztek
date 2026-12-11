package com.example.induztek_ingeniera.model

/**
 * Estado que la pantalla muestra en cada momento: texto escrito, errores,
 * registros cargados y resultado del guardado.
 */
data class PruebaUiState(
    val tipoEquipo: String = "",
    val codigoEquipo: String = "",
    val tipoPrueba: String = "",
    val instalacion: String = "",
    val valorMedicion: String = "",
    val unidadMedicion: String = "",
    val observaciones: String = "",
    val errores: PruebaErrores = PruebaErrores(),
    val pruebas: List<Prueba> = emptyList(),
    val cargando: Boolean = true,
    val guardando: Boolean = false,
    val registroIdGuardado: Long? = null,
    val mensaje: String? = null,
    val error: String? = null,                    // Error al leer el historial de Room
    val emailUsuario: String? = null,             // Usuario con sesión (para "mis pruebas")
    val verTodas: Boolean = true,                 // Supervisor y Admin ven las de todos
    val editandoId: Long? = null,                 // null = prueba nueva; con id = editando esa prueba
    val ultimaEliminada: Prueba? = null           // Permite "Deshacer" en el Snackbar tras eliminar
) {
    /** true cuando el formulario está editando una prueba ya guardada. */
    val esEdicion: Boolean get() = editandoId != null
}

/**
 * Pruebas que el usuario puede ver en Inicio e Historial:
 * el técnico solo las suyas; supervisor y administrador, todas.
 * (La comparación con la medición anterior del equipo siempre usa el historial completo.)
 */
fun PruebaUiState.pruebasVisibles(): List<Prueba> =
    if (verTodas) pruebas else pruebas.filter { it.registradoPorEmail.equals(emailUsuario, ignoreCase = true) }

/**
 * Quién puede editar o eliminar una prueba: supervisor y admin, cualquiera;
 * el técnico, solo las que registró él mismo.
 */
fun PruebaUiState.puedeModificar(prueba: Prueba): Boolean =
    verTodas || prueba.registradoPorEmail.equals(emailUsuario, ignoreCase = true)
