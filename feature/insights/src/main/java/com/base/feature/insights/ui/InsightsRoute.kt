package com.base.feature.insights.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.base.core.compose.LifecycleAwareLaunchedEffect
import com.base.feature.insights.InsightsViewModel
import com.base.feature.insights.navigation.InsightsIntent
import com.base.feature.insights.navigation.InsightsSideEffect

/**
 * Composable entry point for the Insights screen. State drives the whole screen; back goes through
 * the ViewModel's injected Navigator.
 */
@Composable
fun InsightsRoute() {
    val viewModel: InsightsViewModel = hiltViewModel()
    val state by viewModel.stateFlow().collectAsStateWithLifecycle()
    val context = LocalContext.current

    LifecycleAwareLaunchedEffect(viewModel.sideFlow()) { effect ->
        when (effect) {
            is InsightsSideEffect.ShowMessage ->
                Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
        }
    }

    BackHandler { viewModel.handleInsightsIntent(InsightsIntent.HandleBackPress) }

    InsightsScreen(
        state = state,
        onPeriod = { viewModel.handleInsightsIntent(InsightsIntent.PeriodSelected(it)) },
    )
}
