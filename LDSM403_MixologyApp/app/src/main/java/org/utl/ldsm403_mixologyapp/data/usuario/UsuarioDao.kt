package org.utl.ldsm403_mixologyapp.data.usuario

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface UsuarioDao {
    @Query("SELECT * FROM Usuarios WHERE usuario = :usuario LIMIT 1")
    suspend fun obtenerPorUsuario(usuario: String): Usuario?
    @Query("SELECT * FROM Usuarios WHERE usuario = :usuario AND password = :password LIMIT 1")
    suspend fun iniciarSesion(usuario: String, password: String): Usuario?
    @Insert
    suspend fun insertar(usuario: Usuario)
    @Update
    suspend fun actualizar(usuario: Usuario)
    @Delete
    suspend fun eliminar(usuario: Usuario)
}
