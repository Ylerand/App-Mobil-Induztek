package com.example.induztek_ingeniera.model

/** Reúne las reglas sencillas para aceptar o rechazar un formulario. */
object PruebaValidador {

    /** Largo máximo de las observaciones (para que quepan en el protocolo). */
    const val MAX_OBSERVACIONES = 300

    /** Comprueba que los datos necesarios estén presentes y que la medición sea numérica. */
    fun validar(estado: PruebaUiState): PruebaErrores {
        val medicion = convertirMedicion(estado.valorMedicion)
        return PruebaErrores(
            tipoEquipo = if (estado.tipoEquipo.isBlank()) "Escribe el tipo de equipo" else null,
            codigoEquipo = when {
                estado.codigoEquipo.isBlank() -> "Escribe el código del equipo"
                estado.codigoEquipo.trim().length < 3 -> "El código debe tener al menos 3 caracteres"
                else -> null
            },
            tipoPrueba = if (estado.tipoPrueba.isBlank()) "Escribe el tipo de ensayo" else null,
            instalacion = if (estado.instalacion.isBlank()) "Escribe la instalación" else null,
            valorMedicion = when {
                estado.valorMedicion.isBlank() -> "Escribe el valor medido"
                medicion == null -> "Escribe un número válido (ej: 4,8)"
                else -> null
            },
            unidadMedicion = if (estado.unidadMedicion.isBlank()) "Escribe la unidad" else null,
            observaciones = if (estado.observaciones.length > MAX_OBSERVACIONES)
                "Máximo $MAX_OBSERVACIONES caracteres" else null
        )
    }

    /** Acepta coma o punto decimal, pero rechaza texto y valores infinitos. */
    fun convertirMedicion(texto: String): Double? = texto.trim()
        .replace(',', '.')
        .toDoubleOrNull()
        ?.takeIf { it.isFinite() }

    /** Crea la prueba a guardar a partir del formulario (solo si no hay errores). */
    fun crearPrueba(
        estado: PruebaUiState,
        registradoPor: String = "",
        fechaHora: Long = System.currentTimeMillis(),
        registradoPorEmail: String = "",
        rolRegistro: String = ""
    ): Prueba? {
        if (validar(estado).hayErrores()) return null
        return Prueba(
            tipoEquipo = estado.tipoEquipo.trim(),
            codigoEquipo = estado.codigoEquipo.trim().uppercase(),     // TR-0142 y tr-0142 son el mismo equipo
            tipoPrueba = estado.tipoPrueba.trim(),
            instalacion = estado.instalacion.trim(),
            valorMedicion = convertirMedicion(estado.valorMedicion) ?: return null,
            unidadMedicion = estado.unidadMedicion.trim(),
            fechaHora = fechaHora,
            observaciones = estado.observaciones.trim(),
            registradoPor = registradoPor,
            registradoPorEmail = registradoPorEmail,
            rolRegistro = rolRegistro
        )
    }

    /** Copia los datos de una prueba guardada al formulario (para editarla). */
    fun llenarFormulario(estado: PruebaUiState, prueba: Prueba): PruebaUiState = estado.copy(
        tipoEquipo = prueba.tipoEquipo,
        codigoEquipo = prueba.codigoEquipo,
        tipoPrueba = prueba.tipoPrueba,
        instalacion = prueba.instalacion,
        valorMedicion = textoEditable(prueba.valorMedicion),
        unidadMedicion = prueba.unidadMedicion,
        observaciones = prueba.observaciones,
        errores = PruebaErrores(),
        editandoId = prueba.id
    )

    /**
     * Arma la prueba editada: toma los campos nuevos del formulario y conserva
     * el id, la fecha y el autor originales (editar no cambia quién la registró).
     */
    fun aplicarCambios(estado: PruebaUiState, original: Prueba): Prueba? =
        crearPrueba(
            estado,
            registradoPor = original.registradoPor,
            fechaHora = original.fechaHora,
            registradoPorEmail = original.registradoPorEmail,
            rolRegistro = original.rolRegistro
        )?.copy(id = original.id)

    /** Valor completo con coma decimal y sin separador de miles, ej: 1250.5 -> "1250,5". */
    fun textoEditable(valor: Double): String =
        java.math.BigDecimal.valueOf(valor).stripTrailingZeros().toPlainString().replace('.', ',')
}
