package com.base.feature.insights

import androidx.lifecycle.SavedStateHandle
import com.base.core.network.ApiResult
import com.base.feature.insights.navigation.InsightsIntent
import com.base.feature.insights.navigation.InsightsSideEffect
import com.base.model.domain.model.TrendPeriod
import com.base.navigation.NavEvent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.orbitmvi.orbit.test.test

class InsightsViewModelTest {

    private fun viewModel(
        usageRepository: FakeUsageRepository = FakeUsageRepository(),
        navigator: FakeNavigator = FakeNavigator(),
    ) = InsightsViewModel(SavedStateHandle(), usageRepository, navigator)

    @Test
    fun `defaults to the week trend`() = runTest {
        viewModel().test(this) {
            runOnCreate()
            expectInitialState()

            val ready = awaitUntil { it.loadStatus is InsightsLoadStatus.Ready }
            assertEquals(TrendPeriod.WEEK, ready.period)
            assertEquals("headline-WEEK", ready.trend?.headline)
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `selecting month re-fetches the month trend`() = runTest {
        val repo = FakeUsageRepository()
        viewModel(usageRepository = repo).test(this) {
            runOnCreate()
            expectInitialState()
            awaitUntil { it.loadStatus is InsightsLoadStatus.Ready }

            containerHost.handleInsightsIntent(InsightsIntent.PeriodSelected(TrendPeriod.MONTH))

            val month = awaitUntil { it.period == TrendPeriod.MONTH && it.loadStatus is InsightsLoadStatus.Ready }
            assertEquals("headline-MONTH", month.trend?.headline)
            assertTrue(repo.requestedPeriods.contains(TrendPeriod.MONTH))
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `an error surfaces a message`() = runTest {
        val repo = FakeUsageRepository(trendResultFor = { ApiResult.Error(RuntimeException("boom")) })
        viewModel(usageRepository = repo).test(this) {
            runOnCreate()
            expectInitialState()

            val state = awaitUntil { it.loadStatus is InsightsLoadStatus.Error }
            assertTrue(state.loadStatus is InsightsLoadStatus.Error)

            val message = awaitSideEffect() as InsightsSideEffect.ShowMessage
            assertEquals(InsightsStrings.GENERIC_ERROR, message.message)
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `back pops`() = runTest {
        val navigator = FakeNavigator()
        viewModel(navigator = navigator).test(this) {
            runOnCreate()
            expectInitialState()
            awaitUntil { it.loadStatus is InsightsLoadStatus.Ready }

            containerHost.handleInsightsIntent(InsightsIntent.HandleBackPress)

            assertEquals(NavEvent.Pop, navigator.events.first())
            assertTrue(navigator.popped)
            cancelAndIgnoreRemainingItems()
        }
    }
}
