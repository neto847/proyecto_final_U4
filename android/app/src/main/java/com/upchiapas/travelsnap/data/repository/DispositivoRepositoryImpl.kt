package com.upchiapas.travelsnap.data.repository

import com.google.firebase.messaging.FirebaseMessaging
import com.upchiapas.travelsnap.data.remote.ApiService
import com.upchiapas.travelsnap.data.remote.dto.DispositivoRequestDto
import com.upchiapas.travelsnap.data.remote.llamarApi
import com.upchiapas.travelsnap.domain.repository.DispositivoRepository
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class DispositivoRepositoryImpl @Inject constructor(
    private val api: ApiService
) : DispositivoRepository {

    private suspend fun tokenDelTelefono(): String? = try {
        FirebaseMessaging.getInstance().token.await()
    } catch (_: Exception) {
        null
    }

    override suspend fun registrar() {
        val token = tokenDelTelefono() ?: return
        llamarApi { api.registrarDispositivo(DispositivoRequestDto(token)) }
    }

    override suspend fun quitar() {
        val token = tokenDelTelefono() ?: return
        llamarApi { api.quitarDispositivo(token) }
    }
}
