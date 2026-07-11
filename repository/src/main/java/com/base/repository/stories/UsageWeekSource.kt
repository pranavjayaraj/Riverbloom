package com.base.repository.stories

import com.base.model.domain.model.AppCategory
import com.base.model.domain.model.StoryVibe
import com.base.repository.usage.UsageAnalyzer
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

/** One day of real, per-day usage figures feeding a Story. Health metrics the phone can't
 *  measure (steps, sleep) are intentionally absent — every field here is genuinely observed. */
data class DailyUsage(
    val dateString: String,
    val dayLabel: String,
    val screenTimeMinutes: Int,
    val unlockCount: Int,
    val appOpens: Int,
    val topApp: String,
    val topAppMinutes: Int,
    val topCategory: String,
    val lateNightMinutes: Int,
    val vibe: String,
)

/**
 * Builds the last 7 days of [DailyUsage] straight from [UsageAnalyzer]. Each day is analysed
 * over its own local midnight-to-midnight window (today clamped to "now"), so screen time,
 * unlocks, per-app opens and late-night minutes are all genuine per-day figures.
 */
class UsageWeekSource @Inject constructor(
    private val analyzer: UsageAnalyzer,
) {

    private val zone: ZoneId = ZoneId.systemDefault()

    /** Oldest → newest (7 days ending today). May throw SecurityException without usage access. */
    fun lastSevenDays(): List<DailyUsage> {
        val now = System.currentTimeMillis()
        val today = LocalDate.now(zone)
        return (6 downTo 0).map { offset ->
            val day = today.minusDays(offset.toLong())
            val begin = day.atStartOfDay(zone).toInstant().toEpochMilli()
            val end = day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli().coerceAtMost(now)
            val summary = analyzer.analyze(begin, end)
            val top = summary.perApp.firstOrNull()
            val topCategory = top?.category.orEmpty()
            DailyUsage(
                dateString = day.toString(),
                dayLabel = day.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                screenTimeMinutes = summary.totalScreenOnMinutes,
                unlockCount = summary.unlockCount,
                appOpens = summary.perApp.sumOf { it.openCount },
                topApp = top?.appName ?: "—",
                topAppMinutes = top?.totalMinutes ?: 0,
                topCategory = topCategory,
                lateNightMinutes = summary.lateNightMinutes,
                vibe = vibeOf(
                    screenMinutes = summary.totalScreenOnMinutes,
                    lateNightMinutes = summary.lateNightMinutes,
                    unlocks = summary.unlockCount,
                    topCategory = topCategory,
                ),
            )
        }
    }

    companion object {
        /** Deterministic day classification, mapped to one of [StoryVibe]'s illustrations. */
        fun vibeOf(screenMinutes: Int, lateNightMinutes: Int, unlocks: Int, topCategory: String): String = when {
            lateNightMinutes >= 60 -> StoryVibe.STORM_CLOUD
            screenMinutes >= 360 -> StoryVibe.BRAIN_GLOW
            topCategory == AppCategory.SOCIAL.name && screenMinutes >= 120 -> StoryVibe.PARTY_CONFETTI
            unlocks >= 80 -> StoryVibe.ROCKET
            screenMinutes in 1..120 -> StoryVibe.SLEEP_MOON
            else -> StoryVibe.ZEN_LOTUS
        }
    }
}
