package com.base.feature.reflect

import androidx.compose.ui.unit.dp

/** Copy, timings and dimensions for the Reflect flow. No magic values in the UI. */
object ReflectConstants {

    /** Minimum time the Analyzing screen is shown, so it never flickers past on fast devices. */
    const val MIN_DWELL_MS = 2400L

    // Layout
    val screenPaddingH = 30.dp
    val logoSize = 80.dp
    val headerBadgeSize = 34.dp
    val ctaHeight = 58.dp
    val cardRadius = 24.dp
    val statTileGap = 10.dp
    val sectionGap = 18.dp
}

/** Static, user-facing copy for the Reflect flow. Dynamic reflection text comes from the engine. */
object ReflectStrings {
    const val BRAND = "Riverbloom"
    const val WELCOME_TITLE = "See the habits\nyou can't see."
    const val WELCOME_BODY =
        "Riverbloom reads your day and reflects it back — gently. No streaks, no scores, no scolding."
    const val PERMISSION_TITLE = "Why usage access?"
    const val PERMISSION_BODY =
        "To notice your patterns, Riverbloom needs to see when apps open and close. Everything " +
            "stays on your phone — only an anonymous daily summary is ever shared, and only to " +
            "write your reflection."
    const val GRANT_CTA = "Grant usage access"
    const val DEMO_CTA = "Just looking? Try demo mode"

    val ANALYZING_LINES = listOf("Reading your day…", "Noticing patterns…", "Reflecting…")
    const val ANALYZING_CAPTION = "Your data stays on this phone"
    const val ANALYZING_WRITING = "Writing your reflection…"
    const val ANALYZING_WORDS_SUFFIX = "words so far"

    const val INSIGHTS_TITLE = "Your day,\nreflected"
    const val STAT_SCREEN_TIME = "screen time"
    const val STAT_UNLOCKS = "unlocks"
    const val STAT_TOP_APP_SUFFIX = "top app"
    const val SEE_TRENDS = "See your trends"
    const val STORY_HIGHLIGHTS = "✨  Story Highlights"
    const val INSIGHTS_FOOTER = "Insights are reflections, not medical advice."
    const val REFLECT_AGAIN_DESC = "Reflect again"
    const val AI_TOGGLE_LABEL = "On-device AI reflections"
    const val AI_TOGGLE_ON_HINT = "Written by Gemma, on your phone"
    const val AI_TOGGLE_OFF_HINT = "Reflections are paused"

    // Shown in place of the cards when there are no insights to show.
    const val EMPTY_OFF_TITLE = "Reflections are off"
    const val EMPTY_OFF_BODY =
        "Turn on on-device AI reflections below and Riverbloom will interpret your day — gently, " +
            "and entirely on your phone."
    const val EMPTY_UNAVAILABLE_TITLE = "No reflection right now"
    const val EMPTY_UNAVAILABLE_BODY =
        "The on-device model couldn't write a reflection for today. Your day's numbers are still " +
            "here — try again in a moment."

    const val GENERIC_ERROR = "Something went wrong reading your day. Please try again."
}
