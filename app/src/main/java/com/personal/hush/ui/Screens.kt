package com.personal.hush.ui

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.personal.hush.AllowedAppEntry
import com.personal.hush.AllowedApps
import com.personal.hush.FocusService
import com.personal.hush.PermissionsStatus
import com.personal.hush.R
import kotlinx.coroutines.delay

@Composable
fun PermissionsScreen(
    status: PermissionsStatus,
    onOpenAppInfo: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onOpenNotificationListener: () -> Unit,
    onOpenDnd: () -> Unit,
    onOpenOverlay: () -> Unit,
    onRequestNotifications: () -> Unit,
    onContinue: () -> Unit,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 28.dp, vertical = 36.dp),
    ) {
        HushText(
            text = stringResource(R.string.permissions_title),
            style = HushTypography.Title,
        )
        Spacer(modifier = Modifier.height(10.dp))
        HushText(
            text = stringResource(R.string.permissions_subtitle),
            style = HushTypography.BodyDim,
        )

        Spacer(modifier = Modifier.height(28.dp))
        HushDivider()
        Spacer(modifier = Modifier.height(18.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(HushColors.Surface, HushCornerShape)
                .border(1.dp, HushColors.Hairline, HushCornerShape)
                .padding(14.dp),
        ) {
            HushText(
                text = stringResource(R.string.perm_accessibility_note),
                style = HushTypography.BodyDim,
            )
            Spacer(modifier = Modifier.height(10.dp))
            HushText(
                text = stringResource(R.string.perm_app_info),
                style = HushTypography.AccentLabel,
                modifier = Modifier.noRippleClickable(onClick = onOpenAppInfo),
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        PermissionRow(
            title = stringResource(R.string.perm_accessibility_title),
            granted = status.accessibility,
            onOpenSettings = onOpenAccessibility,
        )
        HushDivider()

        PermissionRow(
            title = stringResource(R.string.perm_notification_listener_title),
            granted = status.notificationListener,
            onOpenSettings = onOpenNotificationListener,
        )
        HushDivider()

        PermissionRow(
            title = stringResource(R.string.perm_dnd_title),
            granted = status.dndAccess,
            onOpenSettings = onOpenDnd,
        )
        HushDivider()

        PermissionRow(
            title = stringResource(R.string.perm_overlay_title),
            granted = status.overlay,
            onOpenSettings = onOpenOverlay,
        )
        HushDivider()

        PermissionRow(
            title = stringResource(R.string.perm_post_notifications_title),
            granted = status.notifications,
            onOpenSettings = onRequestNotifications,
        )
        HushDivider()

        Spacer(modifier = Modifier.height(32.dp))

        HushOutlinedButton(
            text = stringResource(R.string.perm_continue),
            onClick = onContinue,
            borderColor = if (status.allGranted) HushColors.Accent else HushColors.Hairline,
            textStyle = if (status.allGranted) HushTypography.AccentLabel else HushTypography.LabelDim,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun PermissionRow(
    title: String,
    granted: Boolean,
    onOpenSettings: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            HushText(
                text = title,
                style = HushTypography.Label,
            )
            Spacer(modifier = Modifier.height(4.dp))
            HushText(
                text = stringResource(
                    if (granted) R.string.perm_status_granted else R.string.perm_status_missing,
                ),
                style = if (granted) HushTypography.AccentLabel else HushTypography.LabelDim,
            )
        }

        Box(
            modifier = Modifier
                .border(
                    width = 1.dp,
                    color = if (granted) HushColors.Hairline else HushColors.Accent,
                    shape = HushCornerShape,
                )
                .noRippleClickable(onClick = onOpenSettings)
                .padding(horizontal = 14.dp, vertical = 9.dp),
        ) {
            HushText(
                text = stringResource(R.string.perm_open_settings),
                style = if (granted) HushTypography.LabelDim else HushTypography.Label,
            )
        }
    }
}

@Composable
fun HomeScreen(
    onStartSession: (Int) -> Unit,
    onOpenPermissions: () -> Unit,
) {
    val presets = listOf(25, 45, 60, 90)
    var selectedPreset by remember { mutableIntStateOf(25) }
    var customInput by remember { mutableStateOf("") }

    val customMinutes = customInput.toIntOrNull()?.takeIf { it in 1..720 }
    val hasValidDuration = customInput.isEmpty() || customMinutes != null
    val activeMinutes = customMinutes ?: selectedPreset

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .padding(horizontal = 28.dp, vertical = 40.dp),
    ) {
        HushText(
            text = stringResource(R.string.home_title),
            style = HushTypography.Title,
        )
        Spacer(modifier = Modifier.height(8.dp))
        HushText(
            text = stringResource(R.string.home_subtitle),
            style = HushTypography.LabelDim,
        )

        Spacer(modifier = Modifier.height(36.dp))
        HushDivider()
        Spacer(modifier = Modifier.height(28.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            presets.forEach { minutes ->
                val isSelected = customInput.isEmpty() && selectedPreset == minutes
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .background(HushColors.Surface, HushCornerShape)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) HushColors.Accent else HushColors.Hairline,
                            shape = HushCornerShape,
                        )
                        .noRippleClickable {
                            customInput = ""
                            selectedPreset = minutes
                        }
                        .padding(vertical = 16.dp),
                ) {
                    HushText(
                        text = stringResource(R.string.home_duration_minutes, minutes),
                        style = if (isSelected) HushTypography.Label else HushTypography.LabelDim,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        HushText(
            text = stringResource(R.string.home_custom_label),
            style = HushTypography.LabelDim,
        )
        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(HushColors.Surface, HushCornerShape)
                .border(
                    width = 1.dp,
                    color = if (customMinutes != null) HushColors.Accent else HushColors.Hairline,
                    shape = HushCornerShape,
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            if (customInput.isEmpty()) {
                HushText(
                    text = stringResource(R.string.home_custom_placeholder),
                    style = HushTypography.LabelDim,
                )
            }
            BasicTextField(
                value = customInput,
                onValueChange = { raw ->
                    val filtered = raw.filter { it.isDigit() }.take(3)
                    customInput = filtered
                },
                singleLine = true,
                textStyle = HushTypography.Label,
                cursorBrush = SolidColor(HushColors.Accent),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(modifier = Modifier.height(36.dp))

        HushOutlinedButton(
            text = stringResource(R.string.home_start),
            onClick = { onStartSession(activeMinutes) },
            enabled = hasValidDuration,
            borderColor = if (hasValidDuration) HushColors.Accent else HushColors.Hairline,
            textStyle = if (hasValidDuration) HushTypography.Label else HushTypography.LabelDim,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.weight(1f))
        HushDivider()
        Spacer(modifier = Modifier.height(18.dp))

        HushText(
            text = stringResource(R.string.home_permissions_link),
            style = HushTypography.LabelDim,
            modifier = Modifier.noRippleClickable(onClick = onOpenPermissions),
        )
    }
}

@Composable
fun FocusHubScreen(
    remainingMillis: Long,
    apps: List<AllowedAppEntry> = AllowedApps.hubApps,
    isAppInstalled: (String) -> Boolean,
    onLaunchApp: (String) -> Unit,
    onHiddenEndTriggered: () -> Unit,
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(start = 28.dp, end = 28.dp, top = 48.dp, bottom = 72.dp),
        ) {
            HushText(
                text = stringResource(R.string.hub_session_label),
                style = HushTypography.LabelDim,
            )
            Spacer(modifier = Modifier.height(14.dp))
            HushText(
                text = FocusService.formatRemaining(remainingMillis),
                style = HushTypography.Timer,
            )

            Spacer(modifier = Modifier.height(36.dp))
            HushDivider()
            Spacer(modifier = Modifier.height(24.dp))

            HushText(
                text = stringResource(R.string.hub_allowed_apps_title),
                style = HushTypography.LabelDim,
            )
            Spacer(modifier = Modifier.height(16.dp))

            apps.forEachIndexed { index, entry ->
                val available = remember(entry.packageName) { isAppInstalled(entry.packageName) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .noRippleClickable(enabled = available) {
                            onLaunchApp(entry.packageName)
                        }
                        .padding(vertical = 15.dp),
                ) {
                    HushText(
                        text = stringResource(entry.labelResId),
                        style = if (available) HushTypography.Label else HushTypography.LabelDim,
                    )
                }
                if (index < apps.lastIndex) {
                    HushDivider()
                }
            }
        }

        // Hidden 6dp dot at ~12% opacity inside a 48dp invisible touch target.
        // Requires a 3-second continuous hold with zero visual or haptic feedback.
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
                .size(48.dp)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        val startTime = SystemClock.uptimeMillis()
                        var releasedOrLeft = false
                        withTimeoutOrNull(3_000L) {
                            while (true) {
                                val event = awaitPointerEvent()
                                val stillPressedInside = event.changes.any { change ->
                                    change.pressed &&
                                        change.position.x in 0f..size.width.toFloat() &&
                                        change.position.y in 0f..size.height.toFloat()
                                }
                                if (!stillPressedInside) {
                                    releasedOrLeft = true
                                    break
                                }
                            }
                        }
                        if (!releasedOrLeft && SystemClock.uptimeMillis() - startTime >= 2_950L) {
                            onHiddenEndTriggered()
                        }
                    }
                },
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(
                        color = HushColors.TextMain.copy(alpha = 0.12f),
                        shape = CircleShape,
                    ),
            )
        }
    }
}

