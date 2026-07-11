package com.base.repository.notifications

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * A tiny in-memory ring buffer of notification events. The [RiverbloomNotificationListenerService]
 * writes here; [NotificationSignalSourceImpl] reads. **Counts and timings only — notification
 * text/content is never captured or stored**, keeping the privacy promise. Process-lifetime
 * only; a real build would persist to a Room `notification_events` table.
 */
object NotificationStore {

    /** One notification post: which app, and when. No content. */
    data class Record(val packageName: String, val postTimeMs: Long)

    private const val MAX_RECORDS = 1000

    private val _events = MutableStateFlow<List<Record>>(emptyList())
    val events: StateFlow<List<Record>> = _events.asStateFlow()

    fun record(packageName: String, postTimeMs: Long) {
        _events.update { current ->
            (current + Record(packageName, postTimeMs)).takeLast(MAX_RECORDS)
        }
    }
}
