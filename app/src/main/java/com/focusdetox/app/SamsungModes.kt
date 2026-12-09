package com.focusdetox.app

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings

/**
 * Samsung no permite que otras apps enciendan sus modos, asi que solo abrimos la pantalla de
 * "Modos y rutinas" para que el usuario active el modo Trabajo con un toque.
 */
object SamsungModes {
    private const val PKG = "com.samsung.android.app.routines"

    fun open(c: Context) {
        val candidates = listOfNotNull(
            c.packageManager.getLaunchIntentForPackage(PKG),
            Intent().setComponent(ComponentName(PKG, "$PKG.ui.main.RoutineMainActivity")),
            Intent("com.samsung.android.app.routines.action.MODES"),
            Intent(Settings.ACTION_SETTINGS),
        )
        for (i in candidates) {
            try {
                c.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return
            } catch (_: Exception) {
            }
        }
    }
}
