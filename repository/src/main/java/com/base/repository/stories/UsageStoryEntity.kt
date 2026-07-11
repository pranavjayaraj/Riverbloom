package com.base.repository.stories

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.base.model.domain.model.UsageStory

/**
 * Room row for one cached day of the Story reel. Mirrors [UsageStory] plus a [timestamp] used
 * only for cache bookkeeping. The generated fields ([isGenerated], [headline], [visualPrompt],
 * [imageBase64]) are null/false until the day is run through the model, then persisted so it is
 * never regenerated.
 */
@Entity(tableName = "usage_stories")
data class UsageStoryEntity(
    @PrimaryKey val dateString: String,
    val dayLabel: String,
    val screenTimeMinutes: Int,
    val unlockCount: Int,
    val appOpens: Int,
    val topApp: String,
    val topAppMinutes: Int,
    val lateNightMinutes: Int,
    val vibe: String,
    val isGenerated: Boolean = false,
    val headline: String? = null,
    val visualPrompt: String? = null,
    val imageBase64: String? = null,
    val timestamp: Long = 0L,
)

fun UsageStoryEntity.toDomain(): UsageStory = UsageStory(
    dateString = dateString,
    dayLabel = dayLabel,
    screenTimeMinutes = screenTimeMinutes,
    unlockCount = unlockCount,
    appOpens = appOpens,
    topApp = topApp,
    topAppMinutes = topAppMinutes,
    lateNightMinutes = lateNightMinutes,
    vibe = vibe,
    isGenerated = isGenerated,
    headline = headline,
    visualPrompt = visualPrompt,
    imageBase64 = imageBase64,
)
