package com.focusdetox.app

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlin.math.max

enum class Phase(val label: String) {
    IDLE("Listo para empezar"),
    WORK("Trabajo"),
    SHORT_BREAK("Descanso corto"),
    LONG_BREAK("Descanso largo"),
}

object Pomodoro {
    const val ACTION_ALARM = "com.focusdetox.app.ALARM"
    const val ACTION_PAUSE = "com.focusdetox.app.PAUSE"
    const val ACTION_RESUME = "com.focusdetox.app.RESUME"
    const val ACTION_SKIP = "com.focusdetox.app.SKIP"
    const val ACTION_STOP = "com.focusdetox.app.STOP"

    val phase: Phase
        get() = runCatching { Phase.valueOf(Prefs.phase) }.getOrDefault(Phase.IDLE)

    fun isBreak() = phase == Phase.SHORT_BREAK || phase == Phase.LONG_BREAK

    fun durationMs(p: Phase): Long = 60_000L * when (p) {
        Phase.WORK, Phase.IDLE -> Prefs.workMin
        Phase.SHORT_BREAK -> Prefs.shortMin
        Phase.LONG_BREAK -> Prefs.longMin
    }

    fun remainingMs(now: Long = System.currentTimeMillis()): Long = when {
        phase == Phase.IDLE -> durationMs(Phase.WORK)
        Prefs.running -> max(0L, Prefs.endAt - now)
        else -> Prefs.remaining
    }

    fun startOrResume(c: Context) {
        when {
            phase == Phase.IDLE -> startPhase(c, Phase.WORK)
            !Prefs.running -> resume(c)
        }
    }

    private fun startPhase(c: Context, p: Phase) {
        Prefs.phase = p.name
        Prefs.endAt = System.currentTimeMillis() + durationMs(p)
        Prefs.running = true
        schedule(c)
        showOngoing(c)
        if (p == Phase.WORK && Prefs.linkWork && !Prefs.workMode) {
            Modes.setWork(c, true, byPomodoro = true)
        }
    }

    fun pause(c: Context) {
        if (!Prefs.running) return
        Prefs.remaining = max(0L, Prefs.endAt - System.currentTimeMillis())
        Prefs.running = false
        cancelAlarm(c)
        showOngoing(c)
    }

    fun resume(c: Context) {
        if (Prefs.running || phase == Phase.IDLE) return
        Prefs.endAt = System.currentTimeMillis() + Prefs.remaining
        Prefs.running = true
        schedule(c)
        showOngoing(c)
    }

    fun stop(c: Context) {
        cancelAlarm(c)
        Prefs.phase = Phase.IDLE.name
        Prefs.running = false
        Prefs.completed = 0
        c.getSystemService(NotificationManager::class.java).cancel(Notifs.ID_TIMER)
        if (Prefs.workByPomodoro && Prefs.workMode) Modes.setWork(c, false)
    }

    fun skip(c: Context) {
        if (phase == Phase.IDLE) return
        cancelAlarm(c)
        advance(c, alert = false)
    }

    fun onAlarm(c: Context) {
        if (!Prefs.running) return
        if (System.currentTimeMillis() < Prefs.endAt - 1500) {
            schedule(c)
            return
        }
        advance(c, alert = true)
    }

    fun onBoot(c: Context) {
        if (phase == Phase.IDLE) return
        if (Prefs.running) schedule(c)
        showOngoing(c)
    }

    private fun advance(c: Context, alert: Boolean) {
        val current = phase
        val next = if (current == Phase.WORK) {
            Prefs.completed = Prefs.completed + 1
            if (Prefs.completed % max(1, Prefs.cycles) == 0) Phase.LONG_BREAK else Phase.SHORT_BREAK
        } else {
            Phase.WORK
        }
        if (alert) alert(c, current, next)
        if (Prefs.autoStart) {
            startPhase(c, next)
        } else {
            Prefs.phase = next.name
            Prefs.running = false
            Prefs.remaining = durationMs(next)
            showOngoing(c)
        }
    }

