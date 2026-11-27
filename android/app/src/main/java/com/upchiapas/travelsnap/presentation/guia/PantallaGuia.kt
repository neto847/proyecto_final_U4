package com.upchiapas.travelsnap.presentation.guia

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

// Pantalla temporal del guia
@Composable
fun PantallaGuia() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Inicio del guia")
    }
}
