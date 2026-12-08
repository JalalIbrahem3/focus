package com.personal.hush

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun allowedApps_allowsRequiredAndBlocksLauncherAndSocial() {
        assertEquals(8, AllowedApps.hubApps.size)
        assertTrue(AllowedApps.isAllowed("com.samsung.android.dialer"))
        assertTrue(AllowedApps.isAllowed("com.samsung.android.incallui"))
        assertTrue(AllowedApps.isAllowed("com.android.server.telecom"))
        assertTrue(AllowedApps.isAllowed("com.android.phone"))
        assertTrue(AllowedApps.isAllowed("com.samsung.android.messaging"))
        assertTrue(AllowedApps.isAllowed("com.anthropic.claude"))
        assertTrue(AllowedApps.isAllowed("com.google.android.apps.bard"))
        assertTrue(AllowedApps.isAllowed("com.openai.chatgpt"))
        assertTrue(AllowedApps.isAllowed("com.sec.android.app.clockpackage"))
        assertTrue(AllowedApps.isAllowed("com.sec.android.gallery3d"))
        assertTrue(AllowedApps.isAllowed("com.sec.android.app.camera"))
        assertTrue(AllowedApps.isAllowed("com.android.systemui"))
        assertTrue(AllowedApps.isAllowed("android"))
        assertTrue(AllowedApps.isAllowed("com.google.android.permissioncontroller"))
        assertTrue(AllowedApps.isAllowed("com.samsung.android.honeyboard"))
        assertTrue(AllowedApps.isAllowed("com.google.android.inputmethod.latin"))
        assertTrue(AllowedApps.isAllowed("com.personal.hush"))

        assertFalse(AllowedApps.isAllowed("com.sec.android.app.launcher"))
        assertFalse(AllowedApps.isAllowed("com.instagram.android"))
        assertFalse(AllowedApps.isAllowed("com.android.chrome"))
        assertFalse(AllowedApps.isAllowed("com.whatsapp"))
        assertFalse(AllowedApps.isAllowed(null))
    }

    @Test
    fun formatRemaining_formatsMinutesAndSeconds() {
        assertEquals("00:00", FocusService.formatRemaining(0L))
        assertEquals("01:00", FocusService.formatRemaining(60_000L))
        assertEquals("24:59", FocusService.formatRemaining(24 * 60_000L + 58_500L))
    }
}
