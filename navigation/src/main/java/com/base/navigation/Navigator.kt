package com.base.navigation

import kotlinx.coroutines.flow.Flow

/** One-shot navigation intents emitted by features and applied by the host. */
sealed interface NavEvent {
    data class Navigate(val screen: Screen, val singleTop: Boolean = true) : NavEvent

    /**
     * Bottom-bar tab change: shows [screen] as a top-level destination with the standard
     * dashboard semantics — the back stack is popped to the start destination (its state
     * saved), the tab is single-top, and a previously visited tab restores its state.
     */
    data class SwitchTab(val screen: Screen) : NavEvent
    data object Pop : NavEvent
    /** Pop everything above [screen]; a no-op when it is already on top. */
    data class PopTo(val screen: Screen) : NavEvent

    /**
     * Fire-and-forget request to launch a system/external Activity by its intent [action]
     * (e.g. `Settings.ACTION_USAGE_ACCESS_SETTINGS`). The payload is a pure String — the host
     * builds the real `Intent` with its own `Context` and calls `startActivity`. Never carries
     * a `Context`, Activity, or `Intent`, keeping this seam leak-safe and KMP-portable.
     */
    data class LaunchIntent(val action: String) : NavEvent
    data object Exit : NavEvent
}

/**
 * The navigation seam. Features (ViewModels) depend on this interface only — never on a
 * `NavController` or on each other. They emit events; a single host observes the [events]
 * stream (see `ObserveNavigation`) and performs the actual navigation.
 */
interface Navigator {
    val events: Flow<NavEvent>

    fun navigate(screen: Screen)
    fun switchTab(screen: Screen)
    fun pop()
    fun popTo(screen: Screen)

    /** Ask the host to launch a system/external Activity by intent [action]. */
    fun launchIntent(action: String)
    fun exit()
}
