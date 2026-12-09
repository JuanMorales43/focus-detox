package com.focusdetox.app

import android.content.Context

/** Enciende y apaga los modos y aplica sus efectos (blanco y negro, No molestar). */
object Modes {
    fun setWork(c: Context, on: Boolean) {
        Prefs.workMode = on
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

        // Versiones anteriores manejaban el No molestar: si quedo encendido por la app, se restaura.
        Dnd.disable(c)

        Tiles.refresh(c)
    }
}
