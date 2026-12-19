package com.duoc.pizzeriaeft.data

import com.duoc.pizzeriaeft.model.ActividadHistorial
import com.duoc.pizzeriaeft.model.AmbitoHistorial
import com.duoc.pizzeriaeft.model.EstadoPedido
import com.duoc.pizzeriaeft.model.ItemCarrito
import com.duoc.pizzeriaeft.model.NotificacionApp
import com.duoc.pizzeriaeft.model.Pedido
import com.duoc.pizzeriaeft.model.Pizza
import com.duoc.pizzeriaeft.model.Promocion
import com.duoc.pizzeriaeft.model.Repartidor
import com.duoc.pizzeriaeft.model.ResumenDia
import com.duoc.pizzeriaeft.model.RolUsuario
import com.duoc.pizzeriaeft.model.TipoEntrega
import com.duoc.pizzeriaeft.model.Usuario
import com.duoc.pizzeriaeft.util.AvisoSistema
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

interface AuthRepositorio {
    val sesion: StateFlow<Usuario?>
    fun iniciarSesion(correo: String, contrasena: String): ResultadoAuth
    fun registrar(
        nombre: String,
        correo: String,
        contrasena: String,
        rol: RolUsuario,
        telefono: String,
        direccion: String
    ): ResultadoAuth
    fun recuperarContrasena(correo: String, nuevaContrasena: String): ResultadoAuth
    fun cerrarSesion()
    fun actualizarPerfil(usuario: Usuario): ResultadoAuth
}

sealed class ResultadoAuth {
    data class Exito(val mensaje: String, val usuario: Usuario? = null) : ResultadoAuth()
    data class Error(val mensaje: String) : ResultadoAuth()
}

interface ClienteRepositorio {
    val clientes: StateFlow<List<Usuario>>
    fun listar(filtro: String = "", ordenNombre: Boolean = true): List<Usuario>
    fun guardar(cliente: Usuario): String?
    fun eliminar(id: String): String?
    fun obtener(id: String): Usuario?
}

interface PizzaRepositorio {
    val pizzas: StateFlow<List<Pizza>>
    fun obtener(id: String): Pizza?
}

interface PedidoRepositorio {
    val pedidos: StateFlow<List<Pedido>>
    fun crear(
        cliente: Usuario,
        items: List<ItemCarrito>,
        tipoEntrega: TipoEntrega,
        direccionEntrega: String,
        ambito: AmbitoHistorial = AmbitoHistorial.CLIENTE
    ): ResultadoPedido
    fun actualizarEstado(pedidoId: String, nuevo: EstadoPedido, confirmarEntrega: Boolean = false): ResultadoPedido
    fun asignarRepartidor(pedidoId: String, repartidorId: String): ResultadoPedido
    fun cancelar(pedidoId: String): ResultadoPedido
    fun eliminar(pedidoId: String): ResultadoPedido
    fun pedidosDeCliente(clienteId: String): List<Pedido>
    fun filtrar(
        estado: EstadoPedido? = null,
        texto: String = "",
        tipoEntrega: TipoEntrega? = null
    ): List<Pedido>
    fun resumenDia(): ResumenDia
}

sealed class ResultadoPedido {
    data class Exito(val mensaje: String, val pedido: Pedido? = null) : ResultadoPedido()
    data class Error(val mensaje: String) : ResultadoPedido()
}

interface RepartidorRepositorio {
    val repartidores: StateFlow<List<Repartidor>>
    fun disponibles(): List<Repartidor>
    fun marcarDisponible(id: String, disponible: Boolean)
}

interface NotificacionRepositorio {
    val notificaciones: StateFlow<List<NotificacionApp>>
    fun deUsuario(usuarioId: String): List<NotificacionApp>
    fun crear(usuarioId: String, titulo: String, mensaje: String)
    fun marcarLeida(id: String)
}

interface HistorialRepositorio {
    val actividades: StateFlow<List<ActividadHistorial>>
    fun registrar(
        descripcion: String,
        relacionadaCon: String,
        ambito: AmbitoHistorial
    )
}

