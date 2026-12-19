package com.duoc.pizzeriaeft.data

import com.duoc.pizzeriaeft.model.AmbitoHistorial
import com.duoc.pizzeriaeft.model.EstadoPedido
import com.duoc.pizzeriaeft.model.ItemCarrito
import com.duoc.pizzeriaeft.model.TipoEntrega
import com.duoc.pizzeriaeft.model.Usuario
import com.duoc.pizzeriaeft.model.RolUsuario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Pruebas unitarias de reglas de pedidos (crear, estados, filtros).
 */
class PedidoRepositorioTest {

    private lateinit var pedidos: PedidoRepositorioLocal
    private lateinit var cliente: Usuario

    @Before
    fun setUp() {
        val historial = HistorialRepositorioLocal()
        val auth = AuthRepositorioLocal(historial)
        val notificaciones = NotificacionRepositorioLocal()
        val repartidores = RepartidorRepositorioLocal(historial)
        pedidos = PedidoRepositorioLocal(
            historial = historial,
            notificaciones = notificaciones,
            repartidores = repartidores,
            clientes = { auth.clientes() }
        )
        cliente = Usuario(
            id = "cli-test",
            nombre = "Cliente Test",
            correo = "t@correo.cl",
            contrasena = "123456",
            rol = RolUsuario.CLIENTE,
            telefono = "912345678",
            direccion = "Calle 1"
        )
    }

    private fun itemDemo() = ItemCarrito(
        pizzaId = "p1",
        nombrePizza = "Margarita",
        tamano = "Mediana",
        ingredientesExtra = emptyList(),
        cantidad = 1,
        precioUnitario = 7990
    )

    @Test
    fun crear_pedido_vacio_falla() {
        val r = pedidos.crear(
            cliente = cliente,
            items = emptyList(),
            tipoEntrega = TipoEntrega.RETIRO,
            direccionEntrega = "",
            ambito = AmbitoHistorial.CLIENTE
        )
        assertTrue(r is ResultadoPedido.Error)
    }

    @Test
    fun crear_delivery_sin_direccion_falla() {
        val r = pedidos.crear(
            cliente = cliente,
            items = listOf(itemDemo()),
            tipoEntrega = TipoEntrega.DOMICILIO,
            direccionEntrega = "",
            ambito = AmbitoHistorial.CLIENTE
        )
        assertTrue(r is ResultadoPedido.Error)
    }

    @Test
    fun crear_pedido_retiro_queda_en_preparacion() {
        val r = pedidos.crear(
            cliente = cliente,
            items = listOf(itemDemo()),
            tipoEntrega = TipoEntrega.RETIRO,
            direccionEntrega = "",
            ambito = AmbitoHistorial.CLIENTE
        )
        assertTrue(r is ResultadoPedido.Exito)
        val pedido = (r as ResultadoPedido.Exito).pedido!!
        assertEquals(EstadoPedido.EN_PREPARACION, pedido.estado)
        assertEquals(7990, pedido.total)
    }

    @Test
    fun retiro_no_puede_pasar_a_en_camino() {
        val creado = pedidos.crear(
            cliente = cliente,
            items = listOf(itemDemo()),
            tipoEntrega = TipoEntrega.RETIRO,
            direccionEntrega = "",
            ambito = AmbitoHistorial.CLIENTE
        ) as ResultadoPedido.Exito
        val id = creado.pedido!!.id

        val r = pedidos.actualizarEstado(id, EstadoPedido.EN_CAMINO)
        assertTrue(r is ResultadoPedido.Error)
    }

    @Test
    fun retiro_puede_pasar_a_listo_para_retirar() {
        val creado = pedidos.crear(
            cliente = cliente,
            items = listOf(itemDemo()),
            tipoEntrega = TipoEntrega.RETIRO,
            direccionEntrega = "",
            ambito = AmbitoHistorial.CLIENTE
        ) as ResultadoPedido.Exito
        val id = creado.pedido!!.id

        val r = pedidos.actualizarEstado(id, EstadoPedido.LISTO_PARA_RETIRAR)
        assertTrue(r is ResultadoPedido.Exito)
        assertEquals(EstadoPedido.LISTO_PARA_RETIRAR, (r as ResultadoPedido.Exito).pedido?.estado)
    }

    @Test
    fun eliminar_pedido_lo_saca_de_la_lista() {
        val creado = pedidos.crear(
            cliente = cliente,
            items = listOf(itemDemo()),
            tipoEntrega = TipoEntrega.RETIRO,
            direccionEntrega = "",
            ambito = AmbitoHistorial.CLIENTE
        ) as ResultadoPedido.Exito
        val id = creado.pedido!!.id

        val elim = pedidos.eliminar(id)
        assertTrue(elim is ResultadoPedido.Exito)
        assertTrue(pedidos.pedidos.value.none { it.id == id })
    }

    @Test
    fun filtrar_por_estado() {
        pedidos.crear(
            cliente = cliente,
            items = listOf(itemDemo()),
            tipoEntrega = TipoEntrega.RETIRO,
            direccionEntrega = "",
            ambito = AmbitoHistorial.CLIENTE
        )
        val lista = pedidos.filtrar(estado = EstadoPedido.EN_PREPARACION, texto = "", tipoEntrega = null)
        assertTrue(lista.isNotEmpty())
        assertTrue(lista.all { it.estado == EstadoPedido.EN_PREPARACION })
    }
}
