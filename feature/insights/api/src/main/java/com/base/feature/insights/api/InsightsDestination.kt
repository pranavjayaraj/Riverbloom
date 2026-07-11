package com.base.feature.insights.api

import com.base.navigation.Screen
import kotlinx.serialization.Serializable

/**
 * The Insights feature's destination — the "Gently downstream" trends screen with the
 * Week / Month / Year toggle. Reached from the Insights screen's "See your trends" action.
 */
@Serializable
data object InsightsDestination : Screen
