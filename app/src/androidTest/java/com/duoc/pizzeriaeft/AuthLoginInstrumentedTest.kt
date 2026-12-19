package com.duoc.pizzeriaeft

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.duoc.pizzeriaeft.data.AppContainer
import com.duoc.pizzeriaeft.data.ResultadoAuth
import com.duoc.pizzeriaeft.model.RolUsuario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas instrumentadas de autenticación (componente real en dispositivo/emulador).
 */
@RunWith(AndroidJUnit4::class)
class AuthLoginInstrumentedTest {

    private lateinit var container: AppContainer

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        container = AppContainer(context)
    }

    @Test
    fun login_fallido_con_credenciales_incorrectas() {
        val resultado = container.auth.iniciarSesion("noexiste@correo.cl", "000000")
        assertTrue(resultado is ResultadoAuth.Error)
    }

    @Test
    fun login_exitoso_trabajador_demo() {
        val resultado = container.auth.iniciarSesion("trabajador@pizzeria.cl", "123456")
        assertTrue(resultado is ResultadoAuth.Exito)
        val user = (resultado as ResultadoAuth.Exito).usuario
        assertEquals(RolUsuario.TRABAJADOR, user?.rol)
    }

    @Test
    fun login_exitoso_cliente_demo() {
        val resultado = container.auth.iniciarSesion("cliente@correo.cl", "123456")
        assertTrue(resultado is ResultadoAuth.Exito)
        val user = (resultado as ResultadoAuth.Exito).usuario
        assertEquals(RolUsuario.CLIENTE, user?.rol)
    }
}
