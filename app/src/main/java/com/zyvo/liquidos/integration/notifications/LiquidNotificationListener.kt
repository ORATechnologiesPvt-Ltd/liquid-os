package com.zyvo.liquidos.integration.notifications

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class LiquidNotificationListener : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        NotificationStore.refresh(activeNotifications)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        NotificationStore.refresh(activeNotifications)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        sbn?.key?.let { NotificationStore.remove(it) }
        NotificationStore.refresh(activeNotifications)
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        // No-op: system may reconnect later. We do not auto-change settings.
    }
}
