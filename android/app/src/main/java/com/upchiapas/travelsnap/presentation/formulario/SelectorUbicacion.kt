package com.upchiapas.travelsnap.presentation.formulario

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView

// Mapa a pantalla completa: se mueve el mapa y el pin del centro marca el lugar
@Composable
fun SelectorUbicacion(
    latInicial: Double,
    lonInicial: Double,
    onElegida: (Double, Double) -> Unit,
    onCancelar: () -> Unit
) {
    val context = LocalContext.current
    val mapa = remember {
        Configuration.getInstance().userAgentValue = context.packageName
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.SHOW_AND_FADEOUT)
            controller.setZoom(17.0)
            controller.setCenter(GeoPoint(latInicial, lonInicial))
        }
    }

    Dialog(
        onDismissRequest = onCancelar,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(Modifier.fillMaxSize()) {
            AndroidView(modifier = Modifier.fillMaxSize(), factory = { mapa })

            // la punta del pin queda justo en el centro del mapa
            Icon(
                imageVector = Icons.Filled.Place,
                contentDescription = "Lugar elegido",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(48.dp)
                    .offset(y = (-24).dp)
            )

            Text(
                "Mueve el mapa hasta poner el pin en el lugar",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 48.dp)
            )

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(24.dp)
            ) {
                OutlinedButton(onClick = onCancelar) { Text("Cancelar") }
                Button(
                    onClick = {
                        val centro = mapa.mapCenter
                        onElegida(centro.latitude, centro.longitude)
                    },
                    modifier = Modifier.padding(start = 16.dp)
                ) { Text("Elegir este punto") }
            }
        }
    }
}
