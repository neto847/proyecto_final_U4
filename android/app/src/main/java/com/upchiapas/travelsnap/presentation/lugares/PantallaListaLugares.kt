package com.upchiapas.travelsnap.presentation.lugares

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import org.osmdroid.views.CustomZoomButtonsController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaListaLugares(
    rol: Rol?,
    onDetalle: (Int) -> Unit,
    onNuevo: () -> Unit,
    onIrALogin: () -> Unit,
    onContacto: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: ListaLugaresViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Solicita permiso GPS al abrir la pantalla
    val permisoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.actualizarUbicacion()
    }

    LaunchedEffect(Unit) {
        Configuration.getInstance().userAgentValue = context.packageName
        permisoLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TravelSnap") },
                actions = {
                    TextButton(onClick = {
                        viewModel.refrescar()
                        viewModel.actualizarUbicacion()
                    }) { Text("Actualizar") }
                    TextButton(onClick = onContacto) { Text("Contacto") }
                    if (rol != null) {
                        TextButton(onClick = onCerrarSesion) { Text("Salir") }
                    } else {
                        TextButton(onClick = onIrALogin) { Text("Entrar") }
                    }
                }
            )
        },
        floatingActionButton = {
            // Si es invitado, onNuevo lo lleva al Login; si tiene sesion, abre el formulario
            FloatingActionButton(onClick = onNuevo) {
                Text("+")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = estado.busqueda,
                onValueChange = viewModel::cambiarBusqueda,
                label = { Text("Buscar punto de interés") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Selector Mapa / Lista + Filtro Cerca de mi
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = estado.vistaMapa,
                    onClick = { viewModel.alternarVistaMapa(true) },
                    label = { Text("Mapa") }
                )
                FilterChip(
                    selected = !estado.vistaMapa,
                    onClick = { viewModel.alternarVistaMapa(false) },
                    label = { Text("Lista") }
                )
                FilterChip(
                    selected = estado.soloCercanos,
                    onClick = viewModel::alternarSoloCercanos,
                    label = { Text("Cerca (<10 km)") }
                )
            }

            if (estado.error != null && estado.lugares.isNotEmpty()) {
                Text(
                    "Sin conexión, mostrando lugares guardados",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            if (estado.vistaMapa) {
                MapaExploracion(
                    lugares = estado.lugares,
                    ubicacionActual = estado.ubicacionActual,
                    onDetalle = onDetalle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(bottom = 8.dp)
                )
            } else {
                when {
                    estado.cargando && estado.lugares.isEmpty() -> Centrado {
                        CircularProgressIndicator()
                    }
                    estado.error != null && estado.lugares.isEmpty() -> Centrado {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(estado.error!!, color = MaterialTheme.colorScheme.error)
                            Button(onClick = viewModel::refrescar) { Text("Reintentar") }
                        }
                    }
                    estado.lugares.isEmpty() -> Centrado {
                        Text("No hay puntos de interés disponibles aquí")
                    }
                    else -> LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(estado.lugares, key = { it.lugar.id }) { item ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onDetalle(item.lugar.id) }
                            ) {
                                Column(Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            item.lugar.nombre,
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        item.distanciaTexto?.let { dist ->
                                            Text(
                                                dist,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    Text(
                                        item.lugar.descripcion,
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
}

@Composable
private fun MapaExploracion(
    lugares: List<LugarConDistancia>,
    ubicacionActual: Pair<Double, Double>?,
    onDetalle: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var centradoInicial by remember { mutableStateOf(false) }

    AndroidView(
        modifier = modifier.clip(RoundedCornerShape(12.dp)),
        factory = { ctx ->
            MapView(ctx).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                controller.setZoom(14.5)
                controller.setCenter(GeoPoint(16.7528, -93.1156))
            }
        },
        update = { mapView ->
            mapView.overlays.clear()

            ubicacionActual?.let { (lat, lon) ->
                val puntoUsuario = GeoPoint(lat, lon)
                val marcadorYo = Marker(mapView).apply {
                    position = puntoUsuario
                    title = "Tu ubicación"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                mapView.overlays.add(marcadorYo)

                if (!centradoInicial) {
                    mapView.controller.animateTo(puntoUsuario)
                    centradoInicial = true
                }
            }

            lugares.forEach { item ->
                val marcador = Marker(mapView).apply {
                    position = GeoPoint(item.lugar.latitud, item.lugar.longitud)
                    title = item.lugar.nombre
                    snippet = item.distanciaTexto?.let { "A $it • Toca para ver ruta" }
                        ?: "Toca para ver detalles y ruta"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    setOnMarkerClickListener { marker, _ ->
                        if (marker.isInfoWindowShown) {
                            onDetalle(item.lugar.id)
                        } else {
                            marker.showInfoWindow()
                        }
                        true
                    }
                }
                mapView.overlays.add(marcador)
            }

            mapView.invalidate()
        },
        onRelease = { mapView ->
            mapView.onDetach()
        }
    )
}

@Composable
private fun Centrado(contenido: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { contenido() }
}