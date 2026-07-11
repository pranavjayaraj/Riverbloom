package com.base.repository.usage

import com.base.core.network.ApiResult
import com.base.model.domain.ReflectionEngine
import com.base.model.domain.UsageRepository
import com.base.model.domain.model.DailySummary
import com.base.model.domain.model.Trend
import com.base.model.domain.model.TrendPeriod
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [UsageRepository] backed by [UsageAnalyzer] over `UsageStatsManager`. All query work runs on
 * the IO dispatcher; a missing usage-access grant (SecurityException / no events) surfaces as
 * [ApiResult.Error]. Demo mode returns the bundled sample. Trend prose is (re)written by the
 * on-device model through [ReflectionEngine.narrateTrend], falling back to the seeded copy.
 */
@Singleton
class UsageRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val analyzer: UsageAnalyzer,
    private val trendAnalyzer: TrendAnalyzer,
    private val reflectionEngine: ReflectionEngine,
) : UsageRepository {

    override suspend fun todaySummary(demo: Boolean): ApiResult<DailySummary> =
        withContext(Dispatchers.IO) {
            if (demo) return@withContext ApiResult.Success(RiverbloomDemoData.summary)
            runCatching { analyzer.analyzeToday() }
                .fold(
                    onSuccess = { ApiResult.Success(it) },
                    onFailure = { ApiResult.Error(it) },
                )
        }

    override suspend fun trend(period: TrendPeriod): ApiResult<Trend> =
        withContext(Dispatchers.IO) {
            // Real multi-day usage aggregated from UsageStatsManager; the numeric bars, headline
            // and delta come straight from the device — no sampled/demo data on the Stats screen.
            val base = trendAnalyzer.analyze(period)
            // Let the on-device model rewrite the improving / room-to-grow narrative; keep the
            // computed prose if no model is available or it returns nothing usable.
            when (val narrated = reflectionEngine.narrateTrend(base)) {
                is ApiResult.Success -> narrated
                else -> narrated
            }
        }
}
