package com.upchiapas.travelsnap

import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.usecase.LoginUseCase
import com.upchiapas.travelsnap.fakes.AuthFalso
import com.upchiapas.travelsnap.presentation.login.LoginViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val auth = AuthFalso()
    private lateinit var vm: LoginViewModel

    @Before
    fun antes() {
        Dispatchers.setMain(StandardTestDispatcher())
        vm = LoginViewModel(LoginUseCase(auth))
    }

    @After
    fun despues() = Dispatchers.resetMain()

    @Test
    fun correoInvalido_muestraErrorYNoLlamaALaApi() = runTest {
        vm.cambiarCorreo("no-es-correo")
        vm.cambiarPassword("123456")
        vm.entrar()
        advanceUntilIdle()

        assertNotNull(vm.uiState.value.errorCorreo)
        assertEquals(0, auth.llamadasLogin)
    }

    @Test
    fun passwordVacia_muestraError() = runTest {
        vm.cambiarCorreo("ana@correo.com")
        vm.entrar()

        assertEquals("Escribe tu contraseña", vm.uiState.value.errorPassword)
    }

    @Test
    fun datosCorrectos_llamaALaApiYTerminaDeCargar() = runTest {
        vm.cambiarCorreo(" ana@correo.com ")
        vm.cambiarPassword("123456")
        vm.entrar()
        advanceUntilIdle()

        assertEquals(1, auth.llamadasLogin)
        // el correo se manda sin espacios
        assertEquals("ana@correo.com", auth.ultimoCorreo)
        assertFalse(vm.uiState.value.cargando)
        assertNull(vm.uiState.value.errorServidor)
    }

    @Test
    fun errorDelServidor_seMuestraEnPantalla() = runTest {
        auth.respuestaLogin = Resultado.Error("Correo o contraseña incorrectos")
        vm.cambiarCorreo("ana@correo.com")
        vm.cambiarPassword("123456")
        vm.entrar()
        advanceUntilIdle()

        assertEquals("Correo o contraseña incorrectos", vm.uiState.value.errorServidor)
    }
}
