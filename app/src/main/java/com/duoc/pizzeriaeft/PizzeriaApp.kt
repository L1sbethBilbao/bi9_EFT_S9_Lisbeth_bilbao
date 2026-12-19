package com.duoc.pizzeriaeft

import android.app.Application
import com.duoc.pizzeriaeft.data.AppContainer

class PizzeriaApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // Escucha cambios reales de red durante toda la vida de la app.
        container.redMonitor.iniciar()
    }
}
