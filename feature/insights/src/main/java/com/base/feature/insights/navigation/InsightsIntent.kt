package com.base.feature.insights.navigation

import com.base.model.domain.model.TrendPeriod

/** All user/UI intents for the Insights screen. */
sealed interface InsightsIntent {
    /** The Week / Month / Year toggle changed. */
    data class PeriodSelected(val period: TrendPeriod) : InsightsIntent

    /** System back — return to the previous screen. */
    data object HandleBackPress : InsightsIntent
}
