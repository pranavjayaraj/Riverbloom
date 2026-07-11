package com.base.model.domain.model

/**
 * One recorded greeting: who it was for ([name]) and the rendered [message]. Immutable and
 * `@Serializable` so the data layer could persist a history of greetings as JSON.
 */
@kotlinx.serialization.Serializable
data class Greeting(
    val name: String,
    val message: String,
)

/** Which soft chime to play. */
enum class ChimeKind { Hello, Farewell }