interface PromocionRepositorio {
    val promociones: StateFlow<List<Promocion>>
    fun avisarPromocionAClientes()
}

private fun nuevoId(): String = UUID.randomUUID().toString().take(8)

class AuthRepositorioLocal(
    private val historial: HistorialRepositorio
) : AuthRepositorio {
    private val _usuarios = MutableStateFlow(
        listOf(
            Usuario(
                id = "u-trab-1",
                nombre = "Ana Trabajadora",
                correo = "trabajador@pizzeria.cl",
                contrasena = "123456",
                rol = RolUsuario.TRABAJADOR,
                telefono = "912345678"
            ),
            Usuario(
                id = "u-cli-1",
                nombre = "Carlos Cliente",
                correo = "cliente@correo.cl",
                contrasena = "123456",
                rol = RolUsuario.CLIENTE,
                telefono = "987654321",
                direccion = "Av. Principal 123",
                preferencias = "Sin cebolla"
            )
        )
    )
    private val _sesion = MutableStateFlow<Usuario?>(null)
    override val sesion: StateFlow<Usuario?> = _sesion.asStateFlow()

    fun todosLosUsuarios(): List<Usuario> = _usuarios.value

    fun upsertCliente(cliente: Usuario) {
        _usuarios.update { lista ->
            val sin = lista.filterNot { it.id == cliente.id }
            sin + cliente.copy(rol = RolUsuario.CLIENTE)
        }
    }

    fun eliminarCliente(id: String) {
        _usuarios.update { it.filterNot { u -> u.id == id && u.rol == RolUsuario.CLIENTE } }
        if (_sesion.value?.id == id) _sesion.value = null
    }

    fun clientes(): List<Usuario> = _usuarios.value.filter { it.rol == RolUsuario.CLIENTE }

    override fun iniciarSesion(correo: String, contrasena: String): ResultadoAuth {
        val user = _usuarios.value.find {
            it.correo.equals(correo.trim(), ignoreCase = true) && it.contrasena == contrasena
        } ?: return ResultadoAuth.Error("Correo o contraseña incorrectos. Inténtalo de nuevo.")
        _sesion.value = user
        historial.registrar(
            "Inicio de sesión: ${user.nombre}",
            user.id,
            if (user.rol == RolUsuario.TRABAJADOR) AmbitoHistorial.TRABAJADOR else AmbitoHistorial.CLIENTE
        )
        return ResultadoAuth.Exito("Bienvenido/a, ${user.nombre}.", user)
    }

    override fun registrar(
        nombre: String,
        correo: String,
        contrasena: String,
        rol: RolUsuario,
        telefono: String,
        direccion: String
    ): ResultadoAuth {
        if (_usuarios.value.any { it.correo.equals(correo.trim(), ignoreCase = true) }) {
            return ResultadoAuth.Error("Ya existe una cuenta con ese correo.")
        }
        val nuevo = Usuario(
            id = nuevoId(),
            nombre = nombre.trim(),
            correo = correo.trim().lowercase(),
            contrasena = contrasena,
            rol = rol,
            telefono = telefono.trim(),
            direccion = direccion.trim()
        )
        _usuarios.update { it + nuevo }
        historial.registrar(
            "Cuenta creada: ${nuevo.nombre} (${nuevo.rol})",
            nuevo.id,
            if (nuevo.rol == RolUsuario.TRABAJADOR) AmbitoHistorial.TRABAJADOR else AmbitoHistorial.CLIENTE
        )
        return ResultadoAuth.Exito("Cuenta creada. Ya puedes iniciar sesión.", nuevo)
    }

    override fun recuperarContrasena(correo: String, nuevaContrasena: String): ResultadoAuth {
        val user = _usuarios.value.find { it.correo.equals(correo.trim(), ignoreCase = true) }
            ?: return ResultadoAuth.Error("No encontramos una cuenta con ese correo.")
        val actualizado = user.copy(contrasena = nuevaContrasena)
        _usuarios.update { lista -> lista.map { if (it.id == user.id) actualizado else it } }
        if (_sesion.value?.id == user.id) _sesion.value = actualizado
        historial.registrar(
            "Contraseña actualizada: ${user.correo}",
            user.id,
            if (user.rol == RolUsuario.TRABAJADOR) AmbitoHistorial.TRABAJADOR else AmbitoHistorial.CLIENTE
        )
        return ResultadoAuth.Exito(
            "Contraseña actualizada. Ya puedes iniciar sesión con la nueva clave."
        )
    }

    override fun cerrarSesion() {
        val actual = _sesion.value
        if (actual != null) {
            historial.registrar(
                "Cierre de sesión: ${actual.nombre}",
                actual.id,
                if (actual.rol == RolUsuario.TRABAJADOR) AmbitoHistorial.TRABAJADOR else AmbitoHistorial.CLIENTE
            )
        }
        _sesion.value = null
    }

    override fun actualizarPerfil(usuario: Usuario): ResultadoAuth {
        _usuarios.update { lista -> lista.map { if (it.id == usuario.id) usuario else it } }
        if (_sesion.value?.id == usuario.id) _sesion.value = usuario
        historial.registrar(
            "Perfil actualizado: ${usuario.nombre}",
            usuario.id,
            if (usuario.rol == RolUsuario.TRABAJADOR) AmbitoHistorial.TRABAJADOR else AmbitoHistorial.CLIENTE
        )
        return ResultadoAuth.Exito("Datos guardados.", usuario)
    }
}

