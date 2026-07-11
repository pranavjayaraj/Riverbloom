package com.base.feature.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.base.feature.home.navigation.HomeIntent
import com.base.feature.home.navigation.HomeSideEffect
import com.base.feature.insights.api.InsightsDestination
import com.base.navigation.Navigator
import dagger.hilt.android.lifecycle.HiltViewModel
import org.orbitmvi.orbit.ContainerHost
import org.orbitmvi.orbit.syntax.simple.intent
import org.orbitmvi.orbit.syntax.simple.postSideEffect
import org.orbitmvi.orbit.syntax.simple.reduce
import org.orbitmvi.orbit.viewmodel.container
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val navigator: Navigator,
) : ViewModel(), ContainerHost<HomeState, HomeSideEffect> {

    override val container = container<HomeState, HomeSideEffect>(HomeState.getDefault()) {
        initData()
    }

    private fun initData() = intent {
        // Init logic here
    }

    fun handleHomeIntent(homeIntent: HomeIntent) = intent {
        when (homeIntent) {
            is HomeIntent.HandleBackPress -> navigator.pop()
            is HomeIntent.NavigateToInsights -> navigator.navigate(InsightsDestination)
        }
    }
}
