package com.personal.hush

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class BlockerAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Implemented in Phase 4
    }

    override fun onInterrupt() {
        // No-op
    }
}
