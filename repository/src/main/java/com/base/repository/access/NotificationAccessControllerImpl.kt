package com.base.repository.access

import android.content.Context
import android.provider.Settings
import com.base.model.domain.NotificationAccessController
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Probes whether Riverbloom's [com.base.repository.notifications.RiverbloomNotificationListenerService]
 * is enabled. Like usage access, this is granted only in system Settings
 * (ACTION_NOTIFICATION_LISTENER_SETTINGS); the enabled listeners are recorded in a flat
 * Settings.Secure string.
 */
@Singleton
class NotificationAccessControllerImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : NotificationAccessController {

    override fun isListenerEnabled(): Boolean {
        val flat = Settings.Secure.getString(context.contentResolver, ENABLED_LISTENERS)
            ?: return false
        val ourPackage = context.packageName
        return flat.split(":").any { component -> component.substringBefore("/") == ourPackage }
    }

    private companion object {
        const val ENABLED_LISTENERS = "enabled_notification_listeners"
    }
}
