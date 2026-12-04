package org.utl.ldsm403_mixologyapp.data.coctel

import com.google.gson.JsonObject
import kotlinx.coroutines.flow.Flow
import org.utl.ldsm403_mixologyapp.data.api.CocktailApi
import java.time.LocalDate

class CoctelRepository(
    private val api: CocktailApi,
    private val coctelDiaDao: CoctelDiaDao,
    private val favoritoDao: FavoritoDao
) {

    // ---------- API ----------

    suspend fun buscarPorNombre(nombre: String): List<CoctelResumen> =
        api.buscarPorNombre(nombre).drinks().mapNotNull { it.aResumen(it.texto("strCategory") ?: "") }

    suspend fun filtrar(filtro: FiltroCategoria): List<CoctelResumen> {
        val respuesta = if (filtro.porAlcohol) {
            api.filtrarPorAlcohol(filtro.valor)
        } else {
            api.filtrarPorCategoria(filtro.valor)
        }
        return respuesta.drinks().mapNotNull { it.aResumen(filtro.etiqueta) }
    }

    suspend fun detalle(id: String): Coctel? =
        api.detallePorId(id).drinks().firstOrNull()?.aCoctel()

    suspend fun aleatorio(): Coctel? =
        api.aleatorio().drinks().firstOrNull()?.aCoctel()

    // ---------- Base de datos (Room) ----------

    suspend fun coctelDelDia(): CoctelResumen? {
        val hoy = LocalDate.now().toString()
        val guardado = coctelDiaDao.obtener(hoy)
        if (guardado != null) {
            return CoctelResumen(guardado.idCoctel, guardado.nombre, guardado.imagen)
        }
        val nuevo = aleatorio() ?: return null
        coctelDiaDao.guardar(CoctelDia(hoy, nuevo.id, nuevo.nombre, nuevo.imagen))
        coctelDiaDao.limpiarAnteriores(hoy)
        return CoctelResumen(nuevo.id, nuevo.nombre, nuevo.imagen)
    }

    // Favoritos
    fun favoritos(usuarioId: Int): Flow<List<Favorito>> = favoritoDao.obtenerTodos(usuarioId)

    fun esFavorito(usuarioId: Int, idCoctel: String): Flow<Boolean> =
        favoritoDao.esFavorito(usuarioId, idCoctel)

    suspend fun guardarFavorito(usuarioId: Int, coctel: Coctel) {
        favoritoDao.insertar(
            Favorito(
                usuarioId = usuarioId,
                idCoctel = coctel.id,
                nombre = coctel.nombre,
                categoria = coctel.categoria,
                imagen = coctel.imagen
            )
        )
    }

    suspend fun quitarFavorito(usuarioId: Int, idCoctel: String) {
        favoritoDao.eliminar(usuarioId, idCoctel)
    }

    // ---------- Conversión del JSON ----------

    // "drinks" puede venir como arreglo, null o como texto ("None Found")
    private fun JsonObject.drinks(): List<JsonObject> {
        val drinks = get("drinks")
        if (drinks == null || !drinks.isJsonArray) return emptyList()
        return drinks.asJsonArray.filter { it.isJsonObject }.map { it.asJsonObject }
    }

    private fun JsonObject.texto(campo: String): String? {
        val valor = get(campo)
        if (valor == null || valor.isJsonNull) return null
        return valor.asString.trim().ifBlank { null }
    }

    private fun JsonObject.aResumen(subtitulo: String): CoctelResumen? {
        val id = texto("idDrink") ?: return null
        val nombre = texto("strDrink") ?: return null
        return CoctelResumen(id, nombre, texto("strDrinkThumb") ?: "", subtitulo)
    }

    private fun JsonObject.aCoctel(): Coctel? {
        val id = texto("idDrink") ?: return null
        val nombre = texto("strDrink") ?: return null

        // La API manda hasta 15 pares strIngredient1..15 / strMeasure1..15
        val ingredientes = (1..15).mapNotNull { n ->
            val ingrediente = texto("strIngredient$n") ?: return@mapNotNull null
            IngredienteReceta(ingrediente, texto("strMeasure$n") ?: "")
        }

        return Coctel(
            id = id,
            nombre = nombre,
            categoria = texto("strCategory") ?: "",
            tipo = texto("strAlcoholic") ?: "",
            vaso = texto("strGlass") ?: "",
            imagen = texto("strDrinkThumb") ?: "",
            // Si existe la versión en español se usa esa
            instrucciones = texto("strInstructionsES") ?: texto("strInstructions") ?: "",
            ingredientes = ingredientes
        )
    }
}
