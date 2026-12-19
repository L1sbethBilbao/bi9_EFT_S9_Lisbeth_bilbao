package com.duoc.pizzeriaeft.util

object Validaciones {
    private val correoRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun correoValido(correo: String): Boolean =
        correo.trim().isNotEmpty() && correoRegex.matches(correo.trim())

    fun mensajeCorreo(correo: String): String? = when {
        correo.isBlank() -> "Ingresa tu correo."
        !correoValido(correo) -> "Revisa tu correo. Debe verse como nombre@dominio.com"
        else -> null
    }

    fun mensajeContrasena(contrasena: String): String? = when {
        contrasena.isBlank() -> "Ingresa tu contraseña."
        contrasena.length < 6 -> "La contraseña debe tener al menos 6 caracteres."
        else -> null
    }

    fun mensajeConfirmacionContrasena(contrasena: String, confirmacion: String): String? = when {
        confirmacion.isBlank() -> "Confirma la nueva contraseña."
        contrasena != confirmacion -> "Las contraseñas no coinciden."
        else -> null
    }

    /** Celular Chile: exactamente 9 dígitos (ej. 912345678). */
    fun telefonoValido(telefono: String): Boolean {
        val digitos = telefono.filter { it.isDigit() }
        return digitos.length == 9
    }

    fun mensajeTelefono(telefono: String): String? = when {
        telefono.isBlank() -> "Ingresa un teléfono."
        telefono.any { !it.isDigit() && !it.isWhitespace() && it != '+' && it != '-' } ->
            "El teléfono solo puede tener números."
        !telefonoValido(telefono) ->
            "Revisa el teléfono: deben ser exactamente 9 dígitos (ej. 912345678)."
        else -> null
    }

    fun mensajeNombre(nombre: String): String? =
        if (nombre.isBlank()) "Ingresa el nombre." else null

    fun mensajeDireccion(direccion: String, requiere: Boolean): String? =
        if (requiere && direccion.isBlank()) "Ingresa la dirección de entrega." else null

    /**
     * Para validar mientras se escribe: no marca error si el campo aún está vacío.
     * Así el borde rojo aparece solo cuando la persona ya escribió algo incorrecto.
     */
    fun errorSiEscrito(valor: String, validador: (String) -> String?): String? =
        if (valor.isBlank()) null else validador(valor)
}
