package org.utl.ldsm403_mixologyapp.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.utl.ldsm403_mixologyapp.components.CoctelItem
import org.utl.ldsm403_mixologyapp.components.MixologyTopBar
import org.utl.ldsm403_mixologyapp.components.Teal
import org.utl.ldsm403_mixologyapp.data.coctel.CoctelViewModel
import org.utl.ldsm403_mixologyapp.data.coctel.Favorito
import org.utl.ldsm403_mixologyapp.data.coctel.aResumen
import org.utl.ldsm403_mixologyapp.data.usuario.UsuarioViewModel

@Composable
fun FavoritosScreen(
    usuarioViewModel: UsuarioViewModel,
    coctelViewModel: CoctelViewModel,
    onAbrirDetalle: (String) -> Unit,
    onBack: () -> Unit
) {
    val usuario by usuarioViewModel.usuarioActual.collectAsState()
    val usuarioId = usuario?.id ?: 0
    val favoritos by remember(usuarioId) {
        coctelViewModel.favoritos(usuarioId)
    }.collectAsState(initial = emptyList<Favorito>())

    Scaffold(
        containerColor = Color.White,
        topBar = { MixologyTopBar(titulo = "Mis Favoritos", onBack = onBack) }
    ) { paddingValues ->
        if (favoritos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Aún no tienes bebidas guardadas.\nAbre una receta y toca \"Guardar\".")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(favoritos, key = { it.idCoctel }) { favorito ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            CoctelItem(
                                coctel = favorito.aResumen(),
                                onClick = { onAbrirDetalle(favorito.idCoctel) }
                            )
                        }
                        IconButton(
                            onClick = { coctelViewModel.quitarFavorito(usuarioId, favorito.idCoctel) }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Quitar de favoritos",
                                tint = Teal
                            )
                        }
                    }
                }
            }
        }
    }
}
