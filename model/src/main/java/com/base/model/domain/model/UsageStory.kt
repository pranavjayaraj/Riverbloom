package com.base.model.domain.model

/**
 * One day of the 7-day "Story Highlights" reel. The numeric fields are real, per-day figures
 * distilled from `UsageStatsManager` (screen time, unlocks, app opens, top app, late-night
 * minutes); [vibe] is a deterministic classification of the day used to pick the illustration.
 *
 * The interpretive layer — [headline], [visualPrompt] and the optional generated [imageBase64]
 * — is filled in on demand by the "Nano Banana 2 Lite" Gemini model and cached. Until a story
 * is generated ([isGenerated] == false) the UI shows the procedural art for [vibe] with the raw
 * stats; once generated it shows the AI headline and (if available) the generated image.
 */
data class UsageStory(
    val dateString: String,        // "yyyy-MM-dd"
    val dayLabel: String,          // localised short weekday, e.g. "Mon"
    val screenTimeMinutes: Int,
    val unlockCount: Int,
    val appOpens: Int,
    val topApp: String,
    val topAppMinutes: Int,
    val lateNightMinutes: Int,
    val vibe: String,              // one of StoryVibe ids
    val isGenerated: Boolean = false,
    val headline: String? = null,  // AI "analysisText"
    val visualPrompt: String? = null,
    val imageBase64: String? = null,
)

/**
 * The fixed set of day "vibes". Each maps 1:1 to an illustration the Story screen can render
 * procedurally, and is also the constrained vocabulary the model must choose from — so a story
 * always has a drawable visual even when image generation is unavailable.
 */
object StoryVibe {
    const val ROCKET = "rocket"                 // restless, high pickups
    const val SLEEP_MOON = "sleep_moon"         // light, low-screen day
    const val BRAIN_GLOW = "brain_glow"         // heavy focus / high screen time
    const val PARTY_CONFETTI = "party_confetti" // social-heavy day
    const val ZEN_LOTUS = "zen_lotus"           // balanced day
    const val STORM_CLOUD = "storm_cloud"       // lots of late-night scrolling

    val ALL = listOf(ROCKET, SLEEP_MOON, BRAIN_GLOW, PARTY_CONFETTI, ZEN_LOTUS, STORM_CLOUD)

    fun sanitize(raw: String?): String = raw?.trim()?.lowercase()?.takeIf { it in ALL } ?: ZEN_LOTUS
}
