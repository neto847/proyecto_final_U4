package com.upchiapas.travelsnap.domain.usecase

import com.upchiapas.travelsnap.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(private val repo: AuthRepository) {
    suspend operator fun invoke(correo: String, password: String) = repo.login(correo, password)
}
