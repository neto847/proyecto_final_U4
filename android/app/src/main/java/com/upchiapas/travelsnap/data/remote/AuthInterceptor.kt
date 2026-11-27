package com.upchiapas.travelsnap.data.remote

import com.upchiapas.travelsnap.domain.repository.SesionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

// Agrega "Authorization: Bearer <token>" a cada peticion si hay sesion.
// Si la API responde 401 con un token enviado, la sesion venció: se borra
// y la app regresa sola al Login.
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

        val respuesta = chain.proceed(peticion)
        if (respuesta.code == 401 && token != null) {
            runBlocking { sesion.limpiar() }
        }
        return respuesta
    }
}
