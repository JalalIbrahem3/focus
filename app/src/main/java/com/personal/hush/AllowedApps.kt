package com.personal.hush

data class AllowedAppEntry(
    val packageName: String,
    val labelResId: Int,
)

object AllowedApps {
    const val OWN_PACKAGE = "com.personal.hush"

    /**
     * The 8 user-facing apps displayed as plain text inside FocusHub.
     */
    val hubApps: List<AllowedAppEntry> = listOf(
        AllowedAppEntry("com.samsung.android.dialer", R.string.app_phone),
        AllowedAppEntry("com.samsung.android.messaging", R.string.app_messages),
        AllowedAppEntry("com.anthropic.claude", R.string.app_claude),
        AllowedAppEntry("com.google.android.apps.bard", R.string.app_gemini),
        AllowedAppEntry("com.openai.chatgpt", R.string.app_chatgpt),
        AllowedAppEntry("com.sec.android.app.clockpackage", R.string.app_clock),
        AllowedAppEntry("com.sec.android.gallery3d", R.string.app_gallery),
        AllowedAppEntry("com.sec.android.app.camera", R.string.app_camera),
    )

    /**
     * All user-facing packages allowed during a focus session (including call UI/telecom).
     */
    val userFacingPackages: Set<String> = setOf(
        "com.samsung.android.dialer",
        "com.samsung.android.incallui",
        "com.android.server.telecom",
        "com.android.phone",
        "com.samsung.android.messaging",
        "com.anthropic.claude",
        "com.google.android.apps.bard",
        "com.openai.chatgpt",
        "com.sec.android.app.clockpackage",
        "com.sec.android.gallery3d",
        "com.sec.android.app.camera",
    )

    /**
     * Essential system packages required so One UI and calls/keyboards do not break.
     * Note: com.sec.android.app.launcher is deliberately excluded.
     */
    val systemPackages: Set<String> = setOf(
        "com.android.systemui",
        "android",
        "com.google.android.permissioncontroller",
        "com.samsung.android.honeyboard",
        "com.google.android.inputmethod.latin",
        OWN_PACKAGE,
    )

    val allAllowedPackages: Set<String> = userFacingPackages + systemPackages

    fun isAllowed(packageName: String?): Boolean {
        return packageName != null && packageName in allAllowedPackages
    }
}
