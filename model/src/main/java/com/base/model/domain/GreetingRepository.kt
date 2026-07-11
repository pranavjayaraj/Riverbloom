package com.base.model.domain

import com.base.model.domain.model.Greeting
import kotlinx.coroutines.flow.Flow

/**
 * Persistence boundary for the Hello feature. Reads are exposed as a cold [Flow] so the
 * ViewModel can drive State reactively; writes are suspending.
 */
interface GreetingRepository {

    /** Every greeting recorded so far, most recent last. */
    val greetings: Flow<List<Greeting>>

    /** Records a rendered greeting. */
    suspend fun recordGreeting(greeting: Greeting)

    /** Forgets every recorded greeting. */
    suspend fun clearHistory()
}
