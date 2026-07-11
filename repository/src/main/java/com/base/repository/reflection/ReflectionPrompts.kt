package com.base.repository.reflection

import com.base.model.domain.model.DailySummary
import com.base.model.domain.model.Insight
import com.base.model.domain.model.InsightKind
import com.base.model.domain.model.NotificationSignal
import com.base.model.domain.model.Trend
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Builds the prompts sent to the on-device model and parses its JSON replies. The model is
 * asked to do only the *interpretation* (warm, mirror-not-scold reflections); deterministic
 * facts (screen time, date, bar values) are formatted locally. Parsing is defensive — small
 * on-device models don't always return clean JSON, so the caller falls back to rules whenever
 * this returns null/empty.
 */
object ReflectionPrompts {

    private val decoder = Json { ignoreUnknownKeys = true; isLenient = true }
    private val encoder = Json { encodeDefaults = true; prettyPrint = false }

    private const val VOICE =
        "You are Riverbloom, a gentle screen-time reflection guide. Your voice is warm and " +
            "mirror-not-scold: you notice patterns with curiosity, never shame. No streaks, no " +
            "scores, no lectures."

    // ── Insights ────────────────────────────────────────────────────────────

    fun insightsPrompt(summary: DailySummary, signals: List<NotificationSignal>): String {
        val input = encoder.encodeToString(ReflectionInput(summary, signals))
        return """
            $VOICE

            Here is a JSON summary of one person's phone usage today:
            $input

            Write 1 to 3 short reflections about this day. For each reflection give:
            - "tag": 2-3 word theme (e.g. "Compulsive checking", "Sleep boundary")
            - "headline": one specific, human observation (a phrase, not a sentence)
            - "body": 2-3 sentences that mirror the pattern back with warmth and curiosity
            - "nudgeLabel": exactly "Try tonight" or "Try tomorrow"
            - "nudge": one small, kind, concrete thing to try

            Respond with ONLY this JSON, nothing else:
            {"insights":[{"tag":"","headline":"","body":"","nudgeLabel":"Try tonight","nudge":""}]}
        """.trimIndent()
    }

    fun parseInsights(raw: String): List<Insight>? = runCatching {
        val json = extractJsonObject(raw) ?: return null
        decoder.decodeFromString<InsightsDto>(json).insights
            .filter { it.headline.isNotBlank() && it.body.isNotBlank() }
            .map {
                Insight(
                    kind = InsightKind.GENERIC,
                    tag = it.tag.ifBlank { "A reflection" },
                    headline = it.headline,
                    body = it.body,
                    nudgeLabel = it.nudgeLabel.ifBlank { "Try tonight" },
                    nudge = it.nudge,
                )
            }
    }.getOrNull()

    // ── Trend narrative ───────────────────────────────────────────────────────

    fun trendPrompt(trend: Trend): String {
        val bars = trend.bars.joinToString(", ") { "${it.label}=${it.value}" }
        return """
            $VOICE

            Here is a person's screen-time trend (${trend.unit}):
            average ${trend.headline} (${trend.headlineSub}), change ${trend.delta} ${trend.deltaLabel}.
            Data points: $bars

            Write two short, warm paragraphs comparing them only to their own past:
            - "improving": what is genuinely getting better
            - "roomToGrow": one gentle area with space to grow

            Respond with ONLY this JSON:
            {"improving":"","roomToGrow":""}
        """.trimIndent()
    }

    fun parseTrend(raw: String): TrendNarrativeDto? = runCatching {
        val json = extractJsonObject(raw) ?: return null
        decoder.decodeFromString<TrendNarrativeDto>(json)
    }.getOrNull()

    /** Pulls the outermost {...} out of a model reply that may wrap it in prose or code fences. */
    private fun extractJsonObject(raw: String): String? {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        return if (start in 0 until end) raw.substring(start, end + 1) else null
    }

    @Serializable
    private data class ReflectionInput(
        val summary: DailySummary,
        val notifications: List<NotificationSignal>,
    )

    @Serializable
    private data class InsightsDto(val insights: List<InsightDto> = emptyList())

    @Serializable
    private data class InsightDto(
        val tag: String = "",
        val headline: String = "",
        val body: String = "",
        val nudgeLabel: String = "Try tonight",
        val nudge: String = "",
    )

    @Serializable
    data class TrendNarrativeDto(
        val improving: String = "",
        val roomToGrow: String = "",
    )
}
