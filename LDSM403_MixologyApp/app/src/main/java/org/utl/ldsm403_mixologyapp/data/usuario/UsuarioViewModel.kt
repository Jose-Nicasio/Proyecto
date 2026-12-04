package org.utl.ldsm403_mixologyapp.data.usuario

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.utl.ldsm403_mixologyapp.data.AppDatabase
import java.security.MessageDigest

class UsuarioViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase
        .getDatabase(application)
        .usuarioDao()

    private val repository = UsuarioRepository(dao)

    // Usuario que inició sesión (null si no hay sesión)
    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    private fun cifrar(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    // Cuenta inicial de la app: admin / 1234 (se crea en la base de datos si no existe)
    private suspend fun asegurarAdmin() {
        if (repository.obtenerPorUsuario(USUARIO_ADMIN) == null) {
            repository.insertar(
                Usuario(
                    nombre = "Administrador",
                    usuario = USUARIO_ADMIN,
                    password = cifrar(PASSWORD_ADMIN)
                )
            )
        }
    }

    // El acceso no es abierto: el usuario debe existir y la contraseña coincidir.
    // alTerminar recibe el mensaje de error, o cadena vacía si todo salió bien
    fun iniciarSesion(usuario: String, password: String, alTerminar: (String) -> Unit) {
        viewModelScope.launch {
            asegurarAdmin()
            val encontrado = repository.iniciarSesion(usuario, cifrar(password))
            if (encontrado == null) {
                alTerminar("Usuario o contraseña incorrectos")
            } else {
                _usuarioActual.value = encontrado
                alTerminar("")
            }
        }
    }

    // Crear cuenta nueva. Entra directo a la app al registrarse.
    fun registrar(nombre: String, usuario: String, password: String, alTerminar: (String) -> Unit) {
        viewModelScope.launch {
            asegurarAdmin()
            if (repository.obtenerPorUsuario(usuario) != null) {
                alTerminar("Ese usuario ya está registrado")
            } else {
                repository.insertar(
                    Usuario(nombre = nombre, usuario = usuario, password = cifrar(password))
                )
                _usuarioActual.value = repository.obtenerPorUsuario(usuario)
                alTerminar("")
            }
        }
    }

    // Recuperar contraseña: se verifica con el usuario y el nombre completo
    // con el que se registró, y luego se guarda la contraseña nueva.
    fun recuperarPassword(
        usuario: String,
        nombre: String,
        nuevaPassword: String,
        alTerminar: (String) -> Unit
    ) {
        viewModelScope.launch {
            asegurarAdmin()
            val existente = repository.obtenerPorUsuario(usuario)
            if (existente == null || !existente.nombre.equals(nombre, ignoreCase = true)) {
                alTerminar("Los datos no coinciden con ninguna cuenta")
            } else {
                repository.actualizar(existente.copy(password = cifrar(nuevaPassword)))
                alTerminar("")
            }
        }
    }

    fun cerrarSesion() {
        _usuarioActual.value = null
    }

    private companion object {
        const val USUARIO_ADMIN = "admin"
        const val PASSWORD_ADMIN = "1234"
    }
}
