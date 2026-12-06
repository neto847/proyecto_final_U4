package com.upchiapas.travelsnap.presentation.permisos

import android.Manifest
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

// Pide el permiso de notificaciones (solo existe desde Android 13) cuando hay sesion
@Composable
fun PedirPermisoNotificaciones(activo: Boolean) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    val pedir = rememberPedirPermiso(
        permiso = Manifest.permission.POST_NOTIFICATIONS,
        motivo = "Te avisamos cuando un guía publica un lugar nuevo."
    ) { /* si no lo da, la app sigue igual, solo no llegan avisos */ }

    LaunchedEffect(activo) {
        if (activo) pedir()
    }
}
