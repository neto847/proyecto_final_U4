package com.upchiapas.travelsnap.presentation.navegacion

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.upchiapas.travelsnap.domain.model.Rol
import com.upchiapas.travelsnap.presentation.contacto.PantallaContacto
import com.upchiapas.travelsnap.presentation.detalle.PantallaDetalleLugar
import com.upchiapas.travelsnap.presentation.formulario.PantallaFormularioLugar
import com.upchiapas.travelsnap.presentation.inicio.InicioUiState
import com.upchiapas.travelsnap.presentation.inicio.InicioViewModel
import com.upchiapas.travelsnap.presentation.login.PantallaLogin
import com.upchiapas.travelsnap.presentation.lugares.PantallaListaLugares
import com.upchiapas.travelsnap.presentation.registro.PantallaRegistro

object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val CONTACTO = "contacto"
    const val VIAJERO = "viajero"
    const val GUIA = "guia"
    const val DETALLE = "detalle/{id}"
    const val FORMULARIO = "formulario/{id}"

    fun detalle(id: Int) = "detalle/$id"
    fun formulario(id: Int) = "formulario/$id"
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

    // a donde debe estar el usuario segun su sesion
    val destino = when (val e = estado) {
        is InicioUiState.ConSesion -> if (e.rol == Rol.GUIA) Rutas.GUIA else Rutas.VIAJERO
        else -> Rutas.LOGIN
    }

    val navController = rememberNavController()

    // Si la sesion cambia (login, cerrar sesion o un 401) se navega solo.
    // popUpTo limpia el historial, asi con Atras no se puede regresar.
    LaunchedEffect(destino) {
        if (navController.currentDestination?.route != destino) {
            navController.navigate(destino) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    val argumentoId = listOf(navArgument("id") { type = NavType.IntType })

    NavHost(navController = navController, startDestination = destino) {
        composable(Rutas.LOGIN) {
            PantallaLogin(
                onRegistro = { navController.navigate(Rutas.REGISTRO) },
                onContacto = { navController.navigate(Rutas.CONTACTO) }
            )
        }
        composable(Rutas.REGISTRO) {
            PantallaRegistro(onVolver = { navController.popBackStack() })
        }
        composable(Rutas.CONTACTO) {
            PantallaContacto(onVolver = { navController.popBackStack() })
        }

        // Cada rol tiene su propio destino. Las dos usan la lista de lugares,
        // pero el guia ve solo los suyos y puede crear nuevos.
        composable(Rutas.VIAJERO) { PantallaPrincipal(navController, viewModel) }
        composable(Rutas.GUIA) { PantallaPrincipal(navController, viewModel) }

        composable(Rutas.DETALLE, arguments = argumentoId) {
            PantallaDetalleLugar(
                onVolver = { navController.popBackStack() },
                onEditar = { id -> navController.navigate(Rutas.formulario(id)) }
            )
        }
        // id = 0 significa lugar nuevo
        composable(Rutas.FORMULARIO, arguments = argumentoId) {
            PantallaFormularioLugar(onVolver = { navController.popBackStack() })
        }
    }
}

@Composable
private fun PantallaPrincipal(
    navController: androidx.navigation.NavController,
    viewModel: InicioViewModel
) {
    PantallaListaLugares(
        onDetalle = { id -> navController.navigate(Rutas.detalle(id)) },
        onNuevo = { navController.navigate(Rutas.formulario(0)) },
        onContacto = { navController.navigate(Rutas.CONTACTO) },
        onCerrarSesion = viewModel::cerrarSesion
    )
}
