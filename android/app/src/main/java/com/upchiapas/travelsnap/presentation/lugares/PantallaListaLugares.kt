package com.upchiapas.travelsnap.presentation.lugares

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.travelsnap.domain.model.Foto
import com.upchiapas.travelsnap.domain.model.Lugar
import com.upchiapas.travelsnap.domain.model.Rol
import com.upchiapas.travelsnap.presentation.permisos.rememberPedirPermiso
import com.upchiapas.travelsnap.ui.components.FotoMemoriaCache
import com.upchiapas.travelsnap.ui.components.MapCameraButton
import com.upchiapas.travelsnap.ui.components.MapLocationButton
import com.upchiapas.travelsnap.ui.components.MapOverlayTabText
import com.upchiapas.travelsnap.ui.components.MapSearchButton
import com.upchiapas.travelsnap.ui.components.TravelSnapAvatarIcon
import com.upchiapas.travelsnap.ui.components.TravelSnapPhotoThumb
import com.upchiapas.travelsnap.ui.components.TravelSnapPrimaryButton
import com.upchiapas.travelsnap.ui.components.TravelSnapSecondaryButton
import com.upchiapas.travelsnap.ui.components.TravelSnapTextField
import com.upchiapas.travelsnap.ui.theme.TravelSnapAccent
import com.upchiapas.travelsnap.ui.theme.TravelSnapBackground
import com.upchiapas.travelsnap.ui.theme.TravelSnapCardBorder
import com.upchiapas.travelsnap.ui.theme.TravelSnapError
import com.upchiapas.travelsnap.ui.theme.TravelSnapMarker
import com.upchiapas.travelsnap.ui.theme.TravelSnapPrimary
import com.upchiapas.travelsnap.ui.theme.TravelSnapText
import com.upchiapas.travelsnap.ui.theme.TravelSnapTextMuted
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import android.graphics.Color as AndroidColor

