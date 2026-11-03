package com.example.induztek_ingeniera.model

/**
 * Rol del usuario en Induztek y lo que puede hacer en la app.
 * - Técnico: registra pruebas en terreno y consulta las suyas.
 * - Supervisor: además revisa el historial de todos y compara pruebas.
 * - Admin: además administra los roles de los usuarios.
 */
enum class Rol(val etiqueta: String, val descripcion: String) {
    TECNICO("Técnico", "Registra pruebas en terreno y consulta las suyas"),
    SUPERVISOR("Supervisor", "Revisa el historial de todos y compara pruebas"),
    ADMIN("Administrador", "Gestiona los usuarios y sus roles");

    val puedeVerTodasLasPruebas: Boolean get() = this != TECNICO
    val puedeComparar: Boolean get() = this != TECNICO
    val puedeGestionarUsuarios: Boolean get() = this == ADMIN

    companion object {
        /** Roles que se pueden elegir al crear la cuenta (Admin se asigna, no se elige). */
        val opcionesRegistro = listOf(TECNICO, SUPERVISOR)

        /** Convierte el texto guardado en Room al rol (Técnico si no se reconoce). */
        fun desde(nombre: String?): Rol = entries.firstOrNull { it.name == nombre } ?: TECNICO
    }
}
