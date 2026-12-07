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
import com.upchiapas.travelsnap.presentation.ajustes.PantallaAjustes
import com.upchiapas.travelsnap.presentation.contacto.PantallaContacto
import com.upchiapas.travelsnap.presentation.detalle.PantallaDetalleLugar
import com.upchiapas.travelsnap.presentation.formulario.PantallaFormularioLugar
import com.upchiapas.travelsnap.presentation.inicio.InicioUiState
import com.upchiapas.travelsnap.presentation.inicio.InicioViewModel
import com.upchiapas.travelsnap.presentation.login.PantallaLogin
import com.upchiapas.travelsnap.presentation.lugares.PantallaListaLugares
import com.upchiapas.travelsnap.presentation.mislugares.PantallaMisLugares
import com.upchiapas.travelsnap.presentation.perfil.PantallaFavoritos
import com.upchiapas.travelsnap.presentation.perfil.PantallaPerfil
import com.upchiapas.travelsnap.presentation.perfil.PantallaPublicaciones
import com.upchiapas.travelsnap.presentation.permisos.PedirPermisoNotificaciones
import com.upchiapas.travelsnap.presentation.registro.PantallaRegistro
import com.upchiapas.travelsnap.presentation.visita.PantallaVisita

object Rutas {
    const val EXPLORAR = "explorar"
    const val PERFIL = "perfil"
    const val PUBLICACIONES = "publicaciones"
    const val FAVORITOS = "favoritos"
    const val AJUSTES = "ajustes"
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
    var tuvoSesion by remember { mutableStateOf(rolActual != null) }
    var lugarEnfocarEnMapa by remember { mutableStateOf<Int?>(null) }

    fun irALugarEnMapa(lugarId: Int) {
        lugarEnfocarEnMapa = lugarId
        navController.navigate(Rutas.EXPLORAR) {
            popUpTo(Rutas.EXPLORAR) { inclusive = false }
            launchSingleTop = true
        }
    }

    LaunchedEffect(estado) {
        val rutaActual = navController.currentDestination?.route
        if (estado is InicioUiState.ConSesion) {
            tuvoSesion = true
            // Al iniciar sesión regresamos directo al mapa principal
            if (rutaActual == Rutas.LOGIN || rutaActual == Rutas.REGISTRO) {
                navController.navigate(Rutas.EXPLORAR) {
                    popUpTo(0) { inclusive = true }
                }
            }
        } else if (tuvoSesion) {
            // Cerrar sesión, eliminar cuenta o token vencido (401): va a Login limpiando historial (HU-03 / HU-07)
            tuvoSesion = false
            navController.navigate(Rutas.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    // Al tocar una notificación push se centra y abre la ficha del lugar nuevo en el mapa
    LaunchedEffect(lugarDePush, estado) {
        if (lugarDePush != null) {
            irALugarEnMapa(lugarDePush)
            onPushAtendida()
        }
    }

    // Android 13+: pedir permiso de notificaciones cuando el usuario inicia sesión
    PedirPermisoNotificaciones(activo = rolActual != null)

    val argumentoId = listOf(navArgument("id") { type = NavType.IntType })

    // La aplicación abre directamente en el Mapa Principal (Sección 3.2 Arquitectura de la Información)
    NavHost(navController = navController, startDestination = Rutas.EXPLORAR) {
        composable(Rutas.EXPLORAR) {
            PantallaListaLugares(
                rol = rolActual,
                lugarInicialId = lugarEnfocarEnMapa,
                onLugarInicialAtendido = { lugarEnfocarEnMapa = null },
                onVisita = { id -> navController.navigate(Rutas.visita(id)) },
                onNuevoLugar = {
                    if (rolActual == Rol.GUIA) {
                        navController.navigate(Rutas.formulario(0))
                    } else {
                        navController.navigate(Rutas.LOGIN)
                    }
                },
                onEditarLugar = { id -> navController.navigate(Rutas.formulario(id)) },
                onIrAPerfil = {
                    if (rolActual != null) {
                        navController.navigate(Rutas.PERFIL)
                    } else {
                        navController.navigate(Rutas.LOGIN)
                    }
                },
                onIrALogin = { navController.navigate(Rutas.LOGIN) }
            )
        }

        composable(Rutas.PERFIL) {
            PantallaPerfil(
                rolSesion = rolActual,
                onVolver = { navController.popBackStack() },
                onIrAAjustes = { navController.navigate(Rutas.AJUSTES) },
                onIrAPublicaciones = { navController.navigate(Rutas.PUBLICACIONES) },
                onIrAFavoritos = { navController.navigate(Rutas.FAVORITOS) },
                onIrAMisLugares = { navController.navigate(Rutas.MIS_LUGARES) },
                onIrALugarEnMapa = ::irALugarEnMapa
            )
        }

        composable(Rutas.PUBLICACIONES) {
            PantallaPublicaciones(
                onVolver = { navController.popBackStack() },
                onIrALugarEnMapa = ::irALugarEnMapa
            )
        }

        composable(Rutas.FAVORITOS) {
            PantallaFavoritos(
                onVolver = { navController.popBackStack() },
                onIrALugarEnMapa = ::irALugarEnMapa
            )
        }

        composable(Rutas.AJUSTES) {
            PantallaAjustes(
                onVolver = { navController.popBackStack() },
                onIrAContacto = { navController.navigate(Rutas.CONTACTO) },
                onCuentaEliminada = {
                    tuvoSesion = false
                    navController.navigate(Rutas.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Rutas.MIS_LUGARES) {
            PantallaMisLugares(
                onVolver = { navController.popBackStack() },
                onNuevo = { navController.navigate(Rutas.formulario(0)) },
                onEditar = { id -> navController.navigate(Rutas.formulario(id)) },
                onIrALugarEnMapa = ::irALugarEnMapa
            )
        }

        composable(Rutas.LOGIN) {
            PantallaLogin(
                onInvitado = {
                    val volvio = navController.popBackStack(Rutas.EXPLORAR, inclusive = false)
                    if (!volvio) {
                        navController.navigate(Rutas.EXPLORAR) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                },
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
