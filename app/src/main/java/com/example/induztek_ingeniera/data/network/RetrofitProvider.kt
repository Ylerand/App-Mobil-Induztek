package com.example.induztek_ingeniera.data.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * PASO 4 (Retrofit): cliente único (singleton) para toda la app.
 * "object" crea una sola instancia y "by lazy" la arma la primera vez que se usa.
 */
object RetrofitProvider {

    // 10.0.2.2 = "localhost" del computador visto desde el emulador de Android.
    // En un celular real, cambiar por la IP del computador donde corre el API Gateway (ej: http://192.168.1.50:8080/).
    const val BASE_URL = "http://10.0.2.2:8080/"

    // Tiempos cortos: en terreno la red es inestable y no queremos dejar al técnico esperando
    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    // Retrofit con la URL base y el conversor Gson (JSON <-> data class)
    val api: InduztekApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(InduztekApiService::class.java)
    }
}
