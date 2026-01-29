package com.example.patientapp.network

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * Reads the backend's JSON responses without throwing, so a malformed or
 * empty body turns into a readable message instead of a crash.
 */
object ApiResponseParser {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private val ERROR_KEYS = listOf("message", "error", "detail", "error_description")
    private const val MAX_MESSAGE_LENGTH = 160

    /** Returns the access token from a login response, or null if there isn't a usable one. */
    fun accessToken(body: String?): String? {
        val obj = parseObject(body) ?: return null
        val token = (obj["access_token"] as? JsonPrimitive)?.takeIf { it.isString }?.content
        return token?.trim()?.takeIf { it.isNotEmpty() }
    }

    /**
     * Turns an error response into a short message for the user. Prefers a
     * message field from the JSON body, then plain text, then the HTTP status.
     */
    fun errorMessage(body: String?, code: Int): String {
        val obj = parseObject(body)
        if (obj != null) {
            for (key in ERROR_KEYS) {
                val value = (obj[key] as? JsonPrimitive)?.content?.trim()
                if (!value.isNullOrEmpty()) return value.take(MAX_MESSAGE_LENGTH)
            }
        }
        val text = body?.trim().orEmpty()
        if (obj == null && text.isNotEmpty() && !text.startsWith("<") && !text.startsWith("{")) {
            return text.take(MAX_MESSAGE_LENGTH)
        }
        return statusMessage(code)
    }

    fun statusMessage(code: Int): String = when (code) {
        400 -> "Some details weren't accepted. Please check and try again."
        401, 403 -> "Your email or password is incorrect, or your session has expired."
        404 -> "The service couldn't be found. Please try again later."
        408, 504 -> "The server took too long to respond. Please try again."
        409 -> "An account with these details already exists."
        429 -> "Too many attempts. Please wait a moment and try again."
        in 500..599 -> "The server ran into a problem. Please try again later."
        else -> "Something went wrong (error $code). Please try again."
    }

    private fun parseObject(body: String?): JsonObject? {
        if (body.isNullOrBlank()) return null
        return try {
            json.parseToJsonElement(body) as? JsonObject
        } catch (e: Exception) {
            null
        }
    }

    /** Exposed for callers that just need a string field from a JSON object body. */
    fun stringField(body: String?, key: String): String? =
        parseObject(body)?.get(key)?.let { (it as? JsonPrimitive)?.content }
}
