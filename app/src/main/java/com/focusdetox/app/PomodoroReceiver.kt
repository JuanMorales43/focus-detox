package com.focusdetox.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class PomodoroReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, intent: Intent) {
        Prefs.init(c)
        when (intent.action) {
            Pomodoro.ACTION_ALARM -> Pomodoro.onAlarm(c)
            Pomodoro.ACTION_PAUSE -> Pomodoro.pause(c)
            Pomodoro.ACTION_RESUME -> Pomodoro.resume(c)
            Pomodoro.ACTION_SKIP -> Pomodoro.skip(c)
            Pomodoro.ACTION_STOP -> Pomodoro.stop(c)
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED -> {
                Pomodoro.onBoot(c)
                Modes.apply(c)
            }
        }
    }
}
