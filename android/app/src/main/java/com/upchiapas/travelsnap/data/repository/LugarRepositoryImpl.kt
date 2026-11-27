package com.upchiapas.travelsnap.data.repository

import com.upchiapas.travelsnap.data.local.LugarDao
import com.upchiapas.travelsnap.data.remote.ApiService
import com.upchiapas.travelsnap.data.remote.dto.LugarRequestDto
import com.upchiapas.travelsnap.data.remote.dto.toDomain
import com.upchiapas.travelsnap.data.remote.dto.toEntity
import com.upchiapas.travelsnap.data.remote.llamarApi
import com.upchiapas.travelsnap.domain.model.Lugar
import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.repository.LugarRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

// La pantalla siempre lee de Room. La API solo sirve para actualizar lo guardado.
class LugarRepositoryImpl @Inject constructor(
    private val api: ApiService,
    private val dao: LugarDao
) : LugarRepository {

    override fun observarLugares(): Flow<List<Lugar>> =
        dao.observarTodos().map { lista -> lista.map { it.toDomain() } }

    override fun observarLugar(id: Int): Flow<Lugar?> =
        dao.observarUno(id).map { it?.toDomain() }

    override suspend fun actualizar(): Resultado<Unit> {
        val r = llamarApi { api.lugares() }
        return when (r) {
            is Resultado.Exito -> {
                dao.reemplazar(r.dato.map { it.toEntity() })
                Resultado.Exito(Unit)
            }
            is Resultado.Error -> r
        }
    }

    override suspend fun crear(
        nombre: String, descripcion: String, latitud: Double, longitud: Double
    ): Resultado<Lugar> {
        val r = llamarApi { api.crearLugar(LugarRequestDto(nombre, descripcion, latitud, longitud)) }
        return when (r) {
            is Resultado.Exito -> {
                dao.insertar(r.dato.toEntity())
                Resultado.Exito(r.dato.toDomain())
            }
            is Resultado.Error -> r
        }
    }

    override suspend fun editar(
        id: Int, nombre: String, descripcion: String, latitud: Double, longitud: Double
    ): Resultado<Lugar> {
        val r = llamarApi { api.editarLugar(id, LugarRequestDto(nombre, descripcion, latitud, longitud)) }
        return when (r) {
            is Resultado.Exito -> {
                dao.insertar(r.dato.toEntity())
                Resultado.Exito(r.dato.toDomain())
            }
            is Resultado.Error -> r
        }
    }

    override suspend fun eliminar(id: Int): Resultado<Unit> {
        val r = llamarApi { api.eliminarLugar(id) }
        return when (r) {
            is Resultado.Exito -> {
                dao.borrar(id)
                Resultado.Exito(Unit)
            }
            is Resultado.Error -> r
        }
    }
}
