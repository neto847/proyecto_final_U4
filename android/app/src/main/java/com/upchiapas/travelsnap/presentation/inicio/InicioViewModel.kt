package com.upchiapas.travelsnap.presentation.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.travelsnap.domain.model.Rol
import com.upchiapas.travelsnap.domain.usecase.CerrarSesionUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarSesionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

// Estados posibles de la sesion
sealed interface InicioUiState {
    data object Cargando : InicioUiState
    data object SinSesion : InicioUiState
    data class ConSesion(val rol: Rol) : InicioUiState
}

@HiltViewModel
class InicioViewModel @Inject constructor(
    observarSesion: ObservarSesionUseCase,
    private val cerrarSesion: CerrarSesionUseCase
) : ViewModel() {

    val uiState: StateFlow<InicioUiState> = observarSesion()
        .map { rol -> if (rol != null) InicioUiState.ConSesion(rol) else InicioUiState.SinSesion }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = InicioUiState.Cargando
        )

    fun cerrarSesion() {
        viewModelScope.launch { cerrarSesion.invoke() }
    }
}
