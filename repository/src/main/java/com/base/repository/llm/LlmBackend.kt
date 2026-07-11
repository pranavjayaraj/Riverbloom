package com.base.repository.llm

import kotlinx.coroutines.flow.Flow

/**
 * A pluggable on-device text-generation backend. The current backend is Gemma 4 E2B via
 * MediaPipe; the seam leaves room to prefer another backend (e.g. Gemini Nano / AICore) ahead
 * of it later. When no backend is available the caller uses the rule-based reflection. Every
 * backend runs entirely on-device — nothing about the user's day leaves the phone.
 */
interface LlmBackend {
    /** Human-readable name, for logging which backend is active. */
    val name: String

    /** Whether this backend can run on this device right now (model present, API level, etc.). */
    suspend fun isAvailable(): Boolean

    /**
     * Streams the completion for [prompt] as it decodes. Each emission is the **cumulative**
     * text generated so far, so a collector can render progress and the last emission is the
     * full result. Cancelling the collector cancels the on-device decode. Emits nothing when
     * the backend is unavailable or on failure.
     */
    fun generate(prompt: String): Flow<String>
}
