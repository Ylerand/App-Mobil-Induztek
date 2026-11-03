package com.example.induztek_ingeniera.model

import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Reglas de validación de los formularios de usuario y protección de contraseñas. */
object UsuarioValidador {

    const val MIN_PASSWORD = 8

    /** Preguntas para recuperar la contraseña sin necesidad de internet ni correo. */
    val preguntas = listOf(
        "¿Nombre de tu primera mascota?",
        "¿Ciudad donde naciste?",
        "¿Nombre de tu escuela básica?",
        "¿Marca de tu primer instrumento de medición?"
    )

    private val regexEmail = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validarEmail(email: String): String? = when {
        email.isBlank() -> "Escribe tu correo"
        !regexEmail.matches(email.trim()) -> "Correo no válido (ej: nombre@induztek.cl)"
        else -> null
    }

    fun validarNombre(nombre: String): String? = when {
        nombre.isBlank() -> "Escribe tu nombre"
        nombre.trim().length < 3 -> "El nombre debe tener al menos 3 letras"
        nombre.any { it.isDigit() } -> "El nombre no debe tener números"
        else -> null
    }

    /** Contraseña segura: mínimo 8 caracteres, con letras y números. */
    fun validarPasswordNueva(password: String): String? = when {
        password.isBlank() -> "Escribe una contraseña"
        password.length < MIN_PASSWORD -> "Mínimo $MIN_PASSWORD caracteres"
        password.none { it.isLetter() } || password.none { it.isDigit() } -> "Debe tener letras y números"
        password.contains(' ') -> "No puede tener espacios"
        else -> null
    }

    fun validarConfirmacion(password: String, confirmar: String): String? = when {
        confirmar.isBlank() -> "Repite la contraseña"
        confirmar != password -> "Las contraseñas no coinciden"
        else -> null
    }

    fun validarPregunta(pregunta: String): String? =
        if (pregunta.isBlank()) "Elige una pregunta de seguridad" else null

    fun validarRespuesta(respuesta: String): String? = when {
        respuesta.isBlank() -> "Escribe la respuesta"
        respuesta.trim().length < 2 -> "Respuesta demasiado corta"
        else -> null
    }

    /** Login: solo revisa que los campos no estén vacíos (la clave se compara después). */
    fun validarLogin(estado: UsuarioUiState) = UsuarioErrores(
        email = validarEmail(estado.email),
        password = if (estado.password.isBlank()) "Escribe tu contraseña" else null
    )

    // ----------------- CÓDIGO DE ADMINISTRADOR -----------------
    // Induztek entrega el código solo a sus administradores. En la app se guarda únicamente su hash,
    // así no aparece en texto plano en el código. (Con el backend, los Admin los creará el servidor.)
    private const val SAL_CODIGO_ADMIN = "induztek-admin"
    private const val HASH_CODIGO_ADMIN = "67c44ddc7d14bef7cb81af380bcfe440e94d891271c805c690d56edda909f525"

    /** true si el código escrito es el código de administrador de Induztek. */
    fun esCodigoAdmin(codigo: String): Boolean =
        codigo.isNotBlank() && coincide(codigo.trim().uppercase(), SAL_CODIGO_ADMIN, HASH_CODIGO_ADMIN)

    /** Código opcional: vacío = cuenta normal; escrito = debe ser el correcto. */
    fun validarCodigoAdmin(codigo: String): String? =
        if (codigo.isBlank() || esCodigoAdmin(codigo)) null else "Código de administrador incorrecto"

    /** El rol es obligatorio, salvo que el código de administrador sea correcto. */
    fun validarRol(estado: UsuarioUiState): String? = when {
        esCodigoAdmin(estado.codigoAdmin) -> null
        estado.rol == null -> "Elige si eres técnico o supervisor"
        estado.rol !in Rol.opcionesRegistro -> "Ese rol solo lo asigna un administrador"
        else -> null
    }

    /** Rol que se guarda: Admin solo con el código correcto; si no, el rol elegido (nunca Admin). */
    fun rolParaNuevaCuenta(codigoAdmin: String, elegido: Rol?): Rol = when {
        esCodigoAdmin(codigoAdmin) -> Rol.ADMIN
        elegido in Rol.opcionesRegistro -> elegido!!
        else -> Rol.TECNICO
    }

    fun validarRegistro(estado: UsuarioUiState) = UsuarioErrores(
        nombre = validarNombre(estado.nombre),
        email = validarEmail(estado.email),
        password = validarPasswordNueva(estado.password),
        confirmarPassword = validarConfirmacion(estado.password, estado.confirmarPassword),
        preguntaSeguridad = validarPregunta(estado.preguntaSeguridad),
        respuestaSeguridad = validarRespuesta(estado.respuestaSeguridad),
        rol = validarRol(estado),
        codigoAdmin = validarCodigoAdmin(estado.codigoAdmin)
    )

    /** Paso 2 de recuperar: respuesta + contraseña nueva. */
    fun validarNuevaPassword(estado: UsuarioUiState) = UsuarioErrores(
        respuestaSeguridad = validarRespuesta(estado.respuestaSeguridad),
        password = validarPasswordNueva(estado.password),
        confirmarPassword = validarConfirmacion(estado.password, estado.confirmarPassword)
    )

    /** Mismo formato para guardar y comparar correos (sin espacios y en minúsculas). */
    fun normalizarEmail(email: String): String = email.trim().lowercase()

    /** Respuesta de seguridad sin importar mayúsculas ni espacios extra. */
    fun normalizarRespuesta(respuesta: String): String =
        respuesta.trim().lowercase().replace(Regex("\\s+"), " ")

    // ----------------- PROTECCIÓN DE CONTRASEÑAS -----------------

    /** Sal aleatoria distinta para cada usuario (hexadecimal). */
    fun generarSal(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.toHex()
    }

    /**
     * Hash PBKDF2 (10.000 iteraciones). Aunque alguien copie la base de datos,
     * no puede leer las contraseñas. PBKDF2WithHmacSHA1 existe desde Android 1, compatible con minSdk 24.
     */
    fun hashear(texto: String, sal: String): String {
        val spec = PBEKeySpec(texto.toCharArray(), sal.toByteArray(), 10_000, 256)
        val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded
        spec.clearPassword()
        return bytes.toHex()
    }

    /** Compara en tiempo constante para no dar pistas por el tiempo de respuesta. */
    fun coincide(texto: String, sal: String, hashGuardado: String): Boolean {
        val calculado = hashear(texto, sal)
        if (calculado.length != hashGuardado.length) return false
        var diferencia = 0
        for (i in calculado.indices) diferencia = diferencia or (calculado[i].code xor hashGuardado[i].code)
        return diferencia == 0
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
}
