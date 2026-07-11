package com.base.repository.llm

import android.content.Context
import android.os.Build
import android.util.Log
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.InputData
import com.google.ai.edge.litertlm.ResponseCallback
import com.google.ai.edge.litertlm.SessionConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The on-device LLM backend: **Gemma 4 E2B** run through the **LiteRT-LM** runtime
 * (`com.google.ai.edge.litertlm`). It natively consumes the single-file `.litertlm` model —
 * a multi-GB file that is **not** in the APK; it is provisioned to the device out of band
 * (downloaded at runtime, or pushed via adb to `/data/local/tmp/llm/`). The [Engine] is loaded
 * once and cached; each [generate] runs a fresh [com.google.ai.edge.litertlm.Session] so
 * reflections don't share context. When the model is absent, on API < 24, or if inference
 * fails, this reports unavailable and the engine falls through to the rule-based reflection.
 * All inference stays on-device.
 */
@Singleton
class LiteRtLmLlm @Inject constructor(
    @ApplicationContext private val context: Context,
) : LlmBackend {

    override val name: String = "Gemma 4 E2B (LiteRT-LM)"

    private val mutex = Mutex()
    @Volatile private var engine: Engine? = null
    @Volatile private var initFailed = false

    override suspend fun isAvailable(): Boolean =
        Build.VERSION.SDK_INT >= MIN_SDK && !initFailed && modelFile() != null

    override fun generate(prompt: String): Flow<String> = callbackFlow {
        if (Build.VERSION.SDK_INT < MIN_SDK) return@callbackFlow
        val engine = ensureEngine() ?: return@callbackFlow
        val session = engine.createSession(SessionConfig())
        // Emit the cumulative text so far on every token so collectors can show live progress.
        val acc = StringBuilder()
        val callback = object : ResponseCallback {
            override fun onNext(part: String) { acc.append(part); trySend(acc.toString()) }
            override fun onDone() { close() }
            override fun onError(t: Throwable) { close(t) }
        }
        // Gemma instruction models only respond when the prompt is wrapped in their turn markers;
        // fed raw text they emit EOS immediately (zero tokens). createSession is low-level and
        // does NOT apply the chat template, so we add it here.
        val templated = "$GEMMA_TURN_START$prompt$GEMMA_TURN_END"
        // generateContentStream blocks its thread until decode finishes, so drive it off this
        // coroutine. Cancelling the collector runs awaitClose → cancelProcess(), which is the
        // only thing that can interrupt the in-flight native decode (a blocking JNI call).
        val worker = launch(Dispatchers.IO) {
            runCatching { session.generateContentStream(listOf(InputData.Text(templated)), callback) }
                .onFailure { close(it) }
        }
        awaitClose {
            runCatching { session.cancelProcess() }
            worker.cancel()
            runCatching { session.close() }
        }
    }
        // Each emission is the full text so far, so only the latest matters: conflate drops
        // superseded snapshots (bounding memory) while still guaranteeing the final one arrives.
        .conflate()
        .catch { Log.w(TAG, "LiteRT-LM stream failed", it) } // swallow → collector sees a clean end
        .flowOn(Dispatchers.IO)

    private suspend fun ensureEngine(): Engine? = mutex.withLock {
        engine?.let { return it }
        if (initFailed) return null
        val path = modelFile()?.absolutePath ?: return null
        // Prefer GPU for much faster decode; fall back to CPU on hardware without a usable GPU
        // delegate (emulators, older devices) where GPU init throws. Only when CPU also fails
        // do we give up and let the caller use rule-based reflections. The CPU backend defaults
        // to a single thread — [cpuThreadCount] spreads decode across the idle cores so a
        // reflection doesn't take minutes.
        (tryEngine(path, Backend.GPU()) ?: tryEngine(path, Backend.CPU(cpuThreadCount())))
            ?.also { engine = it }
            ?: run { initFailed = true; null }
    }

    /** Threads for CPU decode: use most cores but leave a couple for the UI/system. */
    private fun cpuThreadCount(): Int =
        (Runtime.getRuntime().availableProcessors() - 2).coerceIn(2, 6)

    /**
     * Builds and initializes an [Engine] whose LLM decode runs on [backend], or null if init
     * fails (engine closed). Vision/audio stay on CPU: this model constrains them to CPU, and
     * text reflections never exercise them anyway.
     */
    private fun tryEngine(path: String, backend: Backend): Engine? = runCatching {
        val config = EngineConfig(
            modelPath = path,
            backend = backend,
            visionBackend = Backend.CPU(),
            audioBackend = Backend.CPU(),
            // null → the runtime uses the sequence length the .litertlm model was compiled
            // with. Forcing a value here (e.g. 1024) that disagrees with the model's baked
            // KV-cache dimension makes inference die in `dynamic_update_slice` with
            // "Failed to allocate tensors".
            maxNumTokens = null,
            maxNumImages = null,
            cacheDir = context.cacheDir.absolutePath,
        )
        Engine(config).also { engine ->
            runCatching { engine.initialize() }.getOrElse { e ->
                runCatching { engine.close() } // release native resources from the failed attempt
                throw e
            }
        }
    }.onFailure {
        Log.w(TAG, "LiteRT-LM engine init failed on ${backend.name} at $path", it)
    }.getOrNull()

    /** First existing candidate: app-private storage, then the adb-push dev location. */
    private fun modelFile(): File? = listOf(
        File(context.filesDir, "$MODEL_DIR/$MODEL_FILE"),
        File("/data/local/tmp/$MODEL_DIR/$MODEL_FILE"),
    ).firstOrNull { it.exists() && it.length() > 0 }

    private companion object {
        const val TAG = "LiteRtLmLlm"
        const val MIN_SDK = 24
        const val MODEL_DIR = "llm"
        // Gemma 4 E2B, LiteRT-LM single-file format. Set this to match the file you provision.
        const val MODEL_FILE = "gemma-4-E2B-it.litertlm"
        // Gemma chat template turn markers wrapped around each prompt.
        const val GEMMA_TURN_START = "<start_of_turn>user\n"
        const val GEMMA_TURN_END = "<end_of_turn>\n<start_of_turn>model\n"
    }
}
