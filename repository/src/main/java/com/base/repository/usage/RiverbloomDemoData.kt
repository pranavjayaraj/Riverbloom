package com.base.repository.usage

import com.base.model.domain.model.AppUsage
import com.base.model.domain.model.CheckingCircuit
import com.base.model.domain.model.DailySummary
import com.base.model.domain.model.SleepWindow
import java.time.LocalDate

/**
 * Bundled sample day so the reflection flow is demoable without any permissions ("Try demo
 * mode"). Trends are never sampled — the Stats screen uses only real [TrendAnalyzer] data.
 */
object RiverbloomDemoData {

    val summary: DailySummary
        get() = DailySummary(
            date = LocalDate.now().toString(),
            totalScreenOnMinutes = 281,  // 4h 41m
            unlockCount = 89,
            perApp = listOf(
                AppUsage("Instagram", "SOCIAL", openCount = 47, totalMinutes = 72, medianSessionSeconds = 34, longestSessionMinutes = 18, shareAfter9pm = 0.62),
                AppUsage("YouTube", "VIDEO", openCount = 12, totalMinutes = 46, medianSessionSeconds = 210, longestSessionMinutes = 22, shareAfter9pm = 0.30),
                AppUsage("WhatsApp", "MESSAGING", openCount = 31, totalMinutes = 41, medianSessionSeconds = 78, longestSessionMinutes = 12, shareAfter9pm = 0.20),
                AppUsage("Gmail", "PRODUCTIVITY", openCount = 18, totalMinutes = 22, medianSessionSeconds = 55, longestSessionMinutes = 6, shareAfter9pm = 0.10),
            ),
            firstUnlockTime = "06:55",
            minutesFromFirstUnlockToFirstSocialOpen = 1,
            estimatedSleepWindow = SleepWindow(start = "00:41", end = "06:55", durationMinutes = 374), // 6h 14m
            lateNightMinutes = 68,
            longestFocusBlockMinutes = 96,
            checkingCircuits = listOf(CheckingCircuit(listOf("WhatsApp", "Instagram", "Gmail"), count = 14)),
            compulsiveCheckingApps = listOf("Instagram"),
        )
}
