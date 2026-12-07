package com.upchiapas.travelsnap.domain.repository

import com.upchiapas.travelsnap.domain.model.Foto
import com.upchiapas.travelsnap.domain.model.Resultado

interface VisitaRepository {
    // devuelve la distancia en metros a la que se hizo el check-in
    suspend fun hacerCheckin(lugarId: Int, latitud: Double, longitud: Double): Resultado<Int>
    suspend fun misFotos(lugarId: Int): Resultado<List<Foto>>
    suspend fun fotosDelLugar(lugarId: Int): Resultado<List<Foto>> = Resultado.Exito(emptyList())
    suspend fun todasMisFotos(): Resultado<List<Foto>> = Resultado.Exito(emptyList())
    suspend fun subirFoto(lugarId: Int, imagen: ByteArray, latitud: Double?, longitud: Double?): Resultado<Foto>
    suspend fun borrarFoto(id: Int): Resultado<Unit>
    suspend fun imagenDeFoto(id: Int): Resultado<ByteArray>
}
