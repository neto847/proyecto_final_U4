package com.upchiapas.travelsnap.presentation.mislugares

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.travelsnap.domain.model.Lugar

// Pantalla de inicio del guía: sus lugares publicados
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMisLugares(
    onNuevo: () -> Unit,
    onEditar: (Int) -> Unit,
    onDetalle: (Int) -> Unit,
    onVerMapa: () -> Unit,
    onContacto: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: MisLugaresViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var lugarABorrar by remember { mutableStateOf<Lugar?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Mis lugares") }) }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = estado.cargando,
            onRefresh = viewModel::refrescar,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(Modifier.fillMaxSize().padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(onClick = onNuevo) { Text("Publicar lugar") }
                    OutlinedButton(onClick = onVerMapa) { Text("Ver mapa") }
                }

                estado.error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
                }

                if (estado.lugares.isEmpty() && !estado.cargando) {
                    Text(
                        "Todavía no publicas ningún lugar",
                        modifier = Modifier.padding(top = 24.dp)
                    )
                }

                LazyColumn(
                    modifier = Modifier.weight(1f).padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(estado.lugares, key = { it.id }) { lugar ->
                        Card(Modifier.fillMaxWidth().clickable { onDetalle(lugar.id) }) {
                            Column(Modifier.padding(12.dp)) {
                                Text(lugar.nombre, style = MaterialTheme.typography.titleMedium)
                                Text(lugar.descripcion, maxLines = 2)
                                Row {
                                    TextButton(onClick = { onEditar(lugar.id) }) { Text("Editar") }
                                    TextButton(onClick = { lugarABorrar = lugar }) { Text("Borrar") }
                                }
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onContacto) { Text("Contáctame") }
                    TextButton(onClick = onCerrarSesion) { Text("Cerrar sesión") }
                }
            }
        }
    }

    // confirmar antes de borrar
    lugarABorrar?.let { lugar ->
        AlertDialog(
            onDismissRequest = { lugarABorrar = null },
            title = { Text("Borrar lugar") },
            text = { Text("¿Seguro que quieres borrar \"${lugar.nombre}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.borrar(lugar.id)
                    lugarABorrar = null
                }) { Text("Borrar") }
            },
            dismissButton = {
                TextButton(onClick = { lugarABorrar = null }) { Text("Cancelar") }
            }
        )
    }
}
