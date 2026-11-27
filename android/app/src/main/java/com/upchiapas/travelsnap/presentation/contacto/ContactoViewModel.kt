package com.upchiapas.travelsnap.presentation.contacto

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.usecase.EnviarContactoUseCase
import com.upchiapas.travelsnap.presentation.validarCorreo
import com.upchiapas.travelsnap.presentation.validarNoVacio
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ContactoUiState(
    val nombre: String = "",
    val correo: String = "",
    val mensaje: String = "",
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorMensaje: String? = null,
    val errorServidor: String? = null,
    val confirmacion: String? = null,
    val cargando: Boolean = false
)

@HiltViewModel
class ContactoViewModel @Inject constructor(
    private val enviarContacto: EnviarContactoUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactoUiState())
    val uiState: StateFlow<ContactoUiState> = _uiState.asStateFlow()

    fun cambiarNombre(valor: String) {
        _uiState.update { it.copy(nombre = valor, errorNombre = null, confirmacion = null) }
    }

    fun cambiarCorreo(valor: String) {
        _uiState.update { it.copy(correo = valor, errorCorreo = null, confirmacion = null) }
    }

    fun cambiarMensaje(valor: String) {
        _uiState.update { it.copy(mensaje = valor, errorMensaje = null, confirmacion = null) }
    }

    fun enviar() {
        val estado = _uiState.value
        val errorNombre = validarNoVacio(estado.nombre, "tu nombre")
        val errorCorreo = validarCorreo(estado.correo)
        val errorMensaje = validarNoVacio(estado.mensaje, "tu mensaje")

        if (errorNombre != null || errorCorreo != null || errorMensaje != null) {
            _uiState.update {
                it.copy(errorNombre = errorNombre, errorCorreo = errorCorreo, errorMensaje = errorMensaje)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorServidor = null, confirmacion = null) }
            val resultado = enviarContacto(estado.nombre.trim(), estado.correo.trim(), estado.mensaje.trim())
            _uiState.update {
                when (resultado) {
                    // si se envio, limpiamos el formulario
                    is Resultado.Exito -> ContactoUiState(confirmacion = resultado.dato)
                    is Resultado.Error -> it.copy(cargando = false, errorServidor = resultado.mensaje)
                }
            }
        }
    }
}
