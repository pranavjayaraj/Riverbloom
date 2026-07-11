package com.base.feature.reflect

import org.orbitmvi.orbit.test.OrbitTestContext

/** Awaits successive states until [predicate] holds, returning that state. */
suspend fun OrbitTestContext<ReflectState, *, *>.awaitUntil(
    predicate: (ReflectState) -> Boolean,
): ReflectState {
    var state = awaitState()
    while (!predicate(state)) {
        state = awaitState()
    }
    return state
}
