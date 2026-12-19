package com.duoc.pizzeriaeft.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.duoc.pizzeriaeft.data.AppContainer
import com.duoc.pizzeriaeft.model.RolUsuario
import com.duoc.pizzeriaeft.ui.components.ContenidoAdaptativo
import com.duoc.pizzeriaeft.ui.screens.auth.LoginScreen
import com.duoc.pizzeriaeft.ui.screens.auth.RecuperarScreen
import com.duoc.pizzeriaeft.ui.screens.auth.RegistroScreen
import com.duoc.pizzeriaeft.ui.screens.auth.SplashScreen
import com.duoc.pizzeriaeft.ui.screens.cliente.ClienteShell
import com.duoc.pizzeriaeft.ui.screens.cliente.ClienteTab
import com.duoc.pizzeriaeft.ui.screens.trabajador.StaffTab
import com.duoc.pizzeriaeft.ui.screens.trabajador.TrabajadorShell
import com.duoc.pizzeriaeft.viewmodel.AuthViewModel
import com.duoc.pizzeriaeft.viewmodel.ClienteAreaViewModel
import com.duoc.pizzeriaeft.viewmodel.TrabajadorViewModel
import kotlinx.coroutines.delay

object Rutas {
    const val Splash = "splash"
    const val Login = "login"
    const val Registro = "registro"
    const val Recuperar = "recuperar"
    const val Cliente = "cliente"
    const val Trabajador = "trabajador"
}

@Composable
fun PizzeriaNav(container: AppContainer) {
    val nav = rememberNavController()
    val authVm: AuthViewModel = viewModel(factory = AuthViewModel.factory(container.auth))
    val sesion by authVm.sesion.collectAsStateWithLifecycle()
    val conectado by container.redMonitor.conectado.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        AnimatedVisibility(visible = !conectado) {
            Text(
                text = "Sin conexión a Internet. Revisa el Wi‑Fi o los datos móviles.",
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(10.dp),
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
        ContenidoAdaptativo(Modifier.weight(1f)) {
            NavHost(
                navController = nav,
                startDestination = Rutas.Splash,
                modifier = Modifier.fillMaxSize(),
                enterTransition = { fadeIn(tween(400)) },
                exitTransition = { fadeOut(tween(400)) },
                popEnterTransition = { fadeIn(tween(400)) },
                popExitTransition = { fadeOut(tween(400)) }
            ) {
                composable(Rutas.Splash) {
                    var visible by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        visible = true
                        delay(1200)
                        nav.navigate(Rutas.Login) {
                            popUpTo(Rutas.Splash) { inclusive = true }
                        }
                    }
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(700)),
                        exit = fadeOut(tween(300))
                    ) {
                        SplashScreen()
                    }
                }
                composable(Rutas.Login) {
                    LoginScreen(
                        vm = authVm,
                        onIrRegistro = {
                            authVm.limpiarMensajes()
                            nav.navigate(Rutas.Registro)
                        },
                        onIrRecuperar = {
                            authVm.limpiarMensajes()
                            nav.navigate(Rutas.Recuperar)
                        },
                        onExito = { user ->
                            val dest = if (user.rol == RolUsuario.TRABAJADOR) {
                                Rutas.Trabajador
                            } else {
                                Rutas.Cliente
                            }
                            nav.navigate(dest) {
                                popUpTo(Rutas.Login) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }
                composable(Rutas.Registro) {
                    RegistroScreen(
                        vm = authVm,
                        onVolver = { nav.popBackStack() },
                        onExito = { nav.popBackStack() }
                    )
                }
                composable(Rutas.Recuperar) {
                    RecuperarScreen(
                        vm = authVm,
                        onVolver = { nav.popBackStack() }
                    )
                }
                composable(Rutas.Cliente) {
                    val clienteVm: ClienteAreaViewModel = viewModel(
                        factory = ClienteAreaViewModel.factory(
                            container.auth,
                            container.pizzas,
                            container.pedidos,
                            container.notificaciones,
                            container.promociones
                        )
                    )
                    var tab by remember { mutableStateOf(ClienteTab.Inicio) }
                    LaunchedEffect(sesion) {
                        if (sesion == null) {
                            nav.navigate(Rutas.Login) {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                    ClienteShell(
                        vm = clienteVm,
                        tab = tab,
                        onTab = { tab = it },
                        onCerrarSesion = {
                            authVm.cerrarSesion()
                            nav.navigate(Rutas.Login) {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }
                composable(Rutas.Trabajador) {
                    val trabVm: TrabajadorViewModel = viewModel(
                        factory = TrabajadorViewModel.factory(container)
                    )
                    var tab by remember { mutableStateOf(StaffTab.Resumen) }
                    LaunchedEffect(sesion) {
                        if (sesion == null) {
                            nav.navigate(Rutas.Login) {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                    TrabajadorShell(
                        vm = trabVm,
                        tab = tab,
                        onTab = { tab = it },
                        onCerrarSesion = {
                            authVm.cerrarSesion()
                            nav.navigate(Rutas.Login) {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }
        }
    }
}
