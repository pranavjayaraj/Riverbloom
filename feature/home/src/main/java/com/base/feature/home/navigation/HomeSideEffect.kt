package com.base.feature.home.navigation

sealed class HomeSideEffect {
    data class ShowToast(val message: String) : HomeSideEffect()
}
