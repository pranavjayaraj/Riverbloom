package com.base.repository.usage

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import com.base.model.domain.model.AppCategory
import com.base.model.domain.model.AppUsage
import com.base.model.domain.model.CheckingCircuit
import com.base.model.domain.model.DailySummary
import com.base.model.domain.model.SleepWindow
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

/**
 * The core engineering of Riverbloom: reconstructs app sessions from raw
 * [UsageStatsManager] events and distils them into a [DailySummary].
 *
 * Session reconstruction rules:
 *  - Sessions are paired ACTIVITY_RESUMED / ACTIVITY_PAUSED events per package.
 *  - Overlapping activities within the same package are merged (resume-count per package).
 *  - A RESUMED with no matching PAUSED (screen turned off mid-session) is closed
 *    at the next SCREEN_NON_INTERACTIVE event.
 *  - Sessions shorter than 3 seconds are discarded as noise.
 */
class UsageAnalyzer @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    data class Session(
        val packageName: String,
        val startMs: Long,
        val endMs: Long,
    ) {
        val durationMs: Long get() = endMs - startMs
    }

    private val zone: ZoneId = ZoneId.systemDefault()
    private val timeFmt = DateTimeFormatter.ofPattern("HH:mm")

    fun analyzeToday(): DailySummary {
        val end = System.currentTimeMillis()
        val begin = end - 24L * 60 * 60 * 1000
        return analyze(begin, end)
    }

    fun analyze(begin: Long, end: Long): DailySummary {
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val events = usm.queryEvents(begin, end)

        val sessions = mutableListOf<Session>()
        val unlockTimes = mutableListOf<Long>()
        val screenOnAt = mutableListOf<Long>()   // SCREEN_INTERACTIVE timestamps
        val screenOffAt = mutableListOf<Long>()  // SCREEN_NON_INTERACTIVE timestamps

        // Per-package open state: how many activities are currently resumed, and
        // when the merged session began.
        data class OpenState(var resumedCount: Int, var startMs: Long)
        val open = mutableMapOf<String, OpenState>()

        var totalScreenOnMs = 0L
        var lastScreenOn: Long = -1

        val event = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val pkg = event.packageName ?: continue
            val ts = event.timeStamp

            when (event.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> {
                    if (AppCategories.isExcluded(context, pkg)) continue
                    val state = open[pkg]
                    if (state == null) {
                        open[pkg] = OpenState(resumedCount = 1, startMs = ts)
                    } else {
                        // Overlapping activity in the same package: merge.
                        state.resumedCount++
                    }
                }

                UsageEvents.Event.ACTIVITY_PAUSED -> {
                    val state = open[pkg] ?: continue  // PAUSED without RESUMED (window edge) — ignore
                    state.resumedCount--
                    if (state.resumedCount <= 0) {
                        closeSession(sessions, pkg, state.startMs, ts)
                        open.remove(pkg)
                    }
                }

                UsageEvents.Event.SCREEN_INTERACTIVE -> {
                    lastScreenOn = ts
                    screenOnAt += ts
                }

                UsageEvents.Event.SCREEN_NON_INTERACTIVE -> {
                    screenOffAt += ts
                    if (lastScreenOn >= 0) {
                        totalScreenOnMs += ts - lastScreenOn
                        lastScreenOn = -1
                    }
                    // Screen off cuts every open session short: close them all here.
                    for ((openPkg, state) in open) {
                        closeSession(sessions, openPkg, state.startMs, ts)
                    }
                    open.clear()
                }

                UsageEvents.Event.KEYGUARD_HIDDEN -> {
                    unlockTimes += ts
                }
            }
        }

        // Window edge: sessions/screen-time still open at `end`.
        if (lastScreenOn >= 0) totalScreenOnMs += end - lastScreenOn
        for ((openPkg, state) in open) {
            closeSession(sessions, openPkg, state.startMs, end)
        }
        open.clear()

        sessions.sortBy { it.startMs }
        return summarize(sessions, unlockTimes, screenOffAt, totalScreenOnMs, begin, end)
    }

    private fun closeSession(sessions: MutableList<Session>, pkg: String, start: Long, end: Long) {
        if (end - start >= 3_000) {  // discard <3s noise
            sessions += Session(pkg, start, end)
        }
    }

    // ---------------------------------------------------------------- summary

    private fun summarize(
        sessions: List<Session>,
        unlockTimes: List<Long>,
        screenOffAt: List<Long>,
        totalScreenOnMs: Long,
        begin: Long,
        end: Long,
    ): DailySummary {
        val byPkg = sessions.groupBy { it.packageName }
        val categories = byPkg.keys.associateWith { AppCategories.categoryOf(context, it) }
        val labels = byPkg.keys.associateWith { AppCategories.labelOf(context, it) }

        // Per-app stats
        val perApp = byPkg.map { (pkg, appSessions) ->
            val durationsSec = appSessions.map { it.durationMs / 1000.0 }.sorted()
            val median = durationsSec[durationsSec.size / 2]
            val after9pmMs = appSessions.sumOf { msAfterHour(it, 21) }
            val totalMs = appSessions.sumOf { it.durationMs }
            AppUsage(
                appName = labels.getValue(pkg),
                category = categories.getValue(pkg).name,
                openCount = appSessions.size,
                totalMinutes = (totalMs / 60_000).toInt(),
                medianSessionSeconds = median.toInt(),
                longestSessionMinutes = (appSessions.maxOf { it.durationMs } / 60_000).toInt(),
                shareAfter9pm = if (totalMs > 0) (after9pmMs.toDouble() / totalMs).round2() else 0.0,
            )
        }.sortedByDescending { it.totalMinutes }

        val distractionCats = setOf(AppCategory.SOCIAL, AppCategory.VIDEO, AppCategory.GAMES)
        fun isSocial(s: Session) = categories[s.packageName] == AppCategory.SOCIAL
        fun isDistraction(s: Session) = categories[s.packageName] in distractionCats

        // First unlock + minutes to first social open
        val sleepWindow = estimateSleepWindow(unlockTimes, screenOffAt)
        val wakeUnlock = sleepWindow?.wakeUnlockMs ?: unlockTimes.minOrNull()
        val firstSocialAfterWake = wakeUnlock?.let { wake ->
            sessions.firstOrNull { it.startMs >= wake && isSocial(it) }
        }
        val minutesToFirstSocial = if (wakeUnlock != null && firstSocialAfterWake != null)
            ((firstSocialAfterWake.startMs - wakeUnlock) / 60_000).toInt() else null

        // Late-night social + video minutes, 22:00–02:00
        val lateNightMs = sessions
            .filter { categories[it.packageName] in setOf(AppCategory.SOCIAL, AppCategory.VIDEO) }
            .sumOf { msInLateNight(it) }

        // Longest focus block 09:00–18:00: longest stretch without a distraction session
        val longestFocusMin = longestFocusBlock(sessions.filter { isDistraction(it) }, begin, end)

        // Checking circuits: consecutive distinct app opens, n-grams of length 2–3
        val circuits = checkingCircuits(sessions, labels)

        // Compulsive checking: opened often, briefly
        val compulsive = perApp
            .filter { it.openCount >= 15 && it.medianSessionSeconds <= 60 }
            .map { it.appName }

        return DailySummary(
            date = LocalDate.now(zone).toString(),
            totalScreenOnMinutes = (totalScreenOnMs / 60_000).toInt(),
            unlockCount = unlockTimes.size,
            perApp = perApp.take(12),
            firstUnlockTime = wakeUnlock?.let { fmt(it) },
            minutesFromFirstUnlockToFirstSocialOpen = minutesToFirstSocial,
            estimatedSleepWindow = sleepWindow?.window,
            lateNightMinutes = (lateNightMs / 60_000).toInt(),
            longestFocusBlockMinutes = longestFocusMin,
            checkingCircuits = circuits,
            compulsiveCheckingApps = compulsive,
        )
    }

    // ------------------------------------------------------------ sleep window

    private data class SleepEstimate(val window: SleepWindow, val wakeUnlockMs: Long)

    /** Estimated sleep = last screen-off before 4 AM → first unlock after 4 AM. */
    private fun estimateSleepWindow(unlockTimes: List<Long>, screenOffAt: List<Long>): SleepEstimate? {
        val today4am = LocalDate.now(zone).atTime(4, 0).atZone(zone).toInstant().toEpochMilli()
        val lastOffBefore4 = screenOffAt.filter { it < today4am }.maxOrNull() ?: return null
        val firstUnlockAfter4 = unlockTimes.filter { it >= today4am }.minOrNull() ?: return null
        if (firstUnlockAfter4 <= lastOffBefore4) return null
        val duration = ((firstUnlockAfter4 - lastOffBefore4) / 60_000).toInt()
        return SleepEstimate(
            SleepWindow(fmt(lastOffBefore4), fmt(firstUnlockAfter4), duration),
            firstUnlockAfter4,
        )
    }

    // ------------------------------------------------------------- focus block

    private fun longestFocusBlock(distractionSessions: List<Session>, begin: Long, end: Long): Int {
        val dayStart = LocalDate.now(zone).atTime(9, 0).atZone(zone).toInstant().toEpochMilli()
        val dayEnd = LocalDate.now(zone).atTime(18, 0).atZone(zone).toInstant().toEpochMilli()
        val lo = maxOf(dayStart, begin)
        val hi = minOf(dayEnd, end)
        if (hi <= lo) return 0

        // Distraction intervals clipped to the 09:00–18:00 window
        val intervals = distractionSessions
            .mapNotNull {
                val s = maxOf(it.startMs, lo)
                val e = minOf(it.endMs, hi)
                if (e > s) s to e else null
            }
            .sortedBy { it.first }

        var longest = 0L
        var cursor = lo
        for ((s, e) in intervals) {
            if (s > cursor) longest = maxOf(longest, s - cursor)
            cursor = maxOf(cursor, e)
        }
        longest = maxOf(longest, hi - cursor)
        return (longest / 60_000).toInt()
    }

    // -------------------------------------------------------- checking circuits

    /**
     * Top 2 most frequent consecutive app-open sequences of length 2–3. Consecutive means the
     * next app was opened within 2 minutes of the previous session ending — a "circuit" of
     * restless checking, not two unrelated opens.
     */
    private fun checkingCircuits(sessions: List<Session>, labels: Map<String, String>): List<CheckingCircuit> {
        val maxGapMs = 2 * 60_000L
        // Collapse to the sequence of distinct app opens
        val opens = mutableListOf<Session>()
        for (s in sessions) {
            if (opens.isNotEmpty() && opens.last().packageName == s.packageName) continue
            opens += s
        }

        val counts = mutableMapOf<List<String>, Int>()
        for (n in 2..3) {
            for (i in 0..opens.size - n) {
                var chained = true
                for (j in i until i + n - 1) {
                    if (opens[j + 1].startMs - opens[j].endMs > maxGapMs) { chained = false; break }
                }
                if (!chained) continue
                val seq = (i until i + n).map { labels.getValue(opens[it].packageName) }
                if (seq.toSet().size != seq.size) continue  // skip A→B→A style repeats
                counts[seq] = (counts[seq] ?: 0) + 1
            }
        }

        return counts.entries
            .filter { it.value >= 3 }
            .sortedWith(compareByDescending<Map.Entry<List<String>, Int>> { it.value }.thenByDescending { it.key.size })
            .take(2)
            .map { CheckingCircuit(it.key, it.value) }
    }

    // ----------------------------------------------------------------- helpers

    /** Milliseconds of a session that fall after [hour]:00 local time (same day as session start). */
    private fun msAfterHour(s: Session, hour: Int): Long {
        val startDay = Instant.ofEpochMilli(s.startMs).atZone(zone).toLocalDate()
        val cutoff = startDay.atTime(hour, 0).atZone(zone).toInstant().toEpochMilli()
        return (s.endMs - maxOf(s.startMs, cutoff)).coerceAtLeast(0)
    }

    /** Milliseconds of a session that fall within 22:00–02:00 (evening of either bounding day). */
    private fun msInLateNight(s: Session): Long {
        var total = 0L
        val startDay = Instant.ofEpochMilli(s.startMs).atZone(zone).toLocalDate()
        for (day in listOf(startDay.minusDays(1), startDay)) {
            val from = day.atTime(22, 0).atZone(zone).toInstant().toEpochMilli()
            val to = day.plusDays(1).atTime(2, 0).atZone(zone).toInstant().toEpochMilli()
            val overlap = minOf(s.endMs, to) - maxOf(s.startMs, from)
            if (overlap > 0) total += overlap
        }
        return total
    }

    private fun fmt(ms: Long): String =
        LocalDateTime.ofInstant(Instant.ofEpochMilli(ms), zone).format(timeFmt)

    private fun Double.round2(): Double = kotlin.math.round(this * 100) / 100
}