    // --- Alarmas -------------------------------------------------------------

    private fun alarmIntent(c: Context) = PendingIntent.getBroadcast(
        c, 10,
        Intent(c, PomodoroReceiver::class.java).setAction(ACTION_ALARM),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private fun schedule(c: Context) {
        val am = c.getSystemService(AlarmManager::class.java)
        val pi = alarmIntent(c)
        try {
            if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, Prefs.endAt, pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, Prefs.endAt, pi)
            }
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, Prefs.endAt, pi)
        }
    }

    private fun cancelAlarm(c: Context) {
        c.getSystemService(AlarmManager::class.java).cancel(alarmIntent(c))
    }

    // --- Notificaciones ------------------------------------------------------

    private fun openApp(c: Context) = PendingIntent.getActivity(
        c, 0,
        Intent(c, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
        PendingIntent.FLAG_IMMUTABLE,
    )

    private fun action(c: Context, title: String, act: String, code: Int): Notification.Action {
        val pi = PendingIntent.getBroadcast(
            c, code,
            Intent(c, PomodoroReceiver::class.java).setAction(act),
            PendingIntent.FLAG_IMMUTABLE,
        )
        return Notification.Action.Builder(Icon.createWithResource(c, R.drawable.ic_timer), title, pi).build()
    }

    fun format(ms: Long): String {
        val totalSec = (ms + 999) / 1000
        return "%02d:%02d".format(totalSec / 60, totalSec % 60)
    }

    fun showOngoing(c: Context) {
        if (phase == Phase.IDLE) return
        val b = Notification.Builder(c, Notifs.CH_TIMER)
            .setSmallIcon(R.drawable.ic_timer)
            .setContentTitle("Pomodoro: ${phase.label}")
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openApp(c))
        if (Prefs.running) {
            b.setUsesChronometer(true)
                .setChronometerCountDown(true)
                .setWhen(Prefs.endAt)
                .setShowWhen(true)
                .setContentText("En curso")
                .addAction(action(c, "Pausar", ACTION_PAUSE, 1))
        } else {
            b.setShowWhen(false)
                .setContentText("En pausa. Quedan ${format(Prefs.remaining)}")
                .addAction(action(c, if (Prefs.remaining == durationMs(phase)) "Empezar" else "Reanudar", ACTION_RESUME, 2))
        }
        b.addAction(action(c, "Saltar", ACTION_SKIP, 3))
        b.addAction(action(c, "Detener", ACTION_STOP, 4))
        c.getSystemService(NotificationManager::class.java).notify(Notifs.ID_TIMER, b.build())
    }

    private fun alert(c: Context, finished: Phase, next: Phase) {
        val text = if (finished == Phase.WORK) {
            "Terminaste un bloque de trabajo. Ahora: ${next.label.lowercase()}."
        } else {
            "Se acabo el descanso. De vuelta al trabajo."
        }
        val n = Notification.Builder(c, Notifs.CH_ALERT)
            .setSmallIcon(R.drawable.ic_timer)
            .setContentTitle("Pomodoro")
            .setContentText(text)
            .setCategory(Notification.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(openApp(c))
            .build()
        c.getSystemService(NotificationManager::class.java).notify(Notifs.ID_ALERT, n)
        vibrate(c)
    }

    private fun vibrate(c: Context) {
        try {
            val v: Vibrator = if (Build.VERSION.SDK_INT >= 31) {
                c.getSystemService(VibratorManager::class.java).defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                c.getSystemService(Vibrator::class.java)
            }
            val effect = VibrationEffect.createWaveform(longArrayOf(0, 500, 250, 500, 250, 500), -1)
            val attrs = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build()
            @Suppress("DEPRECATION")
            v.vibrate(effect, attrs)
        } catch (_: Exception) {
        }
    }
}
