package com.upchiapas.travelsnap.presentation.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.travelsnap.domain.model.Rol
import com.upchiapas.travelsnap.domain.repository.SesionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

// Estados posibles al abrir la app
sealed interface InicioUiState {
    data object Cargando : InicioUiState
    data object SinSesion : InicioUiState
    data class ConSesion(val rol: Rol) : InicioUiState
}

@HiltViewModel
class InicioViewModel @Inject constructor(
    sesion: SesionRepository
) : ViewModel() {

    // el estado se calcula con el token y el rol guardados
    val uiState: StateFlow<InicioUiState> =
        combine(sesion.token, sesion.rol) { token, rol ->
            if (token != null && rol != null) InicioUiState.ConSesion(rol)
            else InicioUiState.SinSesion
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = InicioUiState.Cargando
        )
}
