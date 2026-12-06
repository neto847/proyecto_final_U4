package com.upchiapas.travelsnap.presentation.lugares

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.travelsnap.domain.model.Rol
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import android.graphics.Color as AndroidColor

private val AzulPrincipal = Color(0xFF2196F3)
private val AzulAcento = Color(0xFF1A73E8)
private val TextoOscuro = Color(0xFF37474F)
private val BordeSutil = Color(0x18000000)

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
    onDetalle: (Int) -> Unit,
    onNuevo: () -> Unit,
    onIrALogin: () -> Unit,
    onContacto: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: ListaLugaresViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val view = LocalView.current
    var mostrarPerfilSheet by remember { mutableStateOf(false) }

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        }
    }

    val permisoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.actualizarUbicacion(centrar = true)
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

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Mapa principal
        MapaPrincipalFullScreen(
            lugares = estado.lugares,
            ubicacionActual = estado.ubicacionActual,
            centrarTick = estado.centrarEnUsuarioTick,
            lugarSeleccionadoId = estado.lugarSeleccionado?.lugar?.id,
            rutaActiva = estado.rutaActiva,
            onPinClick = viewModel::seleccionarLugar
        )

        // 2. HUD superior flotante
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.width(40.dp))

                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, BordeSutil),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        PillTab(
                            texto = "Sugerencia",
                            seleccionado = estado.filtro == FiltroExploracion.SUGERENCIA,
                            onClick = { viewModel.cambiarFiltro(FiltroExploracion.SUGERENCIA) }
                        )
                        PillTab(
                            texto = "Cerca de ti",
                            seleccionado = estado.filtro == FiltroExploracion.CERCA_DE_TI,
                            onClick = { viewModel.cambiarFiltro(FiltroExploracion.CERCA_DE_TI) }
                        )
                    }
                }

                Surface(
                    onClick = { if (rol != null) mostrarPerfilSheet = true else onIrALogin() },
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, BordeSutil),
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "Perfil",
                            tint = if (rol != null) AzulAcento else TextoOscuro,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Buscador desplegable
            AnimatedVisibility(visible = estado.buscadorAbierto) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.97f),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp)) {
                        OutlinedTextField(
                            value = estado.busqueda,
                            onValueChange = viewModel::cambiarBusqueda,
                            placeholder = { Text("Buscar punto de interés...") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { viewModel.alternarBuscador(false) }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar buscador")
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (estado.lugares.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyColumn(
                                modifier = Modifier.height(170.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(estado.lugares, key = { it.lugar.id }) { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { viewModel.seleccionarLugar(item.lugar.id) }
                                            .padding(8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                item.lugar.nombre,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                item.lugar.descripcion,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        item.distanciaTexto?.let { dist ->
                                            Text(
                                                dist,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = AzulAcento,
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

            // Banner de ruta activa
            estado.rutaActiva?.let { ruta ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Ruta hacia ${ruta.destino.nombre}",
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val tiempo = ruta.duracionTexto?.let { " • ~$it" } ?: ""
                            Text("Distancia: ${ruta.distanciaTexto}$tiempo", style = MaterialTheme.typography.bodySmall)
                        }
                        FilledTonalButton(
                            onClick = { abrirNavegacionExterna(context, ruta.destino.latitud, ruta.destino.longitud) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("GPS")
                        }
                        IconButton(onClick = viewModel::limpiarRuta) {
                            Icon(Icons.Rounded.Close, contentDescription = "Quitar ruta")
                        }
                    }
                }
            }
        }

        // 3. Botones laterales derechos
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 16.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // solo el guía publica lugares
            if (rol == Rol.GUIA) {
                FloatingActionButton(
                    onClick = onNuevo,
                    shape = CircleShape,
                    containerColor = AzulPrincipal,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Rounded.PhotoCamera, contentDescription = "Publicar punto")
                }
            }

            SmallFloatingActionButton(
                onClick = { viewModel.actualizarUbicacion(centrar = true) },
                shape = CircleShape,
                containerColor = Color.White,
                contentColor = AzulAcento
            ) {
                Icon(Icons.Rounded.MyLocation, contentDescription = "Mi ubicación")
            }

            SmallFloatingActionButton(
                onClick = { viewModel.alternarBuscador() },
                shape = CircleShape,
                containerColor = Color.White,
                contentColor = TextoOscuro
            ) {
                Icon(Icons.Rounded.Search, contentDescription = "Buscar")
            }
        }

        // 4. Ficha inferior del lugar seleccionado
        estado.lugarSeleccionado?.let { seleccionado ->
            ModalBottomSheet(
                onDismissRequest = { viewModel.seleccionarLugar(null) },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                DetalleLugarBottomSheetContent(
                    item = seleccionado,
                    comentarios = estado.comentariosSeleccionado,
                    sesionIniciada = rol != null,
                    onToggleFavorito = { viewModel.alternarFavorito(seleccionado.lugar.id) },
                    onCalificar = { estrellas -> viewModel.calificarLugar(seleccionado.lugar.id, estrellas) },
                    onAgregarComentario = { texto -> viewModel.agregarComentario(seleccionado.lugar.id, texto) },
                    onAnadirFoto = {
                        if (rol != null) {
                            viewModel.seleccionarLugar(null)
                            onDetalle(seleccionado.lugar.id)
                        } else {
                            onIrALogin()
                        }
                    },
                    onComoLlegar = { viewModel.trazarRutaHacia(seleccionado.lugar) },
                    onIrALogin = onIrALogin,
                    onEliminar = { viewModel.eliminarLugarSeleccionado(seleccionado.lugar.id) }
                )
            }
        }

        // 5. Menú de perfil
        if (mostrarPerfilSheet && rol != null) {
            ModalBottomSheet(
                onDismissRequest = { mostrarPerfilSheet = false },
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                PerfilUsuarioSheetContent(
                    rol = rol,
                    publicaciones = estado.totalPublicacionesUsuario,
                    favoritos = estado.totalFavoritos,
                    onVerMisPublicaciones = {
                        viewModel.cambiarFiltro(FiltroExploracion.MIS_PUBLICACIONES)
                        mostrarPerfilSheet = false
                    },
                    onVerFavoritos = {
                        viewModel.cambiarFiltro(FiltroExploracion.FAVORITOS)
                        mostrarPerfilSheet = false
                    },
                    onExplorarTodo = {
                        viewModel.cambiarFiltro(FiltroExploracion.SUGERENCIA)
                        mostrarPerfilSheet = false
                    },
                    onContacto = {
                        mostrarPerfilSheet = false
                        onContacto()
                    },
                    onCerrarSesion = {
                        mostrarPerfilSheet = false
                        onCerrarSesion()
                    }
                )
            }
        }
    }
}

@Composable
private fun PillTab(texto: String, seleccionado: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (seleccionado) AzulPrincipal else Color.Transparent
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (seleccionado) FontWeight.SemiBold else FontWeight.Medium,
            color = if (seleccionado) Color.White else TextoOscuro,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun DetalleLugarBottomSheetContent(
    item: LugarExploracionUi,
    comentarios: List<ComentarioLugar>,
    sesionIniciada: Boolean,
    onToggleFavorito: () -> Unit,
    onCalificar: (Int) -> Unit,
    onAgregarComentario: (String) -> Unit,
    onAnadirFoto: () -> Unit,
    onComoLlegar: () -> Unit,
    onIrALogin: () -> Unit,
    onEliminar: () -> Unit
) {
    var mostrarCajaComentario by remember { mutableStateOf(false) }
    var textoComentario by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text(item.lugar.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                item.distanciaTexto?.let { dist ->
                    Text("A $dist de tu ubicación", style = MaterialTheme.typography.labelMedium, color = AzulAcento)
                }
            }
            IconButton(onClick = onToggleFavorito) {
                Icon(
                    imageVector = if (item.esFavorito) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Favorito",
                    tint = if (item.esFavorito) Color(0xFFE53935) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (item.esDueno) {
                IconButton(onClick = onEliminar) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Eliminar lugar", tint = MaterialTheme.colorScheme.error)
                }
            }
        }

        // Carrusel horizontal de vistas con calificación
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val gradientes = listOf(
                listOf(Color(0xFF1E88E5), Color(0xFF64B5F6)),
                listOf(Color(0xFF00897B), Color(0xFF4DB6AC)),
                listOf(Color(0xFF3949AB), Color(0xFF7986CB))
            )
            items(gradientes.size) { index ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(width = 135.dp, height = 95.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(gradientes[index])),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.Place, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                            Text("Vista ${index + 1}", color = Color.White, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Row(modifier = Modifier.padding(top = 4.dp)) {
                        for (estrella in 1..5) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = if (estrella <= item.calificacion) Color(0xFFFFB300) else Color.LightGray,
                                modifier = Modifier
                                    .size(15.dp)
                                    .clickable { onCalificar(estrella) }
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = item.lugar.descripcion,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Acciones principales
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { if (sesionIniciada) mostrarCajaComentario = !mostrarCajaComentario else onIrALogin() },
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Comentar", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            FilledTonalButton(
                onClick = onAnadirFoto,
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Foto", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            Button(
                onClick = onComoLlegar,
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier.weight(1.1f)
            ) {
                Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Cómo llegar", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        AnimatedVisibility(visible = mostrarCajaComentario && sesionIniciada) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = textoComentario,
                    onValueChange = { textoComentario = it },
                    placeholder = { Text("Comparte tu experiencia...") },
                    singleLine = true,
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
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Enviar")
                }
            }
        }

        HorizontalDivider()
        Text("Comentarios (${comentarios.size})", style = MaterialTheme.typography.titleSmall)

        if (comentarios.isEmpty()) {
            Text(
                "Sé el primero en dejar una reseña sobre este punto.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            comentarios.forEach { com ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(com.autor, style = MaterialTheme.typography.labelLarge)
                            Text(com.texto, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PerfilUsuarioSheetContent(
    rol: Rol,
    publicaciones: Int,
    favoritos: Int,
    onVerMisPublicaciones: () -> Unit,
    onVerFavoritos: () -> Unit,
    onExplorarTodo: () -> Unit,
    onContacto: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Rounded.Person,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Column {
                Text("Mi Perfil", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    text = if (rol == Rol.GUIA) "Rol: Guía / Publicador" else "Rol: Explorador",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AzulAcento
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ContadorPerfil("Publicaciones", publicaciones, onVerMisPublicaciones)
            ContadorPerfil("Favoritos", favoritos, onVerFavoritos)
        }

        HorizontalDivider()

        OpcionPerfilItem(Icons.Rounded.Explore, "Explorar todos los lugares", onExplorarTodo)
        OpcionPerfilItem(Icons.Rounded.Edit, "Mis publicaciones", onVerMisPublicaciones)
        OpcionPerfilItem(Icons.Rounded.Favorite, "Mis favoritos", onVerFavoritos)
        OpcionPerfilItem(Icons.AutoMirrored.Rounded.HelpOutline, "Ayuda y contacto", onContacto)
        OpcionPerfilItem(
            icono = Icons.AutoMirrored.Rounded.Logout,
            texto = "Cerrar sesión",
            colorTexto = MaterialTheme.colorScheme.error,
            onClick = onCerrarSesion
        )
    }
}

@Composable
private fun ContadorPerfil(titulo: String, valor: Int, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text("$valor", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(titulo, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun OpcionPerfilItem(
    icono: ImageVector,
    texto: String,
    onClick: () -> Unit,
    colorTexto: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icono, contentDescription = null, tint = colorTexto)
        Text(texto, style = MaterialTheme.typography.bodyLarge, color = colorTexto)
    }
}

@Composable
private fun MapaPrincipalFullScreen(
    lugares: List<LugarExploracionUi>,
    ubicacionActual: Pair<Double, Double>?,
    centrarTick: Int,
    lugarSeleccionadoId: Int?,
    rutaActiva: RutaActivaUi?,
    onPinClick: (Int) -> Unit
) {
    val context = LocalContext.current
    var ultimoTickCentrado by remember { mutableIntStateOf(0) }

    val iconoUsuario = remember { crearDrawablePuntoUsuario(context) }
    val iconoPinNormal = remember { crearDrawablePinLugar(context, destacado = false) }
    val iconoPinSeleccionado = remember { crearDrawablePinLugar(context, destacado = true) }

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
                controller.setZoom(16.0)
                controller.setCenter(GeoPoint(16.7528, -93.1156))
            }
        },
        update = { mapView ->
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
                            outlinePaint.color = AndroidColor.parseColor("#2979FF")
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
                            map.controller.animateTo(puntoUsuario, 17.8, 900L)
                            marker.showInfoWindow()
                            true
                        }
                    }
                )
                if (centrarTick != ultimoTickCentrado) {
                    mapView.controller.animateTo(puntoUsuario, 17.8, 900L)
                    ultimoTickCentrado = centrarTick
                }
            }

            lugares.forEach { item ->
                val esSel = item.lugar.id == lugarSeleccionadoId
                mapView.overlays.add(
                    Marker(mapView).apply {
                        position = GeoPoint(item.lugar.latitud, item.lugar.longitud)
                        title = item.lugar.nombre
                        icon = if (esSel) iconoPinSeleccionado else iconoPinNormal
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

    canvas.drawCircle(centro, centro, 32f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.argb(65, 26, 115, 232)
    })
    canvas.drawCircle(centro, centro, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
    })
    canvas.drawCircle(centro, centro, 13f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#1A73E8")
    })

    return BitmapDrawable(context.resources, bitmap)
}

private fun crearDrawablePinLugar(context: Context, destacado: Boolean): BitmapDrawable {
    val bitmap = Bitmap.createBitmap(180, 150, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    // Anillos en la base
    val anilloStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#0288D1")
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    canvas.drawOval(RectF(28f, 120f, 88f, 144f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.argb(65, 41, 182, 246)
    })
    canvas.drawOval(RectF(28f, 120f, 88f, 144f), anilloStroke)
    canvas.drawOval(RectF(40f, 125f, 76f, 139f), anilloStroke)

    // Tarjeta flotante de vista previa
    val rectCard = RectF(68f, 12f, 168f, 84f)
    canvas.drawRoundRect(RectF(71f, 15f, 171f, 87f), 14f, 14f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.argb(45, 0, 0, 0)
    })
    canvas.drawRoundRect(rectCard, 14f, 14f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (destacado) AndroidColor.parseColor("#1E88E5") else AndroidColor.parseColor("#42A5F5")
    })
    canvas.drawRoundRect(RectF(68f, 56f, 168f, 84f), 10f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#81C784")
    })
    canvas.drawCircle(144f, 32f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#FFF59D")
    })
    canvas.drawRoundRect(rectCard, 14f, 14f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 5f
    })

    // Pin rojo tipo gota
    val pinPath = Path().apply {
        moveTo(58f, 130f)
        cubicTo(58f, 114f, 36f, 96f, 36f, 76f)
        arcTo(RectF(36f, 54f, 80f, 98f), 180f, 180f, false)
        cubicTo(80f, 96f, 58f, 114f, 58f, 130f)
        close()
    }
    canvas.drawPath(pinPath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (destacado) AndroidColor.parseColor("#D32F2F") else AndroidColor.parseColor("#E53935")
    })
    canvas.drawPath(pinPath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 3f
    })
    canvas.drawCircle(58f, 76f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
    })

    return BitmapDrawable(context.resources, bitmap)
}