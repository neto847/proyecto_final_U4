package com.upchiapas.travelsnap.presentation.visita

import android.Manifest
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.travelsnap.presentation.permisos.rememberPedirPermiso
import com.upchiapas.travelsnap.ui.components.TravelSnapPhotoThumb
import com.upchiapas.travelsnap.ui.components.TravelSnapPrimaryButton
import com.upchiapas.travelsnap.ui.components.TravelSnapSecondaryButton
import com.upchiapas.travelsnap.ui.theme.TravelSnapAccent
import com.upchiapas.travelsnap.ui.theme.TravelSnapBackground
import com.upchiapas.travelsnap.ui.theme.TravelSnapCardBorder
import com.upchiapas.travelsnap.ui.theme.TravelSnapError
import com.upchiapas.travelsnap.ui.theme.TravelSnapPrimary
import com.upchiapas.travelsnap.ui.theme.TravelSnapText
import com.upchiapas.travelsnap.ui.theme.TravelSnapTextMuted

@Composable
fun PantallaVisita(
    onVolver: () -> Unit,
    viewModel: VisitaViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var camaraAbierta by remember { mutableStateOf(false) }
    var fotoABorrarId by remember { mutableStateOf<Int?>(null) }

    val pedirUbicacion = rememberPedirPermiso(
        permiso = Manifest.permission.ACCESS_FINE_LOCATION,
        motivo = "Usamos tu ubicación para calcular tu distancia al sitio y confirmar tu check-in."
    ) { concedido -> if (concedido) viewModel.buscarUbicacion() }

    val pedirCamara = rememberPedirPermiso(
        permiso = Manifest.permission.CAMERA,
        motivo = "Necesitamos la cámara para tomar y publicar la fotografía de tu visita."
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TravelSnapBackground)
            .statusBarsPadding()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            IconButton(onClick = onVolver) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Volver al mapa",
                    tint = TravelSnapText
                )
            }
            Text(
                text = "Registrar visita y foto",
                style = MaterialTheme.typography.titleLarge,
                color = TravelSnapText,
                modifier = Modifier.clickable(onClick = onVolver)
            )
        }

        val lugar = estado.lugar
        if (lugar == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No se encontró el lugar", color = TravelSnapTextMuted)
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = TravelSnapBackground,
                border = BorderStroke(1.dp, TravelSnapCardBorder),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(lugar.nombre, style = MaterialTheme.typography.titleMedium, color = TravelSnapText)
                    Text(lugar.descripcion, style = MaterialTheme.typography.bodySmall, color = TravelSnapTextMuted)

                    HorizontalDivider(color = TravelSnapCardBorder)

                    // Paso 1: Ubicación + Brújula
                    Text("1. Ubícate con GPS y brújula", style = MaterialTheme.typography.titleSmall)
                    TravelSnapSecondaryButton(
                        text = if (estado.ubicacion == null) "Obtener mi ubicación" else "Actualizar mi ubicación",
                        onClick = pedirUbicacion,
                        enabled = !estado.buscandoUbicacion,
                        loading = estado.buscandoUbicacion,
                        height = 36.dp,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        estado.giroFlecha?.let { giro ->
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFE3F2FD),
                                modifier = Modifier.size(54.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Navigation,
                                        contentDescription = "Brújula hacia el lugar",
                                        tint = TravelSnapAccent,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .rotate(giro)
                                    )
                                }
                            }
                        }
                        estado.distanciaMetros?.let { metros ->
                            Column {
                                Text(
                                    text = "Estás a $metros m del lugar",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TravelSnapPrimary
                                )
                                Text(
                                    text = if (metros <= 100) "Ya estás dentro del rango de check-in (100 m)" else "Acércate a menos de 100 m para hacer check-in",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TravelSnapTextMuted
                                )
                            }
                        }
                    }

                    // Paso 2: Check-in
                    Text("2. Confirma tu llegada", style = MaterialTheme.typography.titleSmall)
                    TravelSnapPrimaryButton(
                        text = if (estado.checkinHecho) "Check-in registrado ✓" else "Hacer check-in",
                        onClick = viewModel::registrarVisita,
                        enabled = estado.ubicacion != null && !estado.trabajando && !estado.checkinHecho,
                        height = 38.dp
                    )

                    // Paso 3: Cámara
                    Text("3. Añade tu fotografía", style = MaterialTheme.typography.titleSmall)
                    TravelSnapPrimaryButton(
                        text = "Abrir cámara",
                        onClick = pedirCamara,
                        enabled = estado.checkinHecho && !estado.trabajando,
                        height = 38.dp
                    )
                    if (!estado.checkinHecho) {
                        Text(
                            text = "Debes registrar tu check-in en el sitio antes de tomar una fotografía.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TravelSnapTextMuted
                        )
                    }

                    if (estado.trabajando) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(22.dp)
                                .align(Alignment.CenterHorizontally),
                            strokeWidth = 2.dp
                        )
                    }
                    estado.mensaje?.let {
                        Text(it, color = TravelSnapPrimary, style = MaterialTheme.typography.bodySmall)
                    }
                    estado.error?.let {
                        Text(it, color = TravelSnapError, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            if (estado.fotos.isNotEmpty()) {
                Text("Mis fotografías en este lugar", style = MaterialTheme.typography.titleMedium)
                estado.fotos.forEach { foto ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = TravelSnapBackground,
                        border = BorderStroke(1.dp, TravelSnapCardBorder),
                        shadowElevation = 3.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(10.dp)) {
                            TravelSnapPhotoThumb(
                                fotoId = foto.id,
                                etiquetaFallback = lugar.nombre,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { fotoABorrarId = foto.id }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = null,
                                        tint = TravelSnapError,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = " Eliminar foto",
                                        color = TravelSnapError,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmación antes de borrar foto (HU-20)
    fotoABorrarId?.let { id ->
        AlertDialog(
            onDismissRequest = { fotoABorrarId = null },
            containerColor = TravelSnapBackground,
            title = { Text("Eliminar fotografía") },
            text = { Text("¿Seguro que deseas eliminar esta fotografía de tu visita?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.eliminarFoto(id)
                        fotoABorrarId = null
                    }
                ) {
                    Text("Eliminar", color = TravelSnapError)
                }
            },
            dismissButton = {
                TextButton(onClick = { fotoABorrarId = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
