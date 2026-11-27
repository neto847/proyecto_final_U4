package com.upchiapas.travelsnap.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.usecase.LoginUseCase
import com.upchiapas.travelsnap.presentation.validarCorreo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val correo: String = "",
    val password: String = "",
    val errorCorreo: String? = null,
    val errorPassword: String? = null,
    val errorServidor: String? = null,
    val cargando: Boolean = false
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val login: LoginUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun cambiarCorreo(valor: String) {
        _uiState.update { it.copy(correo = valor, errorCorreo = null, errorServidor = null) }
    }

    fun cambiarPassword(valor: String) {
        _uiState.update { it.copy(password = valor, errorPassword = null, errorServidor = null) }
    }

    fun entrar() {
        val estado = _uiState.value
        val errorCorreo = validarCorreo(estado.correo)
        val errorPassword = if (estado.password.isEmpty()) "Escribe tu contraseña" else null

        if (errorCorreo != null || errorPassword != null) {
            _uiState.update { it.copy(errorCorreo = errorCorreo, errorPassword = errorPassword) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorServidor = null) }
            val resultado = login(estado.correo.trim(), estado.password)
            // si sale bien se guarda la sesion y la navegacion cambia sola
            _uiState.update {
                it.copy(
                    cargando = false,
                    errorServidor = (resultado as? Resultado.Error)?.mensaje
                )
            }
        }
    }
}
