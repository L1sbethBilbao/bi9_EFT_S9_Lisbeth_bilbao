package com.duoc.pizzeriaeft.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.duoc.pizzeriaeft.data.AuthRepositorio
import com.duoc.pizzeriaeft.data.NotificacionRepositorio
import com.duoc.pizzeriaeft.data.PedidoRepositorio
import com.duoc.pizzeriaeft.data.PizzaRepositorio
import com.duoc.pizzeriaeft.data.PromocionRepositorio
import com.duoc.pizzeriaeft.data.ResultadoPedido
import com.duoc.pizzeriaeft.model.ItemCarrito
import com.duoc.pizzeriaeft.model.TipoEntrega
import com.duoc.pizzeriaeft.model.Usuario
import com.duoc.pizzeriaeft.util.Validaciones
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ClienteAreaUiState(
    val carrito: List<ItemCarrito> = emptyList(),
    val tipoEntrega: TipoEntrega = TipoEntrega.DOMICILIO,
    val direccion: String = "",
    val tamanoSeleccionado: String = "Mediana",
    /** Extras confirmados por pizza (id → nombres). */
    val extrasPorPizza: Map<String, Set<String>> = emptyMap(),
    /** Pizza cuyo diálogo de extras está abierto. */
    val pizzaExtrasId: String? = null,
    /** Selección temporal dentro del diálogo (aún no confirmada). */
    val extrasBorrador: Set<String> = emptySet(),
    val mensaje: String? = null,
    val error: String? = null,
    val cargando: Boolean = false,
    val perfilNombre: String = "",
    val perfilTelefono: String = "",
    val perfilDireccion: String = "",
    val perfilPreferencias: String = ""
)

