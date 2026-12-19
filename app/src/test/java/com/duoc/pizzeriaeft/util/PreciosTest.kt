package com.duoc.pizzeriaeft.util

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Valida que tamaños, extras y totales se calculen bien.
 */
class PreciosTest {

    @Test
    fun margarita_porTamano() {
        val base = 7990
        assertEquals(5992, Precios.porTamano(base, "Personal")) // 7990 * 0.75
        assertEquals(7990, Precios.porTamano(base, "Mediana"))
        assertEquals(10786, Precios.porTamano(base, "Familiar")) // 7990 * 1.35
    }

    @Test
    fun pepperoni_porTamano() {
        val base = 8990
        assertEquals(6742, Precios.porTamano(base, "Personal"))
        assertEquals(8990, Precios.porTamano(base, "Mediana"))
        assertEquals(12136, Precios.porTamano(base, "Familiar"))
    }

    @Test
    fun suma_extras_individuales() {
        assertEquals(800, ExtrasDisponibles.precioDe(listOf("Queso extra")))
        assertEquals(500, ExtrasDisponibles.precioDe(listOf("Aceitunas")))
        assertEquals(600, ExtrasDisponibles.precioDe(listOf("Champiñones")))
        assertEquals(700, ExtrasDisponibles.precioDe(listOf("Jamón")))
        assertEquals(200, ExtrasDisponibles.precioDe(listOf("Orégano extra")))
    }

    @Test
    fun suma_varios_extras() {
        assertEquals(
            1500,
            ExtrasDisponibles.precioDe(listOf("Queso extra", "Aceitunas", "Orégano extra"))
        )
        assertEquals(
            1400,
            ExtrasDisponibles.precioDe(listOf("Champiñones", "Queso extra"))
        )
    }

    @Test
    fun total_pizza_mas_extras_como_en_carrito() {
        // Caso captura: Margarita Mediana + Champiñones + Queso extra = 9390
        val pizza = Precios.porTamano(7990, "Mediana")
        val extras = ExtrasDisponibles.precioDe(listOf("Champiñones", "Queso extra"))
        assertEquals(7990, pizza)
        assertEquals(1400, extras)
        assertEquals(9390, pizza + extras)
    }

    @Test
    fun total_pedido_varios_items() {
        val item1 = Precios.porTamano(7990, "Mediana") +
            ExtrasDisponibles.precioDe(listOf("Queso extra")) // 7990 + 800 = 8790
        val item2 = Precios.porTamano(8990, "Personal") // 6742
        assertEquals(8790, item1)
        assertEquals(6742, item2)
        assertEquals(15532, item1 + item2)
    }

    @Test
    fun extras_desconocidos_no_suman() {
        assertEquals(0, ExtrasDisponibles.precioDe(listOf("Piña inventada")))
        assertEquals(
            800,
            ExtrasDisponibles.precioDe(listOf("Queso extra", "Piña inventada"))
        )
    }
}
