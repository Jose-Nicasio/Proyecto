package org.utl.ldsm403_mixologyapp.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.utl.ldsm403_mixologyapp.R
import org.utl.ldsm403_mixologyapp.components.BotonMixology
import org.utl.ldsm403_mixologyapp.components.MixologyTopBar
import org.utl.ldsm403_mixologyapp.data.usuario.UsuarioViewModel

@Composable
fun LoginScreen(
    usuarioViewModel: UsuarioViewModel,
    onLoginSuccess: () -> Unit,
    onRegistro: () -> Unit,
    onOlvidePassword: () -> Unit
){
    var usuario by remember { mutableStateOf("") }
    val password = rememberTextFieldState()
    var error by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Color.White,
        topBar = { MixologyTopBar(titulo = "MixologyApp") }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.logo_mixology),
                contentDescription = "Logo MixologyApp",
                modifier = Modifier.size(120.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Iniciar Sesión",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = usuario,
                onValueChange = { usuario = it },
                label = { Text("Usuario") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedSecureTextField(
                state = password,
                label = { Text("Contraseña") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (error.isNotBlank()) {
                Text(text = error, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(16.dp))
            }

            BotonMixology(
                texto = "Entrar",
                onClick = {
                    val clave = password.text.toString()
                    if (usuario.isBlank() || clave.isBlank()) {
                        error = "Captura tu usuario y contraseña"
                    } else {
                        usuarioViewModel.iniciarSesion(usuario.trim(), clave) { mensaje ->
                            if (mensaje.isBlank()) {
                                onLoginSuccess()
                            } else {
                                error = mensaje
                            }
                        }
                    }
                }
            )

            TextButton(onClick = onOlvidePassword) {
                Text("¿Olvidaste tu contraseña?")
            }
            TextButton(onClick = onRegistro) {
                Text("¿No tienes cuenta? Crear cuenta")
            }
        }
    }
}
