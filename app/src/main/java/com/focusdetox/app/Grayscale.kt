package com.focusdetox.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings

/** Pantalla en blanco y negro (la misma "Correccion de color" de Samsung). */
object Grayscale {
    private const val ENABLED = "accessibility_display_daltonizer_enabled"
    private const val MODE = "accessibility_display_daltonizer"
    private const val MONOCHROME = 0

    fun hasPermission(c: Context) =
        c.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED

    fun set(c: Context, on: Boolean): Boolean {
        if (!hasPermission(c)) return false
        return try {
            val cr = c.contentResolver
            if (on) Settings.Secure.putInt(cr, MODE, MONOCHROME)
            Settings.Secure.putInt(cr, ENABLED, if (on) 1 else 0)
            true
        } catch (e: SecurityException) {
            false
        }
    }
}
