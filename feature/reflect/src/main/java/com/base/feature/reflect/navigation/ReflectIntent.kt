package com.base.feature.reflect.navigation

/** All user/UI intents for the Reflect flow. */
sealed interface ReflectIntent {
    /** "Grant usage access" — send the user to system Settings via the Navigator. */
    data object GrantUsageAccessClicked : ReflectIntent

    /** "Just looking? Try demo mode" — run the flow against the bundled sample. */
    data object TryDemoModeClicked : ReflectIntent

    /** Fired from the Route on ON_RESUME to re-check whether access was just granted. */
    data object UsageAccessResumed : ReflectIntent

    /** The refresh button on Insights — re-run the reflection. */
    data object ReflectAgainClicked : ReflectIntent

    /** "See your trends" — navigate to the Stats feature. */
    data object SeeTrendsClicked : ReflectIntent

    /** "Story Highlights" — open the 7-day usage story reel. */
    data object StoryHighlightsClicked : ReflectIntent

    /** The AI-reflections toggle changed — persist it and re-reflect. */
    data class SetAiReflections(val enabled: Boolean) : ReflectIntent

    /** System back. */
    data object HandleBackPress : ReflectIntent
}
