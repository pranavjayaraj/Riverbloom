package com.base.feature.insights

import androidx.compose.ui.unit.dp

/** Copy and dimensions for the Insights screen. No magic values in the UI. */
object InsightsConstants {
    val screenPaddingH = 24.dp
    val sectionGap = 18.dp
    val cardRadius = 24.dp
    val chartHeight = 132.dp
    val barMaxWidth = 20.dp
    val badgeSize = 34.dp
}

object InsightsStrings {
    const val EYEBROW = "Your progress"
    const val TITLE = "Gently\ndownstream"
    const val TAB_WEEK = "Week"
    const val TAB_MONTH = "Month"
    const val TAB_YEAR = "Year"
    const val IMPROVING = "What's improving"
    const val ROOM_TO_GROW = "Room to grow"
    const val FOOTER = "Trends compare against your own past — never anyone else's."
    const val GENERIC_ERROR = "Couldn't load your trends. Please try again."
}
