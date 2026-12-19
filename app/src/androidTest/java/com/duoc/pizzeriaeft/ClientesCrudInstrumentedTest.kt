package com.duoc.pizzeriaeft

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.duoc.pizzeriaeft.data.AppContainer
import com.duoc.pizzeriaeft.model.RolUsuario
import com.duoc.pizzeriaeft.model.Usuario
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Prueba instrumentada de CRUD de clientes (gestión de entidades).
 */
@RunWith(AndroidJUnit4::class)
class ClientesCrudInstrumentedTest {

    private lateinit var container: AppContainer

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        container = AppContainer(context)
    }

    @Test
    fun crear_listar_y_eliminar_cliente() {
        val id = "t${System.currentTimeMillis().toString().takeLast(8)}"
        val nuevo = Usuario(
            id = id,
            nombre = "Cliente Prueba EFT",
            correo = "prueba.eft.$id@correo.cl",
            telefono = "912345678",
            direccion = "Calle Test 123",
            preferencias = "Sin cebolla",
            rol = RolUsuario.CLIENTE,
            contrasena = "123456"
        )
        val errorGuardar = container.clientes.guardar(nuevo)
        assertNull(errorGuardar)

        val listados = container.clientes.listar(filtro = "Cliente Prueba EFT")
        assertTrue(listados.isNotEmpty())
        val guardado = listados.first()
        assertNotNull(guardado.id)

        val errorEliminar = container.clientes.eliminar(guardado.id)
        assertNull(errorEliminar)
        assertTrue(container.clientes.listar(filtro = guardado.correo).isEmpty())
    }
}
