package com.duoc.pizzeriaeft.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.duoc.pizzeriaeft.data.AuthRepositorio
import com.duoc.pizzeriaeft.data.AuthRepositorioLocal
import com.duoc.pizzeriaeft.data.ClienteRepositorio
import com.duoc.pizzeriaeft.data.HistorialRepositorio
import com.duoc.pizzeriaeft.data.NotificacionRepositorio
import com.duoc.pizzeriaeft.data.PedidoRepositorio
import com.duoc.pizzeriaeft.data.PizzaRepositorio
import com.duoc.pizzeriaeft.data.PromocionRepositorio
import com.duoc.pizzeriaeft.data.RepartidorRepositorio
import com.duoc.pizzeriaeft.data.ResultadoPedido
import com.duoc.pizzeriaeft.model.AmbitoHistorial
import com.duoc.pizzeriaeft.model.EstadoPedido
import com.duoc.pizzeriaeft.model.ItemCarrito
import com.duoc.pizzeriaeft.model.RolUsuario
import com.duoc.pizzeriaeft.model.TipoEntrega
import com.duoc.pizzeriaeft.model.Usuario
import com.duoc.pizzeriaeft.util.Validaciones
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class TrabajadorUiState(
    val filtroClientes: String = "",
    val ordenClientesNombre: Boolean = true,
    val filtroPedidos: String = "",
    val filtroEstado: EstadoPedido? = null,
    /** Si no es null, limita el filtro al tipo Delivery o Retiro. */
    val filtroTipoEntrega: TipoEntrega? = null,
    val mensaje: String? = null,
    val error: String? = null,
    val cargando: Boolean = false,
    val clienteEditId: String? = null,
    val clienteNombre: String = "",
    val clienteCorreo: String = "",
    val clienteTelefono: String = "",
    val clienteDireccion: String = "",
    val clientePreferencias: String = "",
    val pedidoSeleccionadoId: String? = null,
    val nuevoPedidoClienteId: String = "",
    val nuevoPedidoPizzaId: String = "p1",
    val nuevoPedidoTamano: String = "Mediana",
    val nuevoPedidoTipo: TipoEntrega = TipoEntrega.DOMICILIO,
    val nuevoPedidoDireccion: String = "",
    val confirmarEntregaPedidoId: String? = null
)

