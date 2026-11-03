package com.example.induztek_ingeniera.data.repository

import android.database.sqlite.SQLiteConstraintException
import android.net.Uri
import com.example.induztek_ingeniera.data.local.FotoPerfilStorage
import com.example.induztek_ingeniera.data.local.SesionDataStore
import com.example.induztek_ingeniera.data.local.UsuarioDao
import com.example.induztek_ingeniera.data.local.UsuarioEntity
import com.example.induztek_ingeniera.data.local.toModel
import com.example.induztek_ingeniera.model.Rol
import com.example.induztek_ingeniera.model.Usuario
import com.example.induztek_ingeniera.model.UsuarioValidador
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** Cuentas de usuario (Room) y sesión activa (DataStore). */
class UsuarioRepository(
    private val usuarioDao: UsuarioDao,
    private val sesion: SesionDataStore,
    private val fotos: FotoPerfilStorage
) {

    /**
     * Cuenta Administrador de demostración (datos ficticios, anotados en el README).
     * Se crea una sola vez, la primera vez que se abre la app, si no existe.
     */
    suspend fun asegurarAdminDemo(): Unit = withContext(Dispatchers.Default) {
        if (usuarioDao.buscarPorEmail(ADMIN_DEMO_EMAIL) != null) return@withContext
        val sal = UsuarioValidador.generarSal()
        try {
            usuarioDao.insertar(
                UsuarioEntity(
                    nombre = "Administrador Induztek",
                    email = ADMIN_DEMO_EMAIL,
                    passwordHash = UsuarioValidador.hashear(ADMIN_DEMO_PASSWORD, sal),
                    sal = sal,
                    preguntaSeguridad = UsuarioValidador.preguntas[2],
                    respuestaHash = UsuarioValidador.hashear(UsuarioValidador.normalizarRespuesta(ADMIN_DEMO_RESPUESTA), sal),
                    creadoEn = System.currentTimeMillis(),
                    rol = Rol.ADMIN.name
                )
            )
        } catch (e: SQLiteConstraintException) {
            // Ya existía (otra apertura la creó al mismo tiempo): no hay nada que hacer
        }
    }

    /** Crea la cuenta. Falla si el correo ya está registrado. */
    suspend fun registrar(
        nombre: String,
        email: String,
        password: String,
        pregunta: String,
        respuesta: String,
        rolElegido: Rol?,
        codigoAdmin: String
    ): Result<Usuario> = withContext(Dispatchers.Default) {     // El hash consume CPU: fuera del hilo principal
        val correo = UsuarioValidador.normalizarEmail(email)
        if (usuarioDao.buscarPorEmail(correo) != null) {
            return@withContext Result.failure(IllegalStateException("Ya existe una cuenta con ese correo"))
        }
        // Admin solo con el código de la empresa; el rol Admin nunca se elige en el formulario
        val rol = UsuarioValidador.rolParaNuevaCuenta(codigoAdmin, rolElegido)
        val sal = UsuarioValidador.generarSal()
        val entidad = UsuarioEntity(
            nombre = nombre.trim(),
            email = correo,
            passwordHash = UsuarioValidador.hashear(password, sal),
            sal = sal,
            preguntaSeguridad = pregunta,
            respuestaHash = UsuarioValidador.hashear(UsuarioValidador.normalizarRespuesta(respuesta), sal),
            creadoEn = System.currentTimeMillis(),
            rol = rol.name
        )
        try {
            val id = usuarioDao.insertar(entidad)
            sesion.guardarSesion(correo)                              // Queda con sesión iniciada
            Result.success(entidad.copy(id = id).toModel())
        } catch (e: SQLiteConstraintException) {
            Result.failure(IllegalStateException("Ya existe una cuenta con ese correo"))
        }
    }

    /** Inicia sesión si el correo existe y la contraseña coincide. */
    suspend fun login(email: String, password: String): Result<Usuario> = withContext(Dispatchers.Default) {
        val usuario = usuarioDao.buscarPorEmail(UsuarioValidador.normalizarEmail(email))
        // Mismo mensaje si el correo no existe o la clave es incorrecta (no revela qué cuentas existen)
        if (usuario == null || !UsuarioValidador.coincide(password, usuario.sal, usuario.passwordHash)) {
            return@withContext Result.failure(IllegalArgumentException("Correo o contraseña incorrectos"))
        }
        sesion.guardarSesion(usuario.email)
        Result.success(usuario.toModel())
    }

    /** Usuario con sesión guardada en DataStore (null si no hay). */
    suspend fun usuarioConSesion(): Usuario? {
        val email = sesion.emailSesion() ?: return null
        return usuarioDao.buscarPorEmail(email)?.toModel()
    }

    suspend fun cerrarSesion() = sesion.cerrarSesion()

    /** Guarda la foto elegida y la asigna al usuario. Devuelve el usuario actualizado. */
    suspend fun cambiarFoto(usuario: Usuario, uri: Uri): Usuario = withContext(Dispatchers.IO) {
        val nueva = fotos.guardar(usuario.id, uri)
        usuarioDao.actualizarFoto(usuario.id, nueva)
        fotos.borrar(usuario.fotoPath)                         // La anterior ya no se usa
        usuario.copy(fotoPath = nueva)
    }

    /** Dirección temporal que recibe la foto tomada con la cámara. */
    fun uriParaCamara(): Uri = fotos.uriParaCamara()

    /** Quita la foto de perfil (vuelve a mostrarse con iniciales). */
    suspend fun quitarFoto(usuario: Usuario): Usuario = withContext(Dispatchers.IO) {
        usuarioDao.actualizarFoto(usuario.id, null)
        fotos.borrar(usuario.fotoPath)
        usuario.copy(fotoPath = null)
    }

    /** Lista de usuarios para el administrador. */
    fun observarUsuarios(): Flow<List<Usuario>> =
        usuarioDao.observarTodos().map { lista -> lista.map { it.toModel() } }

    /** Cambia el rol de otro usuario. Solo un Admin puede hacerlo y no puede cambiarse a sí mismo. */
    suspend fun cambiarRol(admin: Usuario, usuarioId: Long, nuevoRol: Rol): Result<Unit> {
        if (admin.rol != Rol.ADMIN) return Result.failure(IllegalStateException("Solo un administrador puede cambiar roles"))
        if (admin.id == usuarioId) return Result.failure(IllegalStateException("No puedes cambiar tu propio rol"))
        usuarioDao.actualizarRol(usuarioId, nuevoRol.name)
        return Result.success(Unit)
    }

    /** Paso 1 de recuperar: devuelve la pregunta de seguridad del correo. */
    suspend fun preguntaDe(email: String): String? =
        usuarioDao.buscarPorEmail(UsuarioValidador.normalizarEmail(email))?.preguntaSeguridad

    /** Paso 2 de recuperar: si la respuesta es correcta, cambia la contraseña. */
    suspend fun restablecerPassword(email: String, respuesta: String, nuevaPassword: String): Result<Unit> =
        withContext(Dispatchers.Default) {
            val usuario = usuarioDao.buscarPorEmail(UsuarioValidador.normalizarEmail(email))
                ?: return@withContext Result.failure(IllegalArgumentException("No existe una cuenta con ese correo"))
            val respuestaOk = UsuarioValidador.coincide(
                UsuarioValidador.normalizarRespuesta(respuesta), usuario.sal, usuario.respuestaHash
            )
            if (!respuestaOk) {
                return@withContext Result.failure(IllegalArgumentException("La respuesta no es correcta"))
            }
            usuarioDao.actualizarPassword(usuario.id, UsuarioValidador.hashear(nuevaPassword, usuario.sal))
            Result.success(Unit)
        }

    companion object {
        const val ADMIN_DEMO_EMAIL = "admin@induztek.cl"
        const val ADMIN_DEMO_PASSWORD = "Admin2026"
        const val ADMIN_DEMO_RESPUESTA = "induztek"
    }
}
