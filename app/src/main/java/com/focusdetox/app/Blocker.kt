package com.focusdetox.app

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent

object Blocker {
    fun shouldBlock(pkg: String): Boolean {
        if (pkg !in Prefs.blockedApps) return false
        val work = Prefs.workMode && Prefs.workBlockApps && !(Prefs.unblockOnBreak && Pomodoro.isBreak())
        val detox = Prefs.detoxMode && Prefs.detoxBlockApps
        return work || detox
    }

    fun isServiceEnabled(c: Context): Boolean {
        val enabled = Settings.Secure.getString(c.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?: return false
        val me = ComponentName(c, BlockerService::class.java)
        return enabled.split(':').any { ComponentName.unflattenFromString(it) == me }
    }
}

/** Detecta que app se abre y, si esta bloqueada, manda al inicio y muestra un aviso. */
class BlockerService : AccessibilityService() {
    private var lastPkg = ""
    private var lastAt = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        Prefs.init(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName) return
        if (!Blocker.shouldBlock(pkg)) return
        val now = SystemClock.elapsedRealtime()
        if (pkg == lastPkg && now - lastAt < 1000) return
        lastPkg = pkg
        lastAt = now
        performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME)
        try {
            startActivity(
                Intent(this, BlockedActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    .putExtra(BlockedActivity.EXTRA_PKG, pkg)
            )
        } catch (_: Exception) {
        }
    }

    override fun onInterrupt() {}
}
