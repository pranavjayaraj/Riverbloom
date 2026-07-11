package com.base.feature.home

import androidx.annotation.Keep
import androidx.compose.runtime.Stable

@Keep
@Stable
data class HomeState(
    val isLoading: Boolean = false
) {
    companion object {
        fun getDefault() = HomeState()
    }
}
