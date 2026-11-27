package com.upchiapas.travelsnap.data.remote

import com.upchiapas.travelsnap.domain.repository.SesionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

// Agrega "Authorization: Bearer <token>" a cada peticion si hay sesion
class AuthInterceptor @Inject constructor(
    private val sesion: SesionRepository
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        // el interceptor no es suspend, por eso se usa runBlocking
        val token = runBlocking { sesion.token.first() }

        val peticion = if (token != null) {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }
        return chain.proceed(peticion)
    }
}
