package com.example.patientapp.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class ReconnectPolicyTest {

    @Test
    fun `delays double and are capped`() {
        val policy = ReconnectPolicy(baseDelayMs = 1_000, maxDelayMs = 5_000, maxAttempts = 5)
        val delays = List(5) { policy.nextDelayMs() }
        assertEquals(listOf(1_000L, 2_000L, 4_000L, 5_000L, 5_000L), delays)
    }

    @Test
    fun `gives up after the maximum attempts`() {
        val policy = ReconnectPolicy(maxAttempts = 2)
        policy.nextDelayMs()
        policy.nextDelayMs()
        assertFalse(policy.canRetry)
        assertNull(policy.nextDelayMs())
    }

    @Test
    fun `reset starts again from the base delay`() {
        val policy = ReconnectPolicy(baseDelayMs = 500, maxAttempts = 3)
        repeat(3) { policy.nextDelayMs() }
        policy.reset()
        assertEquals(0, policy.attempts)
        assertEquals(500L, policy.nextDelayMs())
    }

    @Test
    fun `very high attempt counts don't overflow`() {
        val policy = ReconnectPolicy(baseDelayMs = 2_000, maxDelayMs = 30_000, maxAttempts = 100)
        repeat(99) { policy.nextDelayMs() }
        assertEquals(30_000L, policy.nextDelayMs())
    }
}
