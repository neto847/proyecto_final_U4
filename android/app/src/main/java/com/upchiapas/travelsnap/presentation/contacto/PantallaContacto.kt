package com.upchiapas.travelsnap.presentation.contacto

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.travelsnap.ui.components.TravelSnapFormCard
import com.upchiapas.travelsnap.ui.components.TravelSnapPrimaryButton
import com.upchiapas.travelsnap.ui.components.TravelSnapSecondaryButton
import com.upchiapas.travelsnap.ui.components.TravelSnapTextField
import com.upchiapas.travelsnap.ui.theme.TravelSnapBackground
import com.upchiapas.travelsnap.ui.theme.TravelSnapError
import com.upchiapas.travelsnap.ui.theme.TravelSnapPrimary
import com.upchiapas.travelsnap.ui.theme.TravelSnapText

private const val CORREO = "contacto@travelsnap.com"
private const val TELEFONO = "+529610000000"
private const val WHATSAPP = "529610000000"

@Composable
fun PantallaContacto(
    onVolver: () -> Unit,
    viewModel: ContactoViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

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
                    text = "Contáctame",
                    style = MaterialTheme.typography.titleLarge,
                    color = TravelSnapText,
                    modifier = Modifier.padding(bottom = 2.dp)
                )

                TravelSnapTextField(
                    value = estado.nombre,
                    onValueChange = viewModel::cambiarNombre,
                    placeholder = "Nombre",
                    error = estado.errorNombre
                )

                TravelSnapTextField(
                    value = estado.correo,
                    onValueChange = viewModel::cambiarCorreo,
                    placeholder = "Correo",
                    error = estado.errorCorreo,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                TravelSnapTextField(
                    value = estado.mensaje,
                    onValueChange = viewModel::cambiarMensaje,
                    placeholder = "Mensaje",
                    error = estado.errorMensaje,
                    singleLine = false,
                    minHeight = 96.dp
                )

                estado.errorServidor?.let {
                    Text(
                        text = it,
                        color = TravelSnapError,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }
                estado.confirmacion?.let {
                    Text(
                        text = it,
                        color = TravelSnapPrimary,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }

                TravelSnapPrimaryButton(
                    text = "Enviar",
                    onClick = viewModel::enviar,
                    enabled = !estado.cargando,
                    loading = estado.cargando
                )

                // Fila de 3 accesos directos dentro de la tarjeta igual que en Figma
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TravelSnapSecondaryButton(
                        text = "Correo",
                        onClick = { abrir(context, Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$CORREO"))) },
                        fontSize = 11.sp,
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1f)
                    )
                    TravelSnapSecondaryButton(
                        text = "Llamar",
                        onClick = { abrir(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:$TELEFONO"))) },
                        fontSize = 11.sp,
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1f)
                    )
                    TravelSnapSecondaryButton(
                        text = "WhatsApp",
                        onClick = { abrir(context, Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$WHATSAPP"))) },
                        fontSize = 11.sp,
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1.2f)
                    )
                }
            }
        }
    }
}

private fun abrir(context: Context, intent: Intent) {
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "No hay una aplicación disponible para abrir esto", Toast.LENGTH_SHORT).show()
    }
}
