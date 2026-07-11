package com.base.feature.insights

import com.base.core.network.ApiResult
import com.base.model.domain.UsageRepository
import com.base.model.domain.model.DailySummary
import com.base.model.domain.model.Trend
import com.base.model.domain.model.TrendBar
import com.base.model.domain.model.TrendPeriod
import org.orbitmvi.orbit.test.OrbitTestContext

/** Test doubles + helpers for the Insights ViewModel tests. */

fun sampleTrend(period: TrendPeriod) = Trend(
    period = period,
    unit = "unit-${period.name}",
    bars = listOf(TrendBar("A", "1", 100), TrendBar("B", "2", 50)),
    headline = "headline-${period.name}",
    headlineSub = "sub",
    delta = "↓ 10%",
    deltaLabel = "vs before",
    improving = "improving-${period.name}",
    roomToGrow = "room-${period.name}",
)

class FakeUsageRepository(
    var trendResultFor: (TrendPeriod) -> ApiResult<Trend> = { ApiResult.Success(sampleTrend(it)) },
) : UsageRepository {
    val requestedPeriods = mutableListOf<TrendPeriod>()

    override suspend fun todaySummary(demo: Boolean): ApiResult<DailySummary> =
        ApiResult.Success(DailySummary.empty("2026-07-07"))

    override suspend fun trend(period: TrendPeriod): ApiResult<Trend> {
        requestedPeriods += period
        return trendResultFor(period)
    }
}

/** Awaits successive states until [predicate] holds, returning that state. */
suspend fun OrbitTestContext<InsightsState, *, *>.awaitUntil(
    predicate: (InsightsState) -> Boolean,
): InsightsState {
    var state = awaitState()
    while (!predicate(state)) {
        state = awaitState()
    }
    return state
}
