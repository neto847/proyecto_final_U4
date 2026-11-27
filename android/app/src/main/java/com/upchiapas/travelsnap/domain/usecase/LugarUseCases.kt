package com.upchiapas.travelsnap.domain.usecase

import com.upchiapas.travelsnap.domain.repository.LugarRepository
import com.upchiapas.travelsnap.domain.repository.SesionRepository
import javax.inject.Inject

class ObservarLugaresUseCase @Inject constructor(private val repo: LugarRepository) {
    operator fun invoke() = repo.observarLugares()
}

class ObservarLugarUseCase @Inject constructor(private val repo: LugarRepository) {
    operator fun invoke(id: Int) = repo.observarLugar(id)
}

class ActualizarLugaresUseCase @Inject constructor(private val repo: LugarRepository) {
    suspend operator fun invoke() = repo.actualizar()
}

class CrearLugarUseCase @Inject constructor(private val repo: LugarRepository) {
    suspend operator fun invoke(nombre: String, descripcion: String, latitud: Double, longitud: Double) =
        repo.crear(nombre, descripcion, latitud, longitud)
}

class EditarLugarUseCase @Inject constructor(private val repo: LugarRepository) {
    suspend operator fun invoke(id: Int, nombre: String, descripcion: String, latitud: Double, longitud: Double) =
        repo.editar(id, nombre, descripcion, latitud, longitud)
}

class EliminarLugarUseCase @Inject constructor(private val repo: LugarRepository) {
    suspend operator fun invoke(id: Int) = repo.eliminar(id)
}

// id del usuario con sesion, sirve para saber cuales lugares son suyos
class ObservarUsuarioIdUseCase @Inject constructor(private val sesion: SesionRepository) {
    operator fun invoke() = sesion.usuarioId
}
