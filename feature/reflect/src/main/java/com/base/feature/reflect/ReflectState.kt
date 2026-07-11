package com.base.feature.reflect

import androidx.compose.runtime.Stable
import com.base.model.domain.model.DayReflection

/**
 * Immutable UI state for the Reflect flow. The three screens are a [ReflectStep] in state —
 * an intra-feature change, never a navigation call. [reflection] is populated once analysis
 * completes; [loadStatus] tracks the in-flight fetch. Build new state only with [getDefault]
 * + `copy`.
 */
@Stable
data class ReflectState(
    val step: ReflectStep = ReflectStep.Welcome,
    val hasUsageAccess: Boolean = false,
    val isDemoMode: Boolean = false,
    val useOnDeviceAi: Boolean = true,
    val reflection: DayReflection? = null,
    val loadStatus: LoadStatus = LoadStatus.Idle,
    /** Characters streamed from the model so far, for the Analyzing screen's live progress. */
    val streamedChars: Int = 0,
) {
    companion object {
        fun getDefault() = ReflectState()
    }
}

/** Which of the flow's three screens is showing. */
sealed interface ReflectStep {
    data object Welcome : ReflectStep
    data object Analyzing : ReflectStep
    data object Insights : ReflectStep
}

/** Transient status of the analysis fetch. */
sealed interface LoadStatus {
    data object Idle : LoadStatus
    data object Loading : LoadStatus
    data object Ready : LoadStatus
    data class Error(val message: String) : LoadStatus
}
