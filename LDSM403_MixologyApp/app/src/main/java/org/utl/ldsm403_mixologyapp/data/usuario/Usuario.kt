package org.utl.ldsm403_mixologyapp.data.usuario

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "Usuarios",
    indices = [Index(value = ["usuario"], unique = true)]
)
data class Usuario(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val usuario: String,
    // Se guarda el hash SHA-256 de la contraseña, no la contraseña
    val password: String
)
