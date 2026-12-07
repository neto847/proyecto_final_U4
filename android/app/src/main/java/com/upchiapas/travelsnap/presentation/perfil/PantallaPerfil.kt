package com.upchiapas.travelsnap.presentation.perfil

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Place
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.travelsnap.domain.model.Rol
import com.upchiapas.travelsnap.ui.components.TravelSnapAvatarIcon
import com.upchiapas.travelsnap.ui.components.TravelSnapPhotoThumb
import com.upchiapas.travelsnap.ui.components.TravelSnapTextField
import com.upchiapas.travelsnap.ui.theme.TravelSnapBackground
import com.upchiapas.travelsnap.ui.theme.TravelSnapBorder
import com.upchiapas.travelsnap.ui.theme.TravelSnapCardBorder
import com.upchiapas.travelsnap.ui.theme.TravelSnapError
import com.upchiapas.travelsnap.ui.theme.TravelSnapPrimary
import com.upchiapas.travelsnap.ui.theme.TravelSnapText
import com.upchiapas.travelsnap.ui.theme.TravelSnapTextMuted

/**
 * Pantalla de Perfil de usuario fiel a la Sección 4.1.7 del Reporte y bocetos de Figma:
 * - Tarjeta superior con icono de Ajustes (engrane) a la izquierda y Avatar (#556080) + Nombre con editar a la derecha.
 * - Acceso a "Mis lugares" si el rol es Guía (Fig. 4 Arquitectura de la información).
 * - Vista previa de 3 fotografías en Publicaciones y 3 en Favoritos; tocar cada sección abre su cuadrícula de 4 columnas.
 */
@Composable
fun PantallaPerfil(
    rolSesion: Rol?,
    onVolver: () -> Unit,
    onIrAAjustes: () -> Unit,
    onIrAPublicaciones: () -> Unit,
    onIrAFavoritos: () -> Unit,
    onIrAMisLugares: () -> Unit,
    onIrALugarEnMapa: (Int) -> Unit,
    viewModel: PerfilViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var mostrarEditarNombre by remember { mutableStateOf(false) }
    var nuevoNombre by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.cargarTodo()
    }

    val rolEfectivo = estado.rol ?: rolSesion

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TravelSnapBackground)
            .statusBarsPadding()
    ) {
        // Barra superior discreta para regresar al mapa
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            IconButton(onClick = onVolver) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Volver al mapa",
                    tint = TravelSnapText
                )
            }
            Text(
                text = "Perfil",
                style = MaterialTheme.typography.titleLarge,
                color = TravelSnapText
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Tarjeta superior de identidad idéntica a Figma (engrane a la izquierda, avatar + nombre editable a la derecha)
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = TravelSnapBackground,
                border = BorderStroke(1.dp, TravelSnapBorder),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    IconButton(
                        onClick = onIrAAjustes,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Ajustes",
                            tint = TravelSnapText,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.align(Alignment.CenterEnd)
                    ) {
                        TravelSnapAvatarIcon(size = 44.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.clickable {
                                nuevoNombre = estado.nombre
                                mostrarEditarNombre = true
                            }
                        ) {
                            Text(
                                text = estado.nombre,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                                color = TravelSnapText
                            )
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Editar nombre",
                                tint = TravelSnapText,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = if (rolEfectivo == Rol.GUIA) "Guía" else "Viajero",
                            style = MaterialTheme.typography.labelSmall,
                            color = TravelSnapPrimary
                        )
                    }
                }
            }

            // Opción exclusiva del rol Guía según la Arquitectura de la Información (pág. 12)
            if (rolEfectivo == Rol.GUIA) {
                Surface(
                    onClick = onIrAMisLugares,
                    shape = RoundedCornerShape(6.dp),
                    color = TravelSnapBackground,
                    border = BorderStroke(1.dp, TravelSnapPrimary),
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Place,
                                contentDescription = null,
                                tint = TravelSnapPrimary
                            )
                            Column {
                                Text(
                                    text = "Mis lugares",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TravelSnapText
                                )
                                Text(
                                    text = "Publica, edita o administra tus sitios turísticos",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TravelSnapTextMuted
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = TravelSnapPrimary
                        )
                    }
                }
            }

            if (estado.cargando) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.CenterHorizontally),
                    strokeWidth = 2.dp
                )
            }

            estado.error?.let {
                Text(
                    text = it,
                    color = TravelSnapError,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Sección Publicaciones (tocar el encabezado abre la cuadrícula completa de 4 columnas)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onIrAPublicaciones),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Publicaciones",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                        color = TravelSnapText
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Ver todas (${estado.publicaciones.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = TravelSnapTextMuted
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = TravelSnapTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (estado.publicaciones.isEmpty() && !estado.cargando) {
                    Surface(
                        onClick = onIrAPublicaciones,
                        shape = RoundedCornerShape(6.dp),
                        color = TravelSnapBackground,
                        border = BorderStroke(1.dp, TravelSnapCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Aún no tienes fotografías publicadas. Haz check-in en un lugar para guardar tus recuerdos.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TravelSnapTextMuted,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val preview = estado.publicaciones.take(3)
                        preview.forEach { foto ->
                            TravelSnapPhotoThumb(
                                fotoId = foto.id,
                                etiquetaFallback = foto.lugarNombre,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.15f),
                                onClick = { onIrALugarEnMapa(foto.lugarId) }
                            )
                        }
                        repeat((3 - preview.size).coerceAtLeast(0)) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Sección Favoritos (tocar el encabezado abre la cuadrícula completa de 4 columnas)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onIrAFavoritos),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Favoritos",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                        color = TravelSnapText
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Ver todos (${estado.favoritos.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = TravelSnapTextMuted
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = TravelSnapTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (estado.favoritos.isEmpty() && !estado.cargando) {
                    Surface(
                        onClick = onIrAFavoritos,
                        shape = RoundedCornerShape(6.dp),
                        color = TravelSnapBackground,
                        border = BorderStroke(1.dp, TravelSnapCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Aún no has guardado lugares favoritos. Toca el corazón en la ficha de cualquier lugar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TravelSnapTextMuted,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val previewFav = estado.favoritos.take(3)
                        previewFav.forEach { lugar ->
                            TravelSnapPhotoThumb(
                                fotoId = lugar.portadaFotoId,
                                etiquetaFallback = lugar.nombre,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.15f),
                                onClick = { onIrALugarEnMapa(lugar.id) }
                            )
                        }
                        repeat((3 - previewFav.size).coerceAtLeast(0)) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    if (mostrarEditarNombre) {
        AlertDialog(
            onDismissRequest = { mostrarEditarNombre = false },
            containerColor = TravelSnapBackground,
            title = { Text("Editar nombre") },
            text = {
                TravelSnapTextField(
                    value = nuevoNombre,
                    onValueChange = { nuevoNombre = it },
                    placeholder = "Tu nombre"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.cambiarNombre(nuevoNombre)
                        mostrarEditarNombre = false
                    },
                    enabled = nuevoNombre.trim().length >= 2
                ) {
                    Text("Guardar", color = TravelSnapPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarEditarNombre = false }) {
                    Text("Cancelar", color = TravelSnapTextMuted)
                }
            }
        )
    }
}
