package com.upchiapas.travelsnap.data.remote

import com.upchiapas.travelsnap.data.remote.dto.ErrorDto
import com.upchiapas.travelsnap.domain.model.Resultado
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

private val json = Json { ignoreUnknownKeys = true }

// Hace una llamada a la API y convierte los errores en un Resultado.Error con mensaje
suspend fun <T> llamarApi(llamada: suspend () -> T): Resultado<T> {
    return try {
        Resultado.Exito(llamada())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        Resultado.Error(mensajeDelServidor(e))
    } catch (e: IOException) {
        Resultado.Error("No hay conexión con el servidor")
    } catch (e: Exception) {
        Resultado.Error("Ocurrió un error inesperado")
    }
}

// la API manda un JSON con el campo "error"
private fun mensajeDelServidor(e: HttpException): String {
    return try {
        val cuerpo = e.response()?.errorBody()?.string().orEmpty()
        json.decodeFromString<ErrorDto>(cuerpo).error
    } catch (ex: Exception) {
        "Error del servidor (${e.code()})"
    }
}
