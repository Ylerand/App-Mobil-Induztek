package com.example.induztek_ingeniera.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

/**
 * Campo de texto reutilizable: muestra el error en rojo o una ayuda debajo del campo.
 * Con [esPassword] oculta el texto y agrega el botón Mostrar/Ocultar.
 */
@Composable
fun CampoFormulario(
    valor: String,
    onValorChange: (String) -> Unit,
    etiqueta: String,
    error: String?,
    modifier: Modifier = Modifier,
    ayuda: String? = null,                                   // Texto gris cuando no hay error
    tipoTeclado: KeyboardType = KeyboardType.Text,
    unaLinea: Boolean = true,
    lineasMinimas: Int = 1,
    icono: ImageVector? = null,                              // Ícono a la izquierda (opcional)
    esPassword: Boolean = false,
    habilitado: Boolean = true,
    accionFinal: (() -> Unit)? = null                        // Tecla "Listo" del teclado (último campo)
) {
    var visible by rememberSaveable { mutableStateOf(false) }

    OutlinedTextField(
        value = valor,
        onValueChange = onValorChange,
        label = { Text(etiqueta) },
        isError = error != null,                             // Borde rojo si hay error
        supportingText = {
            val texto = error ?: ayuda
            if (texto != null) Text(texto)
        },
        leadingIcon = if (icono != null) {
            { Icon(icono, contentDescription = null) }
        } else null,
        trailingIcon = if (esPassword) {
            {
                TextButton(onClick = { visible = !visible }) {
                    Text(if (visible) "Ocultar" else "Mostrar")
                }
            }
        } else null,
        visualTransformation = if (esPassword && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        singleLine = unaLinea,
        minLines = lineasMinimas,
        enabled = habilitado,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (esPassword) KeyboardType.Password else tipoTeclado,
            imeAction = when {
                accionFinal != null -> ImeAction.Done
                unaLinea -> ImeAction.Next
                else -> ImeAction.Default
            }
        ),
        keyboardActions = KeyboardActions(onDone = { accionFinal?.invoke() }),
        modifier = modifier.fillMaxWidth()
    )
}
