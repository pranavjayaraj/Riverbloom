package com.base.feature.stories

import androidx.compose.runtime.Stable
import com.base.model.domain.model.UsageStory

/**
 * Immutable UI state for the Story Highlights reel. [currentIndex] is the day currently shown;
 * [generatingDate] is the date whose headline/image is being fetched from the model right now
 * (drives the "analyzing…" affordance). Build new state only with [getDefault] + `copy`.
 */
@Stable
data class StoriesState(
    val stories: List<UsageStory> = emptyList(),
    val currentIndex: Int = 0,
    val loadStatus: StoriesLoadStatus = StoriesLoadStatus.Loading,
    val generatingDate: String? = null,
) {
    val current: UsageStory? get() = stories.getOrNull(currentIndex)
    val isGeneratingCurrent: Boolean get() = current != null && current?.dateString == generatingDate

    companion object {
        fun getDefault() = StoriesState()
    }
}

sealed interface StoriesLoadStatus {
    data object Loading : StoriesLoadStatus
    data object Ready : StoriesLoadStatus
    data class Error(val message: String) : StoriesLoadStatus
}
