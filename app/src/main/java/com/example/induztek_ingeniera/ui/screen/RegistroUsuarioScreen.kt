package com.example.induztek_ingeniera.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.induztek_ingeniera.model.Rol
import com.example.induztek_ingeniera.model.UsuarioValidador
import com.example.induztek_ingeniera.ui.components.Aviso
import com.example.induztek_ingeniera.ui.components.BotonAccion
import com.example.induztek_ingeniera.ui.components.CampoFormulario
import com.example.induztek_ingeniera.ui.components.PlantillaAcceso
import com.example.induztek_ingeniera.ui.components.RequisitosPassword
import com.example.induztek_ingeniera.viewmodel.UsuarioViewModel

/** Crear cuenta de técnico: datos, contraseña segura y pregunta para recuperarla. */
@Composable
fun RegistroUsuarioScreen(
    viewModel: UsuarioViewModel,
    onVolver: () -> Unit
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler(onBack = onVolver)                         // Botón atrás del teléfono

    PlantillaAcceso(
        titulo = "Crear cuenta",
        subtitulo = "Tus pruebas quedarán registradas a tu nombre.",
        onVolver = onVolver
    ) {
        estado.error?.let { Aviso(it) }

        // Rol en Induztek: Técnico o Supervisor; Administrador solo con el código de la empresa
        val esAdmin = UsuarioValidador.esCodigoAdmin(estado.codigoAdmin)
        SelectorRol(
            seleccionado = estado.rol,
            esAdmin = esAdmin,
            error = estado.errores.rol,
            habilitado = !estado.procesando,
            onElegir = viewModel::onRolChange
        )
        CampoFormulario(
            valor = estado.codigoAdmin,
            onValorChange = viewModel::onCodigoAdminChange,
            etiqueta = "Código de administrador (opcional)",
            error = estado.errores.codigoAdmin,
            ayuda = if (esAdmin) "Código correcto: la cuenta se creará como Administrador"
            else "Solo si Induztek te entregó un código de administrador",
            icono = Icons.Filled.Lock,
            esPassword = true,
            habilitado = !estado.procesando
        )

        CampoFormulario(
            valor = estado.nombre,
            onValorChange = viewModel::onNombreChange,
            etiqueta = "Nombre y apellido",
            error = estado.errores.nombre,
            icono = Icons.Filled.Person,
            habilitado = !estado.procesando
        )
        CampoFormulario(
            valor = estado.email,
            onValorChange = viewModel::onEmailChange,
            etiqueta = "Correo",
            error = estado.errores.email,
            tipoTeclado = KeyboardType.Email,
            icono = Icons.Filled.Email,
            habilitado = !estado.procesando
        )
        CampoFormulario(
            valor = estado.password,
            onValorChange = viewModel::onPasswordChange,
            etiqueta = "Contraseña",
            error = estado.errores.password,
            icono = Icons.Filled.Lock,
            esPassword = true,
            habilitado = !estado.procesando
        )
        RequisitosPassword(estado.password)
        CampoFormulario(
            valor = estado.confirmarPassword,
            onValorChange = viewModel::onConfirmarPasswordChange,
            etiqueta = "Repetir contraseña",
            error = estado.errores.confirmarPassword,
            icono = Icons.Filled.Lock,
            esPassword = true,
            habilitado = !estado.procesando
        )
        SelectorPregunta(
            seleccionada = estado.preguntaSeguridad,
            error = estado.errores.preguntaSeguridad,
            habilitado = !estado.procesando,
            onElegir = viewModel::onPreguntaChange
        )
        CampoFormulario(
            valor = estado.respuestaSeguridad,
            onValorChange = viewModel::onRespuestaChange,
            etiqueta = "Respuesta",
            error = estado.errores.respuestaSeguridad,
            ayuda = "Sirve para recuperar tu contraseña sin internet",
            habilitado = !estado.procesando,
            accionFinal = viewModel::registrarUsuario
        )
        BotonAccion(texto = "Crear cuenta", cargando = estado.procesando, onClick = viewModel::registrarUsuario)
        TextButton(onClick = onVolver, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Ya tengo cuenta: iniciar sesión")
        }
    }
}

/** Pregunta "¿Cuál es tu rol?" con una tarjeta por opción. */
@Composable
private fun SelectorRol(
    seleccionado: Rol?,
    esAdmin: Boolean,
    error: String?,
    habilitado: Boolean,
    onElegir: (Rol) -> Unit
) {
    Text("¿Cuál es tu rol en Induztek?", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
    if (esAdmin) {
        Aviso("Código de administrador válido: esta cuenta será Administrador y podrá asignar roles.", esError = false)
        return
    }
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Rol.opcionesRegistro.forEach { rol ->
            val elegido = rol == seleccionado
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (elegido) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    when {
                        elegido -> MaterialTheme.colorScheme.primary
                        error != null -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = elegido,
                        enabled = habilitado,
                        role = Role.RadioButton,
                        onClick = { onElegir(rol) }
                    )
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = elegido, onClick = null, enabled = habilitado)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(rol.etiqueta, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(rol.descripcion, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
    error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
    Text(
        "El rol Administrador requiere el código de la empresa o que otro administrador te lo asigne.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(4.dp))
}

/** Lista desplegable con las preguntas de seguridad. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorPregunta(
    seleccionada: String,
    error: String?,
    habilitado: Boolean,
    onElegir: (String) -> Unit
) {
    var abierto by rememberSaveable { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = abierto, onExpandedChange = { if (habilitado) abierto = it }) {
        OutlinedTextField(
            value = seleccionada.ifBlank { "Seleccionar..." },
            onValueChange = {},
            readOnly = true,
            enabled = habilitado,
            label = { Text("Pregunta de seguridad") },
            isError = error != null,
            supportingText = { error?.let { Text(it) } },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = abierto) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            UsuarioValidador.preguntas.forEach { pregunta ->
                DropdownMenuItem(
                    text = { Text(pregunta) },
                    onClick = { onElegir(pregunta); abierto = false }
                )
            }
        }
    }
}