class ClienteRepositorioLocal(
    private val auth: AuthRepositorioLocal,
    private val historial: HistorialRepositorio
) : ClienteRepositorio {
    private val _clientes = MutableStateFlow(auth.clientes())
    override val clientes: StateFlow<List<Usuario>> = _clientes.asStateFlow()

    fun refrescar() {
        _clientes.value = auth.clientes().sortedBy { it.nombre.lowercase() }
    }

    override fun listar(filtro: String, ordenNombre: Boolean): List<Usuario> {
        val base = auth.clientes().filter {
            filtro.isBlank() ||
                it.nombre.contains(filtro, true) ||
                it.correo.contains(filtro, true) ||
                it.telefono.contains(filtro, true)
        }
        return if (ordenNombre) base.sortedBy { it.nombre.lowercase() }
        else base.sortedByDescending { it.id }
    }

    override fun guardar(cliente: Usuario): String? {
        if (cliente.nombre.isBlank()) return "Ingresa el nombre."
        auth.upsertCliente(cliente)
        refrescar()
        historial.registrar(
            "Cliente guardado: ${cliente.nombre}",
            cliente.id,
            AmbitoHistorial.TRABAJADOR
        )
        return null
    }

    override fun eliminar(id: String): String? {
        val c = auth.obtenerCliente(id) ?: return "No se encontró el cliente."
        auth.eliminarCliente(id)
        refrescar()
        historial.registrar(
            "Cliente eliminado: ${c.nombre}",
            id,
            AmbitoHistorial.TRABAJADOR
        )
        return null
    }

    override fun obtener(id: String): Usuario? = auth.obtenerCliente(id)
}

private fun AuthRepositorioLocal.obtenerCliente(id: String): Usuario? =
    clientes().find { it.id == id }

class PizzaRepositorioLocal : PizzaRepositorio {
    private val _pizzas = MutableStateFlow(
        listOf(
            Pizza("p1", "Margarita", "Tomate, mozzarella y albahaca", 7990, listOf("Tomate", "Mozzarella", "Albahaca")),
            Pizza("p2", "Pepperoni", "Clásica con pepperoni", 8990, listOf("Tomate", "Mozzarella", "Pepperoni")),
            Pizza("p3", "Cuatro Quesos", "Mezcla cremosa de quesos", 9490, listOf("Mozzarella", "Gorgonzola", "Parmesano", "Provolone")),
            Pizza("p4", "Vegetariana", "Verduras frescas de la casa", 8690, listOf("Tomate", "Pimentón", "Champiñón", "Aceituna")),
            Pizza("p5", "Napolitana", "Tomate, jamón y mozzarella", 8790, listOf("Tomate", "Mozzarella", "Jamón"))
        )
    )
    override val pizzas: StateFlow<List<Pizza>> = _pizzas.asStateFlow()
    override fun obtener(id: String): Pizza? = _pizzas.value.find { it.id == id }
}

