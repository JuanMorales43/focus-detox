package com.focusdetox.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

object Notifs {
    const val CH_TIMER = "timer"
    const val CH_ALERT = "alert_v1"
    const val ID_TIMER = 1
    const val ID_ALERT = 2

    fun createChannels(c: Context) {
        val nm = c.getSystemService(NotificationManager::class.java)
        val timer = NotificationChannel(CH_TIMER, "Temporizador en curso", NotificationManager.IMPORTANCE_LOW).apply {
            setShowBadge(false)
        }
        val alert = NotificationChannel(CH_ALERT, "Fin de cada bloque", NotificationManager.IMPORTANCE_HIGH).apply {
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 400, 200, 400)
        }
        nm.createNotificationChannels(listOf(timer, alert))
    }
}
