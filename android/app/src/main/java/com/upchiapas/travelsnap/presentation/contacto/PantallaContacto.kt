package com.upchiapas.travelsnap.presentation.contacto

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// Datos de contacto del equipo (cambiar por los reales)
private const val CORREO = "contacto@travelsnap.com"
private const val TELEFONO = "+529610000000"
private const val WHATSAPP = "529610000000"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaContacto(
    onVolver: () -> Unit,
    viewModel: ContactoViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Contáctame") },
                navigationIcon = { TextButton(onClick = onVolver) { Text("Atrás") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            OutlinedTextField(
                value = estado.nombre,
                onValueChange = viewModel::cambiarNombre,
                label = { Text("Nombre") },
                isError = estado.errorNombre != null,
                supportingText = { estado.errorNombre?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.correo,
                onValueChange = viewModel::cambiarCorreo,
                label = { Text("Correo") },
                isError = estado.errorCorreo != null,
                supportingText = { estado.errorCorreo?.let { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.mensaje,
                onValueChange = viewModel::cambiarMensaje,
                label = { Text("Mensaje") },
                isError = estado.errorMensaje != null,
                supportingText = { estado.errorMensaje?.let { Text(it) } },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            estado.errorServidor?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
            estado.confirmacion?.let {
                Text(it, color = MaterialTheme.colorScheme.primary)
            }

            Button(
                onClick = viewModel::enviar,
                enabled = !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (estado.cargando) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Enviar")
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("O escríbenos directo:")

            // cada boton abre otra app con un Intent
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { abrir(context, Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$CORREO"))) }) {
                    Text("Correo")
                }
                OutlinedButton(onClick = { abrir(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:$TELEFONO"))) }) {
                    Text("Llamar")
                }
                OutlinedButton(onClick = { abrir(context, Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$WHATSAPP"))) }) {
                    Text("WhatsApp")
                }
            }
        }
    }
}

// abre el Intent y si no hay app que lo atienda avisa
private fun abrir(context: Context, intent: Intent) {
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "No hay una app para abrir esto", Toast.LENGTH_SHORT).show()
    }
}
