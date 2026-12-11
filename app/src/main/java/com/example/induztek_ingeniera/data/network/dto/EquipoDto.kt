package com.example.induztek_ingeniera.data.network.dto

import com.google.gson.annotations.SerializedName

/**
 * PASO 2 (Retrofit): modelo de datos que llega en JSON desde equipos-service
 * (GET /api/equipos a través del API Gateway). Cada @SerializedName es el nombre exacto del campo JSON.
 */
data class EquipoDto(
    @SerializedName("id") val id: Long?,                    // Id interno del servidor
    @SerializedName("codigo") val codigo: String,           // Ej: TR-0142
    @SerializedName("tipo") val tipo: String?,              // TRANSFORMADOR, RELE_PROTECCION, CELDA_MT, CABLE_POTENCIA
    @SerializedName("marca") val marca: String?,            // Marca ficticia
    @SerializedName("modelo") val modelo: String?,          // Modelo ficticio
    @SerializedName("nroSerie") val nroSerie: String?,      // Número de serie ficticio
    @SerializedName("cliente") val cliente: String?,        // Razón social ficticia
    @SerializedName("instalacion") val instalacion: String? // Subestación o sala eléctrica
)