class ClienteAreaViewModel(
    private val auth: AuthRepositorio,
    private val pizzasRepo: PizzaRepositorio,
    private val pedidosRepo: PedidoRepositorio,
    private val notificacionesRepo: NotificacionRepositorio,
    private val promocionesRepo: PromocionRepositorio
) : ViewModel() {

    var uiState by mutableStateOf(ClienteAreaUiState())
        private set

    val pizzas = pizzasRepo.pizzas.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val promociones = promocionesRepo.promociones.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val sesion = auth.sesion.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val misPedidos = pedidosRepo.pedidos
        .map { lista ->
            val id = auth.sesion.value?.id
            if (id == null) emptyList() else lista.filter { it.clienteId == id }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val misAvisos = notificacionesRepo.notificaciones
        .map { lista ->
            val id = auth.sesion.value?.id
            if (id == null) emptyList() else lista.filter { it.usuarioId == id }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun sincronizarPerfil(usuario: Usuario) {
        uiState = uiState.copy(
            direccion = usuario.direccion,
            perfilNombre = usuario.nombre,
            perfilTelefono = usuario.telefono,
            perfilDireccion = usuario.direccion,
            perfilPreferencias = usuario.preferencias
        )
    }

    fun onTipoEntrega(t: TipoEntrega) {
        uiState = uiState.copy(tipoEntrega = t, error = null)
    }

    fun onDireccion(v: String) {
        uiState = uiState.copy(direccion = v, error = null)
    }

    fun onTamano(v: String) {
        uiState = uiState.copy(tamanoSeleccionado = v)
    }

    fun abrirExtras(pizzaId: String) {
        val actuales = uiState.extrasPorPizza[pizzaId].orEmpty()
        uiState = uiState.copy(pizzaExtrasId = pizzaId, extrasBorrador = actuales)
    }

    fun cerrarExtras() {
        uiState = uiState.copy(pizzaExtrasId = null, extrasBorrador = emptySet())
    }

    fun toggleExtraBorrador(nombre: String) {
        val actual = uiState.extrasBorrador.toMutableSet()
        if (!actual.add(nombre)) actual.remove(nombre)
        uiState = uiState.copy(extrasBorrador = actual)
    }

    fun confirmarExtras() {
        val id = uiState.pizzaExtrasId ?: return
        val mapa = uiState.extrasPorPizza.toMutableMap()
        if (uiState.extrasBorrador.isEmpty()) mapa.remove(id)
        else mapa[id] = uiState.extrasBorrador
        uiState = uiState.copy(
            extrasPorPizza = mapa,
            pizzaExtrasId = null,
            extrasBorrador = emptySet()
        )
    }

    fun limpiarMensajes() {
        uiState = uiState.copy(mensaje = null, error = null)
    }

    fun precioSegunTamano(precioBase: Int, tamano: String = uiState.tamanoSeleccionado): Int =
        com.duoc.pizzeriaeft.util.Precios.porTamano(precioBase, tamano)

    fun extrasDe(pizzaId: String): List<String> =
        uiState.extrasPorPizza[pizzaId].orEmpty().sorted()

    fun precioPizzaConExtras(pizzaId: String, precioBase: Int): Int {
        val base = precioSegunTamano(precioBase)
        val extras = com.duoc.pizzeriaeft.util.ExtrasDisponibles.precioDe(extrasDe(pizzaId))
        return base + extras
    }

    fun agregarAlCarrito(pizzaId: String) {
        val pizza = pizzasRepo.obtener(pizzaId) ?: return
        val extras = extrasDe(pizzaId)
        val precio = precioPizzaConExtras(pizzaId, pizza.precioBase)
        val item = ItemCarrito(
            pizzaId = pizza.id,
            nombrePizza = pizza.nombre,
            tamano = uiState.tamanoSeleccionado,
            ingredientesExtra = extras,
            cantidad = 1,
            precioUnitario = precio
        )
        val extrasTxt = if (extras.isEmpty()) "" else " + ${extras.joinToString()}"
        val mapa = uiState.extrasPorPizza.toMutableMap().also { it.remove(pizzaId) }
        uiState = uiState.copy(
            carrito = uiState.carrito + item,
            extrasPorPizza = mapa,
            mensaje = "Se agregó 1 pizza ${pizza.nombre} (${uiState.tamanoSeleccionado}$extrasTxt) al carrito."
        )
    }

    fun quitarDelCarrito(index: Int) {
        uiState = uiState.copy(
            carrito = uiState.carrito.filterIndexed { i, _ -> i != index },
            mensaje = "Producto quitado del carrito."
        )
    }

    fun confirmarPedido(onExito: () -> Unit) {
        val usuario = auth.sesion.value
        if (usuario == null) {
            uiState = uiState.copy(error = "Debes iniciar sesión.")
            return
        }
        val dirErr = Validaciones.mensajeDireccion(
            uiState.direccion,
            uiState.tipoEntrega == TipoEntrega.DOMICILIO
        )
        if (dirErr != null) {
            uiState = uiState.copy(error = dirErr)
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(cargando = true, error = null)
            when (
                val r = pedidosRepo.crear(
                    usuario,
                    uiState.carrito,
                    uiState.tipoEntrega,
                    uiState.direccion.ifBlank { usuario.direccion }
                )
            ) {
                is ResultadoPedido.Exito -> {
                    uiState = uiState.copy(
                        cargando = false,
                        carrito = emptyList(),
                        mensaje = r.mensaje
                    )
                    onExito()
                }
                is ResultadoPedido.Error -> {
                    uiState = uiState.copy(cargando = false, error = r.mensaje)
                }
            }
        }
    }

    fun onPerfilNombre(v: String) { uiState = uiState.copy(perfilNombre = v) }
    fun onPerfilTelefono(v: String) {
        uiState = uiState.copy(perfilTelefono = v.filter { it.isDigit() }.take(9))
    }
    fun onPerfilDireccion(v: String) { uiState = uiState.copy(perfilDireccion = v) }
    fun onPerfilPreferencias(v: String) { uiState = uiState.copy(perfilPreferencias = v) }

    fun guardarPerfil() {
        val actual = auth.sesion.value ?: return
        val err = Validaciones.mensajeNombre(uiState.perfilNombre)
            ?: Validaciones.mensajeTelefono(uiState.perfilTelefono)
        if (err != null) {
            uiState = uiState.copy(error = err)
            return
        }
        val actualizado = actual.copy(
            nombre = uiState.perfilNombre.trim(),
            telefono = uiState.perfilTelefono.trim(),
            direccion = uiState.perfilDireccion.trim(),
            preferencias = uiState.perfilPreferencias.trim()
        )
        when (val r = auth.actualizarPerfil(actualizado)) {
            is com.duoc.pizzeriaeft.data.ResultadoAuth.Exito ->
                uiState = uiState.copy(mensaje = "Perfil actualizado.", error = null, direccion = actualizado.direccion)
            is com.duoc.pizzeriaeft.data.ResultadoAuth.Error ->
                uiState = uiState.copy(error = r.mensaje)
        }
    }

    fun marcarAvisoLeido(id: String) {
        notificacionesRepo.marcarLeida(id)
    }

    companion object {
        fun factory(
            auth: AuthRepositorio,
            pizzas: PizzaRepositorio,
            pedidos: PedidoRepositorio,
            notificaciones: NotificacionRepositorio,
            promociones: PromocionRepositorio
        ) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ClienteAreaViewModel(auth, pizzas, pedidos, notificaciones, promociones) as T
        }
    }
}
