package com.example.induztek_ingeniera.navigation

/**
 * Rutas de la app. Evita escribir los textos de las rutas repetidos en varios archivos.
 * [esAcceso] = pantalla de cuenta (sin barra superior ni menú, se usa antes de iniciar sesión).
 */
sealed class Screen(val route: String, val titulo: String, val esAcceso: Boolean = false) {
    // Cuenta de usuario
    data object Login : Screen("login", "Iniciar sesión", esAcceso = true)
    data object RegistroUsuario : Screen("registro_usuario", "Crear cuenta", esAcceso = true)
    data object RecuperarContrasena : Screen("recuperar_contrasena", "Recuperar contraseña", esAcceso = true)

    // Funciones del caso
    data object Inicio : Screen("inicio", "Induztek Ingeniería")
    data object Registro : Screen("registro", "Registrar prueba")
    data object Historial : Screen("historial", "Historial de pruebas")
    data object Recursos : Screen("recursos", "Recursos del caso")
    data object Usuarios : Screen("usuarios", "Usuarios y roles")      // Solo Admin
    data object Perfil : Screen("perfil", "Mi perfil")
    data object Servidor : Screen("servidor", "Servidor y sincronización")   // Retrofit -> backend
    data object ProtocolosServidor : Screen("protocolos_servidor", "Protocolos en el servidor")   // CRUD
    data object Clima : Screen("clima", "Clima en terreno")                  // API externa

    /** Resumen de una prueba: recibe el id por la ruta. */
    data object Resumen : Screen("resumen/{$ARG_PRUEBA_ID}", "Resumen de la prueba") {
        fun crearRuta(pruebaId: Long) = "resumen/$pruebaId"
    }

    /** Editar una prueba guardada: reutiliza el formulario de Registro con los datos cargados. */
    data object EditarPrueba : Screen("editar_prueba/{$ARG_PRUEBA_ID}", "Editar prueba") {
        fun crearRuta(pruebaId: Long) = "editar_prueba/$pruebaId"
    }

    /** Comparación: el id es opcional (desde el menú se elige la prueba en la pantalla). */
    data object Comparacion : Screen("comparacion?$ARG_PRUEBA_ID={$ARG_PRUEBA_ID}", "Comparar pruebas") {
        fun crearRuta(pruebaId: Long? = null) =
            if (pruebaId == null) "comparacion" else "comparacion?$ARG_PRUEBA_ID=$pruebaId"
    }

    companion object {
        const val ARG_PRUEBA_ID = "pruebaId"

        /** Lista para buscar el título de la barra superior según la ruta actual. */
        val todas: List<Screen> by lazy {
            listOf(
                Login, RegistroUsuario, RecuperarContrasena,
                Inicio, Registro, Historial, Recursos, Usuarios, Perfil, Servidor, ProtocolosServidor, Clima, Resumen, EditarPrueba, Comparacion
            )
        }

        fun desdeRuta(route: String?): Screen = todas.firstOrNull { it.route == route } ?: Inicio
    }
}
