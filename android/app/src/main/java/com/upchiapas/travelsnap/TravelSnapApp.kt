package com.upchiapas.travelsnap

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import dagger.hilt.android.HiltAndroidApp

// Clase de la app, Hilt la necesita para crear las dependencias
@HiltAndroidApp
class TravelSnapApp : Application() {

    companion object {
        // mismo id que manda el servidor en la push
        const val CANAL_LUGARES = "lugares_nuevos"
    }

    override fun onCreate() {
        super.onCreate()
        crearCanalDeNotificaciones()
    }

    private fun crearCanalDeNotificaciones() {
        val canal = NotificationChannel(
            CANAL_LUGARES, "Lugares nuevos", NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Avisos cuando un guía publica un lugar nuevo"
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }
}
