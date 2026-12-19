package com.duoc.pizzeriaeft.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.duoc.pizzeriaeft.data.AuthRepositorio
import com.duoc.pizzeriaeft.data.ResultadoAuth
import com.duoc.pizzeriaeft.model.RolUsuario
import com.duoc.pizzeriaeft.model.Usuario
import com.duoc.pizzeriaeft.util.Validaciones
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val correo: String = "",
    val contrasena: String = "",
    val nuevaContrasena: String = "",
    val confirmarContrasena: String = "",
    val nombre: String = "",
    val telefono: String = "",
    val direccion: String = "",
    val rolRegistro: RolUsuario = RolUsuario.CLIENTE,
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val mensajeExito: String? = null
)

class AuthViewModel(
    private val auth: AuthRepositorio
) : ViewModel() {

    var uiState by mutableStateOf(AuthUiState())
        private set

    val sesion = auth.sesion.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onCorreoChange(v: String) {
        uiState = uiState.copy(correo = v, mensajeError = null, mensajeExito = null)
    }

    fun onContrasenaChange(v: String) {
        uiState = uiState.copy(contrasena = v, mensajeError = null)
    }

    fun onNuevaContrasenaChange(v: String) {
        uiState = uiState.copy(nuevaContrasena = v, mensajeError = null)
    }

    fun onConfirmarContrasenaChange(v: String) {
        uiState = uiState.copy(confirmarContrasena = v, mensajeError = null)
    }

    fun onNombreChange(v: String) {
        uiState = uiState.copy(nombre = v, mensajeError = null)
    }

    fun onTelefonoChange(v: String) {
        val soloDigitos = v.filter { it.isDigit() }.take(9)
        uiState = uiState.copy(telefono = soloDigitos, mensajeError = null)
    }

    fun onDireccionChange(v: String) {
        uiState = uiState.copy(direccion = v, mensajeError = null)
    }

    fun onRolRegistroChange(rol: RolUsuario) {
        uiState = uiState.copy(rolRegistro = rol)
    }

    fun limpiarMensajes() {
        uiState = uiState.copy(mensajeError = null, mensajeExito = null)
    }

    fun iniciarSesion(onExito: (Usuario) -> Unit) {
        val correoErr = Validaciones.mensajeCorreo(uiState.correo)
        val passErr = Validaciones.mensajeContrasena(uiState.contrasena)
        if (correoErr != null || passErr != null) {
            uiState = uiState.copy(mensajeError = correoErr ?: passErr)
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(cargando = true, mensajeError = null)
            when (val r = auth.iniciarSesion(uiState.correo, uiState.contrasena)) {
                is ResultadoAuth.Exito -> {
                    uiState = uiState.copy(cargando = false, mensajeExito = r.mensaje, contrasena = "")
                    r.usuario?.let(onExito)
                }
                is ResultadoAuth.Error -> {
                    uiState = uiState.copy(cargando = false, mensajeError = r.mensaje)
                }
            }
        }
    }

    fun registrar(onExito: () -> Unit) {
        val err = Validaciones.mensajeNombre(uiState.nombre)
            ?: Validaciones.mensajeCorreo(uiState.correo)
            ?: Validaciones.mensajeContrasena(uiState.contrasena)
            ?: Validaciones.mensajeTelefono(uiState.telefono)
        if (err != null) {
            uiState = uiState.copy(mensajeError = err)
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(cargando = true)
            when (
                val r = auth.registrar(
                    uiState.nombre,
                    uiState.correo,
                    uiState.contrasena,
                    uiState.rolRegistro,
                    uiState.telefono,
                    uiState.direccion
                )
            ) {
                is ResultadoAuth.Exito -> {
                    uiState = uiState.copy(
                        cargando = false,
                        mensajeExito = r.mensaje,
                        contrasena = ""
                    )
                    onExito()
                }
                is ResultadoAuth.Error -> {
                    uiState = uiState.copy(cargando = false, mensajeError = r.mensaje)
                }
            }
        }
    }

    fun recuperar() {
        val err = Validaciones.mensajeCorreo(uiState.correo)
            ?: Validaciones.mensajeContrasena(uiState.nuevaContrasena)
            ?: Validaciones.mensajeConfirmacionContrasena(
                uiState.nuevaContrasena,
                uiState.confirmarContrasena
            )
        if (err != null) {
            uiState = uiState.copy(mensajeError = err)
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(cargando = true)
            when (
                val r = auth.recuperarContrasena(uiState.correo, uiState.nuevaContrasena)
            ) {
                is ResultadoAuth.Exito ->
                    uiState = uiState.copy(
                        cargando = false,
                        mensajeExito = r.mensaje,
                        mensajeError = null,
                        nuevaContrasena = "",
                        confirmarContrasena = ""
                    )
                is ResultadoAuth.Error ->
                    uiState = uiState.copy(cargando = false, mensajeError = r.mensaje)
            }
        }
    }

    fun cerrarSesion() {
        auth.cerrarSesion()
    }

    companion object {
        fun factory(auth: AuthRepositorio) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AuthViewModel(auth) as T
        }
    }
}
