package com.example.patientapp.network

/**
 * Exponential backoff for WebSocket reconnects: 2s, 4s, 8s ... capped at
 * [maxDelayMs], giving up after [maxAttempts] tries in a row.
 */
class ReconnectPolicy(
    private val baseDelayMs: Long = 2_000,
    private val maxDelayMs: Long = 30_000,
    val maxAttempts: Int = 6,
) {
    var attempts: Int = 0
        private set

    val canRetry: Boolean get() = attempts < maxAttempts

    /** Delay before the next attempt, or null when there are no attempts left. */
    fun nextDelayMs(): Long? {
        if (!canRetry) return null
        val delay = (baseDelayMs shl attempts.coerceAtMost(20)).coerceAtMost(maxDelayMs)
        attempts++
        return delay
    }

    /** Call once a connection opens so the next drop starts from the shortest delay. */
    fun reset() {
        attempts = 0
    }
}
