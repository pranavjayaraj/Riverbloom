package com.base.feature.stories

import androidx.lifecycle.SavedStateHandle
import com.base.core.mvi.BaseViewModel
import com.base.core.network.ApiResult
import com.base.feature.stories.navigation.StoriesIntent
import com.base.feature.stories.navigation.StoriesSideEffect
import com.base.model.domain.StoriesRepository
import com.base.model.domain.model.UsageStory
import com.base.navigation.Navigator
import dagger.hilt.android.lifecycle.HiltViewModel
import org.orbitmvi.orbit.syntax.simple.SimpleSyntax
import org.orbitmvi.orbit.syntax.simple.intent
import org.orbitmvi.orbit.syntax.simple.postSideEffect
import org.orbitmvi.orbit.syntax.simple.reduce
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

/**
 * Drives the Story Highlights reel. On start it rebuilds the last 7 days from usage stats; the
 * day the user is currently viewing is narrated on demand by "Nano Banana 2 Lite" (and cached,
 * so revisiting is instant). Navigation between days is live state; Close goes through the
 * injected [Navigator].
 *
 * Orbit runs intent bodies concurrently and only serialises `reduce`, so the (slow) generate
 * call for a day never blocks the user tapping through to the next one.
 */
@HiltViewModel
class StoriesViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: StoriesRepository,
    private val navigator: Navigator,
) : BaseViewModel<StoriesState, StoriesSideEffect>(savedStateHandle) {

    /** Dates currently being generated, so concurrent triggers for the same day de-dupe. */
    private val inFlight = ConcurrentHashMap.newKeySet<String>()

    override fun initialState() = StoriesState.getDefault()

    override fun initData() {
        intent { load() }
    }

    fun handleStoriesIntent(storiesIntent: StoriesIntent) = when (storiesIntent) {
        StoriesIntent.Next -> move(+1)
        StoriesIntent.Previous -> move(-1)
        is StoriesIntent.Select -> moveTo(storiesIntent.index)
        StoriesIntent.Retry -> intent { load() }
        StoriesIntent.Close -> intent { navigator.pop() }
    }

    private suspend fun SimpleSyntax<StoriesState, StoriesSideEffect>.load() {
        reduce { state.copy(loadStatus = StoriesLoadStatus.Loading) }
        when (val result = repository.refreshWeek()) {
            is ApiResult.Success -> {
                val stories = result.data
                val index = state.currentIndex.coerceIn(0, maxOf(0, stories.lastIndex))
                reduce {
                    state.copy(
                        stories = stories,
                        currentIndex = index,
                        loadStatus = StoriesLoadStatus.Ready,
                    )
                }
                if (stories.isNotEmpty()) ensureGenerated()
            }

            is ApiResult.Error -> {
                reduce { state.copy(loadStatus = StoriesLoadStatus.Error(StoriesStrings.ERROR)) }
                postSideEffect(StoriesSideEffect.ShowMessage(StoriesStrings.ERROR))
            }
        }
    }

    private fun move(delta: Int) = moveBy { it + delta }

    private fun moveTo(index: Int) = moveBy { index }

    private inline fun moveBy(crossinline target: (Int) -> Int) = intent {
        val size = state.stories.size
        if (size == 0) return@intent
        val next = target(state.currentIndex).coerceIn(0, size - 1)
        if (next != state.currentIndex) reduce { state.copy(currentIndex = next) }
        ensureGenerated()
    }

    /**
     * Generate the currently visible story if it isn't fully generated yet — i.e. it has no
     * headline, or its image is still missing (so a failed image retries next time it's shown) —
     * and isn't already running.
     */
    private fun ensureGenerated() = intent {
        val story = state.current ?: return@intent
        if (story.isGenerated && story.imageBase64 != null) return@intent
        if (!inFlight.add(story.dateString)) return@intent

        reduce { state.copy(generatingDate = story.dateString) }
        val result = repository.generate(story.dateString)
        inFlight.remove(story.dateString)

        reduce {
            val stories = if (result is ApiResult.Success) {
                state.stories.replaceStory(result.data)
            } else {
                state.stories
            }
            state.copy(
                stories = stories,
                generatingDate = if (state.generatingDate == story.dateString) null else state.generatingDate,
            )
        }
    }

    private fun List<UsageStory>.replaceStory(updated: UsageStory): List<UsageStory> =
        map { if (it.dateString == updated.dateString) updated else it }
}
