package com.personal.hush

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return

        val store = SessionStore(context)
        if (store.isSessionActive()) {
            try {
                FocusService.resume(context)
            } catch (_: Exception) {
                // Failsafe: if the OS blocks background service start, keep SessionStore accurate;
                // Accessibility/Hub checks will still honor endTimeMillis and auto-expire.
            }
        } else if (store.hasExpiredSessionNeedingCleanup()) {
            DndController(context).restorePreviousDnd()
            store.clearSession()
            FocusService.syncFromStore(context)
        }
    }
}
