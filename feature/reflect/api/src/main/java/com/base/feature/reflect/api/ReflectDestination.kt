package com.base.feature.reflect.api

import com.base.navigation.Screen
import kotlinx.serialization.Serializable

/**
 * The Reflect feature's destination — the Welcome → Analyzing → Insights onboarding flow, and
 * the app's start destination. The three screens are steps in the feature's own state, not
 * separate destinations; this single type is all another feature needs to navigate here.
 */
@Serializable
data object ReflectDestination : Screen
