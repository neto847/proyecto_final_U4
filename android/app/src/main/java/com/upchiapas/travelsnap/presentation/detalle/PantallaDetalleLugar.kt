package com.upchiapas.travelsnap.presentation.detalle

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.travelsnap.domain.model.Rol
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import org.osmdroid.views.CustomZoomButtonsController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetalleLugar(
    rol: Rol?,
    onVolver: () -> Unit,
    onEditar: (Int) -> Unit,
    onIrALogin: () -> Unit,
    onVisita: (Int) -> Unit,
    viewModel: DetalleLugarViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var confirmarBorrado by remember { mutableStateOf(false) }

    LaunchedEffect(estado.eliminado) {
        if (estado.eliminado) onVolver()
    }

    LaunchedEffect(estado.lugar?.id) {
        Configuration.getInstance().userAgentValue = context.packageName
        estado.lugar?.let {
            viewModel.calcularRutaHacia(it.latitud, it.longitud)
        }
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (lugar == null) {
                Text("No se encontró el lugar")
            } else {
                Text(lugar.nombre, style = MaterialTheme.typography.headlineSmall)
                Text(lugar.descripcion)

                // Informacion de distancia y tiempo de llegada
                estado.distanciaTexto?.let { dist ->
                    val tiempo = estado.duracionTexto?.let { " • ~$it en auto" } ?: ""
                    Text(
                        "Distancia desde tu ubicación: $dist$tiempo",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Mapa con la ruta trazada desde tu ubicacion hasta el destino
                MapaRutaDestino(
                    ubicacionActual = estado.ubicacionActual,
                    destinoLat = lugar.latitud,
                    destinoLon = lugar.longitud,
                    nombreDestino = lugar.nombre,
                    puntosRuta = estado.puntosRuta
                )

                // Boton para navegacion paso a paso en Google Maps
                Button(
                    onClick = {
                        val uri = Uri.parse("google.navigation:q=${lugar.latitud},${lugar.longitud}")
                        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                            setPackage("com.google.android.apps.maps")
                        }
                        if (intent.resolveActivity(context.packageManager) != null) {
                            context.startActivity(intent)
                        } else {
                            val webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${lugar.latitud},${lugar.longitud}")
                            context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Iniciar navegación GPS")
                }

                // check-in, brujula y foto de mi visita
                if (rol != null) {
                    OutlinedButton(
                        onClick = { onVisita(lugar.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Registrar mi visita")
                    }
                }

                estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                if (estado.esDueno) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onEditar(lugar.id) }) { Text("Editar") }
                        OutlinedButton(
                            onClick = { confirmarBorrado = true },
                            enabled = !estado.eliminando
                        ) { Text("Eliminar") }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                // Seccion de comentarios (visible para todos, publicar requiere sesion)
                Text("Comentarios", style = MaterialTheme.typography.titleMedium)

                if (rol != null) {
                    OutlinedTextField(
                        value = estado.nuevoComentario,
                        onValueChange = viewModel::cambiarComentario,
                        label = { Text("Escribe tu experiencia o recomendación") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = viewModel::publicarComentario,
                        enabled = estado.nuevoComentario.isNotBlank()
                    ) {
                        Text("Publicar comentario")
                    }
                } else {
                    OutlinedButton(
                        onClick = onIrALogin,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Inicia sesión para comentar")
                    }
                }

                if (estado.comentarios.isEmpty()) {
                    Text(
                        "Aún no hay comentarios en este punto.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    estado.comentarios.forEach { com ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text(com.autor, style = MaterialTheme.typography.labelLarge)
                                Text(com.texto, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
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

@Composable
private fun MapaRutaDestino(
    ubicacionActual: Pair<Double, Double>?,
    destinoLat: Double,
    destinoLon: Double,
    nombreDestino: String,
    puntosRuta: List<GeoPoint>
) {
    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
            .clip(RoundedCornerShape(12.dp)),
        factory = { ctx ->
            MapView(ctx).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                controller.setZoom(15.0)
                controller.setCenter(GeoPoint(destinoLat, destinoLon))
            }
        },
        update = { mapView ->
            mapView.overlays.clear()

            val puntoDestino = GeoPoint(destinoLat, destinoLon)

            // Linea de ruta
            if (puntosRuta.size >= 2) {
                val lineaRuta = Polyline().apply {
                    setPoints(puntosRuta)
                    outlinePaint.color = Color.BLUE
                    outlinePaint.strokeWidth = 10f
                }
                mapView.overlays.add(lineaRuta)
            }

            // Pin de origen (tu ubicacion)
            ubicacionActual?.let { (lat, lon) ->
                val marcadorOrigen = Marker(mapView).apply {
                    position = GeoPoint(lat, lon)
                    title = "Tu ubicación"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                mapView.overlays.add(marcadorOrigen)
            }

            // Pin de destino
            val marcadorDestino = Marker(mapView).apply {
                position = puntoDestino
                title = nombreDestino
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
            mapView.overlays.add(marcadorDestino)

            mapView.controller.setCenter(puntoDestino)
            mapView.invalidate()
        }
    )
}