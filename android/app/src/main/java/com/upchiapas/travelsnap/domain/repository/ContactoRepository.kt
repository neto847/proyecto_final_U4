package com.upchiapas.travelsnap.domain.repository

import com.upchiapas.travelsnap.domain.model.Resultado

interface ContactoRepository {
    suspend fun enviar(nombre: String, correo: String, mensaje: String): Resultado<String>
}
