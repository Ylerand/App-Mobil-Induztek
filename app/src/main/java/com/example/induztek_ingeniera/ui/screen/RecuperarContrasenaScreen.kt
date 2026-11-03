package com.example.induztek_ingeniera.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.induztek_ingeniera.model.PasoRecuperacion
import com.example.induztek_ingeniera.ui.components.Aviso
import com.example.induztek_ingeniera.ui.components.BotonAccion
import com.example.induztek_ingeniera.ui.components.CampoFormulario
import com.example.induztek_ingeniera.ui.components.PlantillaAcceso
import com.example.induztek_ingeniera.ui.components.RequisitosPassword
import com.example.induztek_ingeniera.viewmodel.UsuarioViewModel

/**
 * Recuperar contraseña en dos pasos, sin internet:
 * 1) correo de la cuenta, 2) respuesta a la pregunta de seguridad + contraseña nueva.
 */
@Composable
fun RecuperarContrasenaScreen(
    viewModel: UsuarioViewModel,
    onVolver: () -> Unit,
    onPasswordActualizada: () -> Unit                    // Vuelve al Login con el aviso de éxito
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler(onBack = onVolver)

    LaunchedEffect(estado.passwordActualizada) {
        if (estado.passwordActualizada) onPasswordActualizada()
    }

    val pasoDos = estado.pasoRecuperacion == PasoRecuperacion.RESPUESTA
    PlantillaAcceso(
        titulo = "Recuperar contraseña",
        subtitulo = if (pasoDos) "Paso 2 de 2: responde tu pregunta y crea una contraseña nueva."
        else "Paso 1 de 2: escribe el correo de tu cuenta.",
        onVolver = onVolver
    ) {
        estado.error?.let { Aviso(it) }

        CampoFormulario(
            valor = estado.email,
            onValorChange = viewModel::onEmailChange,
            etiqueta = "Correo",
            error = estado.errores.email,
            tipoTeclado = KeyboardType.Email,
            icono = Icons.Filled.Email,
            habilitado = !estado.procesando && !pasoDos,
            accionFinal = if (pasoDos) null else viewModel::buscarPregunta
        )

        if (!pasoDos) {
            BotonAccion(texto = "Continuar", cargando = estado.procesando, onClick = viewModel::buscarPregunta)
        } else {
            TextButton(onClick = viewModel::cambiarCorreoRecuperacion, modifier = Modifier.align(Alignment.End)) {
                Text("Usar otro correo")
            }
            // Pregunta elegida al crear la cuenta
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    estado.preguntaEncontrada.orEmpty(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(14.dp)
                )
            }
            CampoFormulario(
                valor = estado.respuestaSeguridad,
                onValorChange = viewModel::onRespuestaChange,
                etiqueta = "Respuesta",
                error = estado.errores.respuestaSeguridad,
                ayuda = "No importan mayúsculas ni espacios extra",
                habilitado = !estado.procesando
            )
            CampoFormulario(
                valor = estado.password,
                onValorChange = viewModel::onPasswordChange,
                etiqueta = "Contraseña nueva",
                error = estado.errores.password,
                icono = Icons.Filled.Lock,
                esPassword = true,
                habilitado = !estado.procesando
            )
            RequisitosPassword(estado.password)
            CampoFormulario(
                valor = estado.confirmarPassword,
                onValorChange = viewModel::onConfirmarPasswordChange,
                etiqueta = "Repetir contraseña nueva",
                error = estado.errores.confirmarPassword,
                icono = Icons.Filled.Lock,
                esPassword = true,
                habilitado = !estado.procesando,
                accionFinal = viewModel::restablecerPassword
            )
            BotonAccion(texto = "Guardar contraseña", cargando = estado.procesando, onClick = viewModel::restablecerPassword)
        }
    }
}
