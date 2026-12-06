package com.upchiapas.travelsnap

import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.usecase.LoginUseCase
import com.upchiapas.travelsnap.fakes.AuthFalso
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginUseCaseTest {

    @Test
    fun loginCorrecto_devuelveElUsuario() = runTest {
        val auth = AuthFalso()
        val resultado = LoginUseCase(auth)("ana@correo.com", "123456")

        assertTrue(resultado is Resultado.Exito)
        assertEquals("Ana", (resultado as Resultado.Exito).dato.nombre)
        assertEquals("ana@correo.com", auth.ultimoCorreo)
    }

    @Test
    fun loginIncorrecto_devuelveElMensajeDelServidor() = runTest {
        val auth = AuthFalso().apply {
            respuestaLogin = Resultado.Error("Correo o contraseña incorrectos")
        }
        val resultado = LoginUseCase(auth)("ana@correo.com", "mala")

        assertEquals("Correo o contraseña incorrectos", (resultado as Resultado.Error).mensaje)
    }
}
