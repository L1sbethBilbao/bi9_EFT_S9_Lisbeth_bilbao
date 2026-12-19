package com.duoc.pizzeriaeft.ui.screens.cliente

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalPizza
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import com.duoc.pizzeriaeft.model.Pizza
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.duoc.pizzeriaeft.model.EstadoPedido
import com.duoc.pizzeriaeft.model.Pedido
import com.duoc.pizzeriaeft.model.TipoEntrega
import com.duoc.pizzeriaeft.ui.components.CargandoSi
import com.duoc.pizzeriaeft.ui.components.MensajeUsuario
import com.duoc.pizzeriaeft.ui.components.ResumenCard
import com.duoc.pizzeriaeft.ui.components.colorEstado
import com.duoc.pizzeriaeft.util.ExtrasDisponibles
import com.duoc.pizzeriaeft.util.Precios
import com.duoc.pizzeriaeft.util.Validaciones
import com.duoc.pizzeriaeft.viewmodel.ClienteAreaViewModel

enum class ClienteTab { Inicio, Carta, Carrito, Pedidos, Avisos, Mas }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClienteShell(
    vm: ClienteAreaViewModel,
    tab: ClienteTab,
    onTab: (ClienteTab) -> Unit,
    onCerrarSesion: () -> Unit
) {
    val sesion by vm.sesion.collectAsStateWithLifecycle()
    val avisos by vm.misAvisos.collectAsStateWithLifecycle()
    val avisosNoLeidos = remember(avisos) { avisos.count { !it.leida } }
    LaunchedEffect(sesion) {
        sesion?.let { vm.sincronizarPerfil(it) }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hola, ${sesion?.nombre ?: "cliente"}") },
                actions = {
                    TextButton(onClick = onCerrarSesion) {
                        Text(
                            "Cerrar sesión",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == ClienteTab.Inicio,
                    onClick = { onTab(ClienteTab.Inicio) },
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Inicio") }
                )
                NavigationBarItem(
                    selected = tab == ClienteTab.Carta,
                    onClick = { onTab(ClienteTab.Carta) },
                    icon = { Icon(Icons.Default.LocalPizza, null) },
                    label = { Text("Carta") }
                )
                NavigationBarItem(
                    selected = tab == ClienteTab.Carrito,
                    onClick = { onTab(ClienteTab.Carrito) },
                    icon = { Icon(Icons.Default.ShoppingCart, null) },
                    label = { Text("Carrito") }
                )
                NavigationBarItem(
                    selected = tab == ClienteTab.Pedidos,
                    onClick = { onTab(ClienteTab.Pedidos) },
                    icon = { Icon(Icons.Default.ReceiptLong, null) },
                    label = { Text("Pedidos") }
                )
                NavigationBarItem(
                    selected = tab == ClienteTab.Avisos,
                    onClick = { onTab(ClienteTab.Avisos) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (avisosNoLeidos > 0) {
                                    Badge(
                                        containerColor = Color(0xFFD32F2F),
                                        contentColor = Color.White
                                    ) {
                                        Text(
                                            if (avisosNoLeidos > 99) "99+" else "$avisosNoLeidos"
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = "Avisos")
                        }
                    },
                    label = { Text("Avisos") }
                )
                NavigationBarItem(
                    selected = tab == ClienteTab.Mas,
                    onClick = { onTab(ClienteTab.Mas) },
                    icon = { Icon(Icons.Default.Person, null) },
                    label = { Text("Más") }
                )
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            MensajeUsuario(vm.uiState.error, vm.uiState.mensaje)
            when (tab) {
                ClienteTab.Inicio -> ClienteInicio(vm) { onTab(it) }
                ClienteTab.Carta -> ClienteCarta(vm)
                ClienteTab.Carrito -> ClienteCarrito(vm) { onTab(ClienteTab.Pedidos) }
                ClienteTab.Pedidos -> ClientePedidos(vm)
                ClienteTab.Avisos -> ClienteAvisos(vm)
                ClienteTab.Mas -> ClienteMas(vm)
            }
        }
    }
}

@Composable
private fun ClienteInicio(vm: ClienteAreaViewModel, onTab: (ClienteTab) -> Unit) {
    val promos by vm.promociones.collectAsStateWithLifecycle()
    val pedidos by vm.misPedidos.collectAsStateWithLifecycle()
    val avisos by vm.misAvisos.collectAsStateWithLifecycle()
    val carritoCount = vm.uiState.carrito.size
    val activos = remember(pedidos) {
        pedidos.count {
            it.estado != EstadoPedido.ENTREGADO && it.estado != EstadoPedido.CANCELADO
        }
    }
    val noLeidos = remember(avisos) { avisos.count { !it.leida } }

    Column(
        Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Tu resumen", style = MaterialTheme.typography.titleLarge)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ResumenCard("Pedidos activos", "$activos", Modifier.weight(1f))
            ResumenCard("Avisos nuevos", "$noLeidos", Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ResumenCard("En el carrito", "$carritoCount", Modifier.weight(1f))
            ResumenCard("Historial", "${pedidos.size}", Modifier.weight(1f))
        }
        Text("¿Qué quieres hacer?", style = MaterialTheme.typography.titleMedium)
        Button(onClick = { onTab(ClienteTab.Carta) }, modifier = Modifier.fillMaxWidth()) {
            Text("Ver nuestras pizzas")
        }
        OutlinedButton(onClick = { onTab(ClienteTab.Pedidos) }, modifier = Modifier.fillMaxWidth()) {
            Text("Mis pedidos")
        }
        OutlinedButton(onClick = { onTab(ClienteTab.Carrito) }, modifier = Modifier.fillMaxWidth()) {
            Text("Ir al carrito")
        }
        OutlinedButton(onClick = { onTab(ClienteTab.Avisos) }, modifier = Modifier.fillMaxWidth()) {
            Text("Ver avisos")
        }
        Text("Promociones", style = MaterialTheme.typography.titleMedium)
        promos.forEach { p ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(p.titulo, fontWeight = FontWeight.Bold)
                    Text(p.detalle)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClienteCarta(vm: ClienteAreaViewModel) {
    val pizzas by vm.pizzas.collectAsStateWithLifecycle()
    val s = vm.uiState
    val pizzaDialog = pizzas.find { it.id == s.pizzaExtrasId }

    if (pizzaDialog != null) {
        DialogExtrasPizza(
            pizza = pizzaDialog,
            seleccion = s.extrasBorrador,
            onToggle = vm::toggleExtraBorrador,
            onConfirmar = vm::confirmarExtras,
            onCancelar = vm::cerrarExtras
        )
    }

    Column(Modifier.fillMaxSize()) {
        Text("Nuestras pizzas", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text("Elige el tamaño y verás el precio de cada pizza.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Personal", "Mediana", "Familiar").forEach { t ->
                FilterChip(
                    selected = s.tamanoSeleccionado == t,
                    onClick = { vm.onTamano(t) },
                    label = { Text(t) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(pizzas, key = { it.id }) { pizza ->
                TarjetaPizzaCarta(
                    pizza = pizza,
                    tamano = s.tamanoSeleccionado,
                    extras = vm.extrasDe(pizza.id),
                    precioBaseTamano = Precios.porTamano(pizza.precioBase, s.tamanoSeleccionado),
                    precioTotal = vm.precioPizzaConExtras(pizza.id, pizza.precioBase),
                    onAgregarExtras = { vm.abrirExtras(pizza.id) },
                    onAgregarCarrito = { vm.agregarAlCarrito(pizza.id) }
                )
            }
        }
    }
}

@Composable
private fun FilaPrecio(etiqueta: String, valor: String, negrita: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            etiqueta,
            style = if (negrita) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = if (negrita) FontWeight.Bold else FontWeight.Normal,
            color = if (negrita) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            valor,
            style = if (negrita) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = if (negrita) FontWeight.Bold else FontWeight.SemiBold
        )
    }
}

@Composable
private fun TarjetaPizzaCarta(
    pizza: Pizza,
    tamano: String,
    extras: List<String>,
    precioBaseTamano: Int,
    precioTotal: Int,
    onAgregarExtras: () -> Unit,
    onAgregarCarrito: () -> Unit
) {
    val mute = MaterialTheme.colorScheme.onSurfaceVariant
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(pizza.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(pizza.descripcion, style = MaterialTheme.typography.bodyMedium, color = mute)
            Text(
                "Base: ${pizza.ingredientesBase.joinToString()}",
                style = MaterialTheme.typography.bodySmall,
                color = mute
            )

            HorizontalDivider()

            Text("Precio", style = MaterialTheme.typography.labelLarge, color = mute)
            FilaPrecio("Tamaño $tamano", "$$precioBaseTamano")

            if (extras.isNotEmpty()) {
                Spacer(Modifier.height(2.dp))
                Text("Extras elegidos", style = MaterialTheme.typography.labelLarge, color = mute)
                extras.forEach { nombre ->
                    val precio = ExtrasDisponibles.lista.find { it.nombre == nombre }?.precio ?: 0
                    FilaPrecio(nombre, "+$$precio")
                }
                HorizontalDivider()
                FilaPrecio("Total", "$$precioTotal", negrita = true)
            }

            Spacer(Modifier.height(2.dp))
            OutlinedButton(
                onClick = onAgregarExtras,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (extras.isEmpty()) "Agregar ingrediente extra"
                    else "Cambiar ingredientes extras"
                )
            }
            Button(
                onClick = onAgregarCarrito,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Agregar al carrito $$precioTotal")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DialogExtrasPizza(
    pizza: Pizza,
    seleccion: Set<String>,
    onToggle: (String) -> Unit,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    val totalExtras = ExtrasDisponibles.precioDe(seleccion.toList())
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Extras para ${pizza.nombre}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Elige qué agregar y cuánto cuesta cada uno.")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ExtrasDisponibles.lista.forEach { extra ->
                        FilterChip(
                            selected = extra.nombre in seleccion,
                            onClick = { onToggle(extra.nombre) },
                            label = { Text("${extra.nombre} (+$${extra.precio})") }
                        )
                    }
                }
                Text(
                    if (seleccion.isEmpty()) "Sin extras por ahora."
                    else "Suma de extras: $$totalExtras",
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirmar) { Text("Confirmar extras") }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}

@Composable
private fun ClienteCarrito(vm: ClienteAreaViewModel, onPedidoOk: () -> Unit) {
    val s = vm.uiState
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Tu carrito", style = MaterialTheme.typography.titleLarge)
        if (s.carrito.isEmpty()) {
            Text("Aún no hay pizzas. Ve a la carta para agregar.")
        } else {
            s.carrito.forEachIndexed { index, item ->
                val mute = MaterialTheme.colorScheme.onSurfaceVariant
                val costoExtras = ExtrasDisponibles.precioDe(item.ingredientesExtra)
                val precioSoloPizza = (item.precioUnitario - costoExtras).coerceAtLeast(0)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(
                        Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            item.nombrePizza,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Tamaño: ${item.tamano}", color = mute)

                        HorizontalDivider()

                        Text("Detalle de precio", style = MaterialTheme.typography.labelLarge, color = mute)
                        FilaPrecio("Pizza", "$$precioSoloPizza")

                        if (item.ingredientesExtra.isNotEmpty()) {
                            Text("Extras", style = MaterialTheme.typography.labelLarge, color = mute)
                            item.ingredientesExtra.forEach { nombre ->
                                val p = ExtrasDisponibles.lista.find { it.nombre == nombre }?.precio ?: 0
                                FilaPrecio(nombre, "+$$p")
                            }
                        } else {
                            Text("Sin extras", style = MaterialTheme.typography.bodySmall, color = mute)
                        }

                        HorizontalDivider()
                        FilaPrecio("Subtotal", "$${item.subtotal}", negrita = true)

                        OutlinedButton(
                            onClick = { vm.quitarDelCarrito(index) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Quitar del carrito")
                        }
                    }
                }
            }
            Text(
                "Total del pedido: $${s.carrito.sumOf { it.subtotal }}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text("¿Cómo quieres recibirlo?")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = s.tipoEntrega == TipoEntrega.DOMICILIO,
                    onClick = { vm.onTipoEntrega(TipoEntrega.DOMICILIO) },
                    label = { Text("Delivery") }
                )
                FilterChip(
                    selected = s.tipoEntrega == TipoEntrega.RETIRO,
                    onClick = { vm.onTipoEntrega(TipoEntrega.RETIRO) },
                    label = { Text("Retiro en tienda") }
                )
            }
            if (s.tipoEntrega == TipoEntrega.DOMICILIO) {
                val errorDir = remember(s.direccion) {
                    Validaciones.errorSiEscrito(s.direccion) {
                        Validaciones.mensajeDireccion(it, requiere = true)
                    }
                }
                OutlinedTextField(
                    value = s.direccion,
                    onValueChange = vm::onDireccion,
                    label = { Text("Dirección de entrega") },
                    singleLine = true,
                    isError = errorDir != null,
                    supportingText = {
                        Text(errorDir ?: "Calle, número y comuna")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            CargandoSi(s.cargando)
            Button(
                onClick = { vm.confirmarPedido(onPedidoOk) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !s.cargando
            ) { Text("Confirmar pedido") }
            Text("No se cobra en la app: el pedido llega a la pizzería.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun TextButtonLike(text: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick) { Text(text) }
}

@Composable
private fun ClientePedidos(vm: ClienteAreaViewModel) {
    val pedidos by vm.misPedidos.collectAsStateWithLifecycle()
    val mute = MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.fillMaxSize()) {
        Text("Mis pedidos", style = MaterialTheme.typography.titleLarge)
        Text(
            "Aquí ves el estado y el detalle de cada pedido.",
            style = MaterialTheme.typography.bodyMedium,
            color = mute
        )
        Spacer(Modifier.height(8.dp))
        if (pedidos.isEmpty()) {
            Text("Todavía no tienes pedidos.", color = mute)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(pedidos, key = { it.id }) { p ->
                    PedidoClienteCard(p)
                }
            }
        }
    }
}

@Composable
private fun PedidoClienteCard(pedido: Pedido) {
    val mute = MaterialTheme.colorScheme.onSurfaceVariant
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                pedido.id,
                style = MaterialTheme.typography.labelMedium,
                color = mute
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    pedido.estado.etiqueta,
                    color = colorEstado(pedido.estado),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(pedido.tipoEntrega.etiqueta, style = MaterialTheme.typography.bodyMedium)
            }

            Text(
                "Total: $${pedido.total}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            HorizontalDivider()

            Text("Entrega", style = MaterialTheme.typography.labelLarge, color = mute)
            if (pedido.tipoEntrega == TipoEntrega.DOMICILIO) {
                Text("Dirección", style = MaterialTheme.typography.labelMedium, color = mute)
                Text(pedido.direccionEntrega, style = MaterialTheme.typography.bodyMedium)
            } else {
                Text("Retiro en el local", style = MaterialTheme.typography.bodyMedium)
            }
            pedido.repartidorNombre?.let { nombre ->
                Text("Repartidor", style = MaterialTheme.typography.labelMedium, color = mute)
                Text(nombre, style = MaterialTheme.typography.bodyMedium)
            }

            HorizontalDivider()

            Text(
                "Pizzas (${pedido.items.sumOf { it.cantidad }})",
                style = MaterialTheme.typography.labelLarge,
                color = mute
            )
            pedido.items.forEach { item ->
                Text(
                    "• ${item.nombrePizza}  ·  ${item.tamano}  ×${item.cantidad}",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (item.ingredientesExtra.isNotEmpty()) {
                    Text(
                        "   Extras: ${item.ingredientesExtra.joinToString()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = mute
                    )
                }
            }
        }
    }
}

@Composable
private fun ClienteAvisos(vm: ClienteAreaViewModel) {
    val avisos by vm.misAvisos.collectAsStateWithLifecycle()
    val mute = MaterialTheme.colorScheme.onSurfaceVariant
    // No leído: rojo claro + texto negro. Leído: verde claro + texto negro.
    val colorNoLeido = Color(0xFFFFCDD2)
    val colorTexto = Color(0xFF212121)
    val colorLeido = Color(0xFFC8E6C9)

    Column(Modifier.fillMaxSize()) {
        Text("Avisos", style = MaterialTheme.typography.titleLarge)
        Text(
            "Rojo claro = no leído. Verde claro = ya leído. La campana muestra cuántos faltan por leer.",
            style = MaterialTheme.typography.bodyMedium,
            color = mute
        )
        Spacer(Modifier.height(12.dp))
        if (avisos.isEmpty()) {
            Text("No tienes avisos nuevos.", color = mute)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(avisos, key = { it.id }) { n ->
                    val fondo = if (n.leida) colorLeido else colorNoLeido
                    Card(
                        onClick = { if (!n.leida) vm.marcarAvisoLeido(n.id) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = fondo),
                        elevation = CardDefaults.cardElevation(if (n.leida) 1.dp else 4.dp)
                    ) {
                        Column(
                            Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Notifications,
                                    contentDescription = null,
                                    tint = colorTexto
                                )
                                Spacer(Modifier.padding(4.dp))
                                Text(
                                    n.titulo,
                                    fontWeight = FontWeight.Bold,
                                    color = colorTexto
                                )
                            }
                            Text(n.mensaje, color = colorTexto)
                            Text(
                                if (n.leida) "Leído" else "No leído · Toca para marcar como leído",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colorTexto
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClienteMas(vm: ClienteAreaViewModel) {
    val promos by vm.promociones.collectAsStateWithLifecycle()
    val s = vm.uiState
    val errorNombre = remember(s.perfilNombre) {
        Validaciones.errorSiEscrito(s.perfilNombre, Validaciones::mensajeNombre)
    }
    val errorTelefono = remember(s.perfilTelefono) {
        Validaciones.errorSiEscrito(s.perfilTelefono, Validaciones::mensajeTelefono)
    }
    Column(
        Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Más", style = MaterialTheme.typography.titleLarge)
        Text(
            "Actualiza tu perfil y revisa las promociones. Los avisos están en la pestaña Avisos.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Actualizar mis datos", fontWeight = FontWeight.SemiBold)
                Text(
                    "Modifica tu nombre, teléfono, dirección o preferencias y pulsa Guardar para dejarlos al día.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = s.perfilNombre,
                    onValueChange = vm::onPerfilNombre,
                    label = { Text("Nombre") },
                    singleLine = true,
                    isError = errorNombre != null,
                    supportingText = { Text(errorNombre ?: "Tu nombre") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = s.perfilTelefono,
                    onValueChange = vm::onPerfilTelefono,
                    label = { Text("Teléfono") },
                    singleLine = true,
                    isError = errorTelefono != null,
                    supportingText = {
                        Text(errorTelefono ?: "9 dígitos, ej. 912345678")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = s.perfilDireccion,
                    onValueChange = vm::onPerfilDireccion,
                    label = { Text("Dirección") },
                    singleLine = true,
                    supportingText = { Text("Para delivery") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = s.perfilPreferencias,
                    onValueChange = vm::onPerfilPreferencias,
                    label = { Text("Preferencias (ej. sin cebolla)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = vm::guardarPerfil,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Guardar cambios del perfil")
                }
            }
        }

        Text("Promociones", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(
            "Ofertas vigentes de la pizzería.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        promos.forEach { p ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(p.titulo, fontWeight = FontWeight.Bold)
                    Text(p.detalle)
                }
            }
        }
    }
}
