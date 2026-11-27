package com.upchiapas.travelsnap.domain.usecase

import com.upchiapas.travelsnap.domain.repository.ContactoRepository
import javax.inject.Inject

class EnviarContactoUseCase @Inject constructor(private val repo: ContactoRepository) {
    suspend operator fun invoke(nombre: String, correo: String, mensaje: String) =
        repo.enviar(nombre, correo, mensaje)
}
