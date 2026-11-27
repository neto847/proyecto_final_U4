package com.upchiapas.travelsnap.domain.repository

import com.upchiapas.travelsnap.domain.model.Lugar
import com.upchiapas.travelsnap.domain.model.Resultado
import kotlinx.coroutines.flow.Flow

interface LugarRepository {
    // lo que hay guardado en el telefono (funciona sin internet)
    fun observarLugares(): Flow<List<Lugar>>
    fun observarLugar(id: Int): Flow<Lugar?>

    // pide los lugares a la API y actualiza lo guardado
    suspend fun actualizar(): Resultado<Unit>

    suspend fun crear(nombre: String, descripcion: String, latitud: Double, longitud: Double): Resultado<Lugar>
    suspend fun editar(id: Int, nombre: String, descripcion: String, latitud: Double, longitud: Double): Resultado<Lugar>
    suspend fun eliminar(id: Int): Resultado<Unit>
}
