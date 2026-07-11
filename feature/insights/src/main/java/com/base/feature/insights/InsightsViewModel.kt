package com.base.feature.insights

import androidx.lifecycle.SavedStateHandle
import com.base.core.mvi.BaseViewModel
import com.base.core.network.ApiResult
import com.base.feature.insights.navigation.InsightsIntent
import com.base.feature.insights.navigation.InsightsSideEffect
import com.base.model.domain.UsageRepository
import com.base.model.domain.model.TrendPeriod
import com.base.navigation.Navigator
import dagger.hilt.android.lifecycle.HiltViewModel
import org.orbitmvi.orbit.syntax.simple.SimpleSyntax
import org.orbitmvi.orbit.syntax.simple.intent
import org.orbitmvi.orbit.syntax.simple.postSideEffect
import org.orbitmvi.orbit.syntax.simple.reduce
import javax.inject.Inject

/**
 * Drives the "Gently downstream" trends screen. The Week / Month / Year toggle is live state:
 * selecting a period re-fetches the [com.base.model.domain.model.Trend] through
 * [UsageRepository]. Back goes through the injected [Navigator].
 */
@HiltViewModel
class InsightsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val usageRepository: UsageRepository,
    private val navigator: Navigator,
) : BaseViewModel<InsightsState, InsightsSideEffect>(savedStateHandle) {

    override fun initialState() = InsightsState.getDefault()

    override fun initData() {
        intent { loadTrend(TrendPeriod.WEEK) }
    }

    fun handleInsightsIntent(statsIntent: InsightsIntent) = when (statsIntent) {
        is InsightsIntent.PeriodSelected -> selectPeriod(statsIntent.period)
        InsightsIntent.HandleBackPress -> back()
    }

    private fun selectPeriod(period: TrendPeriod) = intent { loadTrend(period) }

    private fun back() = intent { navigator.pop() }

    private suspend fun SimpleSyntax<InsightsState, InsightsSideEffect>.loadTrend(period: TrendPeriod) {
        reduce { state.copy(period = period, loadStatus = InsightsLoadStatus.Loading) }
        when (val result = usageRepository.trend(period)) {
            is ApiResult.Success -> reduce {
                state.copy(trend = result.data, loadStatus = InsightsLoadStatus.Ready)
            }

            is ApiResult.Error -> {
                reduce { state.copy(loadStatus = InsightsLoadStatus.Error(InsightsStrings.GENERIC_ERROR)) }
                postSideEffect(InsightsSideEffect.ShowMessage(InsightsStrings.GENERIC_ERROR))
            }
        }
    }
}
