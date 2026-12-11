package com.example.induztek_ingeniera.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.induztek_ingeniera.model.Rol
import com.example.induztek_ingeniera.model.Usuario
import com.example.induztek_ingeniera.navigation.Screen
import com.example.induztek_ingeniera.ui.screen.EtiquetaRol
import com.example.induztek_ingeniera.ui.theme.DegradadoInduztek

/** Opción del menú lateral. */
private data class OpcionMenu(val screen: Screen, val icono: ImageVector, val texto: String)

// Opciones agrupadas por sección (el menú muestra un subtítulo antes de cada grupo)
private val opcionesTerreno = listOf(
    OpcionMenu(Screen.Inicio, Icons.Filled.Home, "Inicio"),
    OpcionMenu(Screen.Registro, Icons.Filled.Add, "Registrar prueba"),
    OpcionMenu(Screen.Historial, Icons.AutoMirrored.Filled.List, "Historial"),
    OpcionMenu(Screen.Comparacion, Icons.Filled.Search, "Comparar pruebas"),
    OpcionMenu(Screen.Clima, Icons.Filled.Place, "Clima en terreno")
)
private val opcionesServidor = listOf(
    OpcionMenu(Screen.Servidor, Icons.Filled.Refresh, "Servidor y sincronización"),
    OpcionMenu(Screen.ProtocolosServidor, Icons.Filled.Edit, "Protocolos en el servidor")
)

/** Menú lateral (Navigation Drawer): técnico con sesión, pantallas principales y cerrar sesión. */
@Composable
fun InduztekDrawer(
    rutaActual: String?,
    usuario: Usuario?,
    onNavegar: (Screen) -> Unit,
    onCerrarSesion: () -> Unit
) {
    // Cada rol ve solo las opciones que puede usar
    val rol = usuario?.rol ?: Rol.TECNICO
    val terreno = opcionesTerreno.filter { it.screen != Screen.Comparacion || rol.puedeComparar }
    val cuenta = (if (rol.puedeGestionarUsuarios) listOf(OpcionMenu(Screen.Usuarios, Icons.Filled.Person, "Usuarios y roles")) else emptyList()) +
            listOf(
                OpcionMenu(Screen.Perfil, Icons.Filled.Face, "Mi perfil"),
                OpcionMenu(Screen.Recursos, Icons.Filled.Info, "Recursos del caso")
            )

    ModalDrawerSheet(drawerShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)) {
      // El contenido se desplaza si la pantalla es baja (teléfono horizontal)
      Column(Modifier.verticalScroll(rememberScrollState())) {
        // Encabezado de color con los datos del técnico
        Column(
            Modifier
                .fillMaxWidth()
                .background(DegradadoInduztek)
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarUsuario(nombre = usuario?.nombre.orEmpty(), fotoPath = usuario?.fotoPath)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        usuario?.nombre ?: "Induztek Ingeniería SpA",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        usuario?.email ?: "Protocolos de pruebas eléctricas",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            if (usuario != null) {
                EtiquetaRol(usuario.rol)
                Spacer(Modifier.height(8.dp))
            }
            Text(
                "Induztek Ingeniería SpA · Protocolos de pruebas",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.75f)
            )
        }
        Spacer(Modifier.height(8.dp))
        SubtituloMenu("Trabajo en terreno")
        terreno.forEach { ItemMenu(it, rutaActual, onNavegar) }
        SubtituloMenu("Servidor (Retrofit)")
        opcionesServidor.forEach { ItemMenu(it, rutaActual, onNavegar) }
        SubtituloMenu("Cuenta")
        cuenta.forEach { ItemMenu(it, rutaActual, onNavegar) }
        Spacer(Modifier.height(8.dp))
        HorizontalDivider(Modifier.padding(horizontal = 28.dp))
        Spacer(Modifier.height(8.dp))
        NavigationDrawerItem(
            icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null) },
            label = { Text("Cerrar sesión") },
            selected = false,
            onClick = onCerrarSesion,
            colors = NavigationDrawerItemDefaults.colors(
                unselectedIconColor = MaterialTheme.colorScheme.error,
                unselectedTextColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
        Spacer(Modifier.height(12.dp))
      }
    }
}

/** Subtítulo pequeño que separa los grupos del menú. */
@Composable
private fun SubtituloMenu(texto: String) {
    Text(
        texto.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 28.dp, top = 12.dp, bottom = 6.dp)
    )
}

/** Una opción del menú: resalta la pantalla actual. */
@Composable
private fun ItemMenu(opcion: OpcionMenu, rutaActual: String?, onNavegar: (Screen) -> Unit) {
    NavigationDrawerItem(
        icon = { Icon(opcion.icono, contentDescription = null) },
        label = { Text(opcion.texto) },
        selected = rutaActual == opcion.screen.route,
        onClick = { onNavegar(opcion.screen) },
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
            unselectedIconColor = MaterialTheme.colorScheme.secondary
        ),
        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
    )
}
