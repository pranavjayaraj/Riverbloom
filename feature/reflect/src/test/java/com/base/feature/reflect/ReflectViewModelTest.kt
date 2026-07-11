package com.base.feature.reflect

import android.provider.Settings
import androidx.lifecycle.SavedStateHandle
import com.base.core.network.ApiResult
import com.base.feature.reflect.navigation.ReflectIntent
import com.base.feature.reflect.navigation.ReflectSideEffect
import com.base.feature.insights.api.InsightsDestination
import com.base.navigation.NavEvent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.orbitmvi.orbit.test.test

class ReflectViewModelTest {

    private fun viewModel(
        usageRepository: FakeUsageRepository = FakeUsageRepository(),
        reflectionEngine: FakeReflectionEngine = FakeReflectionEngine(),
        signalSource: FakeNotificationSignalSource = FakeNotificationSignalSource(),
        accessController: FakeUsageAccessController = FakeUsageAccessController(),
        settings: FakeSettingsRepository = FakeSettingsRepository(),
        navigator: FakeNavigator = FakeNavigator(),
    ) = ReflectViewModel(
        SavedStateHandle(),
        usageRepository,
        reflectionEngine,
        signalSource,
        accessController,
        settings,
        navigator,
    )

    @Test
    fun `without usage access it opens on Welcome`() = runTest {
        viewModel(accessController = FakeUsageAccessController(granted = false)).test(this) {
            runOnCreate()
            val initial = awaitState()
            assertEquals(ReflectStep.Welcome, initial.step)
            assertFalse(initial.hasUsageAccess)
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `with usage access already granted it reflects on launch`() = runTest {
        viewModel(accessController = FakeUsageAccessController(granted = true)).test(this) {
            runOnCreate()
            expectInitialState()

            val insights = awaitUntil { it.step == ReflectStep.Insights }
            assertTrue(insights.hasUsageAccess)
            assertFalse(insights.isDemoMode)
            assertNotNull(insights.reflection)
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `grant clicked launches the usage-access settings screen`() = runTest {
        val navigator = FakeNavigator()
        viewModel(navigator = navigator).test(this) {
            expectInitialState()

            containerHost.handleReflectIntent(ReflectIntent.GrantUsageAccessClicked)

            val event = navigator.events.first() as NavEvent.LaunchIntent
            assertEquals(Settings.ACTION_USAGE_ACCESS_SETTINGS, event.action)
            assertEquals(listOf(Settings.ACTION_USAGE_ACCESS_SETTINGS), navigator.launchedIntents)
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `demo mode runs the analysis and reaches Insights`() = runTest {
        val repo = FakeUsageRepository()
        viewModel(usageRepository = repo).test(this) {
            expectInitialState()

            containerHost.handleReflectIntent(ReflectIntent.TryDemoModeClicked)

            val insights = awaitUntil { it.step == ReflectStep.Insights }
            assertTrue(insights.isDemoMode)
            assertEquals(true, repo.lastDemoRequested)
            assertNotNull(insights.reflection)
            assertEquals(LoadStatus.Ready, insights.loadStatus)
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `granting access on resume advances to Insights`() = runTest {
        val access = FakeUsageAccessController(granted = false)
        viewModel(accessController = access).test(this) {
            expectInitialState()

            access.granted = true
            containerHost.handleReflectIntent(ReflectIntent.UsageAccessResumed)

            val insights = awaitUntil { it.step == ReflectStep.Insights }
            assertTrue(insights.hasUsageAccess)
            assertFalse(insights.isDemoMode)
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `a repository error surfaces a message and returns to Welcome`() = runTest {
        val repo = FakeUsageRepository(summaryResult = ApiResult.Error(RuntimeException("no access")))
        viewModel(usageRepository = repo).test(this) {
            expectInitialState()

            containerHost.handleReflectIntent(ReflectIntent.TryDemoModeClicked)

            val state = awaitUntil { it.loadStatus is LoadStatus.Error }
            assertEquals(ReflectStep.Welcome, state.step)

            val message = awaitSideEffect() as ReflectSideEffect.ShowMessage
            assertEquals(ReflectStrings.GENERIC_ERROR, message.message)
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `see trends navigates to Stats`() = runTest {
        val navigator = FakeNavigator()
        viewModel(navigator = navigator).test(this) {
            expectInitialState()

            containerHost.handleReflectIntent(ReflectIntent.SeeTrendsClicked)

            val event = navigator.events.first() as NavEvent.Navigate
            assertEquals(InsightsDestination, event.screen)
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `toggling AI reflections off persists the choice and re-reflects`() = runTest {
        val settings = FakeSettingsRepository(initial = true)
        viewModel(settings = settings).test(this) {
            expectInitialState()

            containerHost.handleReflectIntent(ReflectIntent.TryDemoModeClicked)
            awaitUntil { it.step == ReflectStep.Insights }

            containerHost.handleReflectIntent(ReflectIntent.SetAiReflections(false))

            val toggled = awaitUntil { !it.useOnDeviceAi && it.step == ReflectStep.Insights }
            assertFalse(toggled.useOnDeviceAi)
            assertEquals(false, settings.lastSet)
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `back exits the app`() = runTest {
        val navigator = FakeNavigator()
        viewModel(navigator = navigator).test(this) {
            expectInitialState()

            containerHost.handleReflectIntent(ReflectIntent.HandleBackPress)

            assertEquals(NavEvent.Exit, navigator.events.first())
            assertTrue(navigator.exited)
            cancelAndIgnoreRemainingItems()
        }
    }
}
