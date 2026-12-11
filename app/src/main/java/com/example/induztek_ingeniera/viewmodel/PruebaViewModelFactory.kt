package com.example.induztek_ingeniera.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.induztek_ingeniera.data.repository.ClimaRepository
import com.example.induztek_ingeniera.data.repository.PruebaRepository
import com.example.induztek_ingeniera.data.repository.ServidorRepository
import com.example.induztek_ingeniera.data.repository.UsuarioRepository

/** Crea los ViewModel de la app entregándoles su repositorio (inyección manual). */
class PruebaViewModelFactory(
    private val repository: PruebaRepository,
    private val usuarioRepository: UsuarioRepository,
    private val servidorRepository: ServidorRepository,         // Microservicios propios vía Retrofit
    private val climaRepository: ClimaRepository                // API externa Open-Meteo vía Retrofit
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PruebaViewModel::class.java)) {
            return PruebaViewModel(repository) as T
        }
        if (modelClass.isAssignableFrom(UsuarioViewModel::class.java)) {
            return UsuarioViewModel(usuarioRepository) as T
        }
        if (modelClass.isAssignableFrom(ServidorViewModel::class.java)) {
            return ServidorViewModel(servidorRepository) as T
        }
        if (modelClass.isAssignableFrom(ProtocolosServidorViewModel::class.java)) {
            return ProtocolosServidorViewModel(servidorRepository) as T
        }
        if (modelClass.isAssignableFrom(ClimaViewModel::class.java)) {
            return ClimaViewModel(climaRepository) as T
        }
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}
