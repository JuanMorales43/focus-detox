package com.focusdetox.app

import android.app.NotificationManager
import android.app.NotificationManager.Policy
import android.content.Context
import android.os.Build

/**
 * No molestar propio: silencia todo excepto llamadas y mensajes de contactos favoritos,
 * conversaciones marcadas como prioritarias y alarmas (incluida la del pomodoro).
 */
object Dnd {
    private fun nm(c: Context) = c.getSystemService(NotificationManager::class.java)

    fun hasAccess(c: Context) = nm(c).isNotificationPolicyAccessGranted

    private fun buildPolicy(): Policy {
        var cats = Policy.PRIORITY_CATEGORY_CALLS or
            Policy.PRIORITY_CATEGORY_MESSAGES or
            Policy.PRIORITY_CATEGORY_ALARMS
        if (Prefs.allowRepeatCallers) cats = cats or Policy.PRIORITY_CATEGORY_REPEAT_CALLERS
        val effects = Policy.SUPPRESSED_EFFECT_FULL_SCREEN_INTENT or
            Policy.SUPPRESSED_EFFECT_LIGHTS or
            Policy.SUPPRESSED_EFFECT_PEEK or
            Policy.SUPPRESSED_EFFECT_BADGE or
            Policy.SUPPRESSED_EFFECT_AMBIENT
        return if (Build.VERSION.SDK_INT >= 30) {
            cats = cats or Policy.PRIORITY_CATEGORY_CONVERSATIONS
            Policy(
                cats,
                Policy.PRIORITY_SENDERS_STARRED,
                Policy.PRIORITY_SENDERS_STARRED,
                effects,
                Policy.CONVERSATION_SENDERS_IMPORTANT,
            )
        } else {
            Policy(cats, Policy.PRIORITY_SENDERS_STARRED, Policy.PRIORITY_SENDERS_STARRED, effects)
        }
    }

    fun enable(c: Context): Boolean {
        val nm = nm(c)
        if (!nm.isNotificationPolicyAccessGranted) return false
        try {
            if (!Prefs.dndOwned) {
                Prefs.prevFilter = nm.currentInterruptionFilter
                val p = nm.notificationPolicy
                Prefs.prevCats = p.priorityCategories
                Prefs.prevCallSenders = p.priorityCallSenders
                Prefs.prevMsgSenders = p.priorityMessageSenders
                Prefs.prevEffects = p.suppressedVisualEffects
                if (Build.VERSION.SDK_INT >= 30) Prefs.prevConvSenders = p.priorityConversationSenders
                Prefs.dndOwned = true
            }
            nm.notificationPolicy = buildPolicy()
            nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
            return true
        } catch (e: Exception) {
            return false
        }
    }

    fun disable(c: Context) {
        if (!Prefs.dndOwned) return
        val nm = nm(c)
        if (nm.isNotificationPolicyAccessGranted) {
            try {
                nm.notificationPolicy = if (Build.VERSION.SDK_INT >= 30) {
                    Policy(Prefs.prevCats, Prefs.prevCallSenders, Prefs.prevMsgSenders, Prefs.prevEffects, Prefs.prevConvSenders)
                } else {
                    Policy(Prefs.prevCats, Prefs.prevCallSenders, Prefs.prevMsgSenders, Prefs.prevEffects)
                }
            } catch (_: Exception) {
            }
            try {
                val f = Prefs.prevFilter
                nm.setInterruptionFilter(
                    if (f == NotificationManager.INTERRUPTION_FILTER_UNKNOWN) NotificationManager.INTERRUPTION_FILTER_ALL else f
                )
            } catch (_: Exception) {
            }
        }
        Prefs.dndOwned = false
    }
}
