package com.base.model.domain

import com.base.core.network.ApiResult
import com.base.model.domain.model.UsageStory
import kotlinx.coroutines.flow.Flow

/**
 * Backs the "Story Highlights" screen: a rolling 7-day reel built from on-device usage, with an
 * interpretive headline + illustration generated on demand by the "Nano Banana 2 Lite" model
 * and cached so a given day is only ever generated once.
 *
 * The raw stats come entirely from `UsageStatsManager` (no network). Only [generate] reaches the
 * Gemini API, and only for the day the user is currently viewing; with no API key configured it
 * transparently falls back to on-device analysis and procedural art.
 */
interface StoriesRepository {
    /** A live view of the cached 7-day queue, oldest → newest. Emits again as stories generate. */
    fun stories(): Flow<List<UsageStory>>

    /**
     * Recomputes the last 7 days from usage stats and reconciles them into the cached queue:
     * new days are added, days that fall outside the window are pruned, and already-generated
     * days keep their headline/image (no redundant model calls). A missing usage-access grant
     * surfaces as [ApiResult.Error].
     */
    suspend fun refreshWeek(): ApiResult<List<UsageStory>>

    /**
     * Generates (and caches) the headline + illustration for [dateString] if it hasn't been
     * generated yet; a no-op that returns the cached story otherwise. Persisting the result
     * makes [stories] emit the updated day.
     */
    suspend fun generate(dateString: String): ApiResult<UsageStory>
}
