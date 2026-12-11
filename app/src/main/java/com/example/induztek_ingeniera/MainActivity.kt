package com.example.induztek_ingeniera

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.induztek_ingeniera.data.external.OpenMeteoProvider
import com.example.induztek_ingeniera.data.local.FotoPerfilStorage
import com.example.induztek_ingeniera.data.local.InduztekDatabase
import com.example.induztek_ingeniera.data.local.SesionDataStore
import com.example.induztek_ingeniera.data.network.RetrofitProvider
import com.example.induztek_ingeniera.data.repository.ClimaRepository
import com.example.induztek_ingeniera.data.repository.PruebaRepository
import com.example.induztek_ingeniera.data.repository.ServidorRepository
import com.example.induztek_ingeniera.data.repository.UsuarioRepository
import com.example.induztek_ingeniera.navigation.AppNavigation
import com.example.induztek_ingeniera.ui.theme.InduztekIngenieriaTheme
import com.example.induztek_ingeniera.viewmodel.PruebaViewModelFactory

/** Punto de entrada: arma Room + DataStore + Retrofit -> Repositorios -> Factory y muestra la navegación en Compose. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Íconos blancos en la barra de estado: la barra superior de la app es azul
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))

        // Dependencias (inyección manual)
        val database = InduztekDatabase.getDatabase(applicationContext)
        val repository = PruebaRepository(database.pruebaDao())
        val usuarioRepository = UsuarioRepository(
            database.usuarioDao(),
            SesionDataStore(applicationContext),
            FotoPerfilStorage(applicationContext)
        )
        val servidorRepository = ServidorRepository(RetrofitProvider.api)   // Backend Spring Boot (Retrofit)
        val climaRepository = ClimaRepository(OpenMeteoProvider.api)          // API externa (Open-Meteo)
        val factory = PruebaViewModelFactory(repository, usuarioRepository, servidorRepository, climaRepository)

        setContent {
            InduztekIngenieriaTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppNavigation(factory = factory)
                }
            }
        }
    }
}