private val ESTILO_MAPA_LIMPIO = XYTileSource(
    "OSMFranceClean",
    0,
    19,
    256,
    ".png",
    arrayOf(
        "https://a.tile.openstreetmap.fr/osmfr/",
        "https://b.tile.openstreetmap.fr/osmfr/",
        "https://c.tile.openstreetmap.fr/osmfr/"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaListaLugares(
    rol: Rol?,
    lugarInicialId: Int? = null,
    onLugarInicialAtendido: () -> Unit = {},
    onVisita: (Int) -> Unit,
    onNuevoLugar: () -> Unit,
    onEditarLugar: (Int) -> Unit,
    onIrAPerfil: () -> Unit,
    onIrALogin: () -> Unit,
    viewModel: ListaLugaresViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var mostrarSelectorCamara by remember { mutableStateOf(false) }
    var rutaPendiente by remember { mutableStateOf<Lugar?>(null) }
    var confirmarEliminarLugar by remember { mutableStateOf<Lugar?>(null) }

    // Permiso de ubicación de 5 pasos para centrar en mi posición
    val pedirUbicacionCentrar = rememberPedirPermiso(
        permiso = Manifest.permission.ACCESS_FINE_LOCATION,
        motivo = "Usamos tu ubicación para mostrar tu posición en el mapa y encontrar lugares cerca de ti."
    ) { concedido ->
        if (concedido) viewModel.actualizarUbicacion(centrar = true)
    }

    // Permiso de ubicación de 5 pasos al trazar una ruta ("Cómo llegar")
    val pedirUbicacionRuta = rememberPedirPermiso(
        permiso = Manifest.permission.ACCESS_FINE_LOCATION,
        motivo = "Necesitamos tu ubicación para trazar la ruta desde donde estás hasta el lugar elegido."
    ) { concedido ->
        val destino = rutaPendiente
        rutaPendiente = null
        if (concedido && destino != null) {
            viewModel.trazarRutaHacia(destino)
        }
    }

    LaunchedEffect(Unit) {
        Configuration.getInstance().userAgentValue = context.packageName
        viewModel.refrescar()
        val yaTienePermiso = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (yaTienePermiso) {
            viewModel.actualizarUbicacion(centrar = true)
        }
    }

    LaunchedEffect(lugarInicialId, estado.lugares.size) {
        if (lugarInicialId != null && estado.lugares.any { it.lugar.id == lugarInicialId }) {
            viewModel.seleccionarLugar(lugarInicialId, centrarMapa = true)
            onLugarInicialAtendido()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Mapa principal a pantalla completa
        MapaPrincipalFullScreen(
            lugares = estado.lugares,
            ubicacionActual = estado.ubicacionActual,
            centrarTick = estado.centrarEnUsuarioTick,
            centrarEnPunto = estado.centrarEnPunto,
            centrarEnPuntoTick = estado.centrarEnPuntoTick,
            fotosMapaTick = estado.fotosMapaTick,
            lugarSeleccionadoId = estado.lugarSeleccionado?.lugar?.id,
            rutaActiva = estado.rutaActiva,
            onPinClick = { id -> viewModel.seleccionarLugar(id) }
        )

        // 2. Barra superior flotante estilo Figma ("Sugerencia | Cerca de ti" + Avatar #556080)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.width(40.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MapOverlayTabText(
                        texto = "Sugerencia",
                        seleccionado = estado.filtro == FiltroExploracion.SUGERENCIA,
                        onClick = { viewModel.cambiarFiltro(FiltroExploracion.SUGERENCIA) }
                    )
                    MapOverlayTabText(
                        texto = "Cerca de ti",
                        seleccionado = estado.filtro == FiltroExploracion.CERCA_DE_TI,
                        onClick = {
                            val tienePermiso = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (!tienePermiso) pedirUbicacionCentrar()
                            viewModel.cambiarFiltro(FiltroExploracion.CERCA_DE_TI)
                        }
                    )
                }

                TravelSnapAvatarIcon(
                    size = 40.dp,
                    onClick = { if (rol != null) onIrAPerfil() else onIrALogin() }
                )
            }

            // Aviso de carga o modo sin conexión (HU-08 / HU-13)
            if (estado.cargando && estado.lugares.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = TravelSnapBackground.copy(alpha = 0.95f),
                    border = BorderStroke(1.dp, TravelSnapCardBorder),
                    shadowElevation = 4.dp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Text("Cargando lugares...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else if (estado.error != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = TravelSnapBackground.copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, TravelSnapCardBorder),
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (estado.lugares.isNotEmpty()) {
                                "Modo sin conexión: mostrando lugares guardados"
                            } else {
                                "No se pudieron cargar los lugares"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = TravelSnapText,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = viewModel::refrescar,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Reintentar",
                                tint = TravelSnapPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Buscador desplegable en el mapa (HU-12)
            AnimatedVisibility(visible = estado.buscadorAbierto) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = TravelSnapBackground.copy(alpha = 0.98f),
                    border = BorderStroke(1.dp, TravelSnapCardBorder),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TravelSnapTextField(
                                value = estado.busqueda,
                                onValueChange = viewModel::cambiarBusqueda,
                                placeholder = "Buscar lugar en el mapa...",
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { viewModel.alternarBuscador(false) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Cerrar búsqueda")
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        if (estado.lugares.isEmpty()) {
                            Text(
                                text = "Sin resultados para tu búsqueda.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TravelSnapTextMuted,
                                modifier = Modifier.padding(4.dp)
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.heightIn(max = 180.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items(estado.lugares, key = { it.lugar.id }) { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable { viewModel.seleccionarLugar(item.lugar.id, centrarMapa = true) }
                                            .padding(horizontal = 8.dp, vertical = 7.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                text = item.lugar.nombre,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = item.lugar.descripcion,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TravelSnapTextMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        item.distanciaTexto?.let { dist ->
                                            Text(
                                                text = dist,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = TravelSnapPrimary,
                                                modifier = Modifier.padding(start = 8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Tarjeta de Ruta activa + Brújula en tiempo real (Sección 4.1.4 + HU-10 + HU-11)
            estado.rutaActiva?.let { ruta ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = TravelSnapBackground.copy(alpha = 0.97f),
                    border = BorderStroke(1.dp, TravelSnapCardBorder),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Brújula viva apuntando hacia el lugar
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFE3F2FD),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Navigation,
                                    contentDescription = "Brújula hacia el destino",
                                    tint = TravelSnapAccent,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .rotate(estado.giroBrujulaRuta ?: 0f)
                                )
                            }
                        }

                        Column(Modifier.weight(1f)) {
                            Text(
                                text = ruta.destino.nombre,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val detalleRuta = if (ruta.esLineaDirecta) {
                                "${ruta.distanciaTexto} · línea recta (sin red)"
                            } else {
                                "${ruta.distanciaTexto}${ruta.duracionTexto?.let { " · ~$it" } ?: ""}"
                            }
                            Text(
                                text = detalleRuta,
                                style = MaterialTheme.typography.labelSmall,
                                color = TravelSnapPrimary
                            )
                        }

                        TravelSnapSecondaryButton(
                            text = "Visitar",
                            onClick = {
                                if (rol != null) onVisita(ruta.destino.id) else onIrALogin()
                            },
                            height = 30.dp
                        )

                        TravelSnapSecondaryButton(
                            text = "GPS",
                            onClick = { abrirNavegacionExterna(context, ruta.destino.latitud, ruta.destino.longitud) },
                            height = 30.dp
                        )

                        IconButton(
                            onClick = viewModel::limpiarRuta,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cerrar ruta", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // 3. Los 3 botones laterales derechos de la Guía de Estilo 4.2.3 (Cámara, Mi ubicación, Buscar)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 14.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MapCameraButton(
                onClick = {
                    if (rol == null) {
                        onIrALogin()
                    } else {
                        val destinoRuta = estado.rutaActiva?.destino
                        if (destinoRuta != null && rol != Rol.GUIA) {
                            onVisita(destinoRuta.id)
                        } else {
                            mostrarSelectorCamara = true
                        }
                    }
                }
            )

            MapLocationButton(
                onClick = pedirUbicacionCentrar
            )

            MapSearchButton(
                onClick = { viewModel.alternarBuscador() }
            )
        }

        // 4. Ficha inferior del lugar seleccionado (Sección 4.1.3 y Guía 4.2.4)
        estado.lugarSeleccionado?.let { seleccionado ->
            ModalBottomSheet(
                onDismissRequest = { viewModel.seleccionarLugar(null) },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = TravelSnapBackground,
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
            ) {
                DetalleLugarBottomSheetContent(
                    item = seleccionado,
                    fotos = estado.fotosSeleccionado,
                    comentarios = estado.comentariosSeleccionado,
                    sesionIniciada = rol != null,
                    onToggleFavorito = {
                        if (rol != null) viewModel.alternarFavorito(seleccionado.lugar.id) else onIrALogin()
                    },
                    onCalificar = { estrellas ->
                        if (rol != null) viewModel.calificarLugar(seleccionado.lugar.id, estrellas) else onIrALogin()
                    },
                    onAgregarComentario = { texto ->
                        viewModel.agregarComentario(seleccionado.lugar.id, texto)
                    },
                    onAnadirFoto = {
                        if (rol != null) {
                            val id = seleccionado.lugar.id
                            viewModel.seleccionarLugar(null)
                            onVisita(id)
                        } else {
                            onIrALogin()
                        }
                    },
                    onComoLlegar = {
                        if (rol == null) {
                            onIrALogin()
                        } else {
                            rutaPendiente = seleccionado.lugar
                            pedirUbicacionRuta()
                        }
                    },
                    onIrALogin = onIrALogin,
                    onEditar = {
                        val id = seleccionado.lugar.id
                        viewModel.seleccionarLugar(null)
                        onEditarLugar(id)
                    },
                    onEliminar = {
                        confirmarEliminarLugar = seleccionado.lugar
                    }
                )
            }
        }
    }

    // Selector rápido al tocar el botón azul de Cámara en el mapa (Fig. 4: Cámara -> Tomar foto -> Publicar en un lugar)
    if (mostrarSelectorCamara && rol != null) {
        val ordenados = remember(estado.lugares) {
            estado.lugares.sortedBy { it.distanciaMetros ?: Float.MAX_VALUE }
        }
        AlertDialog(
            onDismissRequest = { mostrarSelectorCamara = false },
            containerColor = TravelSnapBackground,
            title = {
                Text("Cámara de viaje", style = MaterialTheme.typography.titleMedium)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (rol == Rol.GUIA) {
                        Surface(
                            onClick = {
                                mostrarSelectorCamara = false
                                onNuevoLugar()
                            },
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFEAF2FF),
                            border = BorderStroke(1.dp, TravelSnapPrimary)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.AddLocationAlt, contentDescription = null, tint = TravelSnapPrimary)
                                Text(
                                    text = "Publicar un nuevo lugar (Guía)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TravelSnapPrimary
                                )
                            }
                        }
                    }

                    Text(
                        text = "Elige el lugar donde estás para hacer check-in y tomar tu foto:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TravelSnapTextMuted
                    )

                    if (ordenados.isEmpty()) {
                        Text("Aún no hay lugares registrados en el mapa.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 220.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(ordenados, key = { it.lugar.id }) { item ->
                                Surface(
                                    onClick = {
                                        mostrarSelectorCamara = false
                                        onVisita(item.lugar.id)
                                    },
                                    shape = RoundedCornerShape(6.dp),
                                    color = TravelSnapBackground,
                                    border = BorderStroke(1.dp, TravelSnapCardBorder)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.PhotoCamera,
                                                contentDescription = null,
                                                tint = TravelSnapAccent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = item.lugar.nombre,
                                                style = MaterialTheme.typography.bodyMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        item.distanciaTexto?.let { dist ->
                                            Text(
                                                text = dist,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TravelSnapPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarSelectorCamara = false }) {
                    Text("Cancelar", color = TravelSnapTextMuted)
                }
            }
        )
    }

    confirmarEliminarLugar?.let { lugar ->
        AlertDialog(
            onDismissRequest = { confirmarEliminarLugar = null },
            containerColor = TravelSnapBackground,
            title = { Text("Eliminar lugar") },
            text = { Text("¿Seguro que deseas eliminar \"${lugar.nombre}\" y todas sus fotografías?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.eliminarLugarSeleccionado(lugar.id)
                        confirmarEliminarLugar = null
                    }
                ) {
                    Text("Eliminar", color = TravelSnapError)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminarLugar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun DetalleLugarBottomSheetContent(
    item: LugarExploracionUi,
    fotos: List<Foto>,
    comentarios: List<ComentarioLugar>,
    sesionIniciada: Boolean,
    onToggleFavorito: () -> Unit,
    onCalificar: (Int) -> Unit,
    onAgregarComentario: (String) -> Unit,
    onAnadirFoto: () -> Unit,
    onComoLlegar: () -> Unit,
    onIrALogin: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    var mostrarCajaComentario by remember { mutableStateOf(false) }
    var textoComentario by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Cabecera: Nombre del lugar (Inter Bold) + Favorito + Edición si es guía dueño
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = item.lugar.nombre,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TravelSnapText
                )
                item.distanciaTexto?.let { dist ->
                    Text(
                        text = "A $dist de tu ubicación",
                        style = MaterialTheme.typography.labelSmall,
                        color = TravelSnapPrimary
                    )
                }
            }
            IconButton(onClick = onToggleFavorito) {
                Icon(
                    imageVector = if (item.esFavorito) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Guardar en favoritos",
                    tint = if (item.esFavorito) TravelSnapMarker else TravelSnapTextMuted
                )
            }
            if (item.esDueno) {
                IconButton(onClick = onEditar) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Editar lugar", tint = TravelSnapPrimary)
                }
                IconButton(onClick = onEliminar) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Eliminar lugar", tint = TravelSnapError)
                }
            }
        }

        // Galería horizontal de fotografías reales con calificación en estrellas debajo (Sección 4.1.3 y 4.2.4)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (fotos.isNotEmpty()) {
                items(fotos, key = { it.id }) { foto ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        TravelSnapPhotoThumb(
                            fotoId = foto.id,
                            etiquetaFallback = item.lugar.nombre,
                            modifier = Modifier.size(width = 104.dp, height = 78.dp)
                        )
                        FilaEstrellasCalificacion(
                            calificacion = item.calificacion,
                            onCalificar = onCalificar
                        )
                    }
                }
            } else {
                // Cuando el lugar aún no tiene fotos subidas, mostramos miniaturas de invitación
                items(3) { idx ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        TravelSnapPhotoThumb(
                            fotoId = null,
                            etiquetaFallback = if (idx == 0) item.lugar.nombre else "Añade una foto",
                            modifier = Modifier.size(width = 104.dp, height = 78.dp),
                            onClick = onAnadirFoto
                        )
                        FilaEstrellasCalificacion(
                            calificacion = item.calificacion,
                            onCalificar = onCalificar
                        )
                    }
                }
            }
        }

        // Descripción del sitio
        Text(
            text = item.lugar.descripcion,
            style = MaterialTheme.typography.bodySmall,
            color = TravelSnapTextMuted
        )

        // Lista de comentarios con el avatar circular #556080 tal como en el mockup de Figma
        if (comentarios.isEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                TravelSnapAvatarIcon(size = 34.dp)
                Text(
                    text = "Aún no hay comentarios. ¡Comparte tu experiencia!",
                    style = MaterialTheme.typography.bodySmall,
                    color = TravelSnapTextMuted
                )
            }
        } else {
            comentarios.forEach { com ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TravelSnapAvatarIcon(size = 34.dp)
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = com.autor,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = TravelSnapText
                        )
                        Text(
                            text = com.texto,
                            style = MaterialTheme.typography.bodySmall,
                            color = TravelSnapText
                        )
                    }
                }
            }
        }

        // Caja desplegable para escribir un comentario
        AnimatedVisibility(visible = mostrarCajaComentario && sesionIniciada) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TravelSnapTextField(
                    value = textoComentario,
                    onValueChange = { textoComentario = it },
                    placeholder = "Escribe tu comentario...",
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        onAgregarComentario(textoComentario)
                        textoComentario = ""
                        mostrarCajaComentario = false
                    },
                    enabled = textoComentario.isNotBlank()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Publicar comentario",
                        tint = if (textoComentario.isNotBlank()) TravelSnapPrimary else TravelSnapTextMuted
                    )
                }
            }
        }

        HorizontalDivider(color = TravelSnapCardBorder)

        // Las 3 acciones exactas de la Ficha del Lugar en Figma (pág. 15 y 22):
        // "Añadir comentario" | "Añadir foto" | "Cómo llegar"
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TravelSnapSecondaryButton(
                text = "Añadir comentario",
                onClick = {
                    if (sesionIniciada) mostrarCajaComentario = !mostrarCajaComentario else onIrALogin()
                },
                fontSize = 11.sp,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            )

            TravelSnapSecondaryButton(
                text = "Añadir foto",
                onClick = onAnadirFoto,
                fontSize = 11.sp,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            )

            TravelSnapPrimaryButton(
                text = "Cómo llegar",
                onClick = onComoLlegar,
                fontSize = 12.sp,
                height = 32.dp,
                modifier = Modifier.width(105.dp)
            )
        }
    }
}

