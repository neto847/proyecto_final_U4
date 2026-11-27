package com.upchiapas.travelsnap.data.repository

import com.upchiapas.travelsnap.data.remote.ApiService
import com.upchiapas.travelsnap.data.remote.dto.ContactoRequestDto
import com.upchiapas.travelsnap.data.remote.llamarApi
import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.repository.ContactoRepository
import javax.inject.Inject

class ContactoRepositoryImpl @Inject constructor(
    private val api: ApiService
) : ContactoRepository {

    override suspend fun enviar(nombre: String, correo: String, mensaje: String): Resultado<String> {
        val r = llamarApi { api.contacto(ContactoRequestDto(nombre, correo, mensaje)) }
        return when (r) {
            is Resultado.Exito -> Resultado.Exito(r.dato.mensaje)
            is Resultado.Error -> r
        }
    }
}
