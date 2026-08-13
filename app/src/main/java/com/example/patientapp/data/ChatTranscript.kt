package com.example.patientapp.data

enum class Sender { USER, ASSISTANT }

enum class DeliveryStatus { SENT, FAILED }

data class ChatMessage(
    val id: Long,
    val text: String,
    val sender: Sender,
    val timestampMs: Long,
    val status: DeliveryStatus = DeliveryStatus.SENT,
)

/**
 * The messages shown on the chat screen. Cleans up text before it is added,
 * ignores blank messages and keeps only the most recent [maxMessages].
 */
class ChatTranscript(
    private val maxMessages: Int = DEFAULT_MAX_MESSAGES,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val items = mutableListOf<ChatMessage>()
    private var nextId = 1L

    val messages: List<ChatMessage> get() = items.toList()
    val size: Int get() = items.size
    val isEmpty: Boolean get() = items.isEmpty()

    fun addOutgoing(text: String, delivered: Boolean): ChatMessage? =
        add(text, Sender.USER, if (delivered) DeliveryStatus.SENT else DeliveryStatus.FAILED)

    fun addIncoming(text: String): ChatMessage? = add(text, Sender.ASSISTANT, DeliveryStatus.SENT)

    private fun add(text: String, sender: Sender, status: DeliveryStatus): ChatMessage? {
        val clean = clean(text) ?: return null
        val message = ChatMessage(nextId++, clean, sender, clock(), status)
        items.add(message)
        while (items.size > maxMessages) items.removeAt(0)
        return message
    }

    fun clear() {
        items.clear()
    }

    companion object {
        const val DEFAULT_MAX_MESSAGES = 200
        const val MAX_MESSAGE_LENGTH = 1_000

        /** Trims the text and caps its length; returns null when there is nothing to send. */
        fun clean(text: String): String? =
            text.trim().takeIf { it.isNotEmpty() }?.take(MAX_MESSAGE_LENGTH)
    }
}
