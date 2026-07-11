package com.base.feature.home.navigation

sealed interface HomeIntent {
    data object HandleBackPress : HomeIntent
    data object NavigateToInsights : HomeIntent
}
