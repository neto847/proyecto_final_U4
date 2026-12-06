package com.upchiapas.travelsnap.presentation.navegacion

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.upchiapas.travelsnap.presentation.mislugares.PantallaMisLugares
import com.upchiapas.travelsnap.presentation.permisos.PedirPermisoNotificaciones
import com.upchiapas.travelsnap.presentation.registro.PantallaRegistro
import com.upchiapas.travelsnap.presentation.visita.PantallaVisita

object Rutas {
    const val EXPLORAR = "explorar"
    const val MIS_LUGARES = "mis_lugares"
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val CONTACTO = "contacto"
    const val DETALLE = "detalle/{id}"
    const val FORMULARIO = "formulario/{id}"
    const val VISITA = "visita/{id}"

    fun detalle(id: Int) = "detalle/$id"
    fun formulario(id: Int) = "formulario/$id"
    fun visita(id: Int) = "visita/$id"
}

@Composable
fun AppNavegacion(
    lugarDePush: Int? = null,
    onPushAtendida: () -> Unit = {},
    viewModel: InicioViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    if (estado is InicioUiState.Cargando) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val rolActual: Rol? = (estado as? InicioUiState.ConSesion)?.rol
    val navController = rememberNavController()

    // pantalla principal segun el rol: el guia ve sus lugares, el explorador el mapa
    fun inicioDe(rol: Rol?) = when (rol) {
        Rol.GUIA -> Rutas.MIS_LUGARES
        Rol.EXPLORADOR -> Rutas.EXPLORAR
        null -> Rutas.LOGIN
    }
    val destinoInicial = remember { inicioDe(rolActual) }
    var tuvoSesion by remember { mutableStateOf(rolActual != null) }

    LaunchedEffect(estado) {
        val rutaActual = navController.currentDestination?.route
        if (estado is InicioUiState.ConSesion) {
            tuvoSesion = true
            // inicio de sesion: se va a la pantalla de su rol
            if (rutaActual == Rutas.LOGIN || rutaActual == Rutas.REGISTRO) {
                navController.navigate(inicioDe(rolActual)) {
                    popUpTo(0) { inclusive = true }
                }
            }
        } else if (tuvoSesion) {
            // cerrar sesion o token vencido (401): de regreso al login sin poder volver
            tuvoSesion = false
            navController.navigate(Rutas.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    // el usuario toco una notificacion: abre el lugar (si tiene sesion)
    LaunchedEffect(lugarDePush, estado) {
        if (lugarDePush != null && estado is InicioUiState.ConSesion) {
            navController.navigate(Rutas.detalle(lugarDePush))
            onPushAtendida()
        }
    }

    // Android 13+: pedir permiso para mostrar notificaciones al tener sesion
    PedirPermisoNotificaciones(activo = rolActual != null)

    val argumentoId = listOf(navArgument("id") { type = NavType.IntType })

    NavHost(navController = navController, startDestination = destinoInicial) {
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
        composable(Rutas.MIS_LUGARES) {
            PantallaMisLugares(
                onNuevo = { navController.navigate(Rutas.formulario(0)) },
                onEditar = { id -> navController.navigate(Rutas.formulario(id)) },
                onDetalle = { id -> navController.navigate(Rutas.detalle(id)) },
                onVerMapa = { navController.navigate(Rutas.EXPLORAR) },
                onContacto = { navController.navigate(Rutas.CONTACTO) },
                onCerrarSesion = viewModel::cerrarSesion
            )
        }
        composable(Rutas.LOGIN) {
            PantallaLogin(
                onInvitado = { navController.navigate(Rutas.EXPLORAR) },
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
                onIrALogin = { navController.navigate(Rutas.LOGIN) },
                onVisita = { id -> navController.navigate(Rutas.visita(id)) }
            )
        }
        composable(Rutas.VISITA, arguments = argumentoId) {
            PantallaVisita(onVolver = { navController.popBackStack() })
        }
        composable(Rutas.FORMULARIO, arguments = argumentoId) {
            PantallaFormularioLugar(onVolver = { navController.popBackStack() })
        }
    }
}