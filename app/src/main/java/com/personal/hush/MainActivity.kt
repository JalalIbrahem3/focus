package com.personal.hush

import android.Manifest
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.personal.hush.ui.HomeScreen
import com.personal.hush.ui.HushTheme
import com.personal.hush.ui.PermissionsScreen

class MainActivity : ComponentActivity() {

    private var permissionsStatus by mutableStateOf(
        PermissionsStatus(
            accessibility = false,
            notificationListener = false,
            dndAccess = false,
            overlay = false,
            notifications = false,
        ),
    )
    private var showPermissions by mutableStateOf(true)
    private var askedPostNotificationsOnce = false

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        refreshPermissions()
        if (!granted) {
            PermissionsHelper.openAppNotificationSettings(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        if (redirectToFocusHubIfSessionActive()) return

        val initialStatus = PermissionsHelper.checkAll(this)
        permissionsStatus = initialStatus
        showPermissions = !initialStatus.allGranted

        setContent {
            HushTheme {
                Crossfade(
                    targetState = showPermissions,
                    animationSpec = tween(durationMillis = 600),
                    label = "MainRouteFade",
                ) { onPermissions ->
                    if (onPermissions) {
                        PermissionsScreen(
                            status = permissionsStatus,
                            onOpenAppInfo = { PermissionsHelper.openAppInfoSettings(this) },
                            onOpenAccessibility = { PermissionsHelper.openAccessibilitySettings(this) },
                            onOpenNotificationListener = { PermissionsHelper.openNotificationListenerSettings(this) },
                            onOpenDnd = { PermissionsHelper.openDndSettings(this) },
                            onOpenOverlay = { PermissionsHelper.openOverlaySettings(this) },
                            onRequestNotifications = { handleNotificationPermissionClick() },
                            onContinue = { showPermissions = false },
                        )
                    } else {
                        HomeScreen(
                            onStartSession = { minutes -> startFocusSession(minutes) },
                            onOpenPermissions = { showPermissions = true },
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (redirectToFocusHubIfSessionActive()) return
        refreshPermissions()
    }

    private fun refreshPermissions() {
        val updated = PermissionsHelper.checkAll(this)
        permissionsStatus = updated
    }

    private fun handleNotificationPermissionClick() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !PermissionsHelper.areNotificationsGranted(this) &&
            !askedPostNotificationsOnce
        ) {
            askedPostNotificationsOnce = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            PermissionsHelper.openAppNotificationSettings(this)
        }
    }

    private fun startFocusSession(durationMinutes: Int) {
        FocusService.start(this, durationMinutes)
        openFocusHub()
    }

    private fun redirectToFocusHubIfSessionActive(): Boolean {
        val store = SessionStore(this)
        if (store.isSessionActive()) {
            FocusService.resume(this)
            openFocusHub()
            return true
        }
        if (store.hasExpiredSessionNeedingCleanup()) {
            DndController(this).restorePreviousDnd()
            store.clearSession()
            FocusService.syncFromStore(this)
        }
        return false
    }

    private fun openFocusHub() {
        val intent = Intent(this, FocusHubActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        startActivity(intent)
        finish()
    }
}
