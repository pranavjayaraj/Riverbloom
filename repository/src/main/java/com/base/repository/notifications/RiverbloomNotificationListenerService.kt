package com.base.repository.notifications

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

/**
 * Captures notification *signals* — which app posted, and when — to enrich the daily
 * reflection ("notification-driven checking"). **No notification content is ever read or
 * stored**; only the package name and post time reach [NotificationStore]. Declared in the app
 * manifest with BIND_NOTIFICATION_LISTENER_SERVICE; the user grants it in system Settings.
 */
class RiverbloomNotificationListenerService : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val notification = sbn ?: return
        NotificationStore.record(notification.packageName, notification.postTime)
    }
}
