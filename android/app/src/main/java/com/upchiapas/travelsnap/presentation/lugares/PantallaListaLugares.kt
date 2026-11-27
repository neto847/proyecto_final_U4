package com.upchiapas.travelsnap.presentation.lugares

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// Pantalla principal de los dos roles. El viajero ve todos los lugares
// y el guia ve los suyos y puede crear nuevos.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaListaLugares(
    onDetalle: (Int) -> Unit,
    onNuevo: () -> Unit,
    onContacto: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: ListaLugaresViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (estado.esGuia) "Mis lugares" else "Lugares") },
                actions = {
                    TextButton(onClick = viewModel::refrescar) { Text("Actualizar") }
                    TextButton(onClick = onContacto) { Text("Contacto") }
                    TextButton(onClick = onCerrarSesion) { Text("Salir") }
                }
            )
        },
        floatingActionButton = {
            if (estado.esGuia) {
                FloatingActionButton(onClick = onNuevo) { Text("+") }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = estado.busqueda,
                onValueChange = viewModel::cambiarBusqueda,
                label = { Text("Buscar por nombre") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // aviso cuando hay lugares guardados pero no se pudo actualizar
            if (estado.error != null && estado.lugares.isNotEmpty()) {
                Text(
                    "Sin conexión, mostrando lo guardado",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            when {
                // 1. cargando por primera vez
                estado.cargando && estado.lugares.isEmpty() -> Centrado {
                    CircularProgressIndicator()
                }
                // 2. error y no hay nada guardado: boton para reintentar
                estado.error != null && estado.lugares.isEmpty() -> Centrado {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(estado.error!!, color = MaterialTheme.colorScheme.error)
                        Button(onClick = viewModel::refrescar) { Text("Reintentar") }
                    }
                }
                // 3. no hay lugares
                estado.lugares.isEmpty() -> Centrado {
                    Text(
                        if (estado.esGuia) "Aún no tienes lugares, crea uno con el botón +"
                        else "Aún no hay lugares publicados"
                    )
                }
                // 4. la lista
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    items(estado.lugares, key = { it.id }) { lugar ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onDetalle(lugar.id) }
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(lugar.nombre, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    lugar.descripcion,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Centrado(contenido: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { contenido() }
}
