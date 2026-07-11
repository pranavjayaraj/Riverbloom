package com.base.feature.reflect.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.Lifecycle
import com.base.core.compose.LifecycleAwareLaunchedEffect
import com.base.feature.reflect.ReflectStep
import com.base.feature.reflect.ReflectViewModel
import com.base.feature.reflect.navigation.ReflectIntent
import com.base.feature.reflect.navigation.ReflectSideEffect

/**
 * Composable entry point for the Reflect flow. The whole flow renders from
 * [com.base.feature.reflect.ReflectState.step]; screen changes are state, not navigation.
 * Usage access is re-checked on ON_RESUME (returning from system Settings); errors surface as a
 * toast; leaving goes through the ViewModel's injected Navigator.
 */
@Composable
fun ReflectRoute() {
    val viewModel: ReflectViewModel = hiltViewModel()
    val state by viewModel.stateFlow().collectAsStateWithLifecycle()
    val context = LocalContext.current

    LifecycleAwareLaunchedEffect(viewModel.sideFlow()) { effect ->
        when (effect) {
            is ReflectSideEffect.ShowMessage ->
                Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
        }
    }

    // Coming back from the usage-access Settings screen: re-check whether it was just granted.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.handleReflectIntent(ReflectIntent.UsageAccessResumed)
    }

    BackHandler { viewModel.handleReflectIntent(ReflectIntent.HandleBackPress) }

    when (state.step) {
        ReflectStep.Welcome -> WelcomeScreen(
            onGrant = { viewModel.handleReflectIntent(ReflectIntent.GrantUsageAccessClicked) },
            onDemo = { viewModel.handleReflectIntent(ReflectIntent.TryDemoModeClicked) },
        )

        ReflectStep.Analyzing -> AnalyzingScreen(streamedChars = state.streamedChars)

        ReflectStep.Insights -> {
            val reflection = state.reflection

            if (reflection != null) {
                InsightsScreen(
                    reflection = reflection,
                    useOnDeviceAi = state.useOnDeviceAi,
                    onReflectAgain = { viewModel.handleReflectIntent(ReflectIntent.ReflectAgainClicked) },
                    onSeeTrends = { viewModel.handleReflectIntent(ReflectIntent.SeeTrendsClicked) },
                    onOpenStories = { viewModel.handleReflectIntent(ReflectIntent.StoryHighlightsClicked) },
                    onToggleAi = { viewModel.handleReflectIntent(ReflectIntent.SetAiReflections(it)) },
                )
            } else {
                AnalyzingScreen(streamedChars = state.streamedChars)
            }
        }
    }
}
