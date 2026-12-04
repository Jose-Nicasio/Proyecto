package org.utl.ldsm403_mixologyapp.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.remember
import org.utl.ldsm403_mixologyapp.data.coctel.Estado
import org.utl.ldsm403_mixologyapp.data.usuario.UsuarioViewModel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import org.utl.ldsm403_mixologyapp.components.EstadoCarga
import org.utl.ldsm403_mixologyapp.components.MixologyTopBar
import org.utl.ldsm403_mixologyapp.components.Teal
import org.utl.ldsm403_mixologyapp.data.coctel.Coctel
import org.utl.ldsm403_mixologyapp.data.coctel.CoctelViewModel

@Composable
fun DetalleScreen(
    id: String,
    usuarioViewModel: UsuarioViewModel,
    coctelViewModel: CoctelViewModel,
    onBack: () -> Unit
) {
    val detalle by coctelViewModel.detalle.collectAsState()
    val usuario by usuarioViewModel.usuarioActual.collectAsState()
    val usuarioId = usuario?.id ?: 0
    val esFavorito by remember(usuarioId, id) {
        coctelViewModel.esFavorito(usuarioId, id)
    }.collectAsState(initial = false)

    LaunchedEffect(id) {
        coctelViewModel.cargarDetalle(id)
    }

    Scaffold(
        containerColor = Color.White,
        topBar = { MixologyTopBar(titulo = "Detalle del Cóctel") }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(containerColor = Teal, contentColor = Color.White),
                    contentPadding = ButtonDefaults.ContentPadding
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Text("Volver")
                }

                // Guardar / quitar de favoritos (solo cuando ya cargó la receta)
                val coctelCargado = (detalle as? Estado.Exito)?.datos
                if (coctelCargado != null) {
                    OutlinedButton(
                        onClick = {
                            coctelViewModel.alternarFavorito(usuarioId, coctelCargado, esFavorito)
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Teal)
                    ) {
                        Icon(
                            imageVector = if (esFavorito) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(if (esFavorito) "Guardado" else "Guardar")
                    }
                }
            }

            EstadoCarga(
                estado = detalle,
                onReintentar = { coctelViewModel.cargarDetalle(id) }
            ) { coctel ->
                DetalleContenido(coctel)
            }
        }
    }
}

@Composable
private fun DetalleContenido(coctel: Coctel) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = coctel.imagen,
            contentDescription = coctel.nombre,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(180.dp)
                .clip(RoundedCornerShape(12.dp))
        )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Text(coctel.nombre, style = MaterialTheme.typography.headlineMedium)

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Categoría")
        Text(coctel.categoria)
    }
    if (coctel.tipo.isNotBlank()) {
        Text("Tipo: ${coctel.tipo}")
    }
    if (coctel.vaso.isNotBlank()) {
        Text("Vaso: ${coctel.vaso}")
    }

    Spacer(modifier = Modifier.height(8.dp))

    Text("Ingredientes", style = MaterialTheme.typography.titleMedium)
    coctel.ingredientes.forEach { ingrediente ->
        val medida = if (ingrediente.medida.isBlank()) "" else " - ${ingrediente.medida}"
        Text("${ingrediente.nombre}$medida")
    }

    Spacer(modifier = Modifier.height(8.dp))

    Text("Preparación", style = MaterialTheme.typography.titleMedium)
    Text(coctel.instrucciones)
}
