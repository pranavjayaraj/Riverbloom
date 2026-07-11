package com.base.feature.reflect

import com.base.core.network.ApiResult
import com.base.model.domain.NotificationSignalSource
import com.base.model.domain.ReflectionEngine
import com.base.model.domain.SettingsRepository
import com.base.model.domain.UsageAccessController
import com.base.model.domain.UsageRepository
import com.base.model.domain.model.AppUsage
import com.base.model.domain.model.DailySummary
import com.base.model.domain.model.DayReflection
import com.base.model.domain.model.Insight
import com.base.model.domain.model.InsightKind
import com.base.model.domain.model.NotificationSignal
import com.base.model.domain.model.Trend
import com.base.model.domain.model.TrendPeriod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

/** Test doubles + sample domain data for the Reflect ViewModel tests. */

val sampleSummary = DailySummary.empty("2026-07-07").copy(
    totalScreenOnMinutes = 281,
    unlockCount = 89,
    perApp = listOf(
        AppUsage("Instagram", "SOCIAL", openCount = 47, totalMinutes = 72, medianSessionSeconds = 34, longestSessionMinutes = 18, shareAfter9pm = 0.62),
    ),
    compulsiveCheckingApps = listOf("Instagram"),
)

val sampleReflection = DayReflection(
    dateLabel = "TUESDAY, JULY 7",
    screenTime = "4h 41m",
    unlocks = 89,
    topApp = sampleSummary.perApp.first(),
    insights = listOf(
        Insight(InsightKind.COMPULSIVE_CHECKING, "Compulsive checking", "47 visits, 34 seconds each", "body", "Try tonight", "nudge"),
    ),
)

class FakeUsageRepository(
    var summaryResult: ApiResult<DailySummary> = ApiResult.Success(sampleSummary),
    var trendResultFor: (TrendPeriod) -> ApiResult<Trend> = { ApiResult.Error() },
) : UsageRepository {
    var lastDemoRequested: Boolean? = null

    override suspend fun todaySummary(demo: Boolean): ApiResult<DailySummary> {
        lastDemoRequested = demo
        return summaryResult
    }

    override suspend fun trend(period: TrendPeriod): ApiResult<Trend> = trendResultFor(period)
}

class FakeReflectionEngine(
    var result: ApiResult<DayReflection> = ApiResult.Success(sampleReflection),
) : ReflectionEngine {
    override suspend fun reflect(
        summary: DailySummary,
        signals: List<NotificationSignal>,
        onProgress: suspend (Int) -> Unit,
    ): ApiResult<DayReflection> = result
    override suspend fun narrateTrend(trend: Trend): ApiResult<Trend> = ApiResult.Success(trend)
}

class FakeNotificationSignalSource(
    private val signals: List<NotificationSignal> = emptyList(),
) : NotificationSignalSource {
    override fun signals(): Flow<List<NotificationSignal>> = flowOf(signals)
    override suspend fun snapshotToday(): List<NotificationSignal> = signals
}

class FakeUsageAccessController(var granted: Boolean = false) : UsageAccessController {
    override fun hasUsageAccess(): Boolean = granted
}

class FakeSettingsRepository(initial: Boolean = true) : SettingsRepository {
    private val flow = MutableStateFlow(initial)
    override val useOnDeviceAi: Flow<Boolean> = flow
    var lastSet: Boolean? = null
        private set

    override suspend fun setUseOnDeviceAi(enabled: Boolean) {
        lastSet = enabled
        flow.value = enabled
    }
}
