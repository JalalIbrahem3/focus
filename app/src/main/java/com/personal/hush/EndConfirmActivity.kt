package com.personal.hush

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.personal.hush.ui.EndConfirmScreen
import com.personal.hush.ui.HushTheme

class EndConfirmActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        if (!SessionStore(this).isSessionActive()) {
            finish()
            return
        }

        setContent {
            val isActive by FocusService.isSessionActive.collectAsState()

            LaunchedEffect(isActive) {
                if (!isActive && !SessionStore(this@EndConfirmActivity).isSessionActive()) {
                    finish()
                }
            }

            HushTheme {
                EndConfirmScreen(
                    onConfirmEnd = { confirmAndStopSession() },
                    onReturnToFocus = { finish() },
                )
            }
        }
    }

    private fun confirmAndStopSession() {
        FocusService.stop(this)
        val homeIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(homeIntent)
        finish()
    }
}
