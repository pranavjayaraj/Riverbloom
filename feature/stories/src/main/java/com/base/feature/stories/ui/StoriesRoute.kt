package com.base.feature.stories.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.base.core.compose.LifecycleAwareLaunchedEffect
import com.base.feature.stories.StoriesViewModel
import com.base.feature.stories.navigation.StoriesIntent
import com.base.feature.stories.navigation.StoriesSideEffect

/**
 * Composable entry point for the Story Highlights reel. State drives the whole screen; taps and
 * system-back are forwarded as [StoriesIntent]s, and close goes through the ViewModel's Navigator.
 */
@Composable
fun StoriesRoute() {
    val viewModel: StoriesViewModel = hiltViewModel()
    val state by viewModel.stateFlow().collectAsStateWithLifecycle()
    val context = LocalContext.current

    LifecycleAwareLaunchedEffect(viewModel.sideFlow()) { effect ->
        when (effect) {
            is StoriesSideEffect.ShowMessage ->
                Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
        }
    }

    BackHandler { viewModel.handleStoriesIntent(StoriesIntent.Close) }

    StoriesScreen(
        state = state,
        onIntent = viewModel::handleStoriesIntent,
    )
}
