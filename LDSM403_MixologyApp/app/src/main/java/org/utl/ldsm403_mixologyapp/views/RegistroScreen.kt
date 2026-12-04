package org.utl.ldsm403_mixologyapp.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
fun RegistroScreen(
    usuarioViewModel: UsuarioViewModel,
    onRegistroExitoso: () -> Unit,
    onBack: () -> Unit
){
    var nombre by remember { mutableStateOf("") }
    var usuario by remember { mutableStateOf("") }
    val password = rememberTextFieldState()
    val confirmar = rememberTextFieldState()
    var error by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Color.White,
        topBar = { MixologyTopBar(titulo = "Crear Cuenta", onBack = onBack) }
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
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre completo") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = usuario,
                onValueChange = { usuario = it },
                label = { Text("Usuario") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedSecureTextField(
                state = password,
                label = { Text("Contraseña") },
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

            BotonMixology(
                texto = "Registrarme",
                onClick = {
                    val clave = password.text.toString()
                    val clave2 = confirmar.text.toString()
                    error = when {
                        nombre.isBlank() -> "Captura tu nombre"
                        usuario.isBlank() -> "Captura tu usuario"
                        clave.length < 4 -> "La contraseña debe tener al menos 4 caracteres"
                        clave != clave2 -> "Las contraseñas no coinciden"
                        else -> ""
                    }
                    if (error.isBlank()) {
                        usuarioViewModel.registrar(nombre.trim(), usuario.trim(), clave) { mensaje ->
                            if (mensaje.isBlank()) onRegistroExitoso() else error = mensaje
                        }
                    }
                }
            )

            TextButton(onClick = onBack) {
                Text("Volver al inicio de sesión")
            }
        }
    }
}
