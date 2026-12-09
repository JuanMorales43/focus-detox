package com.focusdetox.app

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableIntStateOf
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

/** Toda la configuracion y el estado de la app, guardados en el telefono. */
object Prefs {
    private lateinit var sp: SharedPreferences
    /**
     * Cambia cada vez que se guarda algo. Toda lectura de un ajuste lo lee tambien, asi la
     * pantalla que muestra ese ajuste se redibuja al instante cuando cambia.
     */
    private val versionState = mutableIntStateOf(0)
    val version: Int get() = versionState.intValue

    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        versionState.intValue = versionState.intValue + 1
    }

    fun init(context: Context) {
        if (::sp.isInitialized) return
        sp = context.applicationContext.getSharedPreferences("focus_detox", Context.MODE_PRIVATE)
        sp.registerOnSharedPreferenceChangeListener(listener)
    }

    private fun <T> pref(
        get: (SharedPreferences) -> T,
        put: (SharedPreferences.Editor, T) -> Unit,
    ) = object : ReadWriteProperty<Any?, T> {
        override fun getValue(thisRef: Any?, property: KProperty<*>): T {
            versionState.intValue
            return get(sp)
        }
        override fun setValue(thisRef: Any?, property: KProperty<*>, value: T) {
            val e = sp.edit()
            put(e, value)
            e.apply()
        }
    }

    private fun bool(k: String, d: Boolean) =
        pref<Boolean>({ it.getBoolean(k, d) }, { e, v -> e.putBoolean(k, v) })

    private fun int(k: String, d: Int) =
        pref<Int>({ it.getInt(k, d) }, { e, v -> e.putInt(k, v) })

    private fun long(k: String, d: Long) =
        pref<Long>({ it.getLong(k, d) }, { e, v -> e.putLong(k, v) })

    private fun str(k: String, d: String) =
        pref<String>({ it.getString(k, d) ?: d }, { e, v -> e.putString(k, v) })

    private fun strList(k: String) = pref<List<String>>(
        { p -> (p.getString(k, "") ?: "").split("\n").filter { it.isNotBlank() } },
        { e, v -> e.putString(k, v.joinToString("\n")) },
    )

    // Modos
    var detoxMode by bool("detox_mode", false)



    var detoxApps by strList("detox_apps")

    // Pomodoro: configuracion
    // Duracion de cada bloque en segundos (maximo 90 minutos)
    var workSec by int("work_sec", 25 * 60)
    var breakSec by int("break_sec", 5 * 60)
    var autoStart by bool("auto_start", true)
    var askSamsungMode by bool("ask_samsung_mode", true)

    // Pomodoro: estado
    var phase by str("phase", "IDLE")
    var running by bool("running", false)
    var endAt by long("end_at", 0L)
    var remaining by long("remaining", 0L)
    var completed by int("completed", 0)

    // Lo que habia antes de que la app tocara la pantalla o el No molestar
    var grayOwned by bool("gray_owned", false)
    var dndOwned by bool("dnd_owned", false)
    var prevFilter by int("prev_filter", 1)
    var prevCats by int("prev_cats", 0)
    var prevCallSenders by int("prev_call", 0)
    var prevMsgSenders by int("prev_msg", 0)
    var prevEffects by int("prev_effects", 0)
    var prevConvSenders by int("prev_conv", 3)
}
