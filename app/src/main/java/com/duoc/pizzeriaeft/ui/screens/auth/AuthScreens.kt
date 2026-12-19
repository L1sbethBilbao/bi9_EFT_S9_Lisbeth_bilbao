package com.duoc.pizzeriaeft.ui.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.duoc.pizzeriaeft.R
import com.duoc.pizzeriaeft.model.RolUsuario
import com.duoc.pizzeriaeft.model.Usuario
import com.duoc.pizzeriaeft.ui.components.CargandoSi
import com.duoc.pizzeriaeft.ui.components.MensajeUsuario
import com.duoc.pizzeriaeft.util.Validaciones
import com.duoc.pizzeriaeft.viewmodel.AuthViewModel

@Composable
private fun LogoPizzeria(modifier: Modifier = Modifier.size(160.dp)) {
    Image(
        painter = painterResource(R.drawable.logo_pizzeria),
        contentDescription = "Logo Pizzería EFT",
        modifier = modifier.clip(CircleShape),
        contentScale = ContentScale.Crop
    )
}

@Composable
fun SplashScreen() {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LogoPizzeria()
        Spacer(Modifier.height(16.dp))
        Text("Pizzería EFT", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Pedidos claros, entrega a tiempo")
    }
}

@Composable
fun LoginScreen(
    vm: AuthViewModel,
    onIrRegistro: () -> Unit,
    onIrRecuperar: () -> Unit,
    onExito: (Usuario) -> Unit
) {
    val s = vm.uiState
    val errorCorreo = remember(s.correo) {
        Validaciones.errorSiEscrito(s.correo, Validaciones::mensajeCorreo)
    }
    val errorClave = remember(s.contrasena) {
        Validaciones.errorSiEscrito(s.contrasena, Validaciones::mensajeContrasena)
    }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LogoPizzeria(Modifier.size(120.dp))
        Spacer(Modifier.height(12.dp))
        Text("Iniciar sesión", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text("Usa tu correo y contraseña.")
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = s.correo,
            onValueChange = vm::onCorreoChange,
            label = { Text("Correo") },
            singleLine = true,
            isError = errorCorreo != null,
            supportingText = {
                Text(errorCorreo ?: "Ejemplo: nombre@correo.cl")
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("campo_correo")
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = s.contrasena,
            onValueChange = vm::onContrasenaChange,
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            isError = errorClave != null,
            supportingText = {
                Text(errorClave ?: "Mínimo 6 caracteres")
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("campo_contrasena")
        )
        Spacer(Modifier.height(12.dp))
        MensajeUsuario(s.mensajeError, s.mensajeExito)
        CargandoSi(s.cargando)
        Button(
            onClick = { vm.iniciarSesion(onExito) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("boton_login"),
            enabled = !s.cargando
        ) { Text("Iniciar sesión") }
        TextButton(onClick = onIrRecuperar) { Text("¿Olvidaste tu contraseña?") }
        OutlinedButton(onClick = onIrRegistro, modifier = Modifier.fillMaxWidth()) {
            Text("Crear cuenta")
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Cuentas de prueba:\ntrabajador@pizzeria.cl / 123456\ncliente@correo.cl / 123456",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun RegistroScreen(
    vm: AuthViewModel,
    onVolver: () -> Unit,
    onExito: () -> Unit
) {
    val s = vm.uiState
    val errorNombre = remember(s.nombre) {
        Validaciones.errorSiEscrito(s.nombre, Validaciones::mensajeNombre)
    }
    val errorCorreo = remember(s.correo) {
        Validaciones.errorSiEscrito(s.correo, Validaciones::mensajeCorreo)
    }
    val errorClave = remember(s.contrasena) {
        Validaciones.errorSiEscrito(s.contrasena, Validaciones::mensajeContrasena)
    }
    val errorTelefono = remember(s.telefono) {
        Validaciones.errorSiEscrito(s.telefono, Validaciones::mensajeTelefono)
    }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text("Crear cuenta", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        Text("¿Cómo usarás la app?")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = s.rolRegistro == RolUsuario.CLIENTE,
                onClick = { vm.onRolRegistroChange(RolUsuario.CLIENTE) },
                label = { Text("Cliente") }
            )
            FilterChip(
                selected = s.rolRegistro == RolUsuario.TRABAJADOR,
                onClick = { vm.onRolRegistroChange(RolUsuario.TRABAJADOR) },
                label = { Text("Trabajador") }
            )
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = s.nombre,
            onValueChange = vm::onNombreChange,
            label = { Text("Nombre") },
            singleLine = true,
            isError = errorNombre != null,
            supportingText = { Text(errorNombre ?: "Tu nombre completo") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = s.correo,
            onValueChange = vm::onCorreoChange,
            label = { Text("Correo") },
            singleLine = true,
            isError = errorCorreo != null,
            supportingText = { Text(errorCorreo ?: "Ejemplo: nombre@correo.cl") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = s.contrasena,
            onValueChange = vm::onContrasenaChange,
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            isError = errorClave != null,
            supportingText = { Text(errorClave ?: "Mínimo 6 caracteres") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = s.telefono,
            onValueChange = vm::onTelefonoChange,
            label = { Text("Teléfono") },
            singleLine = true,
            isError = errorTelefono != null,
            supportingText = {
                Text(errorTelefono ?: "Obligatorio: 9 dígitos, ej. 912345678")
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = s.direccion,
            onValueChange = vm::onDireccionChange,
            label = { Text("Dirección (opcional)") },
            singleLine = true,
            supportingText = { Text("Opcional: facilita el delivery") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        MensajeUsuario(s.mensajeError, s.mensajeExito)
        CargandoSi(s.cargando)
        Button(onClick = { vm.registrar(onExito) }, modifier = Modifier.fillMaxWidth()) {
            Text("Registrarme")
        }
        TextButton(onClick = onVolver) { Text("Volver al inicio de sesión") }
    }
}

@Composable
fun RecuperarScreen(
    vm: AuthViewModel,
    onVolver: () -> Unit
) {
    val s = vm.uiState
    val errorCorreo = remember(s.correo) {
        Validaciones.errorSiEscrito(s.correo, Validaciones::mensajeCorreo)
    }
    val errorNueva = remember(s.nuevaContrasena) {
        Validaciones.errorSiEscrito(s.nuevaContrasena, Validaciones::mensajeContrasena)
    }
    val errorConfirm = remember(s.nuevaContrasena, s.confirmarContrasena) {
        Validaciones.errorSiEscrito(s.confirmarContrasena) {
            Validaciones.mensajeConfirmacionContrasena(s.nuevaContrasena, it)
        }
    }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Recuperar contraseña", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text("Ingresa tu correo y crea una contraseña nueva (mínimo 6 caracteres).")
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = s.correo,
            onValueChange = vm::onCorreoChange,
            label = { Text("Correo de la cuenta") },
            singleLine = true,
            isError = errorCorreo != null,
            supportingText = { Text(errorCorreo ?: "El correo con el que te registraste") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = s.nuevaContrasena,
            onValueChange = vm::onNuevaContrasenaChange,
            label = { Text("Nueva contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            isError = errorNueva != null,
            supportingText = { Text(errorNueva ?: "Mínimo 6 caracteres") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = s.confirmarContrasena,
            onValueChange = vm::onConfirmarContrasenaChange,
            label = { Text("Confirmar nueva contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            isError = errorConfirm != null,
            supportingText = { Text(errorConfirm ?: "Repite la misma contraseña") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        MensajeUsuario(s.mensajeError, s.mensajeExito)
        CargandoSi(s.cargando)
        Button(
            onClick = vm::recuperar,
            modifier = Modifier.fillMaxWidth(),
            enabled = !s.cargando
        ) {
            Text("Guardar nueva contraseña")
        }
        TextButton(onClick = onVolver) { Text("Volver al inicio de sesión") }
    }
}
