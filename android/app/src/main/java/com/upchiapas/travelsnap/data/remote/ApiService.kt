package com.upchiapas.travelsnap.data.remote

import com.upchiapas.travelsnap.data.remote.dto.ContactoRequestDto
import com.upchiapas.travelsnap.data.remote.dto.LoginRequestDto
import com.upchiapas.travelsnap.data.remote.dto.LoginResponseDto
import com.upchiapas.travelsnap.data.remote.dto.LugarDto
import com.upchiapas.travelsnap.data.remote.dto.LugarRequestDto
import com.upchiapas.travelsnap.data.remote.dto.MensajeDto
import com.upchiapas.travelsnap.data.remote.dto.RegistroRequestDto
import com.upchiapas.travelsnap.data.remote.dto.UsuarioDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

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

    @GET("places")
    suspend fun lugares(): List<LugarDto>

    @POST("places")
    suspend fun crearLugar(@Body datos: LugarRequestDto): LugarDto

    @PUT("places/{id}")
    suspend fun editarLugar(@Path("id") id: Int, @Body datos: LugarRequestDto): LugarDto

    @DELETE("places/{id}")
    suspend fun eliminarLugar(@Path("id") id: Int)
}
