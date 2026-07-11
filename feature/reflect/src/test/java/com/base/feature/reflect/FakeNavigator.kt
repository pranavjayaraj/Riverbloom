package com.base.feature.reflect

import com.base.navigation.NavEvent
import com.base.navigation.Navigator
import com.base.navigation.Screen
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/** Records navigation calls so ViewModel tests can assert navigate/launchIntent/exit. */
class FakeNavigator : Navigator {
    private val _events = Channel<NavEvent>(Channel.BUFFERED)
    override val events: Flow<NavEvent> = _events.receiveAsFlow()

    val navigated = mutableListOf<Screen>()
    val launchedIntents = mutableListOf<String>()
    var popped = false
        private set
    var exited = false
        private set

    override fun navigate(screen: Screen) {
        navigated += screen
        _events.trySend(NavEvent.Navigate(screen))
    }

    override fun switchTab(screen: Screen) {
        navigated += screen
        _events.trySend(NavEvent.SwitchTab(screen))
    }

    override fun pop() {
        popped = true
        _events.trySend(NavEvent.Pop)
    }

    override fun popTo(screen: Screen) {
        _events.trySend(NavEvent.PopTo(screen))
    }

    override fun launchIntent(action: String) {
        launchedIntents += action
        _events.trySend(NavEvent.LaunchIntent(action))
    }

    override fun exit() {
        exited = true
        _events.trySend(NavEvent.Exit)
    }
}