class TrabajadorViewModel(
    private val auth: AuthRepositorio,
    private val authLocal: AuthRepositorioLocal,
    private val clientesRepo: ClienteRepositorio,
    private val pedidosRepo: PedidoRepositorio,
    private val pizzasRepo: PizzaRepositorio,
    private val repartidoresRepo: RepartidorRepositorio,
    private val historialRepo: HistorialRepositorio,
    private val notificacionesRepo: NotificacionRepositorio,
    private val promocionesRepo: PromocionRepositorio
) : ViewModel() {

    var uiState by mutableStateOf(TrabajadorUiState())
        private set

    val pizzas = pizzasRepo.pizzas.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val repartidores = repartidoresRepo.repartidores.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val historial = historialRepo.actividades.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val avisos = notificacionesRepo.notificaciones.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    /** Flujo para recomponer listas al cambiar datos. */
    val pedidos = pedidosRepo.pedidos.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val resumen = pedidosRepo.pedidos
        .map { pedidosRepo.resumenDia() }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            pedidosRepo.resumenDia()
        )

    fun onFiltroClientes(v: String) {
        uiState = uiState.copy(filtroClientes = v)
    }

    fun setOrdenClientesPorNombre(porNombre: Boolean) {
        uiState = uiState.copy(ordenClientesNombre = porNombre)
    }

    fun onFiltroPedidos(v: String) {
        uiState = uiState.copy(filtroPedidos = v)
    }

    /** null/null = Todos. Con tipo se filtra solo Delivery o solo Retiro. */
    fun onFiltroEstado(e: EstadoPedido?, tipo: TipoEntrega? = null) {
        uiState = uiState.copy(filtroEstado = e, filtroTipoEntrega = tipo)
    }

    fun limpiarMensajes() {
        uiState = uiState.copy(mensaje = null, error = null)
    }

    fun prepararNuevoCliente() {
        uiState = uiState.copy(
            clienteEditId = null,
            clienteNombre = "",
            clienteCorreo = "",
            clienteTelefono = "",
            clienteDireccion = "",
            clientePreferencias = "",
            error = null
        )
    }

    fun editarCliente(c: Usuario) {
        uiState = uiState.copy(
            clienteEditId = c.id,
            clienteNombre = c.nombre,
            clienteCorreo = c.correo,
            clienteTelefono = c.telefono,
            clienteDireccion = c.direccion,
            clientePreferencias = c.preferencias,
            error = null
        )
    }

    fun onClienteNombre(v: String) { uiState = uiState.copy(clienteNombre = v) }
    fun onClienteCorreo(v: String) { uiState = uiState.copy(clienteCorreo = v) }
    fun onClienteTelefono(v: String) {
        uiState = uiState.copy(clienteTelefono = v.filter { it.isDigit() }.take(9))
    }
    fun onClienteDireccion(v: String) { uiState = uiState.copy(clienteDireccion = v) }
    fun onClientePreferencias(v: String) { uiState = uiState.copy(clientePreferencias = v) }

    fun guardarCliente() {
        val err = Validaciones.mensajeNombre(uiState.clienteNombre)
            ?: Validaciones.mensajeCorreo(uiState.clienteCorreo)
            ?: Validaciones.mensajeTelefono(uiState.clienteTelefono)
        if (err != null) {
            uiState = uiState.copy(error = err)
            return
        }
        val id = uiState.clienteEditId ?: UUID.randomUUID().toString().take(8)
        val cliente = Usuario(
            id = id,
            nombre = uiState.clienteNombre.trim(),
            correo = uiState.clienteCorreo.trim().lowercase(),
            contrasena = "123456",
            rol = RolUsuario.CLIENTE,
            telefono = uiState.clienteTelefono.trim(),
            direccion = uiState.clienteDireccion.trim(),
            preferencias = uiState.clientePreferencias.trim()
        )
        val fallo = clientesRepo.guardar(cliente)
        if (fallo != null) {
            uiState = uiState.copy(error = fallo)
        } else {
            uiState = uiState.copy(mensaje = "Cliente guardado.", error = null, clienteEditId = null)
        }
    }

    fun eliminarCliente(id: String) {
        val fallo = clientesRepo.eliminar(id)
        uiState = if (fallo != null) uiState.copy(error = fallo)
        else uiState.copy(mensaje = "Cliente eliminado.")
    }

    fun seleccionarPedido(id: String?) {
        uiState = uiState.copy(pedidoSeleccionadoId = id, confirmarEntregaPedidoId = null)
    }

    fun onNuevoPedidoCliente(id: String) { uiState = uiState.copy(nuevoPedidoClienteId = id) }
    fun onNuevoPedidoPizza(id: String) { uiState = uiState.copy(nuevoPedidoPizzaId = id) }
    fun onNuevoPedidoTamano(t: String) { uiState = uiState.copy(nuevoPedidoTamano = t) }
    fun onNuevoPedidoTipo(t: TipoEntrega) { uiState = uiState.copy(nuevoPedidoTipo = t) }
    fun onNuevoPedidoDireccion(v: String) { uiState = uiState.copy(nuevoPedidoDireccion = v) }

    fun crearPedidoManual() {
        val cliente = authLocal.clientes().find { it.id == uiState.nuevoPedidoClienteId }
            ?: run {
                uiState = uiState.copy(error = "Selecciona un cliente.")
                return
            }
        val pizza = pizzasRepo.obtener(uiState.nuevoPedidoPizzaId)
            ?: run {
                uiState = uiState.copy(error = "Selecciona una pizza.")
                return
            }
        val item = ItemCarrito(
            pizzaId = pizza.id,
            nombrePizza = pizza.nombre,
            tamano = uiState.nuevoPedidoTamano,
            ingredientesExtra = emptyList(),
            cantidad = 1,
            precioUnitario = com.duoc.pizzeriaeft.util.Precios.porTamano(
                pizza.precioBase,
                uiState.nuevoPedidoTamano
            )
        )
        val dir = uiState.nuevoPedidoDireccion.ifBlank { cliente.direccion }
        viewModelScope.launch {
            when (
                val r = pedidosRepo.crear(
                    cliente,
                    listOf(item),
                    uiState.nuevoPedidoTipo,
                    dir,
                    AmbitoHistorial.TRABAJADOR
                )
            ) {
                is ResultadoPedido.Exito ->
                    uiState = uiState.copy(mensaje = r.mensaje, error = null)
                is ResultadoPedido.Error ->
                    uiState = uiState.copy(error = r.mensaje)
            }
        }
    }

    fun pedirConfirmacionEntrega(pedidoId: String) {
        uiState = uiState.copy(confirmarEntregaPedidoId = pedidoId)
    }

    fun cancelarConfirmacionEntrega() {
        uiState = uiState.copy(confirmarEntregaPedidoId = null)
    }

    fun cambiarEstado(pedidoId: String, estado: EstadoPedido, confirmarEntrega: Boolean = false) {
        viewModelScope.launch {
            when (val r = pedidosRepo.actualizarEstado(pedidoId, estado, confirmarEntrega)) {
                is ResultadoPedido.Exito ->
                    uiState = uiState.copy(
                        mensaje = r.mensaje,
                        error = null,
                        confirmarEntregaPedidoId = null
                    )
                is ResultadoPedido.Error ->
                    uiState = uiState.copy(error = r.mensaje)
            }
        }
    }

    fun asignarRepartidor(pedidoId: String, repartidorId: String) {
        viewModelScope.launch {
            when (val r = pedidosRepo.asignarRepartidor(pedidoId, repartidorId)) {
                is ResultadoPedido.Exito ->
                    uiState = uiState.copy(mensaje = r.mensaje, error = null)
                is ResultadoPedido.Error ->
                    uiState = uiState.copy(error = r.mensaje)
            }
        }
    }

    fun cancelarPedido(pedidoId: String) {
        viewModelScope.launch {
            when (val r = pedidosRepo.cancelar(pedidoId)) {
                is ResultadoPedido.Exito ->
                    uiState = uiState.copy(mensaje = "Pedido cancelado.", error = null)
                is ResultadoPedido.Error ->
                    uiState = uiState.copy(error = r.mensaje)
            }
        }
    }

    fun eliminarPedido(pedidoId: String) {
        viewModelScope.launch {
            when (val r = pedidosRepo.eliminar(pedidoId)) {
                is ResultadoPedido.Exito ->
                    uiState = uiState.copy(mensaje = r.mensaje, pedidoSeleccionadoId = null)
                is ResultadoPedido.Error ->
                    uiState = uiState.copy(error = r.mensaje)
            }
        }
    }

    fun avisarPromocion() {
        promocionesRepo.avisarPromocionAClientes()
        uiState = uiState.copy(mensaje = "Promoción enviada a los clientes.")
    }

    fun clientesActuales(): List<Usuario> =
        clientesRepo.listar(uiState.filtroClientes, uiState.ordenClientesNombre)

    fun pedidosActuales() =
        pedidosRepo.filtrar(
            estado = uiState.filtroEstado,
            texto = uiState.filtroPedidos,
            tipoEntrega = uiState.filtroTipoEntrega
        )

    companion object {
        fun factory(container: com.duoc.pizzeriaeft.data.AppContainer) =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    TrabajadorViewModel(
                        auth = container.auth,
                        authLocal = container.authLocal,
                        clientesRepo = container.clientes,
                        pedidosRepo = container.pedidos,
                        pizzasRepo = container.pizzas,
                        repartidoresRepo = container.repartidores,
                        historialRepo = container.historial,
                        notificacionesRepo = container.notificaciones,
                        promocionesRepo = container.promociones
                    ) as T
            }
    }
}
