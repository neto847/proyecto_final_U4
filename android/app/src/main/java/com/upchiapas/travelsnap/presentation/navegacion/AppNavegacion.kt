package com.upchiapas.travelsnap.presentation.navegacion

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.upchiapas.travelsnap.domain.model.Rol
import com.upchiapas.travelsnap.presentation.guia.PantallaGuia
import com.upchiapas.travelsnap.presentation.inicio.InicioUiState
import com.upchiapas.travelsnap.presentation.inicio.InicioViewModel
import com.upchiapas.travelsnap.presentation.login.PantallaLogin
import com.upchiapas.travelsnap.presentation.viajero.PantallaViajero

object Rutas {
    const val LOGIN = "login"
    const val VIAJERO = "viajero"
    const val GUIA = "guia"
}

@Composable
fun AppNavegacion(viewModel: InicioViewModel = hiltViewModel()) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    // mientras se lee la sesion guardada mostramos un circulo
    if (estado is InicioUiState.Cargando) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // la pantalla inicial depende de si hay sesion y de que rol tiene
    val inicio = when (val e = estado) {
        is InicioUiState.ConSesion ->
            if (e.rol == Rol.GUIA) Rutas.GUIA else Rutas.VIAJERO
        else -> Rutas.LOGIN
    }

    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = inicio) {
        composable(Rutas.LOGIN) { PantallaLogin() }
        composable(Rutas.VIAJERO) { PantallaViajero() }
        composable(Rutas.GUIA) { PantallaGuia() }
    }
}
