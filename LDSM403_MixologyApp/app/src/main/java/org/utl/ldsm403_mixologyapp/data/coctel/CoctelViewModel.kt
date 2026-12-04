package org.utl.ldsm403_mixologyapp.data.coctel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.utl.ldsm403_mixologyapp.data.AppDatabase
import org.utl.ldsm403_mixologyapp.data.api.RetrofitClient

class CoctelViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CoctelRepository(
        api = RetrofitClient.api,
        coctelDiaDao = AppDatabase.getDatabase(application).coctelDiaDao(),
        favoritoDao = AppDatabase.getDatabase(application).favoritoDao()
    )

    private val _coctelDia = MutableStateFlow<Estado<CoctelResumen>>(Estado.Cargando)
    val coctelDia: StateFlow<Estado<CoctelResumen>> = _coctelDia.asStateFlow()

    private val _busqueda = MutableStateFlow<Estado<List<CoctelResumen>>>(Estado.Inicial)
    val busqueda: StateFlow<Estado<List<CoctelResumen>>> = _busqueda.asStateFlow()

    private val _filtro = MutableStateFlow(FiltroCategoria.COCKTAILS)
    val filtro: StateFlow<FiltroCategoria> = _filtro.asStateFlow()

    private val _categoria = MutableStateFlow<Estado<List<CoctelResumen>>>(Estado.Inicial)
    val categoria: StateFlow<Estado<List<CoctelResumen>>> = _categoria.asStateFlow()

    private val _detalle = MutableStateFlow<Estado<Coctel>>(Estado.Inicial)
    val detalle: StateFlow<Estado<Coctel>> = _detalle.asStateFlow()

    private val _sorpresaCargando = MutableStateFlow(false)
    val sorpresaCargando: StateFlow<Boolean> = _sorpresaCargando.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    init {
        cargarCoctelDia()
    }

    fun cargarCoctelDia() {
        viewModelScope.launch {
            _coctelDia.value = Estado.Cargando
            _coctelDia.value = try {
                val coctel = repository.coctelDelDia()
                if (coctel != null) Estado.Exito(coctel) else Estado.Error("No se pudo obtener el cóctel del día")
            } catch (e: Exception) {
                Estado.Error("Sin conexión. Revisa tu internet")
            }
        }
    }

    fun buscar(texto: String) {
        val nombre = texto.trim()
        if (nombre.isBlank()) {
            _busqueda.value = Estado.Inicial
            return
        }
        viewModelScope.launch {
            _busqueda.value = Estado.Cargando
            _busqueda.value = try {
                Estado.Exito(repository.buscarPorNombre(nombre))
            } catch (e: Exception) {
                Estado.Error("Sin conexión. Revisa tu internet")
            }
        }
    }

    fun seleccionarFiltro(filtro: FiltroCategoria) {
        _filtro.value = filtro
        viewModelScope.launch {
            _categoria.value = Estado.Cargando
            _categoria.value = try {
                Estado.Exito(repository.filtrar(filtro))
            } catch (e: Exception) {
                Estado.Error("Sin conexión. Revisa tu internet")
            }
        }
    }

    fun cargarDetalle(id: String) {
        viewModelScope.launch {
            _detalle.value = Estado.Cargando
            _detalle.value = try {
                val coctel = repository.detalle(id)
                if (coctel != null) Estado.Exito(coctel) else Estado.Error("No se encontró el cóctel")
            } catch (e: Exception) {
                Estado.Error("Sin conexión. Revisa tu internet")
            }
        }
    }

    // Pide un cóctel aleatorio y avisa su id para abrir el detalle
    fun coctelSorpresa(alEncontrar: (String) -> Unit) {
        if (_sorpresaCargando.value) return
        viewModelScope.launch {
            _sorpresaCargando.value = true
            try {
                val coctel = repository.aleatorio()
                if (coctel != null) {
                    alEncontrar(coctel.id)
                } else {
                    _mensaje.value = "No se pudo obtener un cóctel"
                }
            } catch (e: Exception) {
                _mensaje.value = "Sin conexión. Revisa tu internet"
            }
            _sorpresaCargando.value = false
        }
    }

    // ---------- Favoritos (Room) ----------

    fun favoritos(usuarioId: Int): Flow<List<Favorito>> = repository.favoritos(usuarioId)

    fun esFavorito(usuarioId: Int, idCoctel: String): Flow<Boolean> =
        repository.esFavorito(usuarioId, idCoctel)

    // Si ya era favorito lo quita; si no, lo guarda
    fun alternarFavorito(usuarioId: Int, coctel: Coctel, yaEsFavorito: Boolean) {
        viewModelScope.launch {
            if (yaEsFavorito) {
                repository.quitarFavorito(usuarioId, coctel.id)
            } else {
                repository.guardarFavorito(usuarioId, coctel)
            }
        }
    }

    fun quitarFavorito(usuarioId: Int, idCoctel: String) {
        viewModelScope.launch { repository.quitarFavorito(usuarioId, idCoctel) }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}
