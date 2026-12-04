package org.utl.ldsm403_mixologyapp.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import org.utl.ldsm403_mixologyapp.components.BotonMixology
import org.utl.ldsm403_mixologyapp.components.CoctelItem
import org.utl.ldsm403_mixologyapp.components.EstadoCarga
import org.utl.ldsm403_mixologyapp.components.MixologyTopBar
import org.utl.ldsm403_mixologyapp.data.coctel.CoctelViewModel

@Composable
fun BuscarScreen(
    coctelViewModel: CoctelViewModel,
    onAbrirDetalle: (String) -> Unit,
    onBack: () -> Unit
) {
    var texto by rememberSaveable { mutableStateOf("") }
    val busqueda by coctelViewModel.busqueda.collectAsState()

    Scaffold(
        containerColor = Color.White,
        topBar = { MixologyTopBar(titulo = "Buscar Cócteles", onBack = onBack) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = texto,
                    onValueChange = { texto = it },
                    placeholder = { Text("Buscar...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { coctelViewModel.buscar(texto) })
                )
                BotonMixology(
                    texto = "Buscar",
                    onClick = { coctelViewModel.buscar(texto) }
                )
            }

            EstadoCarga(
                estado = busqueda,
                onReintentar = { coctelViewModel.buscar(texto) }
            ) { resultados ->
                if (resultados.isEmpty()) {
                    Text("No se encontraron cócteles")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(resultados, key = { it.id }) { coctel ->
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
