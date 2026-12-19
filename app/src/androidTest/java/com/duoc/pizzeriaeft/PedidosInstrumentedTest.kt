package com.duoc.pizzeriaeft

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.duoc.pizzeriaeft.data.AppContainer
import com.duoc.pizzeriaeft.data.ResultadoPedido
import com.duoc.pizzeriaeft.model.AmbitoHistorial
import com.duoc.pizzeriaeft.model.EstadoPedido
import com.duoc.pizzeriaeft.model.ItemCarrito
import com.duoc.pizzeriaeft.model.TipoEntrega
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas instrumentadas del componente de pedidos (crear y cambiar estado).
 */
@RunWith(AndroidJUnit4::class)
class PedidosInstrumentedTest {

    private lateinit var container: AppContainer

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        container = AppContainer(context)
    }

    private fun itemDemo() = ItemCarrito(
        pizzaId = "p1",
        nombrePizza = "Margarita",
        tamano = "Mediana",
        ingredientesExtra = listOf("Queso extra"),
        cantidad = 1,
        precioUnitario = 8790
    )

    @Test
    fun crear_pedido_y_pasar_a_listo_para_retirar() {
        val cliente = container.authLocal.clientes().first()
        val creado = container.pedidos.crear(
            cliente = cliente,
            items = listOf(itemDemo()),
            tipoEntrega = TipoEntrega.RETIRO,
            direccionEntrega = "",
            ambito = AmbitoHistorial.CLIENTE
        )
        assertTrue(creado is ResultadoPedido.Exito)
        val id = (creado as ResultadoPedido.Exito).pedido!!.id
        assertEquals(EstadoPedido.EN_PREPARACION, creado.pedido!!.estado)

        val actualizado = container.pedidos.actualizarEstado(
            id,
            EstadoPedido.LISTO_PARA_RETIRAR
        )
        assertTrue(actualizado is ResultadoPedido.Exito)
        assertEquals(
            EstadoPedido.LISTO_PARA_RETIRAR,
            (actualizado as ResultadoPedido.Exito).pedido?.estado
        )
    }

    @Test
    fun delivery_requiere_repartidor_para_ir_en_camino() {
        val cliente = container.authLocal.clientes().first()
        val creado = container.pedidos.crear(
            cliente = cliente,
            items = listOf(itemDemo()),
            tipoEntrega = TipoEntrega.DOMICILIO,
            direccionEntrega = "Av. Demo 100",
            ambito = AmbitoHistorial.CLIENTE
        ) as ResultadoPedido.Exito
        val id = creado.pedido!!.id

        val sinReparto = container.pedidos.actualizarEstado(id, EstadoPedido.LISTO_PARA_RETIRAR)
        assertTrue(sinReparto is ResultadoPedido.Error)

        val repartidor = container.repartidores.disponibles().first()
        val asignado = container.pedidos.asignarRepartidor(id, repartidor.id)
        assertTrue(asignado is ResultadoPedido.Exito)
        assertEquals(
            EstadoPedido.EN_CAMINO,
            (asignado as ResultadoPedido.Exito).pedido?.estado
        )
    }
}
