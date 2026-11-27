package com.upchiapas.travelsnap.domain.usecase

import com.upchiapas.travelsnap.domain.model.Rol
import com.upchiapas.travelsnap.domain.repository.AuthRepository
import javax.inject.Inject

class RegistrarUseCase @Inject constructor(private val repo: AuthRepository) {
    suspend operator fun invoke(nombre: String, correo: String, password: String, rol: Rol) =
        repo.registrar(nombre, correo, password, rol)
}
