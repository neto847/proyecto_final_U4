package com.upchiapas.travelsnap.domain.model

// Resultado de una operacion: salio bien o salio mal con un mensaje para mostrar
sealed interface Resultado<out T> {
    data class Exito<T>(val dato: T) : Resultado<T>
    data class Error(val mensaje: String) : Resultado<Nothing>
}
