package org.utl.ldsm403_mixologyapp.data.coctel

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Bebida guardada como favorita por un usuario. Se guarda lo necesario para
 * mostrar la lista aunque no haya internet; la receta completa se vuelve a
 * pedir a la API al abrir el detalle.
 */
@Entity(
    tableName = "Favoritos",
    primaryKeys = ["usuarioId", "idCoctel"]
)
data class Favorito(
    val usuarioId: Int,
    val idCoctel: String,
    val nombre: String,
    val categoria: String,
    val imagen: String,
    val fechaGuardado: Long = System.currentTimeMillis()
)

fun Favorito.aResumen() = CoctelResumen(idCoctel, nombre, imagen, categoria)

@Dao
interface FavoritoDao {
    @Query("SELECT * FROM Favoritos WHERE usuarioId = :usuarioId ORDER BY fechaGuardado DESC")
    fun obtenerTodos(usuarioId: Int): Flow<List<Favorito>>

    @Query("SELECT COUNT(*) > 0 FROM Favoritos WHERE usuarioId = :usuarioId AND idCoctel = :idCoctel")
    fun esFavorito(usuarioId: Int, idCoctel: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(favorito: Favorito)

    @Query("DELETE FROM Favoritos WHERE usuarioId = :usuarioId AND idCoctel = :idCoctel")
    suspend fun eliminar(usuarioId: Int, idCoctel: String)
}
