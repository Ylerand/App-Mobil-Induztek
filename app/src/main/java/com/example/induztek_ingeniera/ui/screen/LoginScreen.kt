package com.example.induztek_ingeniera.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.induztek_ingeniera.ui.components.Aviso
import com.example.induztek_ingeniera.ui.components.BotonAccion
import com.example.induztek_ingeniera.ui.components.CampoFormulario
import com.example.induztek_ingeniera.ui.components.PlantillaAcceso
import com.example.induztek_ingeniera.viewmodel.UsuarioViewModel

/** Inicio de sesión del técnico con correo y contraseña (cuentas guardadas en Room). */
@Composable
fun LoginScreen(
    viewModel: UsuarioViewModel,
    onCrearCuenta: () -> Unit,
    onOlvidePassword: () -> Unit
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    PlantillaAcceso(
        titulo = "Iniciar sesión",
        subtitulo = "Ingresa para registrar y consultar tus pruebas en terreno."
    ) {
        if (estado.passwordActualizada) {
            Aviso("Contraseña actualizada. Ingresa con tu nueva contraseña.", esError = false)
            TextButton(onClick = viewModel::passwordActualizadaVista, modifier = Modifier.align(Alignment.End)) {
                Text("Entendido")
            }
        }
        estado.error?.let { Aviso(it) }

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
            habilitado = !estado.procesando,
            accionFinal = viewModel::iniciarSesion
        )
        TextButton(onClick = onOlvidePassword, modifier = Modifier.align(Alignment.End)) {
            Text("¿Olvidaste tu contraseña?")
        }
        BotonAccion(texto = "Ingresar", cargando = estado.procesando, onClick = viewModel::iniciarSesion)

        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HorizontalDivider(Modifier.weight(1f))
            Text("¿Eres nuevo?", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            HorizontalDivider(Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onCrearCuenta,
            enabled = !estado.procesando,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Crear cuenta", color = MaterialTheme.colorScheme.secondary)
        }
    }
}
