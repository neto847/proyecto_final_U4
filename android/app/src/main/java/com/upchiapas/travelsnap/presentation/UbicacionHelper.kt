package com.upchiapas.travelsnap.presentation

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class UbicacionHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val clienteUbicacion = LocationServices.getFusedLocationProviderClient(context)

    fun tienePermiso(): Boolean {
        val fino = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val aprox = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fino || aprox
    }

    @SuppressLint("MissingPermission")
    suspend fun obtenerUbicacionActual(): Pair<Double, Double>? {
        if (!tienePermiso()) return null
        return try {
            val actual = suspendCancellableCoroutine<Location?> { cont ->
                clienteUbicacion.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnSuccessListener { cont.resume(it) }
                    .addOnFailureListener { cont.resume(null) }
            }
            if (actual != null) {
                Pair(actual.latitude, actual.longitude)
            } else {
                val ultima = suspendCancellableCoroutine<Location?> { cont ->
                    clienteUbicacion.lastLocation
                        .addOnSuccessListener { cont.resume(it) }
                        .addOnFailureListener { cont.resume(null) }
                }
                ultima?.let { Pair(it.latitude, it.longitude) }
            }
        } catch (_: SecurityException) {
            null
        }
    }

    fun calcularDistanciaMetros(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Float {
        val resultados = FloatArray(1)
        Location.distanceBetween(lat1, lon1, lat2, lon2, resultados)
        return resultados[0]
    }

    fun formatearDistancia(metros: Float): String {
        return if (metros < 1000f) {
            "${metros.toInt()} m"
        } else {
            String.format("%.1f km", metros / 1000f)
        }
    }
}