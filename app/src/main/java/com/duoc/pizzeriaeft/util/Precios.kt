package com.duoc.pizzeriaeft.util

/**
 * Precio según tamaño. La mediana usa el precio base de la pizza;
 * personal es más barata y familiar más cara.
 */
object Precios {
    fun porTamano(precioBase: Int, tamano: String): Int = when (tamano) {
        "Personal" -> (precioBase * 0.75).toInt()
        "Familiar" -> (precioBase * 1.35).toInt()
        else -> precioBase // Mediana
    }

    fun textoLista(precioBase: Int): String {
        val personal = porTamano(precioBase, "Personal")
        val mediana = porTamano(precioBase, "Mediana")
        val familiar = porTamano(precioBase, "Familiar")
        return "Personal $$personal · Mediana $$mediana · Familiar $$familiar"
    }
}

/** Ingredientes extras disponibles al armar el pedido. */
object ExtrasDisponibles {
    data class Extra(val nombre: String, val precio: Int)

    val lista = listOf(
        Extra("Queso extra", 800),
        Extra("Aceitunas", 500),
        Extra("Champiñones", 600),
        Extra("Jamón", 700),
        Extra("Orégano extra", 200)
    )

    fun precioDe(nombres: List<String>): Int =
        lista.filter { it.nombre in nombres }.sumOf { it.precio }
}
