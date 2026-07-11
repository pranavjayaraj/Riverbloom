package com.base.repository.data

import com.base.model.domain.GreetingRepository
import com.base.model.domain.model.Greeting
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/**
 * In-memory [GreetingRepository]. A real app would persist through DataStore/Room; this
 * stand-in keeps the recorded greetings in a [MutableStateFlow] so the wiring is real and
 * the ViewModel can observe history reactively.
 */
@Singleton
class GreetingRepositoryImpl @Inject constructor() : GreetingRepository {

    private val _greetings = MutableStateFlow<List<Greeting>>(emptyList())
    override val greetings: Flow<List<Greeting>> = _greetings.asStateFlow()

    override suspend fun recordGreeting(greeting: Greeting) {
        _greetings.update { it + greeting }
    }

    override suspend fun clearHistory() {
        _greetings.update { emptyList() }
    }
}
