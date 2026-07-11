package com.base.feature.reflect.navigation

/**
 * Feature-local one-shot effects for the Reflect flow. Navigation and launching system
 * Settings are NOT here — they go through the injected [com.base.navigation.Navigator].
 */
sealed class ReflectSideEffect {
    /** Announce a transient message (e.g. an analysis error) to the user. */
    data class ShowMessage(val message: String) : ReflectSideEffect()
}
