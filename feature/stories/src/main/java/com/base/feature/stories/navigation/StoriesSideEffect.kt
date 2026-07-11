package com.base.feature.stories.navigation

/** One-shot effects the Story Highlights screen emits for the host to show. */
sealed interface StoriesSideEffect {
    data class ShowMessage(val message: String) : StoriesSideEffect
}
