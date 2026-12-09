package com.focusdetox.app

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

/** Toda la configuracion y el estado de la app, guardados en el telefono. */
object Prefs {
    private lateinit var sp: SharedPreferences
    private val _version = MutableStateFlow(0)

    /** Cambia cada vez que se guarda algo; la interfaz lo observa para refrescarse. */
    val version: StateFlow<Int> = _version

    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        _version.value = _version.value + 1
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
        override fun getValue(thisRef: Any?, property: KProperty<*>): T = get(sp)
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
    var workMode by bool("work_mode", false)
    var workByPomodoro by bool("work_by_pomodoro", false)
    var detoxMode by bool("detox_mode", false)

    // Que hace el modo trabajo
    var workGrayscale by bool("work_gray", true)
    var workDnd by bool("work_dnd", true)
    var workBlockApps by bool("work_block", true)
    var unblockOnBreak by bool("unblock_break", true)
    var allowRepeatCallers by bool("repeat_callers", true)

    // Que hace el modo detox
    var detoxGrayscale by bool("detox_gray", true)
    var detoxBlockApps by bool("detox_block", false)

    var blockedApps by strList("blocked_apps")
    var detoxApps by strList("detox_apps")

    // Pomodoro: configuracion
    var workMin by int("work_min", 25)
    var shortMin by int("short_min", 5)
    var longMin by int("long_min", 15)
    var cycles by int("cycles", 4)
    var autoStart by bool("auto_start", true)
    var linkWork by bool("link_work", true)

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
