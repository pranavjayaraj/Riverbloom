package com.base.repository.stories

import com.base.core.network.ApiResult
import com.base.model.domain.StoriesRepository
import com.base.model.domain.model.UsageStory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [StoriesRepository] backed by [UsageWeekSource] (real usage stats) + a Room cache + the
 * [NanoBananaClient]. The cache is a rolling 7-day queue: [refreshWeek] refreshes the numbers
 * for each day while preserving any already-generated headline/image, and [generate] fills in
 * the interpretive layer for one day on demand.
 */
@Singleton
class StoriesRepositoryImpl @Inject constructor(
    private val weekSource: UsageWeekSource,
    private val dao: UsageStoryDao,
    private val client: NanoBananaClient,
) : StoriesRepository {

    override fun stories(): Flow<List<UsageStory>> =
        dao.getAllStoriesFlow()
            .map { rows -> rows.map { it.toDomain() } }
            .distinctUntilChanged()

    override suspend fun refreshWeek(): ApiResult<List<UsageStory>> = withContext(Dispatchers.IO) {
        runCatching {
            val days = weekSource.lastSevenDays()
            val existing = dao.getAllStories().associateBy { it.dateString }

            // Refresh each day's raw numbers, but carry over a day's generated headline/image so
            // we never re-call the model for a day we've already narrated.
            val incoming = days.map { d ->
                val prev = existing[d.dateString]
                UsageStoryEntity(
                    dateString = d.dateString,
                    dayLabel = d.dayLabel,
                    screenTimeMinutes = d.screenTimeMinutes,
                    unlockCount = d.unlockCount,
                    appOpens = d.appOpens,
                    topApp = d.topApp,
                    topAppMinutes = d.topAppMinutes,
                    lateNightMinutes = d.lateNightMinutes,
                    // A generated day keeps the model's illustration choice; else the computed vibe.
                    vibe = if (prev?.isGenerated == true) prev.vibe else d.vibe,
                    isGenerated = prev?.isGenerated ?: false,
                    headline = prev?.headline,
                    visualPrompt = prev?.visualPrompt,
                    imageBase64 = prev?.imageBase64,
                    timestamp = prev?.timestamp ?: 0L,
                )
            }
            incoming.forEach { dao.upsert(it) }

            // Pop days that dropped out of the 7-day window.
            val allowed = incoming.mapTo(HashSet()) { it.dateString }
            dao.getAllStories()
                .filter { it.dateString !in allowed }
                .forEach { dao.deleteByDate(it.dateString) }

            incoming.map { it.toDomain() }
        }.fold(
            onSuccess = { ApiResult.Success(it) },
            onFailure = { ApiResult.Error(it) },
        )
    }

    override suspend fun generate(dateString: String): ApiResult<UsageStory> = withContext(Dispatchers.IO) {
        runCatching {
            val story = dao.getStoryByDate(dateString)
                ?: error("No story cached for $dateString")

            // Fully done (headline + image) → return cached, no API calls.
            if (story.isGenerated && story.imageBase64 != null) return@runCatching story.toDomain()

            // Reuse the cached headline/prompt if we already have them (only the image is missing);
            // otherwise generate the text analysis. This lets a day whose image failed retry the
            // image alone next time it's viewed, without re-billing the text model.
            val analysis = if (story.isGenerated && !story.visualPrompt.isNullOrBlank()) {
                NanoBananaAnalysis(
                    analysisText = story.headline.orEmpty(),
                    illustrationType = story.vibe,
                    visualPrompt = story.visualPrompt,
                )
            } else {
                client.analyzeDay(story) // never throws — has a fallback
            }

            val image = story.imageBase64 ?: client.generateImage(analysis.visualPrompt)
            val updated = story.copy(
                isGenerated = true,
                vibe = analysis.illustrationType,
                headline = analysis.analysisText.ifBlank { story.headline },
                visualPrompt = analysis.visualPrompt,
                imageBase64 = image,
                timestamp = System.currentTimeMillis(),
            )
            dao.upsert(updated)
            updated.toDomain()
        }.fold(
            onSuccess = { ApiResult.Success(it) },
            onFailure = { ApiResult.Error(it) },
        )
    }
}
