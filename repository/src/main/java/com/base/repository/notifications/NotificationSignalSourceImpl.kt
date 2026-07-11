package com.base.repository.notifications

import android.content.Context
import com.base.model.domain.NotificationSignalSource
import com.base.model.domain.model.NotificationSignal
import com.base.repository.usage.AppCategories
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Builds per-app [NotificationSignal]s from [NotificationStore], resolving labels/categories
 * through [AppCategories] (PackageManager). Counts and timings only — never content.
 */
@Singleton
class NotificationSignalSourceImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : NotificationSignalSource {

    private val zone: ZoneId = ZoneId.systemDefault()

    override fun signals(): Flow<List<NotificationSignal>> =
        NotificationStore.events.map { records -> toSignals(records) }

    override suspend fun snapshotToday(): List<NotificationSignal> =
        toSignals(NotificationStore.events.first())

    private fun toSignals(records: List<NotificationStore.Record>): List<NotificationSignal> {
        val startOfToday = LocalDate.now(zone).atStartOfDay(zone).toInstant().toEpochMilli()
        return records
            .filter { it.postTimeMs >= startOfToday && !AppCategories.isExcluded(context, it.packageName) }
            .groupBy { it.packageName }
            .map { (pkg, group) ->
                NotificationSignal(
                    packageName = pkg,
                    appName = AppCategories.labelOf(context, pkg),
                    category = AppCategories.categoryOf(context, pkg).name,
                    count = group.size,
                    // TODO: join with usage sessions to measure notification→open latency.
                    medianSecondsToOpen = null,
                )
            }
            .sortedByDescending { it.count }
    }
}