@Composable
private fun FilaEstrellasCalificacion(
    calificacion: Int,
    onCalificar: (Int) -> Unit
) {
    Row(
        modifier = Modifier.padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        for (estrella in 1..5) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = "Calificar $estrella estrellas",
                tint = if (estrella <= calificacion) Color(0xFFFFB300) else Color(0xFFCFD8DC),
                modifier = Modifier
                    .size(14.dp)
                    .clickable { onCalificar(estrella) }
            )
        }
    }
}

@Composable
private fun MapaPrincipalFullScreen(
    lugares: List<LugarExploracionUi>,
    ubicacionActual: Pair<Double, Double>?,
    centrarTick: Int,
    centrarEnPunto: Pair<Double, Double>?,
    centrarEnPuntoTick: Int,
    fotosMapaTick: Int,
    lugarSeleccionadoId: Int?,
    rutaActiva: RutaActivaUi?,
    onPinClick: (Int) -> Unit
) {
    val context = LocalContext.current
    var ultimoTickCentrado by remember { mutableIntStateOf(0) }
    var ultimoTickPunto by remember { mutableIntStateOf(0) }

    val iconoUsuario = remember { crearDrawablePuntoUsuario(context) }

    AndroidView(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds(),
        factory = { ctx ->
            MapView(ctx).apply {
                setTileSource(ESTILO_MAPA_LIMPIO)
                setMultiTouchControls(true)
                isHorizontalMapRepetitionEnabled = false
                isVerticalMapRepetitionEnabled = false
                setScrollableAreaLimitLatitude(
                    MapView.getTileSystem().maxLatitude,
                    MapView.getTileSystem().minLatitude,
                    0
                )
                minZoomLevel = 3.0
                maxZoomLevel = 19.5
                zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                controller.setZoom(15.5)
                controller.setCenter(GeoPoint(16.7528, -93.1156))
            }
        },
        update = { mapView ->
            // leer fotosMapaTick garantiza recomposición cuando llegan las miniaturas de los pines
            @Suppress("UNUSED_EXPRESSION")
            fotosMapaTick

            mapView.overlays.clear()

            rutaActiva?.let { ruta ->
                if (ruta.puntos.size >= 2) {
                    mapView.overlays.add(
                        Polyline().apply {
                            setPoints(ruta.puntos)
                            outlinePaint.color = AndroidColor.WHITE
                            outlinePaint.strokeWidth = 18f
                            outlinePaint.strokeCap = Paint.Cap.ROUND
                        }
                    )
                    mapView.overlays.add(
                        Polyline().apply {
                            setPoints(ruta.puntos)
                            outlinePaint.color = AndroidColor.parseColor("#2196F3")
                            outlinePaint.strokeWidth = 11f
                            outlinePaint.strokeCap = Paint.Cap.ROUND
                        }
                    )
                }
            }

            ubicacionActual?.let { (lat, lon) ->
                val puntoUsuario = GeoPoint(lat, lon)
                mapView.overlays.add(
                    Marker(mapView).apply {
                        position = puntoUsuario
                        title = "Tu ubicación"
                        icon = iconoUsuario
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        setOnMarkerClickListener { marker, map ->
                            map.controller.animateTo(puntoUsuario, 17.5, 800L)
                            marker.showInfoWindow()
                            true
                        }
                    }
                )
                if (centrarTick != ultimoTickCentrado) {
                    mapView.controller.animateTo(puntoUsuario, 16.8, 800L)
                    ultimoTickCentrado = centrarTick
                }
            }

            if (centrarEnPunto != null && centrarEnPuntoTick != ultimoTickPunto) {
                mapView.controller.animateTo(GeoPoint(centrarEnPunto.first, centrarEnPunto.second), 17.2, 800L)
                ultimoTickPunto = centrarEnPuntoTick
            }

            lugares.forEach { item ->
                val esSel = item.lugar.id == lugarSeleccionadoId
                val miniatura = item.portadaFotoId?.let { FotoMemoriaCache.obtener(it) }
                mapView.overlays.add(
                    Marker(mapView).apply {
                        position = GeoPoint(item.lugar.latitud, item.lugar.longitud)
                        title = item.lugar.nombre
                        icon = crearDrawablePinLugar(context, miniatura, destacado = esSel)
                        setAnchor(0.32f, 0.90f)
                        setOnMarkerClickListener { _, _ ->
                            onPinClick(item.lugar.id)
                            true
                        }
                    }
                )
            }

            mapView.invalidate()
        },
        onRelease = { it.onDetach() }
    )
}

