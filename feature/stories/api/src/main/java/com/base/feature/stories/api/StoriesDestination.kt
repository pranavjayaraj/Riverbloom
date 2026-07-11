package com.base.feature.stories.api

import com.base.navigation.Screen
import kotlinx.serialization.Serializable

/**
 * The Story Highlights destination — the full-screen, tap-through reel of the last 7 days of
 * usage, narrated by "Nano Banana 2 Lite". Reached from the Insights screen's "Story Highlights"
 * button.
 */
@Serializable
data object StoriesDestination : Screen
