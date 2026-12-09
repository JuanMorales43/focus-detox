package com.focusdetox.app

import android.app.NotificationManager
import android.app.NotificationManager.Policy
import android.content.Context
import android.os.Build

/**
 * La version 0.1.2 encendia su propio No molestar. Ya no se usa (el modo Trabajo de Samsung lo hace);
 * esto solo deja el No molestar como estaba si esa version lo habia encendido.
 */
object Dnd {
    private fun nm(c: Context) = c.getSystemService(NotificationManager::class.java)

    fun hasAccess(c: Context) = nm(c).isNotificationPolicyAccessGranted

    fun disable(c: Context) {
        if (!Prefs.dndOwned) return
        val nm = nm(c)
        if (nm.isNotificationPolicyAccessGranted) {
            try {
                nm.notificationPolicy = if (Build.VERSION.SDK_INT >= 30) {
                    Policy(Prefs.prevCats, Prefs.prevCallSenders, Prefs.prevMsgSenders, Prefs.prevEffects, Prefs.prevConvSenders)
                } else {
                    Policy(Prefs.prevCats, Prefs.prevCallSenders, Prefs.prevMsgSenders, Prefs.prevEffects)
                }
            } catch (_: Exception) {
            }
            try {
                val f = Prefs.prevFilter
                nm.setInterruptionFilter(
                    if (f == NotificationManager.INTERRUPTION_FILTER_UNKNOWN) NotificationManager.INTERRUPTION_FILTER_ALL else f
                )
            } catch (_: Exception) {
            }
        }
        Prefs.dndOwned = false
    }
}
