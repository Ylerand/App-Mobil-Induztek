package com.example.induztek_ingeniera.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.induztek_ingeniera.ui.components.EstadoCargando
import com.example.induztek_ingeniera.ui.components.EstadoMensaje
import com.example.induztek_ingeniera.model.Rol
import com.example.induztek_ingeniera.model.Usuario
import com.example.induztek_ingeniera.ui.components.AvatarUsuario
import com.example.induztek_ingeniera.viewmodel.UsuarioViewModel

/** Solo Admin: lista de cuentas del teléfono y cambio de rol (Técnico, Supervisor, Administrador). */
@Composable
fun UsuariosScreen(viewModel: UsuarioViewModel) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val usuarios by viewModel.usuarios.collectAsStateWithLifecycle()
    val admin = estado.usuarioActual

    if (admin?.rol?.puedeGestionarUsuarios != true) {
        EstadoMensaje("Acceso restringido", "Solo un administrador puede gestionar usuarios y roles.")
        return
    }
    if (usuarios.isEmpty()) { EstadoCargando(); return }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "${usuarios.size} cuentas en este teléfono. El cambio de rol se aplica la próxima vez que esa persona inicie sesión.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(usuarios, key = { it.id }) { usuario ->
            TarjetaUsuario(
                usuario = usuario,
                esUstedMismo = usuario.id == admin.id,
                onCambiarRol = { rol -> viewModel.cambiarRol(usuario, rol) }
            )
        }
    }
}

@Composable
private fun TarjetaUsuario(usuario: Usuario, esUstedMismo: Boolean, onCambiarRol: (Rol) -> Unit) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarUsuario(nombre = usuario.nombre, fotoPath = usuario.fotoPath, tamano = 44.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(usuario.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(usuario.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                EtiquetaRol(usuario.rol)
            }
            if (esUstedMismo) {
                Text(
                    "Esta es tu cuenta: no puedes cambiar tu propio rol.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Rol.entries.forEach { rol ->
                        FilterChip(
                            selected = usuario.rol == rol,
                            onClick = { onCambiarRol(rol) },
                            label = { Text(rol.etiqueta) }
                        )
                    }
                }
            }
        }
    }
}

/** Etiqueta de color con el rol: cobre = Admin, azul = Supervisor, turquesa = Técnico. */
@Composable
fun EtiquetaRol(rol: Rol) {
    val (fondo, texto) = when (rol) {
        Rol.ADMIN -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        Rol.SUPERVISOR -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        Rol.TECNICO -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
    }
    Surface(color = fondo, contentColor = texto, shape = RoundedCornerShape(50)) {
        Text(
            rol.etiqueta,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
