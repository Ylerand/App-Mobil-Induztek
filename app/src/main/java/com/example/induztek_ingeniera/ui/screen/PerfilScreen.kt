package com.example.induztek_ingeniera.ui.screen

import android.content.ActivityNotFoundException
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.induztek_ingeniera.ui.components.AvatarUsuario
import com.example.induztek_ingeniera.viewmodel.UsuarioViewModel

/** Mi perfil: datos de la cuenta y foto o logo desde la galería o la cámara (recursos nativos). */
@Composable
fun PerfilScreen(viewModel: UsuarioViewModel) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val usuario = estado.usuarioActual ?: return

    // Selector de fotos de Android: no pide permisos y solo entrega la imagen elegida
    val elegirFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.cambiarFoto(uri)
    }

    // Cámara del teléfono (recurso nativo): la foto queda en un archivo temporal y luego se guarda como perfil
    var uriCamara by rememberSaveable { mutableStateOf<Uri?>(null) }
    val tomarFoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { exito ->
        val uri = uriCamara
        if (exito && uri != null) viewModel.cambiarFoto(uri)
    }
    val abrirCamara: () -> Unit = {
        viewModel.uriParaCamara()?.let { uri ->
            uriCamara = uri
            try {
                tomarFoto.launch(uri)
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(context, "Este teléfono no tiene una app de cámara", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AvatarUsuario(nombre = usuario.nombre, fotoPath = usuario.fotoPath, tamano = 132.dp)
        Text(usuario.nombre, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        EtiquetaRol(usuario.rol)
        Text(usuario.email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Button(
            onClick = { elegirFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            enabled = !estado.procesando,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (estado.procesando) {
                CircularProgressIndicator(strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.padding(end = 8.dp).height(18.dp).width(18.dp))
                Text("Guardando foto...")
            } else {
                Icon(Icons.Filled.Face, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (usuario.fotoPath == null) "Elegir foto o logo de la galería" else "Cambiar desde la galería")
            }
        }
        OutlinedButton(onClick = abrirCamara, enabled = !estado.procesando, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.AccountCircle, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Tomar foto con la cámara")
        }
        if (usuario.fotoPath != null) {
            OutlinedButton(onClick = viewModel::quitarFoto, enabled = !estado.procesando, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Delete, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Quitar foto")
            }
        }

        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Qué puedes hacer como ${usuario.rol.etiqueta}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Text(usuario.rol.descripcion, style = MaterialTheme.typography.bodyMedium)
                Text(
                    "La foto se guarda solo en este teléfono y se muestra en el menú lateral.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
