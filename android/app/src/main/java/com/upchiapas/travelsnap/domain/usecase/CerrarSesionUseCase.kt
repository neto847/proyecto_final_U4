package com.upchiapas.travelsnap.domain.usecase

import com.upchiapas.travelsnap.domain.repository.AuthRepository
import javax.inject.Inject

class CerrarSesionUseCase @Inject constructor(private val repo: AuthRepository) {
    suspend operator fun invoke() = repo.cerrarSesion()
}
