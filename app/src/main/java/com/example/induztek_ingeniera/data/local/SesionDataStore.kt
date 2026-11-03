package com.example.induztek_ingeniera.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// DataStore de la app (un archivo de preferencias)
private val Context.dataStore by preferencesDataStore(name = "induztek_sesion")

/** Recuerda qué usuario inició sesión, para no pedir la clave cada vez que se abre la app. */
class SesionDataStore(private val context: Context) {

    private val emailKey = stringPreferencesKey("email_sesion")

    suspend fun guardarSesion(email: String) {
        context.dataStore.edit { it[emailKey] = email }
    }

    suspend fun cerrarSesion() {
        context.dataStore.edit { it.remove(emailKey) }
    }

    /** Correo con sesión activa, o null si no hay sesión. */
    suspend fun emailSesion(): String? = context.dataStore.data.map { it[emailKey] }.first()
}
