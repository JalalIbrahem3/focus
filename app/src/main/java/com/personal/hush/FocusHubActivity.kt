package com.personal.hush

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import com.personal.hush.ui.FocusHubScreen
import com.personal.hush.ui.HushTheme

class FocusHubActivity : ComponentActivity() {

    private val backCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            // Deliberately consume Back while a focus session is active.
            if (!SessionStore(this@FocusHubActivity).isSessionActive()) {
                isEnabled = false
                onBackPressedDispatcher.onBackPressed()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        onBackPressedDispatcher.addCallback(this, backCallback)

        if (!ensureSessionActiveOrExit()) return

        setContent {
            val isActive by FocusService.isSessionActive.collectAsState()
            val remainingMillis by FocusService.remainingMillis.collectAsState()

            LaunchedEffect(isActive) {
                if (!isActive && !SessionStore(this@FocusHubActivity).isSessionActive()) {
                    exitToHomeIfVisible()
                }
            }

            HushTheme {
                FocusHubScreen(
                    remainingMillis = remainingMillis,
                    isAppInstalled = { pkg ->
                        packageManager.getLaunchIntentForPackage(pkg) != null
                    },
                    onLaunchApp = { pkg -> launchAllowedApp(pkg) },
                    onHiddenEndTriggered = { openEndConfirm() },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        ensureSessionActiveOrExit()
    }

    private fun ensureSessionActiveOrExit(): Boolean {
        val store = SessionStore(this)
        if (store.isSessionActive()) {
            FocusService.resume(this)
            return true
        }
        if (store.hasExpiredSessionNeedingCleanup()) {
            DndController(this).restorePreviousDnd()
            store.clearSession()
            FocusService.syncFromStore(this)
        }
        exitToHomeIfVisible()
        return false
    }

    private fun launchAllowedApp(packageName: String) {
        if (!AllowedApps.isAllowed(packageName)) return
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName) ?: return
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            startActivity(launchIntent)
        } catch (_: Exception) {
            // Ignore if target cannot be launched
        }
    }

    private fun openEndConfirm() {
        if (!SessionStore(this).isSessionActive()) return
        startActivity(Intent(this, EndConfirmActivity::class.java))
    }

    private fun exitToHomeIfVisible() {
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            val homeIntent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            startActivity(homeIntent)
        }
        finish()
    }
}
