package com.upchiapas.travelsnap

import com.upchiapas.travelsnap.presentation.validarCorreo
import com.upchiapas.travelsnap.presentation.validarNoVacio
import com.upchiapas.travelsnap.presentation.validarPassword
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidacionesTest {

    @Test
    fun correoValido_noDaError() {
        assertNull(validarCorreo("ana@correo.com"))
    }

    @Test
    fun correoVacio_pideEscribirlo() {
        assertEquals("Escribe tu correo", validarCorreo("  "))
    }

    @Test
    fun correoSinArroba_esInvalido() {
        assertNotNull(validarCorreo("ana.correo.com"))
    }

    @Test
    fun passwordCorta_esInvalida() {
        assertEquals("Mínimo 6 caracteres", validarPassword("abc"))
    }

    @Test
    fun passwordCorrecta_noDaError() {
        assertNull(validarPassword("secreto1"))
    }

    @Test
    fun textoVacio_dicePorCualCampo() {
        assertEquals("Escribe el nombre", validarNoVacio("", "el nombre"))
        assertNull(validarNoVacio("Cascada", "el nombre"))
    }
}
