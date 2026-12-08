package com.personal.hush

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class NotifBlockerService : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        // Implemented in Phase 5
    }
}
