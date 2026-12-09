package com.focusdetox.app

import android.content.Context

/** Enciende y apaga el modo detox. */
object Modes {
    fun setDetox(c: Context, on: Boolean) {
        Prefs.detoxMode = on
        apply(c)
    }

    /** Vuelve a calcular que debe estar encendido segun los modos activos. */
    fun apply(c: Context) {
        // Versiones anteriores ponian la pantalla en blanco y negro: si quedo asi, se restaura.
        if (Prefs.grayOwned) {
            Grayscale.set(c, false)
            Prefs.grayOwned = false
        }

        // Versiones anteriores manejaban el No molestar: si quedo encendido por la app, se restaura.
        Dnd.disable(c)

        Tiles.refresh(c)
    }
}
