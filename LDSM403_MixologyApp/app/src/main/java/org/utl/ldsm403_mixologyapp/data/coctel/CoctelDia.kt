package org.utl.ldsm403_mixologyapp.data.coctel

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query

/**
 * "Cóctel del día" guardado en la base de datos. Se pide uno aleatorio a la
 * API la primera vez que se abre la app en el día y se reutiliza el resto del
 * día (también funciona sin internet).
 */
@Entity(tableName = "CoctelDia")
data class CoctelDia(
    @PrimaryKey val fecha: String,   // yyyy-MM-dd
    val idCoctel: String,
    val nombre: String,
    val imagen: String
)

@Dao
interface CoctelDiaDao {
    @Query("SELECT * FROM CoctelDia WHERE fecha = :fecha LIMIT 1")
    suspend fun obtener(fecha: String): CoctelDia?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(coctel: CoctelDia)

    @Query("DELETE FROM CoctelDia WHERE fecha != :fecha")
    suspend fun limpiarAnteriores(fecha: String)
}
