package com.upchiapas.travelsnap.data.repository

import com.upchiapas.travelsnap.data.remote.ApiService
import com.upchiapas.travelsnap.data.remote.dto.CheckinRequestDto
import com.upchiapas.travelsnap.data.remote.dto.toDomain
import com.upchiapas.travelsnap.data.remote.llamarApi
import com.upchiapas.travelsnap.domain.model.Foto
import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.repository.VisitaRepository
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

class VisitaRepositoryImpl @Inject constructor(
    private val api: ApiService
) : VisitaRepository {

    override suspend fun hacerCheckin(lugarId: Int, latitud: Double, longitud: Double): Resultado<Int> {
        val r = llamarApi { api.checkin(lugarId, CheckinRequestDto(latitud, longitud)) }
        return when (r) {
            is Resultado.Exito -> Resultado.Exito(r.dato.distancia)
            is Resultado.Error -> r
        }
    }

    override suspend fun misFotos(lugarId: Int): Resultado<List<Foto>> {
        val r = llamarApi { api.fotos(lugarId) }
        return when (r) {
            is Resultado.Exito -> Resultado.Exito(r.dato.map { it.toDomain() })
            is Resultado.Error -> r
        }
    }

    override suspend fun fotosDelLugar(lugarId: Int): Resultado<List<Foto>> {
        val r = llamarApi { api.fotosDelLugar(lugarId) }
        return when (r) {
            is Resultado.Exito -> Resultado.Exito(r.dato.map { it.toDomain() })
            is Resultado.Error -> r
        }
    }

    override suspend fun todasMisFotos(): Resultado<List<Foto>> {
        val r = llamarApi { api.todasMisFotos() }
        return when (r) {
            is Resultado.Exito -> Resultado.Exito(r.dato.map { it.toDomain() })
            is Resultado.Error -> r
        }
    }

    override suspend fun subirFoto(
        lugarId: Int, imagen: ByteArray, latitud: Double?, longitud: Double?
    ): Resultado<Foto> {
        val parteFoto = MultipartBody.Part.createFormData(
            "foto", "foto.jpg", imagen.toRequestBody("image/jpeg".toMediaType())
        )
        val texto = "text/plain".toMediaType()
        val r = llamarApi {
            api.subirFoto(
                lugarId, parteFoto,
                latitud?.toString()?.toRequestBody(texto),
                longitud?.toString()?.toRequestBody(texto)
            )
        }
        return when (r) {
            is Resultado.Exito -> Resultado.Exito(r.dato.toDomain())
            is Resultado.Error -> r
        }
    }

    override suspend fun borrarFoto(id: Int): Resultado<Unit> = llamarApi { api.borrarFoto(id) }

    override suspend fun imagenDeFoto(id: Int): Resultado<ByteArray> {
        val r = llamarApi { api.imagenFoto(id).bytes() }
        return r
    }
}
