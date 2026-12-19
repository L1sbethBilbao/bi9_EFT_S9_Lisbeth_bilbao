package com.duoc.pizzeriaeft.data

import android.content.Context
import com.duoc.pizzeriaeft.util.AvisoSistema
import com.duoc.pizzeriaeft.util.AvisoSistemaNotificacion

/**
 * Contenedor simple de dependencias (inyección manual).
 * Cada repositorio tiene una interfaz para respetar SOLID.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val avisoSistema: AvisoSistema = AvisoSistemaNotificacion(appContext)
    val redMonitor = RedMonitor(appContext)

    val historial: HistorialRepositorio = HistorialRepositorioLocal()
    val authLocal = AuthRepositorioLocal(historial)
    val auth: AuthRepositorio = authLocal
    val notificaciones: NotificacionRepositorio = NotificacionRepositorioLocal(avisoSistema)
    val pizzas: PizzaRepositorio = PizzaRepositorioLocal()
    val repartidoresLocal = RepartidorRepositorioLocal(historial)
    val repartidores: RepartidorRepositorio = repartidoresLocal
    val clientesLocal = ClienteRepositorioLocal(authLocal, historial).also { it.refrescar() }
    val clientes: ClienteRepositorio = clientesLocal
    val pedidos: PedidoRepositorio = PedidoRepositorioLocal(
        historial = historial,
        notificaciones = notificaciones,
        repartidores = repartidoresLocal,
        clientes = { authLocal.clientes() }
    )
    val promociones: PromocionRepositorio = PromocionRepositorioLocal(
        notificaciones = notificaciones,
        clientes = { authLocal.clientes() },
        historial = historial
    )
}
