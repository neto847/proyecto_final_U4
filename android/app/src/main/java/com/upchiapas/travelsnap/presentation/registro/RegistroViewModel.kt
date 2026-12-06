package com.upchiapas.travelsnap.presentation.registro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.model.Rol
import com.upchiapas.travelsnap.domain.usecase.RegistrarUseCase
import com.upchiapas.travelsnap.presentation.validarCorreo
import com.upchiapas.travelsnap.presentation.validarNoVacio
import com.upchiapas.travelsnap.presentation.validarPassword
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegistroUiState(
    val nombre: String = "",
    val correo: String = "",
    val password: String = "",
    val rol: Rol = Rol.EXPLORADOR,
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorPassword: String? = null,
    val errorServidor: String? = null,
    val cargando: Boolean = false,
    val registrado: Boolean = false
)

@HiltViewModel
class RegistroViewModel @Inject constructor(
    private val registrar: RegistrarUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState: StateFlow<RegistroUiState> = _uiState.asStateFlow()

    fun cambiarNombre(valor: String) {
        _uiState.update { it.copy(nombre = valor, errorNombre = null, errorServidor = null) }
    }

    fun cambiarCorreo(valor: String) {
        _uiState.update { it.copy(correo = valor, errorCorreo = null, errorServidor = null) }
    }

    fun cambiarPassword(valor: String) {
        _uiState.update { it.copy(password = valor, errorPassword = null, errorServidor = null) }
    }

    fun cambiarRol(valor: Rol) {
        _uiState.update { it.copy(rol = valor) }
    }

    fun registrarse() {
        val estado = _uiState.value
        val errorNombre = validarNoVacio(estado.nombre, "tu nombre")
        val errorCorreo = validarCorreo(estado.correo)
        val errorPassword = validarPassword(estado.password)

        if (errorNombre != null || errorCorreo != null || errorPassword != null) {
            _uiState.update {
                it.copy(errorNombre = errorNombre, errorCorreo = errorCorreo, errorPassword = errorPassword)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorServidor = null) }
            val resultado = registrar(
                estado.nombre.trim(), estado.correo.trim(), estado.password, estado.rol
            )
            _uiState.update {
                when (resultado) {
                    is Resultado.Exito -> it.copy(cargando = false, registrado = true)
                    is Resultado.Error -> it.copy(cargando = false, errorServidor = resultado.mensaje)
                }
            }
        }
    }
}
