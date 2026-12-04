package org.utl.ldsm403_mixologyapp.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import org.utl.ldsm403_mixologyapp.components.BotonMixology
import org.utl.ldsm403_mixologyapp.components.EstadoCarga
import org.utl.ldsm403_mixologyapp.components.MixologyTopBar
import org.utl.ldsm403_mixologyapp.components.Menta
import org.utl.ldsm403_mixologyapp.components.VerdeOscuro
import org.utl.ldsm403_mixologyapp.data.coctel.CoctelViewModel
import org.utl.ldsm403_mixologyapp.data.usuario.UsuarioViewModel

@Composable
fun HomeScreen(
    usuarioViewModel: UsuarioViewModel,
    coctelViewModel: CoctelViewModel,
    onBuscar: () -> Unit,
    onCategorias: () -> Unit,
    onFavoritos: () -> Unit,
    onAbrirDetalle: (String) -> Unit,
    onCerrarSesion: () -> Unit
) {
    val usuario by usuarioViewModel.usuarioActual.collectAsState()
    val coctelDia by coctelViewModel.coctelDia.collectAsState()
    val sorpresaCargando by coctelViewModel.sorpresaCargando.collectAsState()
    val mensaje by coctelViewModel.mensaje.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(mensaje) {
        mensaje?.let {
            snackbarHostState.showSnackbar(it)
            coctelViewModel.limpiarMensaje()
        }
    }

    Scaffold(
        containerColor = Color.White,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            MixologyTopBar(
                titulo = "MixologyApp",
                acciones = {
                    Button(
                        onClick = onCerrarSesion,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Menta,
                            contentColor = VerdeOscuro
                        ),
                        contentPadding = ButtonDefaults.ContentPadding,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Cerrar Sesión")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Bienvenido, ${usuario?.nombre ?: ""}",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Cóctel del día (viene de la API y se guarda en Room)
            EstadoCarga(
                estado = coctelDia,
                onReintentar = { coctelViewModel.cargarCoctelDia() }
            ) { coctel ->
                OutlinedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAbrirDetalle(coctel.id) },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = coctel.imagen + "/preview",
                            contentDescription = coctel.nombre,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.size(16.dp))
                        Column {
                            Text("Cóctel del Día:", style = MaterialTheme.typography.titleMedium)
                            Text(coctel.nombre, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }

            BotonMixology(
                texto = "Buscar por nombre",
                onClick = onBuscar,
                modifier = Modifier.fillMaxWidth()
            )
            BotonMixology(
                texto = "Explorar por categoría",
                onClick = onCategorias,
                modifier = Modifier.fillMaxWidth()
            )
            BotonMixology(
                texto = "Mis favoritos",
                onClick = onFavoritos,
                modifier = Modifier.fillMaxWidth()
            )
            BotonMixology(
                texto = if (sorpresaCargando) "Buscando..." else "Cóctel sorpresa",
                onClick = { coctelViewModel.coctelSorpresa(onAbrirDetalle) },
                habilitado = !sorpresaCargando,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
