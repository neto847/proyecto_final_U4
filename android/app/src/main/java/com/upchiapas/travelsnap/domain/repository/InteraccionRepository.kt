package com.upchiapas.travelsnap.domain.repository

import com.upchiapas.travelsnap.domain.model.Comentario
import com.upchiapas.travelsnap.domain.model.Lugar
import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.model.ResumenCalificacion

// Comentarios, calificaciones y favoritos de los lugares (viven en la API)
interface InteraccionRepository {
    suspend fun comentarios(lugarId: Int): Resultado<List<Comentario>>
    suspend fun comentar(lugarId: Int, texto: String): Resultado<Comentario>
    suspend fun calificacion(lugarId: Int): Resultado<ResumenCalificacion>
    suspend fun calificar(lugarId: Int, estrellas: Int): Resultado<ResumenCalificacion>
    // promedio de estrellas de cada lugar (id del lugar -> promedio)
    suspend fun promedios(): Resultado<Map<Int, Double>>
    suspend fun favoritos(): Resultado<Set<Int>>
    suspend fun lugaresFavoritos(): Resultado<List<Lugar>> = Resultado.Exito(emptyList())
    suspend fun cambiarFavorito(lugarId: Int, favorito: Boolean): Resultado<Unit>
}