class RepartidorRepositorioLocal(
    private val historial: HistorialRepositorio
) : RepartidorRepositorio {
    private val _repartidores = MutableStateFlow(
        listOf(
            Repartidor("r1", "Juan Pérez", "911111111", true),
            Repartidor("r2", "María López", "922222222", true),
            Repartidor("r3", "Pedro Soto", "933333333", false)
        )
    )
    override val repartidores: StateFlow<List<Repartidor>> = _repartidores.asStateFlow()

    override fun disponibles(): List<Repartidor> = _repartidores.value.filter { it.disponible }

    override fun marcarDisponible(id: String, disponible: Boolean) {
        _repartidores.update { lista ->
            lista.map { if (it.id == id) it.copy(disponible = disponible) else it }
        }
        historial.registrar(
            if (disponible) "Repartidor disponible" else "Repartidor ocupado",
            id,
            AmbitoHistorial.TRABAJADOR
        )
    }
}

class HistorialRepositorioLocal : HistorialRepositorio {
    private val _actividades = MutableStateFlow<List<ActividadHistorial>>(emptyList())
    override val actividades: StateFlow<List<ActividadHistorial>> = _actividades.asStateFlow()

    override fun registrar(
        descripcion: String,
        relacionadaCon: String,
        ambito: AmbitoHistorial
    ) {
        val item = ActividadHistorial(nuevoId(), descripcion, relacionadaCon, ambito)
        _actividades.update { listOf(item) + it }
    }
}

class NotificacionRepositorioLocal(
    private val avisoSistema: AvisoSistema? = null
) : NotificacionRepositorio {
    private val _notificaciones = MutableStateFlow<List<NotificacionApp>>(emptyList())
    override val notificaciones: StateFlow<List<NotificacionApp>> = _notificaciones.asStateFlow()

    override fun deUsuario(usuarioId: String): List<NotificacionApp> =
        _notificaciones.value.filter { it.usuarioId == usuarioId }

    override fun crear(usuarioId: String, titulo: String, mensaje: String) {
        val n = NotificacionApp(nuevoId(), usuarioId, titulo, mensaje)
        _notificaciones.update { listOf(n) + it }
        avisoSistema?.mostrar(titulo, mensaje)
    }

    override fun marcarLeida(id: String) {
        _notificaciones.update { lista ->
            lista.map { if (it.id == id) it.copy(leida = true) else it }
        }
    }
}

