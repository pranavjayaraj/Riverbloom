package com.base.repository.usage

import android.app.usage.UsageStatsManager
import android.content.Context
import com.base.model.domain.model.Trend
import com.base.model.domain.model.TrendBar
import com.base.model.domain.model.TrendPeriod
import com.base.repository.reflection.Formatters
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Builds the Stats screen's [Trend] from real device usage via [UsageStatsManager]. Screen-time
 * per window is the summed foreground time of non-excluded apps (launchers / system UI dropped
 * by [AppCategories]); aggregated stats have far longer retention than raw events, so month- and
 * year-scale history survives. Only the numeric bars, headline and delta are produced here — the
 * "what's improving" / "room to grow" prose is left blank for the model's `narrateTrend` to fill.
 */
class TrendAnalyzer @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val zone: ZoneId = ZoneId.systemDefault()

    fun analyze(period: TrendPeriod): Trend = when (period) {
        TrendPeriod.WEEK -> week()
        TrendPeriod.MONTH -> month()
        TrendPeriod.YEAR -> year()
    }

    // ── periods ────────────────────────────────────────────────────────────────

    private fun week(): Trend {
        val today = LocalDate.now(zone)
        val days = (6 downTo 0).map { today.minusDays(it.toLong()) }
        val dayHours = days.map { usageMinutes(it, it.plusDays(1)) / 60.0 }
        val bars = days.mapIndexed { i, d ->
            TrendBar(dayLabel(d), oneDecimal(dayHours[i]), pct(dayHours[i], dayHours.max()))
        }
        val curAvg = avgDailyMinutes(days.first(), today.plusDays(1))
        val prevAvg = avgDailyMinutes(today.minusDays(13), today.minusDays(6))
        return Trend(
            period = TrendPeriod.WEEK,
            unit = "Screen time · hours per day",
            bars = bars,
            headline = Formatters.duration(curAvg.roundToInt()),
            headlineSub = "daily average this week",
            delta = deltaLabel(prevAvg, curAvg),
            deltaLabel = "vs last week",
            improving = "",
            roomToGrow = "",
        )
    }

    private fun month(): Trend {
        val today = LocalDate.now(zone)
        // Four 7-day windows ending today; W4 is the most recent week.
        val weeks = (3 downTo 0).map { w ->
            val end = today.plusDays(1).minusDays((w * 7).toLong())
            end.minusDays(7) to end
        }
        val weekHours = weeks.map { (s, e) -> usageMinutes(s, e) / 60.0 }
        val bars = weekHours.mapIndexed { i, h ->
            TrendBar("W${i + 1}", h.roundToInt().toString(), pct(h, weekHours.max()))
        }
        val curAvg = avgDailyMinutes(today.minusDays(27), today.plusDays(1))
        val prevAvg = avgDailyMinutes(today.minusDays(55), today.minusDays(27))
        return Trend(
            period = TrendPeriod.MONTH,
            unit = "Screen time · hours per week",
            bars = bars,
            headline = Formatters.duration(curAvg.roundToInt()),
            headlineSub = "daily average this month",
            delta = deltaLabel(prevAvg, curAvg),
            deltaLabel = "vs last month",
            improving = "",
            roomToGrow = "",
        )
    }

    private fun year(): Trend {
        val today = LocalDate.now(zone)
        val thisMonth = today.withDayOfMonth(1)
        val months = (11 downTo 0).map { thisMonth.minusMonths(it.toLong()) }
        val monthDailyHours = months.map { m ->
            val end = minOf(m.plusMonths(1), today.plusDays(1))
            val days = ChronoUnit.DAYS.between(m, end).coerceAtLeast(1)
            (usageMinutes(m, m.plusMonths(1)) / 60.0) / days
        }
        val bars = months.mapIndexed { i, m ->
            TrendBar(monthLabel(m), oneDecimal(monthDailyHours[i]), pct(monthDailyHours[i], monthDailyHours.max()))
        }
        val curAvg = avgDailyMinutes(months.first(), today.plusDays(1))
        val prevAvg = avgDailyMinutes(thisMonth.minusMonths(23), thisMonth.minusMonths(11))
        return Trend(
            period = TrendPeriod.YEAR,
            unit = "Screen time · hours per day, monthly avg",
            bars = bars,
            headline = Formatters.duration(curAvg.roundToInt()),
            headlineSub = "daily average this year",
            delta = deltaLabel(prevAvg, curAvg),
            deltaLabel = "vs a year ago",
            improving = "",
            roomToGrow = "",
        )
    }

    // ── usage query ──────────────────────────────────────────────────────────────

    /** Foreground minutes of all non-excluded apps in [start, endExclusive). */
    private fun usageMinutes(start: LocalDate, endExclusive: LocalDate): Double {
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val begin = start.atStartOfDay(zone).toInstant().toEpochMilli()
        val end = endExclusive.atStartOfDay(zone).toInstant().toEpochMilli()
        val stats = usm.queryAndAggregateUsageStats(begin, end)
        val totalMs = stats.values
            .filter { !AppCategories.isExcluded(context, it.packageName) }
            .sumOf { it.totalTimeInForeground }
        return totalMs / 60_000.0
    }

    private fun avgDailyMinutes(start: LocalDate, endExclusive: LocalDate): Double {
        val days = ChronoUnit.DAYS.between(start, endExclusive).coerceAtLeast(1)
        return usageMinutes(start, endExclusive) / days
    }

    // ── formatting ────────────────────────────────────────────────────────────────

    private fun dayLabel(d: LocalDate) = d.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault())
    private fun monthLabel(m: LocalDate) = m.month.getDisplayName(TextStyle.NARROW, Locale.getDefault())

    private fun oneDecimal(h: Double) = String.format(Locale.US, "%.1f", h)

    private fun pct(value: Double, max: Double): Int =
        if (max <= 0.0) 0 else ((value / max) * 100).roundToInt().coerceIn(0, 100)

    private fun deltaLabel(prev: Double, cur: Double): String {
        if (prev <= 0.0) return "—"
        val change = ((cur - prev) / prev * 100).roundToInt()
        val arrow = when {
            change < 0 -> "↓"
            change > 0 -> "↑"
            else -> "→"
        }
        return "$arrow ${abs(change)}%"
    }
}
