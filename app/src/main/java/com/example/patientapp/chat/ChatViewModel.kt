package com.example.patientapp.chat

import androidx.lifecycle.ViewModel
import com.example.patientapp.Constants
import com.example.patientapp.WebSocketMessageListener
import com.example.patientapp.WebSocketServices
import com.example.patientapp.data.ChatMessage
import com.example.patientapp.data.ChatTranscript
import com.example.patientapp.network.SocketMessage
import com.example.patientapp.network.SocketMessageParser

/**
 * Keeps the chat transcript and the WebSocket connection alive across
 * rotation. The activity registers a [Listener] while it is on screen.
 */
class ChatViewModel : ViewModel(), WebSocketMessageListener {

    enum class ConnectionState { CONNECTING, CONNECTED, OFFLINE }

    interface Listener {
        fun onMessagesChanged(messages: List<ChatMessage>)
        fun onConnectionChanged(state: ConnectionState)
    }

    private val transcript = ChatTranscript()
    private val socket = WebSocketServices(this)
    private var started = false

    var listener: Listener? = null
        set(value) {
            field = value
            value?.onConnectionChanged(connectionState)
            value?.onMessagesChanged(transcript.messages)
        }

    var connectionState: ConnectionState = ConnectionState.CONNECTING
        private set(value) {
            field = value
            listener?.onConnectionChanged(value)
        }

    val messages: List<ChatMessage> get() = transcript.messages

    fun start(hasInternet: Boolean) {
        if (started) return
        started = true
        if (hasInternet) {
            connectionState = ConnectionState.CONNECTING
            socket.connect(Constants.WEBSOCKET_URL)
        } else {
            connectionState = ConnectionState.OFFLINE
        }
    }

    /** Sends [text]; returns false when it couldn't be delivered (it still shows, marked as not sent). */
    fun send(text: String): Boolean {
        val clean = ChatTranscript.clean(text) ?: return true
        val delivered = socket.sendMessage(SocketMessageParser.textFrame(clean))
        transcript.addOutgoing(clean, delivered)
        notifyMessages()
        return delivered
    }

    override fun onConnected() {
        connectionState = ConnectionState.CONNECTED
    }

    override fun onDisconnected() {
        connectionState = ConnectionState.OFFLINE
    }

    override fun onError(error: String) {
        connectionState = ConnectionState.OFFLINE
    }

    override fun onMessageReceived(message: String) {
        val parsed = SocketMessageParser.parse(message)
        if (parsed is SocketMessage.Text && transcript.addIncoming(parsed.text) != null) {
            notifyMessages()
        }
    }

    private fun notifyMessages() {
        listener?.onMessagesChanged(transcript.messages)
    }

    override fun onCleared() {
        listener = null
        socket.disconnect()
        super.onCleared()
    }
}
