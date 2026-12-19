package com.duoc.pizzeriaeft.ui.screens.trabajador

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.Alignment
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.duoc.pizzeriaeft.model.AmbitoHistorial
import com.duoc.pizzeriaeft.model.EstadoPedido
import com.duoc.pizzeriaeft.model.Pedido
import com.duoc.pizzeriaeft.model.Repartidor
import com.duoc.pizzeriaeft.model.TipoEntrega
import com.duoc.pizzeriaeft.ui.components.MensajeUsuario
import com.duoc.pizzeriaeft.ui.components.ResumenCard
import com.duoc.pizzeriaeft.ui.components.colorEstado
import com.duoc.pizzeriaeft.util.Validaciones
import com.duoc.pizzeriaeft.viewmodel.TrabajadorViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class StaffTab { Resumen, Clientes, Pedidos, Repartidores, Historial }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrabajadorShell(
    vm: TrabajadorViewModel,
    tab: StaffTab,
    onTab: (StaffTab) -> Unit,
    onCerrarSesion: () -> Unit
) {
    val confirmarId = vm.uiState.confirmarEntregaPedidoId
    if (confirmarId != null) {
        AlertDialog(
            onDismissRequest = vm::cancelarConfirmacionEntrega,
            title = { Text("Confirmar entrega") },
            text = { Text("¿Confirmas que el pedido $confirmarId fue entregado?") },
            confirmButton = {
                TextButton(onClick = {
                    vm.cambiarEstado(confirmarId, EstadoPedido.ENTREGADO, confirmarEntrega = true)
                }) { Text("Sí, entregado") }
            },
            dismissButton = {
                TextButton(onClick = vm::cancelarConfirmacionEntrega) { Text("No, volver") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel pizzería") },
                actions = {
                    TextButton(onClick = onCerrarSesion) { Text("Cerrar sesión") }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(tab == StaffTab.Resumen, { onTab(StaffTab.Resumen) }, { Icon(Icons.Default.Home, null) }, label = { Text("Resumen") })
                NavigationBarItem(tab == StaffTab.Clientes, { onTab(StaffTab.Clientes) }, { Icon(Icons.Default.People, null) }, label = { Text("Clientes") })
                NavigationBarItem(tab == StaffTab.Pedidos, { onTab(StaffTab.Pedidos) }, { Icon(Icons.Default.ReceiptLong, null) }, label = { Text("Pedidos") })
                NavigationBarItem(tab == StaffTab.Repartidores, { onTab(StaffTab.Repartidores) }, { Icon(Icons.Default.DeliveryDining, null) }, label = { Text("Reparto") })
                NavigationBarItem(tab == StaffTab.Historial, { onTab(StaffTab.Historial) }, { Icon(Icons.Default.History, null) }, label = { Text("Historial") })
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
                StaffTab.Resumen -> StaffResumen(vm)
                StaffTab.Clientes -> StaffClientes(vm)
                StaffTab.Pedidos -> StaffPedidos(vm)
                StaffTab.Repartidores -> StaffReparto(vm)
                StaffTab.Historial -> StaffHistorial(vm)
            }
        }
    }
}

@Composable
private fun StaffResumen(vm: TrabajadorViewModel) {
    val resumen by vm.resumen.collectAsStateWithLifecycle()
    Column(
        Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Resumen del día", style = MaterialTheme.typography.titleLarge)
        Text("Se actualiza solo cuando cambian pedidos o clientes.")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ResumenCard("Pedidos", "${resumen.pedidosHoy}", Modifier.weight(1f))
            ResumenCard("Preparación", "${resumen.enPreparacion}", Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ResumenCard("En camino", "${resumen.enCamino}", Modifier.weight(1f))
            ResumenCard("Listos retiro", "${resumen.listosRetiro}", Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ResumenCard("Entregados", "${resumen.entregados}", Modifier.weight(1f))
            ResumenCard("Cancelados", "${resumen.cancelados}", Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ResumenCard("Clientes", "${resumen.clientes}", Modifier.weight(1f))
            ResumenCard("Repartidores libres", "${resumen.repartidoresDisponibles}", Modifier.weight(1f))
        }
        Button(onClick = vm::avisarPromocion, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Notifications, null)
            Spacer(Modifier.padding(4.dp))
            Text("Avisar promoción a clientes")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StaffClientes(vm: TrabajadorViewModel) {
    val pedidosTick by vm.pedidos.collectAsStateWithLifecycle()
    val historialTick by vm.historial.collectAsStateWithLifecycle()
    val s = vm.uiState
    val clientes = remember(
        pedidosTick,
        historialTick,
        s.filtroClientes,
        s.ordenClientesNombre
    ) {
        vm.clientesActuales()
    }
    val editando = s.clienteEditId != null
    val mute = MaterialTheme.colorScheme.onSurfaceVariant
    val errorNombre = remember(s.clienteNombre) {
        Validaciones.errorSiEscrito(s.clienteNombre, Validaciones::mensajeNombre)
    }
    val errorCorreo = remember(s.clienteCorreo) {
        Validaciones.errorSiEscrito(s.clienteCorreo, Validaciones::mensajeCorreo)
    }
    val errorTelefono = remember(s.clienteTelefono) {
        Validaciones.errorSiEscrito(s.clienteTelefono, Validaciones::mensajeTelefono)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Clientes", style = MaterialTheme.typography.titleLarge)
            Text(
                "Agenda de clientes para pedidos y contacto.",
                style = MaterialTheme.typography.bodyMedium,
                color = mute
            )
        }

        item {
            OutlinedTextField(
                value = s.filtroClientes,
                onValueChange = vm::onFiltroClientes,
                label = { Text("Buscar por nombre, correo o teléfono") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text("Cómo ordenar la lista", style = MaterialTheme.typography.labelLarge, color = mute)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = s.ordenClientesNombre,
                    onClick = { vm.setOrdenClientesPorNombre(true) },
                    label = { Text("A–Z (nombre)", maxLines = 1) }
                )
                FilterChip(
                    selected = !s.ordenClientesNombre,
                    onClick = { vm.setOrdenClientesPorNombre(false) },
                    label = { Text("Más recientes", maxLines = 1) }
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        if (editando) "Editar cliente" else "Agregar cliente",
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (editando) {
                            "Estás modificando un cliente. Guarda para aplicar los cambios."
                        } else {
                            "Completa los datos y guarda para dar de alta un cliente nuevo."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = mute
                    )
                    if (editando) {
                        TextButton(onClick = vm::prepararNuevoCliente) {
                            Text("Limpiar formulario (dejar de editar)")
                        }
                    }
                    OutlinedTextField(
                        value = s.clienteNombre,
                        onValueChange = vm::onClienteNombre,
                        label = { Text("Nombre") },
                        singleLine = true,
                        isError = errorNombre != null,
                        supportingText = { Text(errorNombre ?: "Nombre del cliente") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = s.clienteCorreo,
                        onValueChange = vm::onClienteCorreo,
                        label = { Text("Correo") },
                        singleLine = true,
                        isError = errorCorreo != null,
                        supportingText = { Text(errorCorreo ?: "Ejemplo: nombre@correo.cl") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = s.clienteTelefono,
                        onValueChange = vm::onClienteTelefono,
                        label = { Text("Teléfono") },
                        singleLine = true,
                        isError = errorTelefono != null,
                        supportingText = {
                            Text(errorTelefono ?: "9 dígitos, ej. 912345678")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = s.clienteDireccion,
                        onValueChange = vm::onClienteDireccion,
                        label = { Text("Dirección") },
                        singleLine = true,
                        supportingText = { Text("Calle, número y comuna") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = s.clientePreferencias,
                        onValueChange = vm::onClientePreferencias,
                        label = { Text("Preferencias") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = vm::guardarCliente,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (editando) "Guardar cambios" else "Guardar cliente nuevo")
                    }
                }
            }
        }

        item {
            Text(
                "Lista de clientes (${clientes.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (clientes.isEmpty()) {
            item {
                Text("No hay clientes con esta búsqueda.", color = mute)
            }
        }

        items(clientes, key = { it.id }) { c ->
            Card(Modifier.fillMaxWidth()) {
                Column(
                    Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(c.nombre, fontWeight = FontWeight.Bold)
                    Text(c.correo, style = MaterialTheme.typography.bodyMedium)
                    Text(c.telefono, style = MaterialTheme.typography.bodyMedium)
                    Text(c.direccion, style = MaterialTheme.typography.bodyMedium)
                    if (c.preferencias.isNotBlank()) {
                        Text(
                            "Preferencias: ${c.preferencias}",
                            style = MaterialTheme.typography.bodySmall,
                            color = mute
                        )
                    }
                    Row {
                        TextButton(onClick = { vm.editarCliente(c) }) { Text("Editar") }
                        TextButton(onClick = { vm.eliminarCliente(c.id) }) { Text("Eliminar") }
                    }
                }
            }
        }
    }
}

private fun etiquetaFiltroCorta(estado: EstadoPedido): String = when (estado) {
    EstadoPedido.EN_PREPARACION -> "Preparación"
    EstadoPedido.LISTO_PARA_RETIRAR -> "Listo"
    EstadoPedido.EN_CAMINO -> "En camino"
    EstadoPedido.ENTREGADO -> "Entregado"
    EstadoPedido.CANCELADO -> "Cancelado"
}

private val estadosFiltroDelivery = listOf(
    EstadoPedido.EN_PREPARACION,
    EstadoPedido.EN_CAMINO,
    EstadoPedido.ENTREGADO,
    EstadoPedido.CANCELADO
)

private val estadosFiltroRetiro = listOf(
    EstadoPedido.EN_PREPARACION,
    EstadoPedido.LISTO_PARA_RETIRAR,
    EstadoPedido.ENTREGADO,
    EstadoPedido.CANCELADO
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StaffPedidos(vm: TrabajadorViewModel) {
    val pedidosTick by vm.pedidos.collectAsStateWithLifecycle()
    val pizzas by vm.pizzas.collectAsStateWithLifecycle()
    val repartidores by vm.repartidores.collectAsStateWithLifecycle()
    val historialTick by vm.historial.collectAsStateWithLifecycle()
    val s = vm.uiState
    val pedidos = remember(
        pedidosTick,
        s.filtroPedidos,
        s.filtroEstado,
        s.filtroTipoEntrega
    ) {
        vm.pedidosActuales()
    }
    val clientes = remember(historialTick, pedidosTick) { vm.clientesActuales() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Pedidos", style = MaterialTheme.typography.titleLarge)
            Text(
                "Busca y gestiona pedidos; más abajo puedes registrar uno por teléfono o mostrador.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // —— 1. Buscar y filtrar ——
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Buscar y filtrar", fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = s.filtroPedidos,
                        onValueChange = vm::onFiltroPedidos,
                        label = { Text("Cliente o N° de pedido") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        "Ver todos",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FilterChip(
                        selected = s.filtroEstado == null && s.filtroTipoEntrega == null,
                        onClick = { vm.onFiltroEstado(null, null) },
                        label = { Text("Todos", maxLines = 1) }
                    )

                    Text(
                        "Estados · Delivery",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        estadosFiltroDelivery.forEach { e ->
                            FilterChip(
                                selected = s.filtroEstado == e &&
                                    s.filtroTipoEntrega == TipoEntrega.DOMICILIO,
                                onClick = { vm.onFiltroEstado(e, TipoEntrega.DOMICILIO) },
                                label = { Text(etiquetaFiltroCorta(e), maxLines = 1) }
                            )
                        }
                    }

                    Text(
                        "Estados · Retiro en local",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        estadosFiltroRetiro.forEach { e ->
                            FilterChip(
                                selected = s.filtroEstado == e &&
                                    s.filtroTipoEntrega == TipoEntrega.RETIRO,
                                onClick = { vm.onFiltroEstado(e, TipoEntrega.RETIRO) },
                                label = { Text(etiquetaFiltroCorta(e), maxLines = 1) }
                            )
                        }
                    }
                }
            }
        }

        // —— 2. Resultados (justo debajo del filtro) ——
        item {
            Text(
                "Resultados (${pedidos.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "Toca un pedido para ver acciones.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (pedidos.isEmpty()) {
            item {
                Text(
                    "No hay pedidos con este filtro.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(pedidos, key = { it.id }) { p ->
            PedidoStaffCard(
                pedido = p,
                seleccionado = s.pedidoSeleccionadoId == p.id,
                repartidores = repartidores,
                onToggle = {
                    vm.seleccionarPedido(
                        if (s.pedidoSeleccionadoId == p.id) null else p.id
                    )
                },
                onListoRetiro = {
                    vm.cambiarEstado(p.id, EstadoPedido.LISTO_PARA_RETIRAR)
                },
                onAsignarRepartidor = { vm.asignarRepartidor(p.id, it) },
                onEntregar = { vm.pedirConfirmacionEntrega(p.id) },
                onCancelar = { vm.cancelarPedido(p.id) },
                onEliminar = { vm.eliminarPedido(p.id) }
            )
        }

        // —— 3. Pedido manual (teléfono / mostrador) ——
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Registrar pedido manual", fontWeight = FontWeight.SemiBold)
                    Text(
                        "Úsalo si el cliente pide por teléfono, mostrador o WhatsApp (sin usar la app).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (clientes.isEmpty()) {
                        Text(
                            "Primero registra un cliente en la pestaña Clientes.",
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        Text("1. Cliente", style = MaterialTheme.typography.labelLarge)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            clientes.forEach { c ->
                                FilterChip(
                                    selected = s.nuevoPedidoClienteId == c.id,
                                    onClick = { vm.onNuevoPedidoCliente(c.id) },
                                    label = {
                                        Text(
                                            c.nombre.split(" ").first(),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                            }
                        }

                        Text("2. Pizza", style = MaterialTheme.typography.labelLarge)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            pizzas.forEach { p ->
                                FilterChip(
                                    selected = s.nuevoPedidoPizzaId == p.id,
                                    onClick = { vm.onNuevoPedidoPizza(p.id) },
                                    label = {
                                        Text(p.nombre, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                )
                            }
                        }

                        Text("3. Tipo de entrega", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = s.nuevoPedidoTipo == TipoEntrega.DOMICILIO,
                                onClick = { vm.onNuevoPedidoTipo(TipoEntrega.DOMICILIO) },
                                label = { Text("Delivery", maxLines = 1) }
                            )
                            FilterChip(
                                selected = s.nuevoPedidoTipo == TipoEntrega.RETIRO,
                                onClick = { vm.onNuevoPedidoTipo(TipoEntrega.RETIRO) },
                                label = { Text("Retiro en local", maxLines = 1) }
                            )
                        }

                        if (s.nuevoPedidoTipo == TipoEntrega.DOMICILIO) {
                            OutlinedTextField(
                                value = s.nuevoPedidoDireccion,
                                onValueChange = vm::onNuevoPedidoDireccion,
                                label = { Text("Dirección de entrega") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Button(
                            onClick = vm::crearPedidoManual,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Registrar pedido")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PedidoStaffCard(
    pedido: Pedido,
    seleccionado: Boolean,
    repartidores: List<Repartidor>,
    onToggle: () -> Unit,
    onListoRetiro: () -> Unit,
    onAsignarRepartidor: (String) -> Unit,
    onEntregar: () -> Unit,
    onCancelar: () -> Unit,
    onEliminar: () -> Unit
) {
    val mute = MaterialTheme.colorScheme.onSurfaceVariant
    Card(
        onClick = onToggle,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(if (seleccionado) 4.dp else 2.dp)
    ) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Cabecera
            Text(pedido.clienteNombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(pedido.id, style = MaterialTheme.typography.labelMedium, color = mute)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    pedido.estado.etiqueta,
                    color = colorEstado(pedido.estado),
                    fontWeight = FontWeight.SemiBold
                )
                Text(pedido.tipoEntrega.etiqueta, style = MaterialTheme.typography.bodyMedium)
            }

            Text(
                "Total: $${pedido.total}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            if (!seleccionado) {
                Text(
                    "Toca para ver detalle y acciones",
                    style = MaterialTheme.typography.bodySmall,
                    color = mute
                )
            } else {
                HorizontalDivider()

                Text("Pizzas del pedido", style = MaterialTheme.typography.labelLarge, color = mute)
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

                HorizontalDivider()

                Text("Entrega", style = MaterialTheme.typography.labelLarge, color = mute)
                if (pedido.tipoEntrega == TipoEntrega.DOMICILIO &&
                    pedido.direccionEntrega.isNotBlank()
                ) {
                    Text("Dirección", style = MaterialTheme.typography.labelMedium, color = mute)
                    Text(pedido.direccionEntrega, style = MaterialTheme.typography.bodyMedium)
                }
                if (pedido.tipoEntrega == TipoEntrega.RETIRO) {
                    Text("Retiro en el local", style = MaterialTheme.typography.bodyMedium)
                }
                pedido.repartidorNombre?.let { nombre ->
                    Spacer(Modifier.height(2.dp))
                    Text("Repartidor", style = MaterialTheme.typography.labelMedium, color = mute)
                    Text(nombre, style = MaterialTheme.typography.bodyMedium)
                }

                HorizontalDivider()

                Text("Acciones", style = MaterialTheme.typography.labelLarge, color = mute)

                if (pedido.tipoEntrega == TipoEntrega.RETIRO &&
                    pedido.estado == EstadoPedido.EN_PREPARACION
                ) {
                    Button(onClick = onListoRetiro, modifier = Modifier.fillMaxWidth()) {
                        Text("Marcar listo para retirar")
                    }
                }

                if (pedido.tipoEntrega == TipoEntrega.DOMICILIO &&
                    pedido.estado == EstadoPedido.EN_PREPARACION
                ) {
                    Text(
                        "Asignar repartidor",
                        style = MaterialTheme.typography.labelMedium,
                        color = mute
                    )
                    repartidores
                        .filter { it.disponible || it.id == pedido.repartidorId }
                        .forEach { r ->
                            OutlinedButton(
                                onClick = { onAsignarRepartidor(r.id) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "${r.nombre} (${if (r.disponible) "disponible" else "asignado"})"
                                )
                            }
                        }
                }

                if (pedido.estado == EstadoPedido.EN_CAMINO ||
                    pedido.estado == EstadoPedido.LISTO_PARA_RETIRAR
                ) {
                    Button(onClick = onEntregar, modifier = Modifier.fillMaxWidth()) {
                        Text("Marcar como entregado")
                    }
                }

                if (pedido.estado != EstadoPedido.CANCELADO &&
                    pedido.estado != EstadoPedido.ENTREGADO
                ) {
                    OutlinedButton(onClick = onCancelar, modifier = Modifier.fillMaxWidth()) {
                        Text("Cancelar pedido")
                    }
                }

                TextButton(onClick = onEliminar, modifier = Modifier.fillMaxWidth()) {
                    Text("Eliminar de la lista")
                }
            }
        }
    }
}

@Composable
private fun StaffReparto(vm: TrabajadorViewModel) {
    val repartidores by vm.repartidores.collectAsStateWithLifecycle()
    val pedidos by vm.pedidos.collectAsStateWithLifecycle()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Repartidores", style = MaterialTheme.typography.titleLarge)
        Text("La asignación se hace desde el detalle del pedido (Delivery).")
        repartidores.forEach { r ->
            val pedidoActivo = pedidos.find {
                it.repartidorId == r.id && it.estado == EstadoPedido.EN_CAMINO
            }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(r.nombre, fontWeight = FontWeight.Bold)
                    Text(r.telefono)
                    Text(if (r.disponible) "Disponible" else "Ocupado")
                    pedidoActivo?.let { Text("Llevando: ${it.id} → ${it.clienteNombre}") }
                }
            }
        }
    }
}

@Composable
private fun StaffHistorial(vm: TrabajadorViewModel) {
    val historial by vm.historial.collectAsStateWithLifecycle()
    val avisos by vm.avisos.collectAsStateWithLifecycle()
    val fmt = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }
    val delTrabajador = remember(historial) {
        historial.filter { it.ambito == AmbitoHistorial.TRABAJADOR }
    }
    val delCliente = remember(historial) {
        historial.filter { it.ambito == AmbitoHistorial.CLIENTE }
    }
    val mute = MaterialTheme.colorScheme.onSurfaceVariant

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text("Historial", style = MaterialTheme.typography.titleLarge)
            Text(
                "Actividades separadas: personal del local y clientes.",
                style = MaterialTheme.typography.bodyMedium,
                color = mute
            )
        }

        item {
            Text(
                "Actividades del trabajador (${delTrabajador.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        if (delTrabajador.isEmpty()) {
            item {
                Text("Aún no hay actividades del personal.", color = mute)
            }
        }
        items(delTrabajador, key = { "t-${it.id}" }) { a ->
            CardHistorialActividad(a.descripcion, fmt.format(Date(a.creadaEn)))
        }

        item {
            Spacer(Modifier.height(8.dp))
            Text(
                "Actividades de clientes (${delCliente.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        if (delCliente.isEmpty()) {
            item {
                Text("Aún no hay actividades de clientes.", color = mute)
            }
        }
        items(delCliente, key = { "c-${it.id}" }) { a ->
            CardHistorialActividad(a.descripcion, fmt.format(Date(a.creadaEn)))
        }

        item {
            Spacer(Modifier.height(8.dp))
            Text(
                "Avisos enviados (${avisos.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        if (avisos.isEmpty()) {
            item {
                Text("No se han enviado avisos aún.", color = mute)
            }
        }
        items(avisos, key = { it.id }) { n ->
            Card(Modifier.fillMaxWidth()) {
                Column(
                    Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(n.titulo, fontWeight = FontWeight.Bold)
                    Text(n.mensaje)
                }
            }
        }
    }
}

@Composable
private fun CardHistorialActividad(descripcion: String, fecha: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(descripcion)
            Text(
                fecha,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
