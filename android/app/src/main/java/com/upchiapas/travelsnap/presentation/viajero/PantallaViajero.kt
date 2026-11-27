package com.upchiapas.travelsnap.presentation.viajero

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Pantalla temporal del viajero, la lista de lugares se hace en la fase 5
@Composable
fun PantallaViajero(onContacto: () -> Unit, onCerrarSesion: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Inicio del viajero")
        OutlinedButton(onClick = onContacto) { Text("Contáctame") }
        Button(onClick = onCerrarSesion) { Text("Cerrar sesión") }
    }
}
