package com.personal.hush

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

class FocusService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var timerJob: Job? = null
    private lateinit var sessionStore: SessionStore
    private lateinit var dndController: DndController
    private var lastNotifiedSecond: Long = -1L

    override fun onCreate() {
        super.onCreate()
        isServiceRunning = true
        sessionStore = SessionStore(this)
        dndController = DndController(this)
        createNotificationChannel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                endSessionAndStop()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                val alreadyStored = intent.getBooleanExtra(EXTRA_ALREADY_STORED, false)
                if (!alreadyStored || !sessionStore.isSessionActive()) {
                    val durationMinutes = intent.getIntExtra(EXTRA_DURATION_MINUTES, DEFAULT_DURATION_MINUTES)
                    sessionStore.startSession(durationMinutes)
                }
                startForegroundWithType(buildNotification(formatRemaining(sessionStore.remainingMillis())))
                dndController.enableFocusDnd()
                NotifBlockerService.sweepActiveNotifications()
                beginCountdownLoop()
                return START_STICKY
            }
            ACTION_RESUME, null -> {
                startForegroundWithType(buildNotification(formatRemaining(sessionStore.remainingMillis())))
                if (sessionStore.isSessionActive()) {
                    dndController.enableFocusDnd()
                    NotifBlockerService.sweepActiveNotifications()
                    beginCountdownLoop()
                    return START_STICKY
                } else {
                    endSessionAndStop()
                    return START_NOT_STICKY
                }
            }
            else -> {
                startForegroundWithType(buildNotification(formatRemaining(sessionStore.remainingMillis())))
                if (sessionStore.isSessionActive()) {
                    beginCountdownLoop()
                    return START_STICKY
                } else {
                    endSessionAndStop()
                    return START_NOT_STICKY
                }
            }
        }
    }

    override fun onDestroy() {
        isServiceRunning = false
        timerJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startForegroundWithType(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun beginCountdownLoop() {
        timerJob?.cancel()
        lastNotifiedSecond = -1L
        _isSessionActive.value = true

        timerJob = serviceScope.launch {
            while (isActive) {
                val remaining = sessionStore.remainingMillis()
                _remainingMillis.value = remaining

                if (remaining <= 0L) {
                    endSessionAndStop()
                    break
                }

                val ceilSeconds = (remaining + 999L) / 1000L
                if (ceilSeconds != lastNotifiedSecond) {
                    lastNotifiedSecond = ceilSeconds
                    updateNotification(formatRemaining(remaining))
                }

                delay(TICK_INTERVAL_MS)
            }
        }
    }

    private fun endSessionAndStop() {
        timerJob?.cancel()
        dndController.restorePreviousDnd()
        sessionStore.clearSession()
        _remainingMillis.value = 0L
        _isSessionActive.value = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createNotificationChannel() {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notif_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = getString(R.string.notif_channel_desc)
            setShowBadge(false)
            enableLights(false)
            enableVibration(false)
            setSound(null, null)
        }
        manager.createNotificationChannel(channel)
    }

    private fun updateNotification(formattedRemaining: String) {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        manager.notify(NOTIFICATION_ID, buildNotification(formattedRemaining))
    }

    private fun buildNotification(formattedRemaining: String): Notification {
        val launchIntent = Intent(this, FocusHubActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_hush_notif)
            .setContentTitle(getString(R.string.notif_session_title))
            .setContentText(getString(R.string.notif_session_text, formattedRemaining))
            .setOngoing(true)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(pendingIntent)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "hush_focus_session"
        private const val NOTIFICATION_ID = 1001
        private const val DEFAULT_DURATION_MINUTES = 25
        private const val TICK_INTERVAL_MS = 500L

        const val ACTION_START = "com.personal.hush.action.START"
        const val ACTION_RESUME = "com.personal.hush.action.RESUME"
        const val ACTION_STOP = "com.personal.hush.action.STOP"
        const val EXTRA_DURATION_MINUTES = "duration_minutes"
        private const val EXTRA_ALREADY_STORED = "already_stored"

        @Volatile
        private var isServiceRunning = false

        private val _isSessionActive = MutableStateFlow(false)
        val isSessionActive: StateFlow<Boolean> = _isSessionActive.asStateFlow()

        private val _remainingMillis = MutableStateFlow(0L)
        val remainingMillis: StateFlow<Long> = _remainingMillis.asStateFlow()

        fun syncFromStore(context: Context) {
            val store = SessionStore(context)
            val active = store.isSessionActive()
            _isSessionActive.value = active
            _remainingMillis.value = if (active) store.remainingMillis() else 0L
        }

        fun start(context: Context, durationMinutes: Int) {
            val store = SessionStore(context)
            store.startSession(durationMinutes)
            syncFromStore(context)
            val intent = Intent(context, FocusService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_DURATION_MINUTES, durationMinutes)
                putExtra(EXTRA_ALREADY_STORED, true)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun resume(context: Context) {
            val store = SessionStore(context)
            if (!store.isSessionActive()) {
                if (store.hasExpiredSessionNeedingCleanup()) {
                    DndController(context).restorePreviousDnd()
                    store.clearSession()
                }
                syncFromStore(context)
                return
            }
            syncFromStore(context)
            if (isServiceRunning) return
            val intent = Intent(context, FocusService::class.java).apply {
                action = ACTION_RESUME
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, FocusService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
            DndController(context).restorePreviousDnd()
            SessionStore(context).clearSession()
            _remainingMillis.value = 0L
            _isSessionActive.value = false
        }

        fun formatRemaining(millis: Long): String {
            val totalSeconds = ((millis + 999L) / 1000L).coerceAtLeast(0L)
            val minutes = totalSeconds / 60L
            val seconds = totalSeconds % 60L
            return String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }
}
