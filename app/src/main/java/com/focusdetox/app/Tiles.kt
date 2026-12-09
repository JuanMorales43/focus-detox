package com.focusdetox.app

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

/** Botones en el panel rapido (deslizando desde arriba) para encender los modos. */
object Tiles {
    fun refresh(c: Context) {
        try {
            TileService.requestListeningState(c, ComponentName(c, WorkTile::class.java))
            TileService.requestListeningState(c, ComponentName(c, DetoxTile::class.java))
        } catch (_: Exception) {
        }
    }
}

abstract class ModeTile : TileService() {
    abstract fun isOn(): Boolean
    abstract fun toggle()

    override fun onStartListening() {
        super.onStartListening()
        update()
    }

    override fun onClick() {
        super.onClick()
        toggle()
        update()
    }

    private fun update() {
        val t = qsTile ?: return
        t.state = if (isOn()) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        t.updateTile()
    }
}

class WorkTile : ModeTile() {
    override fun isOn() = Prefs.workMode
    override fun toggle() = Modes.setWork(this, !Prefs.workMode)
}

class DetoxTile : ModeTile() {
    override fun isOn() = Prefs.detoxMode

    override fun toggle() {
        val on = !Prefs.detoxMode
        Modes.setDetox(this, on)
        if (on) {
            val home = Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_HOME)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                if (Build.VERSION.SDK_INT >= 34) {
                    startActivityAndCollapse(
                        PendingIntent.getActivity(this, 0, home, PendingIntent.FLAG_IMMUTABLE)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    startActivityAndCollapse(home)
                }
            } catch (_: Exception) {
            }
        }
    }
}
