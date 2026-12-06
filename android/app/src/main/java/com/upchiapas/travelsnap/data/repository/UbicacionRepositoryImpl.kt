package com.upchiapas.travelsnap.data.repository

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import com.upchiapas.travelsnap.domain.model.Coordenada
import com.upchiapas.travelsnap.domain.repository.UbicacionRepository
import com.upchiapas.travelsnap.presentation.UbicacionHelper
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class UbicacionRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val helper: UbicacionHelper
) : UbicacionRepository {

    override suspend fun ubicacionActual(): Coordenada? =
        helper.obtenerUbicacionActual()?.let { Coordenada(it.first, it.second) }

    // Sensor de rotacion: manda datos todo el tiempo mientras alguien los observe
    override fun observarRumbo(): Flow<Float> = callbackFlow {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        if (sensor == null) {
            close()
            return@callbackFlow
        }

        val matriz = FloatArray(9)
        val orientacion = FloatArray(3)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(evento: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(matriz, evento.values)
                SensorManager.getOrientation(matriz, orientacion)
                val grados = Math.toDegrees(orientacion[0].toDouble()).toFloat()
                trySend((grados + 360f) % 360f)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        // al dejar de observar se apaga el sensor
        awaitClose { manager.unregisterListener(listener) }
    }

    override fun distanciaMetros(origen: Coordenada, destino: Coordenada): Float =
        helper.calcularDistanciaMetros(
            origen.latitud, origen.longitud, destino.latitud, destino.longitud
        )

    override fun rumboHacia(origen: Coordenada, destino: Coordenada): Float {
        val a = Location("origen").apply { latitude = origen.latitud; longitude = origen.longitud }
        val b = Location("destino").apply { latitude = destino.latitud; longitude = destino.longitud }
        return (a.bearingTo(b) + 360f) % 360f
    }
}