class PedidoRepositorioLocal(
    private val historial: HistorialRepositorio,
    private val notificaciones: NotificacionRepositorio,
    private val repartidores: RepartidorRepositorioLocal,
    private val clientes: () -> List<Usuario>
) : PedidoRepositorio {
    private val _pedidos = MutableStateFlow<List<Pedido>>(emptyList())
    override val pedidos: StateFlow<List<Pedido>> = _pedidos.asStateFlow()

    override fun crear(
        cliente: Usuario,
        items: List<ItemCarrito>,
        tipoEntrega: TipoEntrega,
        direccionEntrega: String,
        ambito: AmbitoHistorial
    ): ResultadoPedido {
        if (items.isEmpty()) return ResultadoPedido.Error("Agrega al menos una pizza al pedido.")
        if (tipoEntrega == TipoEntrega.DOMICILIO && direccionEntrega.isBlank()) {
            return ResultadoPedido.Error("Ingresa la dirección de entrega.")
        }
        val pedido = Pedido(
            id = "PED-${nuevoId().uppercase()}",
            clienteId = cliente.id,
            clienteNombre = cliente.nombre,
            items = items,
            tipoEntrega = tipoEntrega,
            direccionEntrega = if (tipoEntrega == TipoEntrega.RETIRO) "Retiro en tienda" else direccionEntrega,
            estado = EstadoPedido.EN_PREPARACION,
            total = items.sumOf { it.subtotal }
        )
        _pedidos.update { listOf(pedido) + it }
        historial.registrar(
            "Pedido creado ${pedido.id} para ${cliente.nombre}",
            pedido.id,
            ambito
        )
        notificaciones.crear(
            cliente.id,
            "Pedido recibido",
            "Tu pedido ${pedido.id} está en preparación."
        )
        return ResultadoPedido.Exito("Pedido enviado a la pizzería.", pedido)
    }

    override fun actualizarEstado(
        pedidoId: String,
        nuevo: EstadoPedido,
        confirmarEntrega: Boolean
    ): ResultadoPedido {
        val actual = _pedidos.value.find { it.id == pedidoId }
            ?: return ResultadoPedido.Error("No se encontró el pedido.")
        if (nuevo == EstadoPedido.ENTREGADO && !confirmarEntrega) {
            return ResultadoPedido.Error("Confirma que el pedido fue entregado.")
        }
        if (actual.tipoEntrega == TipoEntrega.RETIRO && nuevo == EstadoPedido.EN_CAMINO) {
            return ResultadoPedido.Error("Los pedidos de retiro no van en camino. Usa “Listo para retirar”.")
        }
        if (actual.tipoEntrega == TipoEntrega.DOMICILIO && nuevo == EstadoPedido.LISTO_PARA_RETIRAR) {
            return ResultadoPedido.Error("Este pedido es a domicilio. Asigna un repartidor para enviarlo.")
        }
        val liberar = nuevo == EstadoPedido.ENTREGADO || nuevo == EstadoPedido.CANCELADO
        val actualizado = actual.copy(
            estado = nuevo,
            actualizadoEn = System.currentTimeMillis(),
            repartidorId = if (liberar) actual.repartidorId else actual.repartidorId,
            repartidorNombre = if (liberar) actual.repartidorNombre else actual.repartidorNombre
        )
        _pedidos.update { lista -> lista.map { if (it.id == pedidoId) actualizado else it } }
        if (liberar && actual.repartidorId != null) {
            repartidores.marcarDisponible(actual.repartidorId, true)
        }
        historial.registrar(
            "Pedido ${pedidoId}: ${nuevo.etiqueta}",
            pedidoId,
            AmbitoHistorial.TRABAJADOR
        )
        when (nuevo) {
            EstadoPedido.LISTO_PARA_RETIRAR -> notificaciones.crear(
                actual.clienteId,
                "Pedido listo",
                "Tu pedido ${pedidoId} está listo para retirar en la tienda."
            )
            EstadoPedido.EN_CAMINO -> notificaciones.crear(
                actual.clienteId,
                "Pedido en camino",
                "Tu pedido ${pedidoId} va en camino. ¡Pronto llegará!"
            )
            EstadoPedido.ENTREGADO -> notificaciones.crear(
                actual.clienteId,
                "Pedido entregado",
                "Tu pedido ${pedidoId} fue entregado. ¡Buen provecho!"
            )
            EstadoPedido.CANCELADO -> notificaciones.crear(
                actual.clienteId,
                "Pedido cancelado",
                "Tu pedido ${pedidoId} fue cancelado."
            )
            else -> Unit
        }
        return ResultadoPedido.Exito("Estado actualizado: ${nuevo.etiqueta}.", actualizado)
    }

    override fun asignarRepartidor(pedidoId: String, repartidorId: String): ResultadoPedido {
        val pedido = _pedidos.value.find { it.id == pedidoId }
            ?: return ResultadoPedido.Error("No se encontró el pedido.")
        if (pedido.tipoEntrega != TipoEntrega.DOMICILIO) {
            return ResultadoPedido.Error("Solo los pedidos a domicilio necesitan repartidor.")
        }
        if (pedido.estado == EstadoPedido.CANCELADO || pedido.estado == EstadoPedido.ENTREGADO) {
            return ResultadoPedido.Error("Este pedido ya no se puede asignar.")
        }
        val repartidor = repartidores.repartidores.value.find { it.id == repartidorId }
            ?: return ResultadoPedido.Error("No se encontró el repartidor.")
        if (!repartidor.disponible && pedido.repartidorId != repartidorId) {
            return ResultadoPedido.Error("${repartidor.nombre} no está disponible ahora.")
        }
        pedido.repartidorId?.let { anterior ->
            if (anterior != repartidorId) repartidores.marcarDisponible(anterior, true)
        }
        repartidores.marcarDisponible(repartidorId, false)
        val actualizado = pedido.copy(
            repartidorId = repartidor.id,
            repartidorNombre = repartidor.nombre,
            estado = EstadoPedido.EN_CAMINO,
            actualizadoEn = System.currentTimeMillis()
        )
        _pedidos.update { lista -> lista.map { if (it.id == pedidoId) actualizado else it } }
        historial.registrar(
            "Repartidor ${repartidor.nombre} asignado a $pedidoId",
            pedidoId,
            AmbitoHistorial.TRABAJADOR
        )
        notificaciones.crear(
            pedido.clienteId,
            "Pedido en camino",
            "Tu pedido $pedidoId va con ${repartidor.nombre}."
        )
        return ResultadoPedido.Exito("Repartidor asignado. El pedido quedó en camino.", actualizado)
    }

    override fun cancelar(pedidoId: String): ResultadoPedido =
        actualizarEstado(pedidoId, EstadoPedido.CANCELADO, confirmarEntrega = true)

    override fun eliminar(pedidoId: String): ResultadoPedido {
        val pedido = _pedidos.value.find { it.id == pedidoId }
            ?: return ResultadoPedido.Error("No se encontró el pedido.")
        pedido.repartidorId?.let { repartidores.marcarDisponible(it, true) }
        _pedidos.update { it.filterNot { p -> p.id == pedidoId } }
        historial.registrar(
            "Pedido eliminado $pedidoId",
            pedidoId,
            AmbitoHistorial.TRABAJADOR
        )
        return ResultadoPedido.Exito("Pedido eliminado de la lista.")
    }

    override fun pedidosDeCliente(clienteId: String): List<Pedido> =
        _pedidos.value.filter { it.clienteId == clienteId }

    override fun filtrar(
        estado: EstadoPedido?,
        texto: String,
        tipoEntrega: TipoEntrega?
    ): List<Pedido> =
        _pedidos.value.filter { p ->
            (estado == null || p.estado == estado) &&
                (tipoEntrega == null || p.tipoEntrega == tipoEntrega) &&
                (texto.isBlank() ||
                    p.id.contains(texto, true) ||
                    p.clienteNombre.contains(texto, true))
        }

    override fun resumenDia(): ResumenDia {
        val lista = _pedidos.value
        return ResumenDia(
            pedidosHoy = lista.size,
            enPreparacion = lista.count { it.estado == EstadoPedido.EN_PREPARACION },
            enCamino = lista.count { it.estado == EstadoPedido.EN_CAMINO },
            listosRetiro = lista.count { it.estado == EstadoPedido.LISTO_PARA_RETIRAR },
            entregados = lista.count { it.estado == EstadoPedido.ENTREGADO },
            cancelados = lista.count { it.estado == EstadoPedido.CANCELADO },
            clientes = clientes().size,
            repartidoresDisponibles = repartidores.disponibles().size
        )
    }
}

class PromocionRepositorioLocal(
    private val notificaciones: NotificacionRepositorio,
    private val clientes: () -> List<Usuario>,
    private val historial: HistorialRepositorio
) : PromocionRepositorio {
    private val _promociones = MutableStateFlow(
        listOf(
            Promocion("pr1", "2x1 Martes", "Lleva 2 medianas y paga 1. Solo retiro en tienda."),
            Promocion("pr2", "Delivery gratis", "En pedidos sobre \$15.000 a domicilio."),
            Promocion("pr3", "Pepperoni -10%", "Descuento en Pepperoni esta semana.")
        )
    )
    override val promociones: StateFlow<List<Promocion>> = _promociones.asStateFlow()

    override fun avisarPromocionAClientes() {
        val promo = _promociones.value.firstOrNull() ?: return
        clientes().forEach { c ->
            notificaciones.crear(c.id, "Nueva promoción", "${promo.titulo}: ${promo.detalle}")
        }
        historial.registrar(
            "Promoción avisada a clientes: ${promo.titulo}",
            promo.id,
            AmbitoHistorial.TRABAJADOR
        )
    }
}
