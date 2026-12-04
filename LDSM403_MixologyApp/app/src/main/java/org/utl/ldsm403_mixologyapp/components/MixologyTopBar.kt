package org.utl.ldsm403_mixologyapp.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import org.utl.ldsm403_mixologyapp.data.coctel.CoctelResumen
import org.utl.ldsm403_mixologyapp.data.coctel.Estado

// Paleta tomada del logo: fondo verde casi negro y verde menta
val VerdeOscuro = Color(0xFF062B2B)   // barra superior (fondo del logo)
val Teal = Color(0xFF00796B)          // botones y acentos (blanco sobre este color: 5.3:1)
val Menta = Color(0xFF3DDBB0)         // detalles claros (menta del logo)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MixologyTopBar(
    titulo: String,
    onBack: (() -> Unit)? = null,
    acciones: @Composable RowScope.() -> Unit = {}
){
    CenterAlignedTopAppBar(
        title = { Text(text = titulo) },
        navigationIcon = {
            if(onBack != null){
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Regresar"
                    )
                }
            }
        },
        actions = acciones,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = VerdeOscuro,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
            actionIconContentColor = Color.White
        )
    )
}

@Composable
fun BotonMixology(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true
){
    Button(
        onClick = onClick,
        enabled = habilitado,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = Teal,
            contentColor = Color.White
        )
    ) {
        Text(text = texto)
    }
}

/** Fila de lista: foto + nombre (+ subtítulo opcional). Se usa en Buscar y Categorías. */
@Composable
fun CoctelItem(
    coctel: CoctelResumen,
    onClick: () -> Unit
){
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            // "/preview" pide a la API la miniatura (más ligera para listas)
            model = if (coctel.imagen.isBlank()) null else coctel.imagen + "/preview",
            contentDescription = coctel.nombre,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(8.dp))
        )
        Spacer(modifier = Modifier.size(16.dp))
        Column {
            Text(coctel.nombre, style = MaterialTheme.typography.titleLarge)
            if (coctel.subtitulo.isNotBlank()) {
                Text(coctel.subtitulo, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/** Muestra cargando / error con reintento. Para el estado Exito usa [contenido]. */
@Composable
fun <T> EstadoCarga(
    estado: Estado<T>,
    onReintentar: (() -> Unit)? = null,
    contenido: @Composable (T) -> Unit
){
    when (estado) {
        is Estado.Inicial -> {}
        is Estado.Cargando -> Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Teal)
        }
        is Estado.Error -> Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(estado.mensaje, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.error)
            if (onReintentar != null) {
                BotonMixology(texto = "Reintentar", onClick = onReintentar)
            }
        }
        is Estado.Exito -> contenido(estado.datos)
    }
}
