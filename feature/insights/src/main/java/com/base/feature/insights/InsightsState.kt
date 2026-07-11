package com.base.feature.insights

import androidx.compose.runtime.Stable
import com.base.model.domain.model.Trend
import com.base.model.domain.model.TrendPeriod

/**
 * Immutable UI state for the Insights screen. The Week / Month / Year toggle is live — it is
 * [period] in state, changed by intent and re-fetched. Build new state only with [getDefault]
 * + `copy`.
 */
@Stable
data class InsightsState(
    val period: TrendPeriod = TrendPeriod.WEEK,
    val trend: Trend? = null,
    val loadStatus: InsightsLoadStatus = InsightsLoadStatus.Loading,
) {
    companion object {
        fun getDefault() = InsightsState()
    }
}

sealed interface InsightsLoadStatus {
    data object Loading : InsightsLoadStatus
    data object Ready : InsightsLoadStatus
    data class Error(val message: String) : InsightsLoadStatus
}
