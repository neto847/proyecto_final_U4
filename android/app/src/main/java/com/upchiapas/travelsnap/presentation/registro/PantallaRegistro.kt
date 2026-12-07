package com.upchiapas.travelsnap.presentation.registro

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.travelsnap.domain.model.Rol
import com.upchiapas.travelsnap.ui.components.TravelSnapFormCard
import com.upchiapas.travelsnap.ui.components.TravelSnapPrimaryButton
import com.upchiapas.travelsnap.ui.components.TravelSnapTextField
import com.upchiapas.travelsnap.ui.theme.TravelSnapBackground
import com.upchiapas.travelsnap.ui.theme.TravelSnapError
import com.upchiapas.travelsnap.ui.theme.TravelSnapPrimary
import com.upchiapas.travelsnap.ui.theme.TravelSnapText
import com.upchiapas.travelsnap.ui.theme.TravelSnapTextMuted

@Composable
fun PantallaRegistro(
    onVolver: () -> Unit,
    viewModel: RegistroViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(estado.registrado) {
        if (estado.registrado) {
            Toast.makeText(context, "Cuenta creada, ya puedes iniciar sesión", Toast.LENGTH_LONG).show()
            onVolver()
        }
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
                    contentDescription = "Volver",
                    tint = TravelSnapText
                )
            }
            Text(
                text = "Iniciar sesión",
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
                    text = "Crear cuenta",
                    style = MaterialTheme.typography.titleLarge,
                    color = TravelSnapText,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                TravelSnapTextField(
                    value = estado.correo,
                    onValueChange = viewModel::cambiarCorreo,
                    placeholder = "Correo electrónico",
                    error = estado.errorCorreo,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                TravelSnapTextField(
                    value = estado.nombre,
                    onValueChange = viewModel::cambiarNombre,
                    placeholder = "Nombre",
                    error = estado.errorNombre
                )

                TravelSnapTextField(
                    value = estado.password,
                    onValueChange = viewModel::cambiarPassword,
                    placeholder = "Contraseña",
                    error = estado.errorPassword,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                // Selección de rol en una fila compacta centrada como en Figma
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { viewModel.cambiarRol(Rol.EXPLORADOR) }
                    ) {
                        RadioButton(
                            selected = estado.rol == Rol.EXPLORADOR,
                            onClick = { viewModel.cambiarRol(Rol.EXPLORADOR) },
                            colors = RadioButtonDefaults.colors(selectedColor = TravelSnapPrimary),
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Viajero",
                            style = MaterialTheme.typography.bodySmall,
                            color = TravelSnapText,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(18.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { viewModel.cambiarRol(Rol.GUIA) }
                    ) {
                        RadioButton(
                            selected = estado.rol == Rol.GUIA,
                            onClick = { viewModel.cambiarRol(Rol.GUIA) },
                            colors = RadioButtonDefaults.colors(selectedColor = TravelSnapPrimary),
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Guía",
                            style = MaterialTheme.typography.bodySmall,
                            color = TravelSnapText,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }

                estado.errorServidor?.let {
                    Text(
                        text = it,
                        color = TravelSnapError,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }

                TravelSnapPrimaryButton(
                    text = "Crear cuenta",
                    onClick = viewModel::registrarse,
                    enabled = !estado.cargando,
                    loading = estado.cargando
                )

                Text(
                    text = "Ya tengo una cuenta",
                    style = MaterialTheme.typography.labelSmall,
                    color = TravelSnapTextMuted,
                    modifier = Modifier
                        .clickable(onClick = onVolver)
                        .padding(top = 2.dp)
                )
            }
        }
    }
}
