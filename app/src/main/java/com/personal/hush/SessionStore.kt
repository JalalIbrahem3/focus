package com.personal.hush

import android.content.Context
import androidx.core.content.edit

class SessionStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun startSession(durationMinutes: Int): Long {
        val safeMinutes = durationMinutes.coerceAtLeast(1)
        val endTimeMillis = System.currentTimeMillis() + safeMinutes * 60_000L
        prefs.edit(commit = true) {
            putLong(KEY_END_TIME_MILLIS, endTimeMillis)
            putBoolean(KEY_SESSION_ACTIVE, true)
        }
        return endTimeMillis
    }

    fun getEndTimeMillis(): Long {
        return prefs.getLong(KEY_END_TIME_MILLIS, 0L)
    }

    fun remainingMillis(): Long {
        if (!prefs.getBoolean(KEY_SESSION_ACTIVE, false)) return 0L
        return (getEndTimeMillis() - System.currentTimeMillis()).coerceAtLeast(0L)
    }

    fun isSessionActive(): Boolean {
        return prefs.getBoolean(KEY_SESSION_ACTIVE, false) &&
            getEndTimeMillis() > System.currentTimeMillis()
    }

    fun hasExpiredSessionNeedingCleanup(): Boolean {
        return prefs.getBoolean(KEY_SESSION_ACTIVE, false) &&
            getEndTimeMillis() <= System.currentTimeMillis()
    }

    fun clearSession() {
        prefs.edit(commit = true) {
            putLong(KEY_END_TIME_MILLIS, 0L)
            putBoolean(KEY_SESSION_ACTIVE, false)
        }
    }

    fun savePreviousDndFilter(filter: Int) {
        if (prefs.contains(KEY_PREVIOUS_DND_FILTER)) return
        prefs.edit(commit = true) {
            putInt(KEY_PREVIOUS_DND_FILTER, filter)
        }
    }

    fun getPreviousDndFilter(): Int {
        return prefs.getInt(KEY_PREVIOUS_DND_FILTER, UNKNOWN_DND_FILTER)
    }

    fun clearPreviousDndFilter() {
        prefs.edit(commit = true) {
            remove(KEY_PREVIOUS_DND_FILTER)
        }
    }

    companion object {
        const val UNKNOWN_DND_FILTER = -1
        private const val PREFS_NAME = "hush_session_prefs"
        private const val KEY_END_TIME_MILLIS = "end_time_millis"
        private const val KEY_SESSION_ACTIVE = "session_active"
        private const val KEY_PREVIOUS_DND_FILTER = "previous_dnd_filter"
    }
}
