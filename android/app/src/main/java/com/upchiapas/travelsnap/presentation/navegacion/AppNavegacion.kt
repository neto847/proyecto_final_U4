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
    const val EXPLORAR = "explorar"
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val CONTACTO = "contacto"
    const val DETALLE = "detalle/{id}"
    const val FORMULARIO = "formulario/{id}"

    fun detalle(id: Int) = "detalle/$id"
    fun formulario(id: Int) = "formulario/$id"
}

@Composable
fun AppNavegacion(viewModel: InicioViewModel = hiltViewModel()) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    if (estado is InicioUiState.Cargando) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val rolActual: Rol? = (estado as? InicioUiState.ConSesion)?.rol
    val navController = rememberNavController()

    // Si el usuario inicia sesion desde LOGIN o REGISTRO, regresa automatico al mapa
    LaunchedEffect(estado) {
        val rutaActual = navController.currentDestination?.route
        if (estado is InicioUiState.ConSesion &&
            (rutaActual == Rutas.LOGIN || rutaActual == Rutas.REGISTRO)
        ) {
            navController.navigate(Rutas.EXPLORAR) {
                popUpTo(Rutas.EXPLORAR) { inclusive = true }
            }
        }
    }

    val argumentoId = listOf(navArgument("id") { type = NavType.IntType })

    NavHost(navController = navController, startDestination = Rutas.EXPLORAR) {
        composable(Rutas.EXPLORAR) {
            PantallaListaLugares(
                rol = rolActual,
                onDetalle = { id -> navController.navigate(Rutas.detalle(id)) },
                onNuevo = {
                    if (rolActual != null) {
                        navController.navigate(Rutas.formulario(0))
                    } else {
                        navController.navigate(Rutas.LOGIN)
                    }
                },
                onIrALogin = { navController.navigate(Rutas.LOGIN) },
                onContacto = { navController.navigate(Rutas.CONTACTO) },
                onCerrarSesion = viewModel::cerrarSesion
            )
        }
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
        composable(Rutas.DETALLE, arguments = argumentoId) {
            PantallaDetalleLugar(
                rol = rolActual,
                onVolver = { navController.popBackStack() },
                onEditar = { id -> navController.navigate(Rutas.formulario(id)) },
                onIrALogin = { navController.navigate(Rutas.LOGIN) }
            )
        }
        composable(Rutas.FORMULARIO, arguments = argumentoId) {
            PantallaFormularioLugar(onVolver = { navController.popBackStack() })
        }
    }
}