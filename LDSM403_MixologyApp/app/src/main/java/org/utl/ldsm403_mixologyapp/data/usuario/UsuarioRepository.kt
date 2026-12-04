package org.utl.ldsm403_mixologyapp.data.usuario

class UsuarioRepository(
    private val usuarioDao: UsuarioDao
){
    suspend fun obtenerPorUsuario(usuario: String): Usuario? {
        return usuarioDao.obtenerPorUsuario(usuario)
    }
    suspend fun iniciarSesion(usuario: String, password: String): Usuario? {
        return usuarioDao.iniciarSesion(usuario, password)
    }
    suspend fun insertar(usuario: Usuario) {
        usuarioDao.insertar(usuario)
    }
    suspend fun actualizar(usuario: Usuario) {
        usuarioDao.actualizar(usuario)
    }
    suspend fun eliminar(usuario: Usuario) {
        usuarioDao.eliminar(usuario)
    }
}
