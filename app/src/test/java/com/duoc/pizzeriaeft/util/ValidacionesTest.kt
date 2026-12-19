package com.duoc.pizzeriaeft.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesTest {

    @Test
    fun correo_valido_y_mensaje() {
        assertTrue(Validaciones.correoValido("cliente@correo.cl"))
        assertNull(Validaciones.mensajeCorreo("cliente@correo.cl"))
        assertFalse(Validaciones.correoValido("sin-arroba"))
        assertEquals("Ingresa tu correo.", Validaciones.mensajeCorreo(""))
    }

    @Test
    fun contrasena_minimo_seis() {
        assertEquals(
            "La contraseña debe tener al menos 6 caracteres.",
            Validaciones.mensajeContrasena("123")
        )
        assertNull(Validaciones.mensajeContrasena("123456"))
    }

    @Test
    fun telefono_exactamente_nueve_digitos() {
        assertTrue(Validaciones.telefonoValido("912345678"))
        assertFalse(Validaciones.telefonoValido("12345"))
        assertNull(Validaciones.mensajeTelefono("912345678"))
    }

    @Test
    fun confirmacion_contrasena() {
        assertEquals(
            "Las contraseñas no coinciden.",
            Validaciones.mensajeConfirmacionContrasena("123456", "654321")
        )
        assertNull(Validaciones.mensajeConfirmacionContrasena("123456", "123456"))
    }
}