@Composable
fun EndConfirmScreen(
    onConfirmEnd: () -> Unit,
    onReturnToFocus: () -> Unit,
) {
    var secondsLeft by remember { mutableIntStateOf(30) }

    LaunchedEffect(Unit) {
        while (secondsLeft > 0) {
            delay(1_000L)
            secondsLeft -= 1
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 28.dp, vertical = 48.dp),
    ) {
        HushText(
            text = stringResource(R.string.end_confirm_title),
            style = HushTypography.Title,
        )
        Spacer(modifier = Modifier.height(10.dp))
        HushText(
            text = stringResource(R.string.end_confirm_subtitle),
            style = HushTypography.LabelDim,
        )

        Spacer(modifier = Modifier.height(36.dp))

        HushText(
            text = secondsLeft.toString().padStart(2, '0'),
            style = HushTypography.CountdownSmall,
        )

        Spacer(modifier = Modifier.height(36.dp))
        HushDivider()
        Spacer(modifier = Modifier.height(28.dp))

        AnimatedVisibility(
            visible = secondsLeft == 0,
            enter = fadeIn(animationSpec = tween(durationMillis = 600)),
        ) {
            HushText(
                text = stringResource(R.string.end_confirm_button),
                style = HushTypography.LabelDim,
                modifier = Modifier
                    .noRippleClickable(onClick = onConfirmEnd)
                    .padding(vertical = 12.dp),
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        HushText(
            text = stringResource(R.string.end_confirm_back),
            style = HushTypography.AccentLabel,
            modifier = Modifier
                .noRippleClickable(onClick = onReturnToFocus)
                .padding(vertical = 12.dp),
        )
    }
}
