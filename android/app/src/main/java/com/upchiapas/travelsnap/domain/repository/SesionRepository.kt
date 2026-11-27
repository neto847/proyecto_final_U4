package com.upchiapas.travelsnap.domain.repository

import com.upchiapas.travelsnap.domain.model.Rol
import kotlinx.coroutines.flow.Flow

// Guarda el token, el rol y el id del usuario. La implementacion vive en data.
interface SesionRepository {
    val token: Flow<String?>
    val rol: Flow<Rol?>
    val usuarioId: Flow<Int?>

    suspend fun guardar(token: String, rol: Rol, usuarioId: Int)
    suspend fun limpiar()
}
