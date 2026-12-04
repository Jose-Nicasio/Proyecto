package org.utl.ldsm403_mixologyapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import org.utl.ldsm403_mixologyapp.data.coctel.CoctelDia
import org.utl.ldsm403_mixologyapp.data.coctel.CoctelDiaDao
import org.utl.ldsm403_mixologyapp.data.coctel.Favorito
import org.utl.ldsm403_mixologyapp.data.coctel.FavoritoDao
import org.utl.ldsm403_mixologyapp.data.usuario.Usuario
import org.utl.ldsm403_mixologyapp.data.usuario.UsuarioDao

@Database(
    entities = [Usuario::class, CoctelDia::class, Favorito::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun coctelDiaDao(): CoctelDiaDao
    abstract fun favoritoDao(): FavoritoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mixology_db"
                )
                    // La versión 1 tenía tablas del CRUD anterior (Bebidas, etc.)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build().also { INSTANCE = it }
            }
        }
    }
}
