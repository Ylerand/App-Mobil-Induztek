package com.example.induztek_ingeniera.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.induztek_ingeniera.ui.theme.DegradadoCobre
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Foto o logo de perfil en un círculo; si no hay foto, muestra las iniciales sobre cobre. */
@Composable
fun AvatarUsuario(nombre: String, fotoPath: String?, tamano: Dp = 52.dp, modifier: Modifier = Modifier) {
    // La imagen se lee del archivo fuera del hilo principal
    val foto by produceState<ImageBitmap?>(initialValue = null, fotoPath) {
        value = withContext(Dispatchers.IO) {
            fotoPath?.takeIf { File(it).exists() }?.let { BitmapFactory.decodeFile(it)?.asImageBitmap() }
        }
    }
    Box(
        modifier
            .size(tamano)
            .clip(CircleShape)
            .background(DegradadoCobre)
            .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        val imagen = foto
        if (imagen != null) {
            Image(
                bitmap = imagen,
                contentDescription = "Foto de perfil de $nombre",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                iniciales(nombre),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (tamano.value * 0.36f).sp
            )
        }
    }
}

/** "Técnico Prueba" -> "TP". */
fun iniciales(nombre: String): String = nombre.split(" ").filter { it.isNotBlank() }.take(2)
    .joinToString("") { it.first().uppercase() }.ifBlank { "IZ" }
