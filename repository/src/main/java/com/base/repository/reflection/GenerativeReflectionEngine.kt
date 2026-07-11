package com.base.repository.reflection

import com.base.core.network.ApiResult
import com.base.model.domain.ReflectionEngine
import com.base.model.domain.SettingsRepository
import com.base.model.domain.model.DailySummary
import com.base.model.domain.model.DayReflection
import com.base.model.domain.model.Insight
import com.base.model.domain.model.NotificationSignal
import com.base.model.domain.model.Trend
import com.base.repository.llm.OnDeviceLlm
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The bound [ReflectionEngine]. The interpretive reflection cards come **solely** from the
 * on-device model ([OnDeviceLlm]: Gemma 4 E2B via MediaPipe) — there is no rule-based fallback.
 * The day's deterministic facts (date, screen time, unlocks, top app; and a trend's bars and
 * deltas) are always computed locally. When AI reflections are off, or no model is available,
 * or the model returns nothing usable, the reflection carries those facts with an **empty**
 * insights list — the Insights screen then shows the day with no cards (and the toggle to turn
 * AI back on), rather than erroring out.
 */
@Singleton
class GenerativeReflectionEngine @Inject constructor(
    private val llm: OnDeviceLlm,
    private val settings: SettingsRepository,
) : ReflectionEngine {

    override suspend fun reflect(
        summary: DailySummary,
        signals: List<NotificationSignal>,
        onProgress: suspend (Int) -> Unit,
    ): ApiResult<DayReflection> {
        // The day's facts always show; only the interpretive cards depend on the model.
        val base = summary.toReflection(insights = emptyList())

        // AI off → show the facts with no cards (nothing to generate).
        if (!settings.useOnDeviceAi.first()) return ApiResult.Success(base)

        // Collect the stream: each emission is the cumulative text, so `raw` ends up holding the
        // full reply while onProgress reports how many characters have arrived so far.
        var raw: String? = null
        runCatching {
            llm.generate(ReflectionPrompts.insightsPrompt(summary, signals)).collect { cumulative ->
                raw = cumulative
                onProgress(cumulative.length)
            }
        }
        // No model / unusable output → the same facts-only reflection, no cards.
        val insights = raw?.let { ReflectionPrompts.parseInsights(it) }?.takeIf { it.isNotEmpty() }
            ?: return ApiResult.Success(base)

        return ApiResult.Success(base.copy(insights = insights.take(3)))
    }

    private fun DailySummary.toReflection(insights: List<Insight>) =
        DayReflection(
            dateLabel = Formatters.dateLabel(date),
            screenTime = Formatters.duration(totalScreenOnMinutes),
            unlocks = unlockCount,
            topApp = topApp,
            insights = insights,
        )

    override suspend fun narrateTrend(trend: Trend): ApiResult<Trend> {
        if (!settings.useOnDeviceAi.first()) return ApiResult.Success(trend)

        val raw = runCatching { llm.complete(ReflectionPrompts.trendPrompt(trend)) }.getOrNull()
        val narrative = raw?.let { ReflectionPrompts.parseTrend(it) }
            ?: return ApiResult.Success(trend)
        return ApiResult.Success(
            trend.copy(
                improving = narrative.improving.ifBlank { trend.improving },
                roomToGrow = narrative.roomToGrow.ifBlank { trend.roomToGrow },
            ),
        )
    }
}
