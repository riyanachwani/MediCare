package com.example.patientapp.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SocketMessageParserTest {

    @Test
    fun `plain text is shown as it is`() {
        assertEquals(SocketMessage.Text("hello", isJson = false), SocketMessageParser.parse("  hello "))
    }

    @Test
    fun `json message field is extracted`() {
        assertEquals(
            SocketMessage.Text("Hello from MediCare!", isJson = true),
            SocketMessageParser.parse("""{"type":"text","message":"Hello from MediCare!"}"""),
        )
    }

    @Test
    fun `text and content keys are accepted too`() {
        assertEquals(SocketMessage.Text("a", true), SocketMessageParser.parse("""{"text":"a"}"""))
        assertEquals(SocketMessage.Text("b", true), SocketMessageParser.parse("""{"content":"b"}"""))
    }

    @Test
    fun `blank frames are empty`() {
        assertEquals(SocketMessage.Empty, SocketMessageParser.parse("   "))
        assertEquals(SocketMessage.Empty, SocketMessageParser.parse(null))
    }

    @Test
    fun `broken json or json without text is unreadable, not a crash`() {
        assertTrue(SocketMessageParser.parse("{not json") is SocketMessage.Unreadable)
        assertTrue(SocketMessageParser.parse("""{"type":"ping"}""") is SocketMessage.Unreadable)
        assertTrue(SocketMessageParser.parse("""{"message":{"nested":true}}""") is SocketMessage.Unreadable)
    }

    @Test
    fun `outgoing frames are valid json and escape quotes`() {
        val frame = SocketMessageParser.textFrame("He said \"hi\"")
        assertEquals("""{"type":"text","message":"He said \"hi\""}""", frame)
        assertEquals(SocketMessage.Text("He said \"hi\"", true), SocketMessageParser.parse(frame))
    }
}
