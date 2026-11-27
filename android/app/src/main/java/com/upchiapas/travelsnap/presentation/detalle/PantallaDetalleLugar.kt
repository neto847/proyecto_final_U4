package com.upchiapas.travelsnap.presentation.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetalleLugar(
    onVolver: () -> Unit,
    onEditar: (Int) -> Unit,
    viewModel: DetalleLugarViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var confirmarBorrado by remember { mutableStateOf(false) }

    // cuando se elimina el lugar regresamos a la lista
    LaunchedEffect(estado.eliminado) {
        if (estado.eliminado) onVolver()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(estado.lugar?.nombre ?: "Lugar") },
                navigationIcon = { TextButton(onClick = onVolver) { Text("Atrás") } }
            )
        }
    ) { padding ->
        val lugar = estado.lugar
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (lugar == null) {
                Text("No se encontró el lugar")
            } else {
                Text(lugar.nombre, style = MaterialTheme.typography.headlineSmall)
                Text(lugar.descripcion)
                Text("Latitud: ${lugar.latitud}")
                Text("Longitud: ${lugar.longitud}")

                estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                // solo el guia dueño puede editar o eliminar
                if (estado.esDueno) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onEditar(lugar.id) }) { Text("Editar") }
                        OutlinedButton(
                            onClick = { confirmarBorrado = true },
                            enabled = !estado.eliminando
                        ) { Text("Eliminar") }
                    }
                }
            }
        }
    }

    if (confirmarBorrado) {
        AlertDialog(
            onDismissRequest = { confirmarBorrado = false },
            title = { Text("Eliminar lugar") },
            text = { Text("Se borrará el lugar y sus fotos. No se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarBorrado = false
                    viewModel.eliminar()
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarBorrado = false }) { Text("Cancelar") }
            }
        )
    }
}
