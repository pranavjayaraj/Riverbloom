package com.base.repository.llm

import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Resolves the on-device LLM backend. For now the only backend is **Gemma 4 E2B** via the
 * LiteRT-LM runtime ([LiteRtLmLlm]); the [LlmBackend] seam is kept so another backend (e.g.
 * Gemini Nano / AICore) can be slotted in ahead of it later without touching callers. The
 * chosen backend is resolved once (probing can be expensive) and cached for the process.
 * [generate] returns null when no backend is available, which is the caller's cue to use the
 * rule-based reflection instead.
 */
@Singleton
class OnDeviceLlm @Inject constructor(
    private val gemma: LiteRtLmLlm,
) {

    private val mutex = Mutex()
    @Volatile private var resolved = false
    @Volatile private var active: LlmBackend? = null

    /** The active backend for this process, or null if no on-device model is available. */
    suspend fun backend(): LlmBackend? = mutex.withLock {
        if (resolved) return active
        resolved = true
        active = gemma.takeIf { it.isAvailable() }
        Log.i(TAG, "On-device LLM: ${active?.name ?: "none (rule-based reflections)"}")
        active
    }

    /**
     * Streams the completion for [prompt] (cumulative text per emission), or an empty flow when
     * no backend is available. Cancelling the collector cancels the on-device decode.
     */
    fun generate(prompt: String): Flow<String> = flow {
        val backend = backend() ?: return@flow
        emitAll(backend.generate(prompt))
    }

    /** Terminal helper for callers that only need the final text (no live progress). */
    suspend fun complete(prompt: String): String? =
        generate(prompt).lastOrNull()?.takeIf { it.isNotBlank() }

    private companion object {
        const val TAG = "OnDeviceLlm"
    }
}
