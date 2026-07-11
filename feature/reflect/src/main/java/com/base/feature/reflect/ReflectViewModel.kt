package com.base.feature.reflect

import android.provider.Settings
import androidx.lifecycle.SavedStateHandle
import com.base.core.mvi.BaseViewModel
import com.base.core.network.ApiResult
import com.base.feature.reflect.navigation.ReflectIntent
import com.base.feature.reflect.navigation.ReflectSideEffect
import com.base.feature.insights.api.InsightsDestination
import com.base.feature.stories.api.StoriesDestination
import com.base.model.domain.NotificationSignalSource
import com.base.model.domain.ReflectionEngine
import com.base.model.domain.SettingsRepository
import com.base.model.domain.UsageAccessController
import com.base.model.domain.UsageRepository
import com.base.navigation.Navigator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import org.orbitmvi.orbit.syntax.simple.SimpleSyntax
import org.orbitmvi.orbit.syntax.simple.intent
import org.orbitmvi.orbit.syntax.simple.postSideEffect
import org.orbitmvi.orbit.syntax.simple.reduce
import javax.inject.Inject

/**
 * Drives the Welcome → Analyzing → Insights flow. Reads on-device usage through
 * [UsageRepository], distils it with [ReflectionEngine] (enriched by [NotificationSignalSource]),
 * and gates entry on the PACKAGE_USAGE_STATS grant probed via [UsageAccessController]. Sending
 * the user to system Settings and navigating to Stats both go through the injected [Navigator]
 * — never a side effect, never from the UI.
 */
@HiltViewModel
class ReflectViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val usageRepository: UsageRepository,
    private val reflectionEngine: ReflectionEngine,
    private val notificationSignalSource: NotificationSignalSource,
    private val usageAccessController: UsageAccessController,
    private val settingsRepository: SettingsRepository,
    private val navigator: Navigator,
) : BaseViewModel<ReflectState, ReflectSideEffect>(savedStateHandle) {

    override fun initialState() = ReflectState.getDefault()

    /** Seed the AI-reflections toggle, then, if access is already granted, reflect straight away. */
    override fun initData() {
        intent {
            val useAi = settingsRepository.useOnDeviceAi.first()
            val granted = usageAccessController.hasUsageAccess()
            reduce { state.copy(useOnDeviceAi = useAi, hasUsageAccess = granted) }
            if (granted) runAnalysis(demo = false)
        }
    }

    fun handleReflectIntent(reflectIntent: ReflectIntent) = when (reflectIntent) {
        ReflectIntent.GrantUsageAccessClicked -> openUsageAccessSettings()
        ReflectIntent.TryDemoModeClicked -> startDemo()
        ReflectIntent.UsageAccessResumed -> onUsageAccessResumed()
        ReflectIntent.ReflectAgainClicked -> reflectAgain()
        ReflectIntent.SeeTrendsClicked -> openStats()
        ReflectIntent.StoryHighlightsClicked -> openStories()
        is ReflectIntent.SetAiReflections -> setAiReflections(reflectIntent.enabled)
        ReflectIntent.HandleBackPress -> back()
    }

    private fun startDemo() = intent { runAnalysis(demo = true) }

    /** Persist the toggle and re-reflect so the change is visible immediately. */
    private fun setAiReflections(enabled: Boolean) = intent {
        settingsRepository.setUseOnDeviceAi(enabled)
        reduce { state.copy(useOnDeviceAi = enabled) }
        if (state.reflection != null || state.step is ReflectStep.Insights) {
            runAnalysis(demo = state.isDemoMode)
        }
    }

    private fun reflectAgain() = intent { runAnalysis(demo = state.isDemoMode) }

    private fun openStats() = intent { navigator.navigate(InsightsDestination) }

    private fun openStories() = intent { navigator.navigate(StoriesDestination) }

    private fun back() = intent { navigator.exit() }

    /** Send the user to the usage-access Settings screen; the Route re-checks on resume. */
    private fun openUsageAccessSettings() = intent {
        navigator.launchIntent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
    }

    /** On returning from Settings: if access is newly granted, advance and reflect. */
    private fun onUsageAccessResumed() = intent {
        val granted = usageAccessController.hasUsageAccess()
        val newlyGranted = granted && !state.hasUsageAccess
        reduce { state.copy(hasUsageAccess = granted) }
        if (newlyGranted && state.step is ReflectStep.Welcome) runAnalysis(demo = false)
    }

    /** The Analyzing → Insights work: fetch summary, enrich, reflect, respect the min dwell. */
    private suspend fun SimpleSyntax<ReflectState, ReflectSideEffect>.runAnalysis(demo: Boolean) {
        reduce {
            state.copy(
                step = ReflectStep.Analyzing,
                isDemoMode = demo,
                loadStatus = LoadStatus.Loading,
                reflection = null,
                streamedChars = 0,
            )
        }
        val startedAt = System.currentTimeMillis()

        when (val summary = usageRepository.todaySummary(demo)) {
            is ApiResult.Success -> {
                val signals = notificationSignalSource.snapshotToday()
                val reflection = reflectionEngine.reflect(summary.data, signals) { chars ->
                    reduce { state.copy(streamedChars = chars) }
                }
                when (reflection) {
                    is ApiResult.Success -> {
                        ensureMinDwell(startedAt)
                        reduce {
                            state.copy(
                                step = ReflectStep.Insights,
                                reflection = reflection.data,
                                loadStatus = LoadStatus.Ready,
                            )
                        }
                    }

                    is ApiResult.Error -> fail()
                }
            }

            is ApiResult.Error -> fail()
        }
    }

    /** Analysis failed (most often a revoked usage grant) — fall back to Welcome and announce it. */
    private suspend fun SimpleSyntax<ReflectState, ReflectSideEffect>.fail() {
        val granted = usageAccessController.hasUsageAccess()
        reduce {
            state.copy(
                step = if (granted) state.step else ReflectStep.Welcome,
                hasUsageAccess = granted,
                loadStatus = LoadStatus.Error(ReflectStrings.GENERIC_ERROR),
            )
        }
        postSideEffect(ReflectSideEffect.ShowMessage(ReflectStrings.GENERIC_ERROR))
    }

    private suspend fun ensureMinDwell(startedAt: Long) {
        val elapsed = System.currentTimeMillis() - startedAt
        if (elapsed < ReflectConstants.MIN_DWELL_MS) {
            delay(ReflectConstants.MIN_DWELL_MS - elapsed)
        }
    }
}
