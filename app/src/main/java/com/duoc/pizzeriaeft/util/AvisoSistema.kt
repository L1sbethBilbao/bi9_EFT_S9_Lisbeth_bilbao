package com.duoc.pizzeriaeft.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.duoc.pizzeriaeft.MainActivity
import com.duoc.pizzeriaeft.R

/**
 * Contrato para avisos del sistema (barra de notificaciones).
 * Separado del repositorio in-app para respetar SOLID.
 */
interface AvisoSistema {
    fun mostrar(titulo: String, mensaje: String)
}

class AvisoSistemaNotificacion(context: Context) : AvisoSistema {
    private val appContext = context.applicationContext
    private val canalId = "pedidos_pizzeria"
    private var contador = 1000

    init {
        val canal = NotificationChannel(
            canalId,
            "Pedidos y promociones",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Avisos automáticos de estado de pedido y promociones"
        }
        val nm = appContext.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(canal)
    }

    override fun mostrar(titulo: String, mensaje: String) {
        val intent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            appContext,
            contador,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notificacion = NotificationCompat.Builder(appContext, canalId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setStyle(NotificationCompat.BigTextStyle().bigText(mensaje))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        try {
            NotificationManagerCompat.from(appContext).notify(contador++, notificacion)
        } catch (_: SecurityException) {
            // Sin permiso POST_NOTIFICATIONS en Android 13+: el aviso in-app sigue activo.
        }
    }
}
