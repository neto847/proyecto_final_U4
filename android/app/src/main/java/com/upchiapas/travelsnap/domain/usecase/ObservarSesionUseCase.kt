package com.upchiapas.travelsnap.domain.usecase

import com.upchiapas.travelsnap.domain.model.Rol
import com.upchiapas.travelsnap.domain.repository.SesionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

// Devuelve el rol del usuario con sesion, o null si no hay sesion
class ObservarSesionUseCase @Inject constructor(private val sesion: SesionRepository) {
    operator fun invoke(): Flow<Rol?> =
        combine(sesion.token, sesion.rol) { token, rol -> if (token != null) rol else null }
}
