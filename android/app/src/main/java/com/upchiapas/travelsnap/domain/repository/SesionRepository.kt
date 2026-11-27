package com.upchiapas.travelsnap.domain.repository

import com.upchiapas.travelsnap.domain.model.Rol
import kotlinx.coroutines.flow.Flow

// Guarda el token y el rol del usuario. La implementacion vive en data.
interface SesionRepository {
    val token: Flow<String?>
    val rol: Flow<Rol?>

    suspend fun guardar(token: String, rol: Rol)
    suspend fun limpiar()
}
