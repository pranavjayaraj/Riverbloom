package com.base.feature.stories

import androidx.compose.ui.unit.dp

/** Copy and dimensions for the Story Highlights screen. No magic values in the UI. */
object StoriesConstants {
    val progressBarHeight = 3.dp
    val progressBarGap = 4.dp
    val screenPadding = 20.dp
    val artHeightFraction = 0.62f
    val headlineTopGap = 28.dp
    val statGap = 14.dp
}

object StoriesStrings {
    const val TITLE = "Story Highlights"
    const val SUBTITLE = "Your week, one day at a time"
    const val EMPTY = "No usage yet this week. Check back after some screen time."
    const val ERROR = "Couldn't read your usage. Grant usage access and try again."
    const val ANALYZING = "Nano Banana 2 Lite is reading your day…"
    const val RETRY = "Try again"
    const val ATTRIBUTION = "Generated on-device where possible · Nano Banana 2 Lite"
    const val STAT_SCREEN = "Screen time"
    const val STAT_UNLOCKS = "Unlocks"
    const val STAT_OPENS = "App opens"
    const val STAT_TOP = "Most used"
    const val STAT_LATE_NIGHT = "Late-night"
}
