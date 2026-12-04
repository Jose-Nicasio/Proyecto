package org.utl.ldsm403_mixologyapp.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.utl.ldsm403_mixologyapp.components.BotonMixology
import org.utl.ldsm403_mixologyapp.components.MixologyTopBar
import org.utl.ldsm403_mixologyapp.data.usuario.UsuarioViewModel

@Composable
fun RecuperarScreen(
    usuarioViewModel: UsuarioViewModel,
    onListo: () -> Unit,
    onBack: () -> Unit
){
    var usuario by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    val nueva = rememberTextFieldState()
    val confirmar = rememberTextFieldState()
    var error by remember { mutableStateOf("") }
    var exito by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.White,
        topBar = { MixologyTopBar(titulo = "Recuperar Contraseña", onBack = onBack) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Captura tu usuario y el nombre completo con el que te registraste para crear una contraseña nueva.",
                style = MaterialTheme.typography.bodyMedium
            )
            OutlinedTextField(
                value = usuario,
                onValueChange = { usuario = it },
                label = { Text("Usuario") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre completo") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedSecureTextField(
                state = nueva,
                label = { Text("Contraseña nueva") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )
            OutlinedSecureTextField(
                state = confirmar,
                label = { Text("Confirmar contraseña") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )

            if (error.isNotBlank()) {
                Text(text = error, color = MaterialTheme.colorScheme.error)
            }
            if (exito) {
                Text("Contraseña actualizada. Ya puedes iniciar sesión.")
            }

            BotonMixology(
                texto = if (exito) "Ir a iniciar sesión" else "Cambiar contraseña",
                onClick = {
                    if (exito) {
                        onListo()
                    } else {
                        val clave = nueva.text.toString()
                        val clave2 = confirmar.text.toString()
                        error = when {
                            usuario.isBlank() -> "Captura tu usuario"
                            nombre.isBlank() -> "Captura tu nombre completo"
                            clave.length < 4 -> "La contraseña debe tener al menos 4 caracteres"
                            clave != clave2 -> "Las contraseñas no coinciden"
                            else -> ""
                        }
                        if (error.isBlank()) {
                            usuarioViewModel.recuperarPassword(usuario.trim(), nombre.trim(), clave) { mensaje ->
                                if (mensaje.isBlank()) exito = true else error = mensaje
                            }
                        }
                    }
                }
            )

            if (!exito) {
                TextButton(onClick = onBack) {
                    Text("Volver al inicio de sesión")
                }
            }
        }
    }
}
