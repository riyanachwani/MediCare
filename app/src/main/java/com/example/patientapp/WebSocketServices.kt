package com.example.patientapp

import okhttp3.*
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit

interface WebSocketMessageListener {
    fun onConnected()
    fun onDisconnected()
    fun onError(error: String)
    fun onMessageReceived(message: String)
}

class WebSocketServices(private val messageListener: WebSocketMessageListener) : WebSocketListener() {
    private var webSocket: WebSocket? = null
    private val client = OkHttpClient.Builder()
        .retryOnConnectionFailure(true)
        .pingInterval(10, TimeUnit.SECONDS) // Keep connection alive
        .connectTimeout(15, TimeUnit.SECONDS) // Increase timeout
        .build()

    private var serverUrl: String? = null

    fun connect(url: String) {
        serverUrl = url
        if (webSocket != null) {
            disconnect()
        }

        val request = Request.Builder().url(url).build()
        webSocket = client.newWebSocket(request, this)
    }

    fun sendMessage(message: String) {
        if (webSocket != null) {
            webSocket?.send(message)
            println("WebSocket Message Sent: $message")
        } else {
            println("WebSocket is not connected!")
        }
    }

    fun disconnect() {
        webSocket?.close(1000, "User disconnected")
        webSocket = null
    }

    override fun onOpen(webSocket: WebSocket, response: Response) {
        println("✅ WebSocket Successfully Connected!")
        messageListener.onConnected()
    }

    override fun onMessage(webSocket: WebSocket, text: String) {
        println("🔥 WebSocket Message Received: $text") // Log incoming messages

        if (text.isEmpty()) {
            println("⚠ Warning: Received an empty message from WebSocket")
        }

        messageListener.onMessageReceived(text) // Forward to DashboardActivity
    }

    override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
        println("WebSocket Error: ${t.message}")
        messageListener.onError(t.message ?: "Unknown error")

        // Prevent unnecessary reconnections by checking the error type
        if (t.message?.contains("timeout", true) == true || t.message?.contains("failed to connect", true) == true) {
            println("WebSocket connection lost. Reconnecting in 5 seconds...")
            serverUrl?.let {
                Thread.sleep(5000) // Wait before reconnecting
                connect(it)
            }
        }
    }

    override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
        println("WebSocket Closing: $reason")
        messageListener.onDisconnected()
    }
}
