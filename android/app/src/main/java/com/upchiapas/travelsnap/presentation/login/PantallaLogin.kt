package com.upchiapas.travelsnap.presentation.login

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.travelsnap.ui.components.TravelSnapFormCard
import com.upchiapas.travelsnap.ui.components.TravelSnapPrimaryButton
import com.upchiapas.travelsnap.ui.components.TravelSnapTextField
import com.upchiapas.travelsnap.ui.theme.TravelSnapBackground
import com.upchiapas.travelsnap.ui.theme.TravelSnapError
import com.upchiapas.travelsnap.ui.theme.TravelSnapPrimary
import com.upchiapas.travelsnap.ui.theme.TravelSnapText
import com.upchiapas.travelsnap.ui.theme.TravelSnapTextMuted

@Composable
fun PantallaLogin(
    onRegistro: () -> Unit,
    onContacto: () -> Unit,
    onInvitado: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var recordarSesion by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TravelSnapBackground)
            .statusBarsPadding()
    ) {
        // Volver al mapa como invitado
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            IconButton(onClick = onInvitado) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Volver al mapa",
                    tint = TravelSnapText
                )
            }
            Text(
                text = "Mapa",
                style = MaterialTheme.typography.bodyMedium,
                color = TravelSnapText,
                modifier = Modifier.clickable(onClick = onInvitado)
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
                    text = "Iniciar sesión",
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
                    value = estado.password,
                    onValueChange = viewModel::cambiarPassword,
                    placeholder = "Contraseña",
                    error = estado.errorPassword,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { recordarSesion = !recordarSesion }
                ) {
                    Checkbox(
                        checked = recordarSesion,
                        onCheckedChange = { recordarSesion = it },
                        colors = CheckboxDefaults.colors(checkedColor = TravelSnapPrimary),
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Recordarme",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = TravelSnapText,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }

                estado.errorServidor?.let {
                    Text(
                        text = it,
                        color = TravelSnapError,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                TravelSnapPrimaryButton(
                    text = "Entrar",
                    onClick = viewModel::entrar,
                    enabled = !estado.cargando,
                    loading = estado.cargando
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Crear cuenta",
                        style = MaterialTheme.typography.labelSmall,
                        color = TravelSnapTextMuted,
                        modifier = Modifier
                            .clickable(onClick = onRegistro)
                            .padding(vertical = 4.dp)
                    )
                    Text(
                        text = "Contáctame",
                        style = MaterialTheme.typography.labelSmall,
                        color = TravelSnapTextMuted,
                        modifier = Modifier
                            .clickable(onClick = onContacto)
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}
