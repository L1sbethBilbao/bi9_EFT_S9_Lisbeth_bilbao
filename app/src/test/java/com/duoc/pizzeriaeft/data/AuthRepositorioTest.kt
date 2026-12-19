package com.duoc.pizzeriaeft.data

import com.duoc.pizzeriaeft.model.RolUsuario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Pruebas unitarias del componente de autenticación (login y recuperación).
 */
class AuthRepositorioTest {

    private lateinit var auth: AuthRepositorioLocal

    @Before
    fun setUp() {
        auth = AuthRepositorioLocal(HistorialRepositorioLocal())
    }

    @Test
    fun login_fallido_credenciales_incorrectas() {
        val r = auth.iniciarSesion("nadie@correo.cl", "000000")
        assertTrue(r is ResultadoAuth.Error)
    }

    @Test
    fun login_exitoso_trabajador() {
        val r = auth.iniciarSesion("trabajador@pizzeria.cl", "123456")
        assertTrue(r is ResultadoAuth.Exito)
        assertEquals(RolUsuario.TRABAJADOR, (r as ResultadoAuth.Exito).usuario?.rol)
    }

    @Test
    fun login_exitoso_cliente() {
        val r = auth.iniciarSesion("cliente@correo.cl", "123456")
        assertTrue(r is ResultadoAuth.Exito)
        assertEquals(RolUsuario.CLIENTE, (r as ResultadoAuth.Exito).usuario?.rol)
    }

    @Test
    fun recuperar_contrasena_y_entrar_con_la_nueva() {
        val cambio = auth.recuperarContrasena("cliente@correo.cl", "abcdef")
        assertTrue(cambio is ResultadoAuth.Exito)

        val conVieja = auth.iniciarSesion("cliente@correo.cl", "123456")
        assertTrue(conVieja is ResultadoAuth.Error)

        val conNueva = auth.iniciarSesion("cliente@correo.cl", "abcdef")
        assertTrue(conNueva is ResultadoAuth.Exito)
    }

    @Test
    fun recuperar_correo_inexistente_falla() {
        val r = auth.recuperarContrasena("noexiste@x.cl", "abcdef")
        assertTrue(r is ResultadoAuth.Error)
    }
}
