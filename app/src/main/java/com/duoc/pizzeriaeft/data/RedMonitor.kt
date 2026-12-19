package com.duoc.pizzeriaeft.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Observa la red real con [ConnectivityManager.NetworkCallback]
 * (válido en Android 8+; no usa receivers obsoletos del manifest).
 */
class RedMonitor(context: Context) {
    private val appContext = context.applicationContext
    private val cm = appContext.getSystemService(ConnectivityManager::class.java)

    private val _conectado = MutableStateFlow(hayRed())
    val conectado: StateFlow<Boolean> = _conectado.asStateFlow()

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _conectado.value = true
        }

        override fun onLost(network: Network) {
            _conectado.value = hayRed()
        }

        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) {
            _conectado.value = networkCapabilities.hasCapability(
                NetworkCapabilities.NET_CAPABILITY_INTERNET
            )
        }
    }

    private var registrado = false

    fun iniciar() {
        if (registrado) return
        cm.registerDefaultNetworkCallback(callback)
        _conectado.value = hayRed()
        registrado = true
    }

    fun detener() {
        if (!registrado) return
        runCatching { cm.unregisterNetworkCallback(callback) }
        registrado = false
    }

    private fun hayRed(): Boolean {
        val red = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(red) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
