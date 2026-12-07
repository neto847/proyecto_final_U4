package com.upchiapas.travelsnap.presentation.mislugares

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.travelsnap.domain.model.Lugar
import com.upchiapas.travelsnap.ui.components.TravelSnapPhotoThumb
import com.upchiapas.travelsnap.ui.components.TravelSnapPrimaryButton
import com.upchiapas.travelsnap.ui.theme.TravelSnapBackground
import com.upchiapas.travelsnap.ui.theme.TravelSnapCardBorder
import com.upchiapas.travelsnap.ui.theme.TravelSnapError
import com.upchiapas.travelsnap.ui.theme.TravelSnapPrimary
import com.upchiapas.travelsnap.ui.theme.TravelSnapText
import com.upchiapas.travelsnap.ui.theme.TravelSnapTextMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMisLugares(
    onVolver: () -> Unit,
    onNuevo: () -> Unit,
    onEditar: (Int) -> Unit,
    onIrALugarEnMapa: (Int) -> Unit,
    viewModel: MisLugaresViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var lugarABorrar by remember { mutableStateOf<Lugar?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TravelSnapBackground)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onVolver) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Atrás",
                        tint = TravelSnapText
                    )
                }
                Text(
                    text = "Mis lugares",
                    style = MaterialTheme.typography.titleLarge,
                    color = TravelSnapText
                )
            }

            TravelSnapPrimaryButton(
                text = "+ Nuevo lugar",
                onClick = onNuevo,
                height = 34.dp,
                modifier = Modifier
                    .padding(end = 12.dp)
                    .width(126.dp)
            )
        }

        PullToRefreshBox(
            isRefreshing = estado.cargando,
            onRefresh = viewModel::refrescar,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) {
                estado.error?.let {
                    Text(
                        text = it,
                        color = TravelSnapError,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                if (estado.lugares.isEmpty() && !estado.cargando) {
                    Text(
                        text = "Aún no has publicado ningún lugar. Pulsa \"+ Nuevo lugar\" para dar a conocer un sitio en el mapa.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TravelSnapTextMuted,
                        modifier = Modifier.padding(top = 24.dp)
                    )
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(estado.lugares, key = { it.id }) { lugar ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = TravelSnapBackground,
                            border = BorderStroke(1.dp, TravelSnapCardBorder),
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onIrALugarEnMapa(lugar.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                TravelSnapPhotoThumb(
                                    fotoId = lugar.portadaFotoId,
                                    etiquetaFallback = lugar.nombre,
                                    modifier = Modifier.size(width = 74.dp, height = 58.dp)
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = lugar.nombre,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TravelSnapText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = lugar.descripcion,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TravelSnapTextMuted,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { onEditar(lugar.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Editar",
                                        tint = TravelSnapPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(onClick = { lugarABorrar = lugar }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Eliminar",
                                        tint = TravelSnapError,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.padding(bottom = 16.dp)) }
                }
            }
        }
    }

    lugarABorrar?.let { lugar ->
        AlertDialog(
            onDismissRequest = { lugarABorrar = null },
            containerColor = TravelSnapBackground,
            title = { Text("Eliminar lugar") },
            text = { Text("¿Seguro que deseas eliminar \"${lugar.nombre}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.borrar(lugar.id)
                        lugarABorrar = null
                    }
                ) {
                    Text("Eliminar", color = TravelSnapError)
                }
            },
            dismissButton = {
                TextButton(onClick = { lugarABorrar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
