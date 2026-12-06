package com.upchiapas.travelsnap.presentation.visita

import android.Manifest
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.travelsnap.presentation.permisos.rememberPedirPermiso

// Registrar mi visita: ubicacion + brujula -> check-in -> foto con la camara
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaVisita(
    onVolver: () -> Unit,
    viewModel: VisitaViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var camaraAbierta by remember { mutableStateOf(false) }

    val pedirUbicacion = rememberPedirPermiso(
        permiso = Manifest.permission.ACCESS_FINE_LOCATION,
        motivo = "Usamos tu ubicación para saber qué tan lejos estás del lugar y confirmar tu visita."
    ) { concedido -> if (concedido) viewModel.buscarUbicacion() }

    val pedirCamara = rememberPedirPermiso(
        permiso = Manifest.permission.CAMERA,
        motivo = "Necesitamos la cámara para que puedas tomar una foto de tu visita."
    ) { concedido -> if (concedido) camaraAbierta = true }

    if (camaraAbierta) {
        VistaCamara(
            onFoto = { bytes ->
                camaraAbierta = false
                viewModel.guardarFoto(bytes)
            },
            onError = { texto ->
                camaraAbierta = false
                viewModel.errorDeCamara(texto)
            },
            onCerrar = { camaraAbierta = false }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi visita") },
                navigationIcon = { TextButton(onClick = onVolver) { Text("Atrás") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val lugar = estado.lugar
            if (lugar == null) {
                Text("No se encontró el lugar")
                return@Column
            }
            Text(lugar.nombre, style = MaterialTheme.typography.headlineSmall)

            // Paso 1: ubicacion y brujula
            Text("1. Ubícate", style = MaterialTheme.typography.titleMedium)
            Button(
                onClick = pedirUbicacion,
                enabled = !estado.buscandoUbicacion,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (estado.buscandoUbicacion) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(if (estado.ubicacion == null) "Ver dónde estoy" else "Actualizar mi ubicación")
                }
            }

            estado.distanciaMetros?.let { metros ->
                Text("Estás a $metros m del lugar", style = MaterialTheme.typography.titleSmall)
            }
            estado.giroFlecha?.let { giro ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowUpward,
                        contentDescription = "Dirección del lugar",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(96.dp)
                            .rotate(giro)
                    )
                    Text("Sigue la flecha para llegar", style = MaterialTheme.typography.bodySmall)
                }
            }

            // Paso 2: check-in
            Text("2. Registra tu visita", style = MaterialTheme.typography.titleMedium)
            Button(
                onClick = viewModel::registrarVisita,
                enabled = estado.ubicacion != null && !estado.trabajando && !estado.checkinHecho,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (estado.checkinHecho) "Visita registrada" else "Hacer check-in")
            }

            // Paso 3: foto
            Text("3. Toma una foto", style = MaterialTheme.typography.titleMedium)
            Button(
                onClick = pedirCamara,
                enabled = estado.checkinHecho && !estado.trabajando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Abrir cámara")
            }
            if (!estado.checkinHecho) {
                Text(
                    "Primero haz check-in a menos de 100 m del lugar.",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (estado.trabajando) CircularProgressIndicator()
            estado.mensaje?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
            estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            // mis fotos de este lugar
            if (estado.fotos.isNotEmpty()) {
                Text("Mis fotos", style = MaterialTheme.typography.titleMedium)
                estado.fotos.forEach { foto ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(8.dp)) {
                            MiniaturaFoto(id = foto.id, cargar = viewModel::imagenDe)
                            Row {
                                TextButton(onClick = { viewModel.eliminarFoto(foto.id) }) {
                                    Text("Borrar foto")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniaturaFoto(id: Int, cargar: suspend (Int) -> ByteArray?) {
    val imagen by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, id) {
        value = cargar(id)?.let { bytes ->
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }
    }
    val bitmap = imagen
    if (bitmap == null) {
        Text("Cargando foto...", style = MaterialTheme.typography.bodySmall)
    } else {
        Image(
            bitmap = bitmap,
            contentDescription = "Foto de mi visita",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(8.dp))
        )
    }
}
