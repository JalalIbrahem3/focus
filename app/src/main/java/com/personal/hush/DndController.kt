package com.personal.hush

import android.app.NotificationManager
import android.content.Context

class DndController(private val context: Context) {

    private val sessionStore = SessionStore(context)

    fun enableFocusDnd() {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (!manager.isNotificationPolicyAccessGranted) return

        sessionStore.savePreviousDndFilter(manager.currentInterruptionFilter)

        val focusPolicy = NotificationManager.Policy(
            NotificationManager.Policy.PRIORITY_CATEGORY_CALLS or
                NotificationManager.Policy.PRIORITY_CATEGORY_MESSAGES or
                NotificationManager.Policy.PRIORITY_CATEGORY_ALARMS,
            NotificationManager.Policy.PRIORITY_SENDERS_ANY,
            NotificationManager.Policy.PRIORITY_SENDERS_ANY,
        )
        try {
            manager.notificationPolicy = focusPolicy
            manager.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
        } catch (_: SecurityException) {
            // Permission may have been revoked externally
        }
    }

    fun restorePreviousDnd() {
        val previousFilter = sessionStore.getPreviousDndFilter()
        if (previousFilter == SessionStore.UNKNOWN_DND_FILTER) return

        val manager = context.getSystemService(NotificationManager::class.java)
        if (manager == null || !manager.isNotificationPolicyAccessGranted) {
            sessionStore.clearPreviousDndFilter()
            return
        }

        try {
            manager.setInterruptionFilter(previousFilter)
        } catch (_: SecurityException) {
            // Permission may have been revoked externally
        } finally {
            sessionStore.clearPreviousDndFilter()
        }
    }
}
