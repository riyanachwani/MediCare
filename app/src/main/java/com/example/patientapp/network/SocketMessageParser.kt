package com.example.patientapp.network

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** A message received over the WebSocket, reduced to what the screens display. */
sealed class SocketMessage {
    data class Text(val text: String, val isJson: Boolean) : SocketMessage()
    object Empty : SocketMessage()
    data class Unreadable(val raw: String) : SocketMessage()
}

/**
 * Parses incoming WebSocket frames. JSON frames carry their text in a
 * "message" field (falling back to "text" or "content"); anything that isn't
 * JSON is shown as plain text.
 */
object SocketMessageParser {

    private val json = Json { isLenient = true }
    private val TEXT_KEYS = listOf("message", "text", "content")

    fun parse(raw: String?): SocketMessage {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return SocketMessage.Empty
        if (!trimmed.startsWith("{")) return SocketMessage.Text(trimmed, isJson = false)

        val obj = try {
            json.parseToJsonElement(trimmed) as? JsonObject
        } catch (e: Exception) {
            null
        } ?: return SocketMessage.Unreadable(trimmed)

        for (key in TEXT_KEYS) {
            val value = (obj[key] as? JsonPrimitive)?.takeIf { it.isString }?.content?.trim()
            if (!value.isNullOrEmpty()) return SocketMessage.Text(value, isJson = true)
        }
        return SocketMessage.Unreadable(trimmed)
    }

    /** Builds the outgoing text frame in the same {"type":"text","message":...} shape the app already sent. */
    fun textFrame(message: String): String =
        JsonObject(
            mapOf(
                "type" to JsonPrimitive("text"),
                "message" to JsonPrimitive(message),
            )
        ).toString()
}
