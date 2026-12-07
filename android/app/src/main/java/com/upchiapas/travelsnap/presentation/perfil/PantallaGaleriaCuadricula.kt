package com.upchiapas.travelsnap.presentation.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.travelsnap.ui.components.TravelSnapPhotoThumb
import com.upchiapas.travelsnap.ui.components.TravelSnapSecondaryButton
import com.upchiapas.travelsnap.ui.theme.TravelSnapBackground
import com.upchiapas.travelsnap.ui.theme.TravelSnapError
import com.upchiapas.travelsnap.ui.theme.TravelSnapText
import com.upchiapas.travelsnap.ui.theme.TravelSnapTextMuted

/**
 * Pantalla de Publicaciones (Sección 4.1.8 + HU-19 + HU-20):
 * Cuadrícula vertical de 4 columnas con fotografías publicadas; tocar cada imagen regresa al lugar en el mapa.
 */
@Composable
fun PantallaPublicaciones(
    onVolver: () -> Unit,
    onIrALugarEnMapa: (Int) -> Unit,
    viewModel: PerfilViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var fotoABorrarId by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        viewModel.cargarTodo()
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
                    contentDescription = "Atrás",
                    tint = TravelSnapText
                )
            }
            Text(
                text = "Publicaciones",
                style = MaterialTheme.typography.titleLarge,
                color = TravelSnapText
            )
        }

        when {
            estado.cargando && estado.publicaciones.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            estado.error != null && estado.publicaciones.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = estado.error ?: "Error al cargar tus publicaciones",
                            color = TravelSnapError,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        TravelSnapSecondaryButton(
                            text = "Reintentar",
                            onClick = viewModel::cargarTodo
                        )
                    }
                }
            }
            estado.publicaciones.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Todavía no has publicado fotografías.\nVisita un lugar en el mapa, haz check-in y captura tus recuerdos.",
                        color = TravelSnapTextMuted,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(estado.publicaciones, key = { it.id }) { foto ->
                        Box {
                            TravelSnapPhotoThumb(
                                fotoId = foto.id,
                                etiquetaFallback = foto.lugarNombre,
                                cornerRadius = 6.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.1f),
                                onClick = { onIrALugarEnMapa(foto.lugarId) }
                            )
                            Surface(
                                onClick = { fotoABorrarId = foto.id },
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(3.dp)
                                    .size(20.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Eliminar foto",
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    fotoABorrarId?.let { id ->
        AlertDialog(
            onDismissRequest = { fotoABorrarId = null },
            containerColor = TravelSnapBackground,
            title = { Text("Eliminar fotografía") },
            text = { Text("¿Seguro que deseas eliminar esta fotografía de tus publicaciones?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.eliminarPublicacion(id)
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

/**
 * Pantalla de Favoritos (Sección 4.1.8 + HU-14):
 * Cuadrícula vertical de 4 columnas con los lugares guardados; tocar cada miniatura regresa al lugar en el mapa.
 */
@Composable
fun PantallaFavoritos(
    onVolver: () -> Unit,
    onIrALugarEnMapa: (Int) -> Unit,
    viewModel: PerfilViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.cargarTodo()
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
                    contentDescription = "Atrás",
                    tint = TravelSnapText
                )
            }
            Text(
                text = "Favoritos",
                style = MaterialTheme.typography.titleLarge,
                color = TravelSnapText
            )
        }

        when {
            estado.cargando && estado.favoritos.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            estado.error != null && estado.favoritos.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = estado.error ?: "Error al cargar tus favoritos",
                            color = TravelSnapError,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        TravelSnapSecondaryButton(
                            text = "Reintentar",
                            onClick = viewModel::cargarTodo
                        )
                    }
                }
            }
            estado.favoritos.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aún no tienes lugares favoritos.\nExplora el mapa y marca con un corazón los sitios que quieras guardar.",
                        color = TravelSnapTextMuted,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(estado.favoritos, key = { it.id }) { lugar ->
                        TravelSnapPhotoThumb(
                            fotoId = lugar.portadaFotoId,
                            etiquetaFallback = lugar.nombre,
                            cornerRadius = 6.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.1f),
                            onClick = { onIrALugarEnMapa(lugar.id) }
                        )
                    }
                }
            }
        }
    }
}
