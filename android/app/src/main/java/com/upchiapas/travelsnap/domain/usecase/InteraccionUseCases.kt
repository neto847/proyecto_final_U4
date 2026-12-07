package com.upchiapas.travelsnap.domain.usecase

import com.upchiapas.travelsnap.domain.repository.InteraccionRepository
import javax.inject.Inject

class ObtenerComentariosUseCase @Inject constructor(private val repo: InteraccionRepository) {
    suspend operator fun invoke(lugarId: Int) = repo.comentarios(lugarId)
}

class PublicarComentarioUseCase @Inject constructor(private val repo: InteraccionRepository) {
    suspend operator fun invoke(lugarId: Int, texto: String) = repo.comentar(lugarId, texto)
}

class ObtenerCalificacionUseCase @Inject constructor(private val repo: InteraccionRepository) {
    suspend operator fun invoke(lugarId: Int) = repo.calificacion(lugarId)
}

class CalificarLugarUseCase @Inject constructor(private val repo: InteraccionRepository) {
    suspend operator fun invoke(lugarId: Int, estrellas: Int) = repo.calificar(lugarId, estrellas)
}

class ObtenerFavoritosUseCase @Inject constructor(private val repo: InteraccionRepository) {
    suspend operator fun invoke() = repo.favoritos()
}

class ObtenerLugaresFavoritosUseCase @Inject constructor(private val repo: InteraccionRepository) {
    suspend operator fun invoke() = repo.lugaresFavoritos()
}

class CambiarFavoritoUseCase @Inject constructor(private val repo: InteraccionRepository) {
    suspend operator fun invoke(lugarId: Int, favorito: Boolean) = repo.cambiarFavorito(lugarId, favorito)
}

class ObtenerPromediosUseCase @Inject constructor(private val repo: InteraccionRepository) {
    suspend operator fun invoke() = repo.promedios()
}
