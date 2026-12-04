package org.utl.ldsm403_mixologyapp.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.utl.ldsm403_mixologyapp.components.CoctelItem
import org.utl.ldsm403_mixologyapp.components.EstadoCarga
import org.utl.ldsm403_mixologyapp.components.MixologyTopBar
import org.utl.ldsm403_mixologyapp.components.Menta
import org.utl.ldsm403_mixologyapp.components.Teal
import org.utl.ldsm403_mixologyapp.components.VerdeOscuro
import org.utl.ldsm403_mixologyapp.data.coctel.CoctelViewModel
import org.utl.ldsm403_mixologyapp.data.coctel.FiltroCategoria

@Composable
fun CategoriasScreen(
    coctelViewModel: CoctelViewModel,
    onAbrirDetalle: (String) -> Unit,
    onBack: () -> Unit
) {
    val filtroActual by coctelViewModel.filtro.collectAsState()
    val categoria by coctelViewModel.categoria.collectAsState()

    // Al entrar se carga la categoría que esté seleccionada
    LaunchedEffect(Unit) {
        coctelViewModel.seleccionarFiltro(coctelViewModel.filtro.value)
    }

    Scaffold(
        containerColor = Color.White,
        topBar = { MixologyTopBar(titulo = "Categorías", onBack = onBack) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FiltroCategoria.entries) { filtro ->
                    FilterChip(
                        selected = filtro == filtroActual,
                        onClick = { coctelViewModel.seleccionarFiltro(filtro) },
                        label = { Text(filtro.etiqueta) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Menta,
                            selectedLabelColor = VerdeOscuro
                        )
                    )
                }
            }

            EstadoCarga(
                estado = categoria,
                onReintentar = { coctelViewModel.seleccionarFiltro(filtroActual) }
            ) { lista ->
                if (lista.isEmpty()) {
                    Text("No hay cócteles en esta categoría")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(lista, key = { it.id }) { coctel ->
                            CoctelItem(
                                coctel = coctel,
                                onClick = { onAbrirDetalle(coctel.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}
