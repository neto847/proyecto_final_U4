package com.upchiapas.travelsnap.domain.repository

import com.upchiapas.travelsnap.domain.model.Coordenada
import kotlinx.coroutines.flow.Flow

interface UbicacionRepository {
    // GPS: una sola lectura (respuesta unica). Null si no hay permiso o no se pudo
    suspend fun ubicacionActual(): Coordenada?

    // Brujula: flujo continuo con el rumbo del telefono en grados (0 = norte)
    fun observarRumbo(): Flow<Float>

    fun distanciaMetros(origen: Coordenada, destino: Coordenada): Float

    // rumbo en grados desde el origen hacia el destino
    fun rumboHacia(origen: Coordenada, destino: Coordenada): Float
}
