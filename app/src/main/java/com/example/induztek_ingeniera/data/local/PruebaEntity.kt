package com.example.induztek_ingeniera.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.induztek_ingeniera.model.Prueba

/** Tabla "pruebas" de SQLite: una fila por cada ensayo registrado en terreno. */
@Entity(
    tableName = "pruebas",
    indices = [Index("codigoEquipo")]          // Búsquedas rápidas por equipo (historial y comparación)
)
data class PruebaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val tipoEquipo: String,                    // Ej: Transformador de poder
    val codigoEquipo: String,                  // Ej: TR-0142
    val tipoPrueba: String,                    // Ej: Resistencia de aislamiento
    val instalacion: String,                   // Ej: Subestación Norte
    val valorMedicion: Double,                 // Valor medido
    val unidadMedicion: String,                // Ej: MΩ
    val fechaHora: Long,                       // Epoch millis
    val observaciones: String,
    @ColumnInfo(defaultValue = "''")
    val registradoPor: String = "",        // Usuario que registró la prueba (v2)
    @ColumnInfo(defaultValue = "''")
    val registradoPorEmail: String = "",   // Su correo (v3)
    @ColumnInfo(defaultValue = "''")
    val rolRegistro: String = ""           // Su rol al registrar (v3)
)

/** Convierte la fila de Room al modelo que usa la interfaz. */
fun PruebaEntity.toModel(): Prueba = Prueba(
    id = id,
    tipoEquipo = tipoEquipo,
    codigoEquipo = codigoEquipo,
    tipoPrueba = tipoPrueba,
    instalacion = instalacion,
    valorMedicion = valorMedicion,
    unidadMedicion = unidadMedicion,
    fechaHora = fechaHora,
    observaciones = observaciones,
    registradoPor = registradoPor,
    registradoPorEmail = registradoPorEmail,
    rolRegistro = rolRegistro
)

/** Convierte el modelo a fila de Room para guardarlo. */
fun Prueba.toEntity(): PruebaEntity = PruebaEntity(
    id = id,
    tipoEquipo = tipoEquipo,
    codigoEquipo = codigoEquipo,
    tipoPrueba = tipoPrueba,
    instalacion = instalacion,
    valorMedicion = valorMedicion,
    unidadMedicion = unidadMedicion,
    fechaHora = fechaHora,
    observaciones = observaciones,
    registradoPor = registradoPor,
    registradoPorEmail = registradoPorEmail,
    rolRegistro = rolRegistro
)
