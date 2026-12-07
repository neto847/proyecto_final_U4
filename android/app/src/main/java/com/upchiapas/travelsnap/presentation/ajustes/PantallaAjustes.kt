package com.upchiapas.travelsnap.presentation.ajustes

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.travelsnap.domain.model.Rol
import com.upchiapas.travelsnap.presentation.perfil.PerfilViewModel
import com.upchiapas.travelsnap.ui.components.TravelSnapTextField
import com.upchiapas.travelsnap.ui.theme.TravelSnapBackground
import com.upchiapas.travelsnap.ui.theme.TravelSnapError
import com.upchiapas.travelsnap.ui.theme.TravelSnapPrimary
import com.upchiapas.travelsnap.ui.theme.TravelSnapText
import com.upchiapas.travelsnap.ui.theme.TravelSnapTextMuted

/**
 * Pantalla de Ajustes fiel a la Sección 4.1.9 del Reporte y bocetos de Figma:
 * Opciones: Comentarios, Acerca de, Cuenta, Valorar, Ayuda (-> Contáctame), Cerrar sesión y Eliminar cuenta.
 * Cerrar sesión y Eliminar cuenta piden diálogo de confirmación antes de ejecutarse.
 */
@Composable
fun PantallaAjustes(
    onVolver: () -> Unit,
    onIrAContacto: () -> Unit,
    onCuentaEliminada: () -> Unit,
    viewModel: PerfilViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var mostrarAcercaDe by remember { mutableStateOf(false) }
    var mostrarCuenta by remember { mutableStateOf(false) }
    var mostrarValorar by remember { mutableStateOf(false) }
    var confirmarCerrarSesion by remember { mutableStateOf(false) }
    var confirmarEliminarCuenta by remember { mutableStateOf(false) }
    var estrellasApp by remember { mutableIntStateOf(5) }
    var nombreEditable by remember { mutableStateOf("") }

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
                text = "Ajustes",
                style = MaterialTheme.typography.titleLarge,
                color = TravelSnapText
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FilaOpcionAjuste(texto = "Comentarios", onClick = onIrAContacto)
            FilaOpcionAjuste(texto = "Acerca de", onClick = { mostrarAcercaDe = true })
            FilaOpcionAjuste(
                texto = "Cuenta",
                onClick = {
                    nombreEditable = estado.nombre
                    mostrarCuenta = true
                }
            )
            FilaOpcionAjuste(texto = "Valorar", onClick = { mostrarValorar = true })
            FilaOpcionAjuste(texto = "Ayuda", onClick = onIrAContacto)

            Spacer(modifier = Modifier.height(8.dp))

            FilaOpcionAjuste(
                texto = "Cerrar sesión",
                onClick = { confirmarCerrarSesion = true },
                mostrarFlecha = false
            )
            FilaOpcionAjuste(
                texto = "Eliminar cuenta",
                colorTexto = TravelSnapError,
                onClick = { confirmarEliminarCuenta = true },
                mostrarFlecha = false
            )

            estado.error?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = it,
                    color = TravelSnapError,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }

    if (mostrarAcercaDe) {
        AlertDialog(
            onDismissRequest = { mostrarAcercaDe = false },
            containerColor = TravelSnapBackground,
            title = { Text("Acerca de TravelSnap") },
            text = {
                Text(
                    "TravelSnap v1.0\n\n" +
                        "Herramienta móvil de navegación turística para descubrir sitios de interés, " +
                        "orientarse con rutas y brújula, y conservar fotografías ligadas a cada lugar.\n\n" +
                        "Universidad Politécnica de Chiapas · Ingeniería en TI e Innovación Digital."
                )
            },
            confirmButton = {
                TextButton(onClick = { mostrarAcercaDe = false }) {
                    Text("Aceptar", color = TravelSnapPrimary)
                }
            }
        )
    }

    if (mostrarCuenta) {
        AlertDialog(
            onDismissRequest = { mostrarCuenta = false },
            containerColor = TravelSnapBackground,
            title = { Text("Mi cuenta") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Correo: ${estado.correo.ifBlank { "Sesión activa" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TravelSnapTextMuted
                    )
                    Text(
                        text = "Rol: ${if (estado.rol == Rol.GUIA) "Guía" else "Viajero"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TravelSnapPrimary
                    )
                    TravelSnapTextField(
                        value = nombreEditable,
                        onValueChange = { nombreEditable = it },
                        placeholder = "Nombre"
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.cambiarNombre(nombreEditable)
                        mostrarCuenta = false
                    },
                    enabled = nombreEditable.trim().length >= 2
                ) {
                    Text("Guardar", color = TravelSnapPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCuenta = false }) {
                    Text("Cerrar", color = TravelSnapTextMuted)
                }
            }
        )
    }

    if (mostrarValorar) {
        AlertDialog(
            onDismissRequest = { mostrarValorar = false },
            containerColor = TravelSnapBackground,
            title = { Text("Valorar TravelSnap") },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "¿Cómo ha sido tu experiencia descubriendo lugares con TravelSnap?",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (i in 1..5) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "$i estrellas",
                                tint = if (i <= estrellasApp) Color(0xFFFFB300) else Color(0xFFCFD8DC),
                                modifier = Modifier
                                    .size(32.dp)
                                    .clickable { estrellasApp = i }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarValorar = false
                        Toast.makeText(context, "¡Gracias por tu valoración de $estrellasApp estrellas!", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Enviar", color = TravelSnapPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarValorar = false }) {
                    Text("Cancelar", color = TravelSnapTextMuted)
                }
            }
        )
    }

    // Confirmación obligatoria para Cerrar sesión (Sección 4.1.9, pág. 19)
    if (confirmarCerrarSesion) {
        AlertDialog(
            onDismissRequest = { confirmarCerrarSesion = false },
            containerColor = TravelSnapBackground,
            title = { Text("Cerrar sesión") },
            text = { Text("¿Seguro que deseas cerrar tu sesión en este dispositivo?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmarCerrarSesion = false
                        viewModel.cerrarSesion()
                    }
                ) {
                    Text("Cerrar sesión", color = TravelSnapError)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarCerrarSesion = false }) {
                    Text("Cancelar", color = TravelSnapTextMuted)
                }
            }
        )
    }

    // Confirmación obligatoria para Eliminar cuenta (Sección 4.1.9 y HU-07)
    if (confirmarEliminarCuenta) {
        AlertDialog(
            onDismissRequest = { confirmarEliminarCuenta = false },
            containerColor = TravelSnapBackground,
            title = { Text("Eliminar cuenta") },
            text = {
                Text("Se eliminarán de forma permanente tu cuenta, tus fotografías publicadas y tus favoritos. Esta acción no se puede deshacer.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmarEliminarCuenta = false
                        viewModel.eliminarCuenta(onEliminada = onCuentaEliminada)
                    },
                    enabled = !estado.procesandoCuenta
                ) {
                    Text("Eliminar cuenta", color = TravelSnapError)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminarCuenta = false }) {
                    Text("Cancelar", color = TravelSnapTextMuted)
                }
            }
        )
    }
}

@Composable
private fun FilaOpcionAjuste(
    texto: String,
    onClick: () -> Unit,
    colorTexto: Color = TravelSnapText,
    mostrarFlecha: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyLarge,
            color = colorTexto
        )
        if (mostrarFlecha) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = TravelSnapTextMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
