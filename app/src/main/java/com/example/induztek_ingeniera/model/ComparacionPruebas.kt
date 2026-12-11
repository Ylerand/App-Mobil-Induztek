package com.example.induztek_ingeniera.model

import kotlin.math.abs

/** Contiene dos mediciones comparables; la diferencia se calcula sin juzgar conformidad. */
data class ComparacionPruebas(
    val actual: Prueba,
    val anterior: Prueba
) {
    /** Resultado actual menos resultado anterior, expresado en la unidad registrada. */
    val diferencia: Double
        get() = actual.valorMedicion - anterior.valorMedicion

    /** Variación porcentual respecto de la prueba anterior (null si la anterior vale 0). */
    val diferenciaPorcentual: Double?
        get() = if (anterior.valorMedicion == 0.0) null
        else diferencia / abs(anterior.valorMedicion) * 100.0

    /** true si la variación supera el umbral de alerta (misma regla que el backend: más de 20 %). */
    val superaUmbral: Boolean
        get() = diferenciaPorcentual?.let { abs(it) > UMBRAL_ALERTA_PCT } ?: false   // Sin % (anterior = 0) no hay alerta

    companion object {
        /** Variación máxima aceptada antes de avisar, igual que ComparadorHistorial del backend. */
        const val UMBRAL_ALERTA_PCT = 20.0

        /** Dos pruebas se pueden comparar si son del mismo equipo, ensayo y unidad. */
        fun sonComparables(a: Prueba, b: Prueba): Boolean =
            a.id != b.id &&
                    a.codigoEquipo.equals(b.codigoEquipo, ignoreCase = true) &&
                    a.tipoPrueba.equals(b.tipoPrueba, ignoreCase = true) &&
                    a.unidadMedicion.equals(b.unidadMedicion, ignoreCase = true)

        /** Pruebas anteriores a [actual] que se pueden comparar con ella, la más reciente primero. */
        fun opcionesAnteriores(pruebas: List<Prueba>, actual: Prueba): List<Prueba> =
            pruebas
                .filter { sonComparables(actual, it) && it.fechaHora < actual.fechaHora }
                .sortedByDescending { it.fechaHora }

        /** Busca el registro previo del mismo equipo, ensayo y unidad. */
        fun buscar(pruebas: List<Prueba>, actual: Prueba): ComparacionPruebas? {
            val anterior = opcionesAnteriores(pruebas, actual).firstOrNull() ?: return null
            return ComparacionPruebas(actual = actual, anterior = anterior)
        }
    }
}
