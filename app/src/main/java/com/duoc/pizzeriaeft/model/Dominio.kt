package com.duoc.pizzeriaeft.model

enum class RolUsuario {
    TRABAJADOR,
    CLIENTE
}

enum class EstadoPedido(val etiqueta: String) {
    EN_PREPARACION("En preparación"),
    LISTO_PARA_RETIRAR("Listo para retirar"),
    EN_CAMINO("En camino"),
    ENTREGADO("Entregado"),
    CANCELADO("Cancelado")
}

enum class TipoEntrega(val etiqueta: String) {
    DOMICILIO("Delivery a domicilio"),
    RETIRO("Retiro en tienda")
}

data class Usuario(
    val id: String,
    val nombre: String,
    val correo: String,
    val contrasena: String,
    val rol: RolUsuario,
    val telefono: String = "",
    val direccion: String = "",
    val preferencias: String = ""
)

data class Pizza(
    val id: String,
    val nombre: String,
    val descripcion: String,
    val precioBase: Int,
    val ingredientesBase: List<String>
)

data class ItemCarrito(
    val pizzaId: String,
    val nombrePizza: String,
    val tamano: String,
    val ingredientesExtra: List<String>,
    val cantidad: Int,
    val precioUnitario: Int
) {
    val subtotal: Int get() = precioUnitario * cantidad
}

data class Pedido(
    val id: String,
    val clienteId: String,
    val clienteNombre: String,
    val items: List<ItemCarrito>,
    val tipoEntrega: TipoEntrega,
    val direccionEntrega: String,
    val estado: EstadoPedido,
    val repartidorId: String? = null,
    val repartidorNombre: String? = null,
    val total: Int,
    val creadoEn: Long = System.currentTimeMillis(),
    val actualizadoEn: Long = System.currentTimeMillis()
)

data class Repartidor(
    val id: String,
    val nombre: String,
    val telefono: String,
    val disponible: Boolean
)

data class NotificacionApp(
    val id: String,
    val usuarioId: String,
    val titulo: String,
    val mensaje: String,
    val leida: Boolean = false,
    val creadaEn: Long = System.currentTimeMillis()
)

/** Quién originó la actividad: separa el historial en secciones. */
enum class AmbitoHistorial {
    TRABAJADOR,
    CLIENTE
}

data class ActividadHistorial(
    val id: String,
    val descripcion: String,
    val relacionadaCon: String,
    val ambito: AmbitoHistorial,
    val creadaEn: Long = System.currentTimeMillis()
)

data class Promocion(
    val id: String,
    val titulo: String,
    val detalle: String
)

data class ResumenDia(
    val pedidosHoy: Int,
    val enPreparacion: Int,
    val enCamino: Int,
    val listosRetiro: Int,
    val entregados: Int,
    val cancelados: Int,
    val clientes: Int,
    val repartidoresDisponibles: Int
)
