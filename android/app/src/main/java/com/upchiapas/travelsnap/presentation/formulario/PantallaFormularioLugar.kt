package com.upchiapas.travelsnap.presentation.formulario

import android.Manifest
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.travelsnap.presentation.permisos.rememberPedirPermiso

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaFormularioLugar(
    onVolver: () -> Unit,
    viewModel: FormularioLugarViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    var mostrarMapa by remember { mutableStateOf(false) }

    val pedirUbicacion = rememberPedirPermiso(
        permiso = Manifest.permission.ACCESS_FINE_LOCATION,
        motivo = "Usamos tu ubicación para llenar las coordenadas del lugar donde estás."
    ) { concedido -> if (concedido) viewModel.usarMiUbicacion() }

    // al guardar bien regresamos a la pantalla anterior
    LaunchedEffect(estado.guardado) {
        if (estado.guardado) onVolver()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (estado.esEdicion) "Editar lugar" else "Nuevo lugar") },
                navigationIcon = { TextButton(onClick = onVolver) { Text("Atrás") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            OutlinedTextField(
                value = estado.nombre,
                onValueChange = viewModel::cambiarNombre,
                label = { Text("Nombre") },
                isError = estado.errorNombre != null,
                supportingText = { estado.errorNombre?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = estado.descripcion,
                onValueChange = viewModel::cambiarDescripcion,
                label = { Text("Descripción") },
                isError = estado.errorDescripcion != null,
                supportingText = { estado.errorDescripcion?.let { Text(it) } },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(
                onClick = pedirUbicacion,
                enabled = !estado.buscandoUbicacion,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (estado.buscandoUbicacion) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Usar mi ubicación actual")
                }
            }
            OutlinedButton(
                onClick = { mostrarMapa = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Seleccionar ubicación en el mapa")
            }
            Text(
                "Tip: también puedes pegar las coordenadas de Google Maps (16.75, -93.11) en Latitud.",
                style = MaterialTheme.typography.bodySmall
            )
            OutlinedTextField(
                value = estado.latitud,
                onValueChange = viewModel::cambiarLatitud,
                label = { Text("Latitud") },
                isError = estado.errorLatitud != null,
                supportingText = { estado.errorLatitud?.let { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = estado.longitud,
                onValueChange = viewModel::cambiarLongitud,
                label = { Text("Longitud") },
                isError = estado.errorLongitud != null,
                supportingText = { estado.errorLongitud?.let { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            estado.errorServidor?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = viewModel::guardar,
                enabled = !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (estado.cargando) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Guardar")
                }
            }
        }
    }

    if (mostrarMapa) {
        // empieza en las coordenadas escritas, o en Tuxtla Gutierrez si estan vacias
        SelectorUbicacion(
            latInicial = estado.latitud.comoNumero() ?: 16.7528,
            lonInicial = estado.longitud.comoNumero() ?: -93.1156,
            onElegida = { lat, lon ->
                viewModel.fijarUbicacion(lat, lon)
                mostrarMapa = false
            },
            onCancelar = { mostrarMapa = false }
        )
    }
}

private fun String.comoNumero(): Double? = trim().replace(',', '.').toDoubleOrNull()
