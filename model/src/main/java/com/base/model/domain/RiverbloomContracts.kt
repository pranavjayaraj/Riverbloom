package com.base.model.domain

import com.base.core.network.ApiResult
import com.base.model.domain.model.DailySummary
import com.base.model.domain.model.DayReflection
import com.base.model.domain.model.NotificationSignal
import com.base.model.domain.model.Trend
import com.base.model.domain.model.TrendPeriod
import kotlinx.coroutines.flow.Flow

/**
 * Reads on-device usage (via UsageStatsManager in the data layer) and distils it into a
 * [DailySummary] / [Trend]. Fallible fetches return [ApiResult] so the ViewModel can branch
 * on Success/Error — a missing usage-access grant surfaces as [ApiResult.Error].
 */
interface UsageRepository {
    /** Today's behavioural summary. [demo] returns a bundled sample for demo mode. */
    suspend fun todaySummary(demo: Boolean = false): ApiResult<DailySummary>

    /** Aggregated trend for the given [period], for the Stats screen. */
    suspend fun trend(period: TrendPeriod): ApiResult<Trend>
}

/**
 * Turns a raw [DailySummary] plus notification [signals] into warm, mirror-not-scold
 * [DayReflection] cards. The default implementation reasons entirely on-device (no network),
 * honouring Riverbloom's "everything stays on your phone" promise.
 */
interface ReflectionEngine {
    /**
     * The interpretive cards come solely from the on-device model; there is no rule-based
     * fallback. When AI reflections are off or no usable model output is available, the result
     * still carries the day's deterministic facts but with an empty insights list. [onProgress]
     * is invoked as the reflection is generated, with the cumulative number of characters
     * produced so far — the UI can render live progress.
     */
    suspend fun reflect(
        summary: DailySummary,
        signals: List<NotificationSignal>,
        onProgress: suspend (chars: Int) -> Unit = {},
    ): ApiResult<DayReflection>

    /**
     * Rewrites a [Trend]'s "what's improving" / "room to grow" narrative for the Stats screen.
     * The numeric bars, headline and delta stay as computed; only the interpretive prose is
     * (re)generated. Implementations that can't add value return the [trend] unchanged.
     */
    suspend fun narrateTrend(trend: Trend): ApiResult<Trend>
}

/**
 * Per-app notification signals captured by the NotificationListenerService. Counts and
 * timings only — notification content is never stored or exposed.
 */
interface NotificationSignalSource {
    /** A live stream of the current day's per-app signals. */
    fun signals(): Flow<List<NotificationSignal>>

    /** A one-shot snapshot of today's signals, for enriching a reflection. */
    suspend fun snapshotToday(): List<NotificationSignal>
}

/** Probes whether the user has granted the PACKAGE_USAGE_STATS special access. */
interface UsageAccessController {
    fun hasUsageAccess(): Boolean
}

/** Probes whether Riverbloom's NotificationListenerService is enabled in Settings. */
interface NotificationAccessController {
    fun isListenerEnabled(): Boolean
}
