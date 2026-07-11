package com.base.repository.stories

import android.util.Log
import com.base.model.domain.model.StoryVibe
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// ── Gemini REST payloads ─────────────────────────────────────────────────────

data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null,
)

data class Content(val parts: List<Part>)

data class Part(val text: String? = null, val inlineData: InlineData? = null)

data class InlineData(val mimeType: String, val data: String)

data class GenerationConfig(
    val responseMimeType: String? = null,
    val temperature: Double? = null,
    val responseModalities: List<String>? = null,
)

data class GenerateContentResponse(val candidates: List<Candidate>? = null)

data class Candidate(val content: Content? = null)

/** The structured reply we ask "Nano Banana 2 Lite" for. */
data class NanoBananaAnalysis(
    val analysisText: String,
    val illustrationType: String,
    val visualPrompt: String,
)

private interface GeminiApiService {
    @POST("v1beta/models/gemini-2.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest,
    ): GenerateContentResponse

    @POST("v1beta/models/gemini-2.5-flash-image:generateContent")
    suspend fun generateImage(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest,
    ): GenerateContentResponse
}

/**
 * "Nano Banana 2 Lite" — the day-highlight generator. [analyzeDay] asks Gemini for a witty,
 * stats-grounded one-liner plus an illustration choice and an image prompt; [generateImage]
 * renders that prompt with the Gemini image model and returns base64 PNG bytes.
 *
 * Every call degrades gracefully: a blank [apiKey] or any network/parse error falls back to a
 * fully on-device, deterministic analysis keyed off the day's [StoryVibe], so the reel always
 * has a headline and a drawable visual.
 */
class NanoBananaClient(private val apiKey: String) {

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val analysisAdapter = moshi.adapter(NanoBananaAnalysis::class.java)

    private val service: GeminiApiService by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(45, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(45, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    val hasKey: Boolean get() = apiKey.isNotBlank()

    suspend fun analyzeDay(story: UsageStoryEntity): NanoBananaAnalysis = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) return@withContext localFallback(story)

        val prompt = """
            Analyze this single day of PHONE USAGE and turn it into a fun, shareable highlight.
            - Date: ${story.dateString} (${story.dayLabel})
            - Screen time: ${story.screenTimeMinutes} minutes
            - Phone unlocks: ${story.unlockCount}
            - App opens: ${story.appOpens}
            - Most-used app: ${story.topApp} (${story.topAppMinutes} min)
            - Late-night minutes (22:00–02:00): ${story.lateNightMinutes}

            Be specific to these exact numbers. Funny, warm, a little cheeky — never shaming.
            Pick exactly one illustrationType that fits the day:
            - "rocket" (restless, tons of pickups)
            - "sleep_moon" (light, low-screen, restful day)
            - "brain_glow" (deep focus / very high screen time)
            - "party_confetti" (social-app heavy day)
            - "zen_lotus" (calm, balanced day)
            - "storm_cloud" (lots of late-night scrolling)
            Also write a vivid visual prompt for a cute cartoon banana mascot embodying this day.
        """.trimIndent()

        val systemInstruction = """
            You are 'Nano Banana 2 Lite', a witty, upbeat digital-wellbeing sidekick.
            Return ONLY a JSON object exactly matching:
            {"analysisText":"funny one-liner citing the real numbers","illustrationType":"one of: rocket, sleep_moon, brain_glow, party_confetti, zen_lotus, storm_cloud","visualPrompt":"detailed image prompt starring a banana mascot"}
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(listOf(Part(text = prompt)))),
            generationConfig = GenerationConfig(temperature = 0.82, responseMimeType = "application/json"),
            systemInstruction = Content(listOf(Part(text = systemInstruction))),
        )

        try {
            val json = service.generateContent(apiKey, request)
                .candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: error("empty Gemini response")
            val parsed = analysisAdapter.fromJson(json) ?: error("unparseable analysis")
            // Constrain the model's illustration choice to a vibe the UI can actually draw.
            parsed.copy(illustrationType = StoryVibe.sanitize(parsed.illustrationType))
        } catch (e: Exception) {
            Log.e(TAG, "analyzeDay failed, using on-device fallback: ${e.message}", e)
            localFallback(story)
        }
    }

    suspend fun generateImage(prompt: String): String? = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) return@withContext null
        val finalPrompt = "Cute comic vector style, vibrant colors, flat design, plain background. $prompt"
        val request = GenerateContentRequest(
            contents = listOf(Content(listOf(Part(text = finalPrompt)))),
            generationConfig = GenerationConfig(responseModalities = listOf("TEXT", "IMAGE")),
        )
        try {
            service.generateImage(apiKey, request)
                .candidates?.firstOrNull()?.content?.parts
                ?.firstOrNull { it.inlineData?.mimeType?.startsWith("image/") == true }
                ?.inlineData?.data
        } catch (e: Exception) {
            Log.e(TAG, "generateImage failed: ${e.message}", e)
            null
        }
    }

    private fun localFallback(story: UsageStoryEntity): NanoBananaAnalysis {
        val hrs = story.screenTimeMinutes / 60
        val mins = story.screenTimeMinutes % 60
        val screen = if (hrs > 0) "${hrs}h ${mins}m" else "${mins}m"
        val text = when (story.vibe) {
            StoryVibe.ROCKET ->
                "${story.unlockCount} unlocks — your thumb ran a marathon. ${story.topApp} led the charge!"
            StoryVibe.SLEEP_MOON ->
                "Only $screen of screen time. A gloriously light phone day — well played."
            StoryVibe.BRAIN_GLOW ->
                "$screen locked in, mostly on ${story.topApp}. Deep-focus mode: fully engaged."
            StoryVibe.PARTY_CONFETTI ->
                "${story.topApp} stole the show today with ${story.topAppMinutes} social minutes. Very online, very fun."
            StoryVibe.STORM_CLOUD ->
                "${story.lateNightMinutes} late-night minutes. The 2am scroll called and you answered — tomorrow's a fresh start."
            else ->
                "$screen of screen time across ${story.appOpens} opens. A calm, balanced day. Nicely done."
        }
        val visual = when (story.vibe) {
            StoryVibe.ROCKET -> "A sporty banana riding a rocket through a starry sky."
            StoryVibe.SLEEP_MOON -> "A cozy banana in a nightcap dozing on a crescent moon."
            StoryVibe.BRAIN_GLOW -> "A studious banana with glasses glowing with focused ideas."
            StoryVibe.PARTY_CONFETTI -> "A cheerful banana tossing colorful confetti at a party."
            StoryVibe.STORM_CLOUD -> "A little banana under a tiny rain cloud holding an umbrella at night."
            else -> "A serene banana meditating on a lotus flower."
        }
        return NanoBananaAnalysis(text, story.vibe, visual)
    }

    private companion object {
        const val TAG = "NanoBananaClient"
    }
}
