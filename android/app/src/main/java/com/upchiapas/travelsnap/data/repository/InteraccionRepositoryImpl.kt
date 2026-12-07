package com.upchiapas.travelsnap.data.repository

import com.upchiapas.travelsnap.data.remote.ApiService
import com.upchiapas.travelsnap.data.remote.dto.CalificacionRequestDto
import com.upchiapas.travelsnap.data.remote.dto.ComentarioRequestDto
import com.upchiapas.travelsnap.data.remote.dto.toDomain
import com.upchiapas.travelsnap.data.remote.llamarApi
import com.upchiapas.travelsnap.domain.model.Comentario
import com.upchiapas.travelsnap.domain.model.Lugar
import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.model.ResumenCalificacion
import com.upchiapas.travelsnap.domain.repository.InteraccionRepository
import javax.inject.Inject

class InteraccionRepositoryImpl @Inject constructor(
    private val api: ApiService
) : InteraccionRepository {

    override suspend fun comentarios(lugarId: Int): Resultado<List<Comentario>> {
        val r = llamarApi { api.comentarios(lugarId) }
        return when (r) {
            is Resultado.Exito -> Resultado.Exito(r.dato.map { it.toDomain() })
            is Resultado.Error -> r
        }
    }

    override suspend fun comentar(lugarId: Int, texto: String): Resultado<Comentario> {
        val r = llamarApi { api.comentar(lugarId, ComentarioRequestDto(texto)) }
        return when (r) {
            is Resultado.Exito -> Resultado.Exito(r.dato.toDomain())
            is Resultado.Error -> r
        }
    }

    override suspend fun calificacion(lugarId: Int): Resultado<ResumenCalificacion> {
        val r = llamarApi { api.calificacion(lugarId) }
        return when (r) {
            is Resultado.Exito -> Resultado.Exito(r.dato.toDomain())
            is Resultado.Error -> r
        }
    }

    override suspend fun calificar(lugarId: Int, estrellas: Int): Resultado<ResumenCalificacion> {
        val r = llamarApi { api.calificar(lugarId, CalificacionRequestDto(estrellas)) }
        return when (r) {
            is Resultado.Exito -> Resultado.Exito(r.dato.toDomain())
            is Resultado.Error -> r
        }
    }

    override suspend fun promedios(): Resultado<Map<Int, Double>> {
        val r = llamarApi { api.promedios() }
        return when (r) {
            is Resultado.Exito -> Resultado.Exito(r.dato.associate { it.lugarId to it.promedio })
            is Resultado.Error -> r
        }
    }

    override suspend fun favoritos(): Resultado<Set<Int>> {
        val r = llamarApi { api.misFavoritos() }
        return when (r) {
            is Resultado.Exito -> Resultado.Exito(r.dato.map { it.id }.toSet())
            is Resultado.Error -> r
        }
    }

    override suspend fun lugaresFavoritos(): Resultado<List<Lugar>> {
        val r = llamarApi { api.misFavoritos() }
        return when (r) {
            is Resultado.Exito -> Resultado.Exito(r.dato.map { it.toDomain() })
            is Resultado.Error -> r
        }
    }

    override suspend fun cambiarFavorito(lugarId: Int, favorito: Boolean): Resultado<Unit> =
        llamarApi { if (favorito) api.marcarFavorito(lugarId) else api.quitarFavorito(lugarId) }
}