private fun abrirNavegacionExterna(context: Context, lat: Double, lon: Double) {
    val uri = Uri.parse("google.navigation:q=$lat,$lon")
    val intent = Intent(Intent.ACTION_VIEW, uri).apply { setPackage("com.google.android.apps.maps") }
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$lat,$lon"))
        )
    }
}

private fun crearDrawablePuntoUsuario(context: Context): BitmapDrawable {
    val size = 72
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val centro = size / 2f

    canvas.drawCircle(centro, centro, 31f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.argb(70, 33, 150, 243)
    })
    canvas.drawCircle(centro, centro, 17f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
    })
    canvas.drawCircle(centro, centro, 12.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#2196F3")
    })

    return BitmapDrawable(context.resources, bitmap)
}

// Pin oficial de la Guía 4.2.1 y 4.2.3: anillos #80D6FB, marcador #FF5D5D y fotografía real junto al pin
private fun crearDrawablePinLugar(
    context: Context,
    miniatura: Bitmap?,
    destacado: Boolean
): BitmapDrawable {
    val bitmap = Bitmap.createBitmap(186, 152, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    // Anillos celestes (#80D6FB) en la base
    val anilloStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#2196F3")
        style = Paint.Style.STROKE
        strokeWidth = 2.8f
    }
    canvas.drawOval(RectF(28f, 120f, 88f, 144f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#8880D6FB")
    })
    canvas.drawOval(RectF(28f, 120f, 88f, 144f), anilloStroke)
    canvas.drawOval(RectF(40f, 125f, 76f, 139f), anilloStroke)

    // Tarjeta flotante con la fotografía real del lugar (o vista estilizada si aún no tiene foto)
    val rectCard = RectF(68f, 10f, 174f, 84f)
    canvas.drawRoundRect(RectF(71f, 14f, 177f, 88f), 12f, 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.argb(55, 0, 0, 0)
    })

    if (miniatura != null && miniatura.width > 0 && miniatura.height > 0) {
        val shader = BitmapShader(miniatura, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        val scale = maxOf(
            rectCard.width() / miniatura.width.toFloat(),
            rectCard.height() / miniatura.height.toFloat()
        )
        val dx = rectCard.left + (rectCard.width() - miniatura.width * scale) * 0.5f
        val dy = rectCard.top + (rectCard.height() - miniatura.height * scale) * 0.5f
        shader.setLocalMatrix(Matrix().apply {
            setScale(scale, scale)
            postTranslate(dx, dy)
        })
        canvas.drawRoundRect(rectCard, 12f, 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.shader = shader
        })
    } else {
        canvas.drawRoundRect(rectCard, 12f, 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (destacado) AndroidColor.parseColor("#4B81C8") else AndroidColor.parseColor("#6BA5E7")
        })
        canvas.drawRoundRect(RectF(68f, 56f, 174f, 84f), 10f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#7CB342")
        })
        canvas.drawCircle(148f, 30f, 7f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#FFF59D")
        })
    }

    canvas.drawRoundRect(rectCard, 12f, 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (destacado) AndroidColor.parseColor("#4B81C8") else AndroidColor.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 4.5f
    })

    // Pin coral/rojo (#FF5D5D) con contorno oscuro/blanco estilo Guía 4.2.3
    val pinPath = Path().apply {
        moveTo(58f, 130f)
        cubicTo(58f, 114f, 36f, 96f, 36f, 76f)
        arcTo(RectF(36f, 54f, 80f, 98f), 180f, 180f, false)
        cubicTo(80f, 96f, 58f, 114f, 58f, 130f)
        close()
    }
    canvas.drawPath(pinPath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (destacado) AndroidColor.parseColor("#E53935") else AndroidColor.parseColor("#FF5D5D")
    })
    canvas.drawPath(pinPath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#263238")
        style = Paint.Style.STROKE
        strokeWidth = 2.6f
    })
    canvas.drawCircle(58f, 76f, 7.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
    })

    return BitmapDrawable(context.resources, bitmap)
}
