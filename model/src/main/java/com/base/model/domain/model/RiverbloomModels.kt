package com.base.model.domain.model

import kotlinx.serialization.Serializable

/**
 * Riverbloom's domain models. The behavioural summary of one day ([DailySummary]) is built
 * from on-device usage signals by the data layer and distilled into a warm, mirror-not-scold
 * [DayReflection] for the Insights screen. No raw event data ever leaves the device — only
 * this aggregate summary. [Trend] powers the Stats screen.
 */

// ── Raw daily summary (from UsageStatsManager) ────────────────────────────────

@Serializable
data class DailySummary(
    val date: String,
    val totalScreenOnMinutes: Int,
    val unlockCount: Int,
    val perApp: List<AppUsage>,
    val firstUnlockTime: String? = null,
    val minutesFromFirstUnlockToFirstSocialOpen: Int? = null,
    val estimatedSleepWindow: SleepWindow? = null,
    val lateNightMinutes: Int,
    val longestFocusBlockMinutes: Int,
    val checkingCircuits: List<CheckingCircuit>,
    val compulsiveCheckingApps: List<String>,
) {
    /** The single most-used app of the day, if any. */
    val topApp: AppUsage? get() = perApp.maxByOrNull { it.totalMinutes }

    companion object {
        fun empty(date: String) = DailySummary(
            date = date,
            totalScreenOnMinutes = 0,
            unlockCount = 0,
            perApp = emptyList(),
            lateNightMinutes = 0,
            longestFocusBlockMinutes = 0,
            checkingCircuits = emptyList(),
            compulsiveCheckingApps = emptyList(),
        )
    }
}

@Serializable
data class AppUsage(
    val appName: String,
    val category: String,
    val openCount: Int,
    val totalMinutes: Int,
    val medianSessionSeconds: Int,
    val longestSessionMinutes: Int,
    /** 0.0–1.0 share of this app's usage that happened after 21:00. */
    val shareAfter9pm: Double,
)

@Serializable
data class SleepWindow(
    val start: String,   // "HH:mm"
    val end: String,     // "HH:mm"
    val durationMinutes: Int,
)

@Serializable
data class CheckingCircuit(
    val sequence: List<String>,  // e.g. ["WhatsApp", "Instagram", "Gmail"]
    val count: Int,
)

enum class AppCategory { SOCIAL, VIDEO, MESSAGING, NEWS, GAMES, PRODUCTIVITY, OTHER }

// ── Notification enrichment (from NotificationListenerService) ─────────────────

/** Per-app notification signal. Counts and timings only — never any notification content. */
@Serializable
data class NotificationSignal(
    val packageName: String,
    val appName: String,
    val category: String,
    val count: Int,
    /** Median seconds from a notification to the next open of that app, if measurable. */
    val medianSecondsToOpen: Int? = null,
)

// ── Rendered reflection (for the Insights screen) ─────────────────────────────

enum class InsightKind { COMPULSIVE_CHECKING, SLEEP_BOUNDARY, MORNING_RITUAL, NOTIFICATION_PULL, FOCUS_WIN, GENERIC }

/** One reflection card: a tag, a serif headline, a warm body, and a gentle "try tonight" nudge. */
data class Insight(
    val kind: InsightKind,
    val tag: String,
    val headline: String,
    val body: String,
    val nudgeLabel: String,
    val nudge: String,
)

/** Everything the Insights screen renders for a single day. */
data class DayReflection(
    val dateLabel: String,       // "TUESDAY, JULY 7"
    val screenTime: String,      // "4h 41m"
    val unlocks: Int,            // 89
    val topApp: AppUsage?,       // for the third stat tile
    val insights: List<Insight>,
)

// ── Trends (for the Stats screen) ─────────────────────────────────────────────

enum class TrendPeriod { WEEK, MONTH, YEAR }

data class TrendBar(
    val label: String,   // "M", "W1", "F"…
    val value: String,   // "6.2"
    val pct: Int,        // 0–100, bar height
)

data class Trend(
    val period: TrendPeriod,
    val unit: String,          // "Screen time · hours per day"
    val bars: List<TrendBar>,
    val headline: String,      // "4h 41m"
    val headlineSub: String,   // "daily average this week"
    val delta: String,         // "↓ 18%"
    val deltaLabel: String,    // "vs last week"
    val improving: String,     // "What's improving" body
    val roomToGrow: String,    // "Room to grow" body
)
