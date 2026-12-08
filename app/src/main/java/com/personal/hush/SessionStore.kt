package com.personal.hush

import android.content.Context

class SessionStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isSessionActive(): Boolean {
        return prefs.getLong(KEY_END_TIME_MILLIS, 0L) > System.currentTimeMillis()
    }

    companion object {
        private const val PREFS_NAME = "hush_session_prefs"
        private const val KEY_END_TIME_MILLIS = "end_time_millis"
    }
}
