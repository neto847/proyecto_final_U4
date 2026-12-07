package com.upchiapas.travelsnap.data.remote

import com.upchiapas.travelsnap.data.remote.dto.ActualizarPerfilRequestDto
import com.upchiapas.travelsnap.data.remote.dto.ContactoRequestDto
import com.upchiapas.travelsnap.data.remote.dto.LoginRequestDto
import com.upchiapas.travelsnap.data.remote.dto.LoginResponseDto
import com.upchiapas.travelsnap.data.remote.dto.LugarDto
import com.upchiapas.travelsnap.data.remote.dto.LugarRequestDto
import com.upchiapas.travelsnap.data.remote.dto.MensajeDto
import com.upchiapas.travelsnap.data.remote.dto.RegistroRequestDto
import com.upchiapas.travelsnap.data.remote.dto.UsuarioDto
import com.upchiapas.travelsnap.data.remote.dto.CheckinRequestDto
import com.upchiapas.travelsnap.data.remote.dto.CheckinResponseDto
import com.upchiapas.travelsnap.data.remote.dto.DispositivoRequestDto
import com.upchiapas.travelsnap.data.remote.dto.FotoDto
import com.upchiapas.travelsnap.data.remote.dto.CalificacionDto
import com.upchiapas.travelsnap.data.remote.dto.CalificacionRequestDto
import com.upchiapas.travelsnap.data.remote.dto.ComentarioDto
import com.upchiapas.travelsnap.data.remote.dto.ComentarioRequestDto
import com.upchiapas.travelsnap.data.remote.dto.PromedioLugarDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.Part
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

    @PUT("users/me")
    suspend fun actualizarPerfil(@Body datos: ActualizarPerfilRequestDto): UsuarioDto

    @DELETE("users/me")
    suspend fun eliminarCuenta()

    @GET("users/me/photos")
    suspend fun todasMisFotos(): List<FotoDto>

    @GET("places")
    suspend fun lugares(): List<LugarDto>

    @POST("places")
    suspend fun crearLugar(@Body datos: LugarRequestDto): LugarDto

    @PUT("places/{id}")
    suspend fun editarLugar(@Path("id") id: Int, @Body datos: LugarRequestDto): LugarDto

    @DELETE("places/{id}")
    suspend fun eliminarLugar(@Path("id") id: Int)

    @POST("places/{id}/checkin")
    suspend fun checkin(@Path("id") id: Int, @Body datos: CheckinRequestDto): CheckinResponseDto

    @GET("places/{id}/photos")
    suspend fun fotosDelLugar(@Path("id") id: Int): List<FotoDto>

    @GET("places/{id}/photos?mias=1")
    suspend fun fotos(@Path("id") id: Int): List<FotoDto>

    @Multipart
    @POST("places/{id}/photos")
    suspend fun subirFoto(
        @Path("id") id: Int,
        @Part foto: MultipartBody.Part,
        @Part("latitud") latitud: RequestBody?,
        @Part("longitud") longitud: RequestBody?
    ): FotoDto

    @DELETE("photos/{id}")
    suspend fun borrarFoto(@Path("id") id: Int)

    @GET("photos/{id}/image")
    suspend fun imagenFoto(@Path("id") id: Int): ResponseBody

    @POST("devices")
    suspend fun registrarDispositivo(@Body datos: DispositivoRequestDto): MensajeDto

    @DELETE("devices/{token}")
    suspend fun quitarDispositivo(@Path("token") token: String)

    @GET("places/{id}/comments")
    suspend fun comentarios(@Path("id") id: Int): List<ComentarioDto>

    @POST("places/{id}/comments")
    suspend fun comentar(@Path("id") id: Int, @Body datos: ComentarioRequestDto): ComentarioDto

    @GET("places/{id}/rating")
    suspend fun calificacion(@Path("id") id: Int): CalificacionDto

    @PUT("places/{id}/rating")
    suspend fun calificar(@Path("id") id: Int, @Body datos: CalificacionRequestDto): CalificacionDto

    @GET("users/me/favorites")
    suspend fun misFavoritos(): List<LugarDto>

    @PUT("places/{id}/favorite")
    suspend fun marcarFavorito(@Path("id") id: Int)

    @DELETE("places/{id}/favorite")
    suspend fun quitarFavorito(@Path("id") id: Int)

    @GET("places/ratings")
    suspend fun promedios(): List<PromedioLugarDto>
}
