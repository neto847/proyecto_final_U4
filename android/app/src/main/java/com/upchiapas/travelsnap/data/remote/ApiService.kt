package com.upchiapas.travelsnap.data.remote

import com.upchiapas.travelsnap.data.remote.dto.ContactoRequestDto
import com.upchiapas.travelsnap.data.remote.dto.LoginRequestDto
import com.upchiapas.travelsnap.data.remote.dto.MensajeDto
import com.upchiapas.travelsnap.data.remote.dto.LoginResponseDto
import com.upchiapas.travelsnap.data.remote.dto.RegistroRequestDto
import com.upchiapas.travelsnap.data.remote.dto.UsuarioDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

// Endpoints de la API. Se van agregando conforme se necesitan.
interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body datos: LoginRequestDto): LoginResponseDto

    @POST("auth/register")
    suspend fun registrar(@Body datos: RegistroRequestDto): UsuarioDto

    @POST("contact")
    suspend fun contacto(@Body datos: ContactoRequestDto): MensajeDto

    @GET("users/me")
    suspend fun miPerfil(): UsuarioDto
}
