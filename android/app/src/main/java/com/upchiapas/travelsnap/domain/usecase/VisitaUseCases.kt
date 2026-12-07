package com.upchiapas.travelsnap.domain.usecase

import com.upchiapas.travelsnap.domain.model.Coordenada
import com.upchiapas.travelsnap.domain.repository.UbicacionRepository
import com.upchiapas.travelsnap.domain.repository.VisitaRepository
import javax.inject.Inject

class HacerCheckinUseCase @Inject constructor(private val repo: VisitaRepository) {
    suspend operator fun invoke(lugarId: Int, ubicacion: Coordenada) =
        repo.hacerCheckin(lugarId, ubicacion.latitud, ubicacion.longitud)
}

class ObtenerMisFotosUseCase @Inject constructor(private val repo: VisitaRepository) {
    suspend operator fun invoke(lugarId: Int) = repo.misFotos(lugarId)
}

class ObtenerFotosLugarUseCase @Inject constructor(private val repo: VisitaRepository) {
    suspend operator fun invoke(lugarId: Int) = repo.fotosDelLugar(lugarId)
}

class ObtenerTodasMisFotosUseCase @Inject constructor(private val repo: VisitaRepository) {
    suspend operator fun invoke() = repo.todasMisFotos()
}

class SubirFotoUseCase @Inject constructor(private val repo: VisitaRepository) {
    suspend operator fun invoke(lugarId: Int, imagen: ByteArray, ubicacion: Coordenada?) =
        repo.subirFoto(lugarId, imagen, ubicacion?.latitud, ubicacion?.longitud)
}

class BorrarFotoUseCase @Inject constructor(private val repo: VisitaRepository) {
    suspend operator fun invoke(id: Int) = repo.borrarFoto(id)
}

class ObtenerImagenFotoUseCase @Inject constructor(private val repo: VisitaRepository) {
    suspend operator fun invoke(id: Int) = repo.imagenDeFoto(id)
}

class ObtenerUbicacionUseCase @Inject constructor(private val repo: UbicacionRepository) {
    suspend operator fun invoke() = repo.ubicacionActual()
}

class ObservarRumboUseCase @Inject constructor(private val repo: UbicacionRepository) {
    operator fun invoke() = repo.observarRumbo()
}

class CalcularDistanciaUseCase @Inject constructor(private val repo: UbicacionRepository) {
    operator fun invoke(origen: Coordenada, destino: Coordenada) = repo.distanciaMetros(origen, destino)
}

class CalcularRumboUseCase @Inject constructor(private val repo: UbicacionRepository) {
    operator fun invoke(origen: Coordenada, destino: Coordenada) = repo.rumboHacia(origen, destino)
}
