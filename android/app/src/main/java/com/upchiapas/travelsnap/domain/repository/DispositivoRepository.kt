package com.upchiapas.travelsnap.domain.repository

interface DispositivoRepository {
    // registra el token de push de este telefono en el servidor
    suspend fun registrar()
    // lo quita (al cerrar sesion)
    suspend fun quitar()
}
