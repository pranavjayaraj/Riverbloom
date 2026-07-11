package com.base.repository.data

import com.base.model.domain.model.Greeting
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GreetingRepositoryImplTest {

    @Test
    fun `records greetings in order`() = runTest {
        val repo = GreetingRepositoryImpl()

        repo.recordGreeting(Greeting("Ada", "Hello, Ada"))
        repo.recordGreeting(Greeting("Alan", "Hello, Alan"))

        val history = repo.greetings.first()
        assertEquals(listOf("Ada", "Alan"), history.map { it.name })
    }

    @Test
    fun `clearing forgets the history`() = runTest {
        val repo = GreetingRepositoryImpl()
        repo.recordGreeting(Greeting("Ada", "Hello, Ada"))

        repo.clearHistory()

        assertTrue(repo.greetings.first().isEmpty())
    }
}
