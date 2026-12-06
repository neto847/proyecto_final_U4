package com.upchiapas.travelsnap

import com.upchiapas.travelsnap.domain.model.Lugar
import com.upchiapas.travelsnap.domain.usecase.ActualizarLugaresUseCase
import com.upchiapas.travelsnap.domain.usecase.CerrarSesionUseCase
import com.upchiapas.travelsnap.domain.usecase.EliminarLugarUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarLugaresUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarUsuarioIdUseCase
import com.upchiapas.travelsnap.fakes.AuthFalso
import com.upchiapas.travelsnap.fakes.LugarFalso
import com.upchiapas.travelsnap.fakes.SesionFalsa
import com.upchiapas.travelsnap.presentation.mislugares.MisLugaresViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CerrarSesionYMisLugaresTest {

    private val lugares = listOf(
        Lugar(1, "Cascada", "Bonita", 16.0, -93.0, guiaId = 10),
        Lugar(2, "Mirador", "Alto", 16.1, -93.1, guiaId = 20),
        Lugar(3, "Museo", "Antiguo", 16.2, -93.2, guiaId = 10)
    )

    @Before
    fun antes() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun despues() = Dispatchers.resetMain()

    private fun crearViewModel(repo: LugarFalso, usuarioId: Int) = MisLugaresViewModel(
        ObservarLugaresUseCase(repo),
        ObservarUsuarioIdUseCase(SesionFalsa(usuarioId)),
        ActualizarLugaresUseCase(repo),
        EliminarLugarUseCase(repo)
    )

    @Test
    fun cerrarSesion_avisaAlRepositorio() = runTest {
        val auth = AuthFalso()
        CerrarSesionUseCase(auth)()
        assertTrue(auth.sesionCerrada)
    }

    @Test
    fun misLugares_muestraSoloLosDelGuia() = runTest {
        val vm = crearViewModel(LugarFalso(lugares), usuarioId = 10)
        advanceUntilIdle()

        assertEquals(listOf("Cascada", "Museo"), vm.uiState.value.lugares.map { it.nombre })
    }

    @Test
    fun borrar_quitaElLugarDeLaLista() = runTest {
        val vm = crearViewModel(LugarFalso(lugares), usuarioId = 10)
        advanceUntilIdle()

        vm.borrar(1)
        advanceUntilIdle()

        assertEquals(listOf("Museo"), vm.uiState.value.lugares.map { it.nombre })
    }
}
