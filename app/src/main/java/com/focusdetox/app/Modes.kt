package com.focusdetox.app

import android.content.Context

/** Enciende y apaga los modos y aplica sus efectos (blanco y negro, No molestar). */
object Modes {
    fun setWork(c: Context, on: Boolean, byPomodoro: Boolean = false) {
        Prefs.workMode = on
        Prefs.workByPomodoro = on && byPomodoro
        apply(c)
    }

    fun setDetox(c: Context, on: Boolean) {
        Prefs.detoxMode = on
        apply(c)
    }

    /** Vuelve a calcular que debe estar encendido segun los modos activos. */
    fun apply(c: Context) {
        val wantGray = (Prefs.workMode && Prefs.workGrayscale) || (Prefs.detoxMode && Prefs.detoxGrayscale)
        if (wantGray) {
            if (Grayscale.set(c, true)) Prefs.grayOwned = true
        } else if (Prefs.grayOwned) {
            Grayscale.set(c, false)
            Prefs.grayOwned = false
        }

        if (Prefs.workMode && Prefs.workDnd) Dnd.enable(c) else Dnd.disable(c)

        Tiles.refresh(c)
    }
}
