package com.personal.hush

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent

class BlockerAccessibilityService : AccessibilityService() {

    private lateinit var sessionStore: SessionStore
    private var lastBounceElapsedMs: Long = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        sessionStore = SessionStore(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val packageName = event.packageName?.toString() ?: return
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

        if (AllowedApps.isAllowed(packageName)) return

        val now = SystemClock.elapsedRealtime()
        if (now - lastBounceElapsedMs < BOUNCE_COOLDOWN_MS) return
        lastBounceElapsedMs = now

        val hubIntent = Intent(this, FocusHubActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

        try {
            startActivity(hubIntent)
        } catch (_: Exception) {
            performGlobalAction(GLOBAL_ACTION_HOME)
        }
    }

    override fun onInterrupt() {
        // No-op
    }

    companion object {
        private const val BOUNCE_COOLDOWN_MS = 150L
    }
}
