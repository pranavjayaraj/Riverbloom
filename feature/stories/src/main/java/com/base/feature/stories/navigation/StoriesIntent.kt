package com.base.feature.stories.navigation

/** All user/UI intents for the Story Highlights screen. */
sealed interface StoriesIntent {
    /** Advance to the next day (right tap / swipe). No-op on the last story. */
    data object Next : StoriesIntent

    /** Go back to the previous day (left tap). No-op on the first story. */
    data object Previous : StoriesIntent

    /** Jump straight to a specific day (tapping its progress segment). */
    data class Select(val index: Int) : StoriesIntent

    /** Re-read usage and rebuild the reel after an error. */
    data object Retry : StoriesIntent

    /** Close the reel — return to the previous screen. */
    data object Close : StoriesIntent
}
