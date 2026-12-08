package com.personal.hush

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import java.lang.ref.WeakReference

class NotifBlockerService : NotificationListenerService() {

    private lateinit var sessionStore: SessionStore

    override fun onCreate() {
        super.onCreate()
        sessionStore = SessionStore(this)
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        instanceRef = WeakReference(this)
        sweepBlockedNotifications()
    }

    override fun onListenerDisconnected() {
        if (instanceRef?.get() === this) {
            instanceRef = null
        }
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val notification = sbn ?: return
        if (!::sessionStore.isInitialized) {
            sessionStore = SessionStore(this)
        }

        if (!sessionStore.isSessionActive()) {
            if (sessionStore.hasExpiredSessionNeedingCleanup()) {
                DndController(this).restorePreviousDnd()
                sessionStore.clearSession()
                FocusService.syncFromStore(this)
            }
            return
        }

        if (AllowedApps.isAllowed(notification.packageName)) return

        try {
            cancelNotification(notification.key)
        } catch (_: Exception) {
            // Ignore if listener is disconnecting
        }
    }

    fun sweepBlockedNotifications() {
        if (!::sessionStore.isInitialized) {
            sessionStore = SessionStore(this)
        }
        if (!sessionStore.isSessionActive()) return

        val currentNotifications = try {
            activeNotifications
        } catch (_: Exception) {
            null
        } ?: return

        for (sbn in currentNotifications) {
            if (!AllowedApps.isAllowed(sbn.packageName)) {
                try {
                    cancelNotification(sbn.key)
                } catch (_: Exception) {
                    // Ignore individual failures
                }
            }
        }
    }

    companion object {
        @Volatile
        private var instanceRef: WeakReference<NotifBlockerService>? = null

        fun sweepActiveNotifications() {
            instanceRef?.get()?.sweepBlockedNotifications()
        }
    }
}
