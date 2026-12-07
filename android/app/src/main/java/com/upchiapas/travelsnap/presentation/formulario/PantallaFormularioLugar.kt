package com.upchiapas.travelsnap.presentation.formulario

import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.travelsnap.presentation.permisos.rememberPedirPermiso
import com.upchiapas.travelsnap.ui.components.TravelSnapFormCard
import com.upchiapas.travelsnap.ui.components.TravelSnapPrimaryButton
import com.upchiapas.travelsnap.ui.components.TravelSnapSecondaryButton
import com.upchiapas.travelsnap.ui.components.TravelSnapTextField
import com.upchiapas.travelsnap.ui.theme.TravelSnapBackground
import com.upchiapas.travelsnap.ui.theme.TravelSnapError
import com.upchiapas.travelsnap.ui.theme.TravelSnapPrimary
import com.upchiapas.travelsnap.ui.theme.TravelSnapText

@Composable
fun PantallaFormularioLugar(
    onVolver: () -> Unit,
    viewModel: FormularioLugarViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var mostrarMapa by remember { mutableStateOf(false) }

    val pedirUbicacion = rememberPedirPermiso(
        permiso = Manifest.permission.ACCESS_FINE_LOCATION,
        motivo = "Usamos tu ubicación para llenar automáticamente las coordenadas del lugar donde estás."
    ) { concedido -> if (concedido) viewModel.usarMiUbicacion() }

    LaunchedEffect(estado.guardado) {
        if (estado.guardado) onVolver()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TravelSnapBackground)
            .statusBarsPadding()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.TopStart)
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
                text = "Atrás",
                style = MaterialTheme.typography.bodyMedium,
                color = TravelSnapText,
                modifier = Modifier.clickable(onClick = onVolver)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TravelSnapFormCard {
                Text(
                    text = if (estado.esEdicion) "Editar lugar" else "Nuevo lugar",
                    style = MaterialTheme.typography.titleLarge,
                    color = TravelSnapText,
                    modifier = Modifier.padding(bottom = 2.dp)
                )

                TravelSnapTextField(
                    value = estado.nombre,
                    onValueChange = viewModel::cambiarNombre,
                    placeholder = "Nombre del lugar",
                    error = estado.errorNombre
                )

                TravelSnapTextField(
                    value = estado.descripcion,
                    onValueChange = viewModel::cambiarDescripcion,
                    placeholder = "Descripción",
                    error = estado.errorDescripcion,
                    singleLine = false,
                    minHeight = 88.dp
                )

                TravelSnapTextField(
                    value = estado.latitud,
                    onValueChange = viewModel::cambiarLatitud,
                    placeholder = "Latitud",
                    error = estado.errorLatitud,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                TravelSnapTextField(
                    value = estado.longitud,
                    onValueChange = viewModel::cambiarLongitud,
                    placeholder = "Longitud",
                    error = estado.errorLongitud,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                TravelSnapSecondaryButton(
                    text = "Usar mi ubicación",
                    onClick = pedirUbicacion,
                    enabled = !estado.buscandoUbicacion,
                    loading = estado.buscandoUbicacion,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "O elegir punto en el mapa",
                    style = MaterialTheme.typography.labelSmall,
                    color = TravelSnapPrimary,
                    modifier = Modifier
                        .clickable { mostrarMapa = true }
                        .padding(vertical = 2.dp)
                )

                estado.errorServidor?.let {
                    Text(
                        text = it,
                        color = TravelSnapError,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }

                TravelSnapPrimaryButton(
                    text = if (estado.esEdicion) "Guardar" else "Publicar",
                    onClick = viewModel::guardar,
                    enabled = !estado.cargando,
                    loading = estado.cargando
                )
            }
        }
    }

    if (mostrarMapa) {
        SelectorUbicacion(
            latInicial = estado.latitud.comoNumero() ?: 16.7528,
            lonInicial = estado.longitud.comoNumero() ?: -93.1156,
            onElegida = { lat, lon ->
                viewModel.fijarUbicacion(lat, lon)
                mostrarMapa = false
            },
            onCancelar = { mostrarMapa = false }
        )
    }
}

private fun String.comoNumero(): Double? = trim().replace(',', '.').toDoubleOrNull()
