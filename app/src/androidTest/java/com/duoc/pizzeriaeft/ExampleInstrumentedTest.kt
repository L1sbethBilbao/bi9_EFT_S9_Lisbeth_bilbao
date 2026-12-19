package com.duoc.pizzeriaeft

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun usa_paquete_de_la_aplicacion() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.duoc.pizzeriaeft", appContext.packageName)
    }
}
