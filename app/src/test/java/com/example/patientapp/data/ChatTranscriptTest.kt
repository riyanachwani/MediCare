package com.example.patientapp.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatTranscriptTest {

    private var now = 1_000L
    private fun transcript(max: Int = 200) = ChatTranscript(max) { now++ }

    @Test
    fun `messages are added in order with increasing ids and times`() {
        val chat = transcript()
        val first = chat.addOutgoing("Hi", delivered = true)!!
        val second = chat.addIncoming("Hello! How can I help?")!!
        assertEquals(listOf(first, second), chat.messages)
        assertTrue(second.id > first.id)
        assertTrue(second.timestampMs > first.timestampMs)
        assertEquals(Sender.USER, first.sender)
        assertEquals(Sender.ASSISTANT, second.sender)
    }

    @Test
    fun `blank messages are ignored and text is trimmed`() {
        val chat = transcript()
        assertNull(chat.addOutgoing("   ", delivered = true))
        assertNull(chat.addIncoming(""))
        assertEquals("Need a refill", chat.addOutgoing("  Need a refill \n", delivered = true)!!.text)
        assertEquals(1, chat.size)
    }

    @Test
    fun `undelivered messages are marked as failed`() {
        val chat = transcript()
        assertEquals(DeliveryStatus.FAILED, chat.addOutgoing("hello", delivered = false)!!.status)
        assertEquals(DeliveryStatus.SENT, chat.addOutgoing("hello", delivered = true)!!.status)
    }

    @Test
    fun `only the most recent messages are kept`() {
        val chat = transcript(max = 3)
        (1..5).forEach { chat.addIncoming("m$it") }
        assertEquals(listOf("m3", "m4", "m5"), chat.messages.map { it.text })
    }

    @Test
    fun `long messages are capped`() {
        val text = "a".repeat(ChatTranscript.MAX_MESSAGE_LENGTH + 50)
        assertEquals(ChatTranscript.MAX_MESSAGE_LENGTH, ChatTranscript.clean(text)!!.length)
    }

    @Test
    fun `clear empties the transcript`() {
        val chat = transcript()
        chat.addIncoming("x")
        chat.clear()
        assertTrue(chat.isEmpty)
    }
}
