package com.example.patientapp

import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.patientapp.network.ReconnectPolicy
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit

interface WebSocketMessageListener {
    fun onConnected()
    fun onDisconnected()
    fun onError(error: String)
    fun onMessageReceived(message: String)
}

/**
 * OkHttp WebSocket wrapper. All listener callbacks are delivered on the main
 * thread. Dropped connections are retried with exponential backoff, but never
 * after [disconnect] has been called, and reconnects are scheduled instead of
 * blocking OkHttp's thread with Thread.sleep.
 */
class WebSocketServices(
    private val messageListener: WebSocketMessageListener,
    private val reconnectPolicy: ReconnectPolicy = ReconnectPolicy(),
) : WebSocketListener() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val client = OkHttpClient.Builder()
        .pingInterval(10, TimeUnit.SECONDS)
        .connectTimeout(15, TimeUnit.SECONDS)
        .build()

    private var webSocket: WebSocket? = null
    private var serverUrl: String? = null
    private var closedByUser = false
    private val reconnectRunnable = Runnable { serverUrl?.let { openSocket(it) } }

    @Volatile
    var isConnected: Boolean = false
        private set

    fun connect(url: String) {
        serverUrl = url
        closedByUser = false
        reconnectPolicy.reset()
        mainHandler.removeCallbacks(reconnectRunnable)
        openSocket(url)
    }

    private fun openSocket(url: String) {
        webSocket?.cancel()
        val request = Request.Builder().url(url).build()
        webSocket = client.newWebSocket(request, this)
    }

    /** Sends [message]; returns false when there is no open connection to send it on. */
    fun sendMessage(message: String): Boolean {
        val socket = webSocket
        if (socket == null || !isConnected) {
            Log.w(TAG, "Message not sent: WebSocket is not connected")
            return false
        }
        return socket.send(message)
    }

    fun disconnect() {
        closedByUser = true
        mainHandler.removeCallbacks(reconnectRunnable)
        webSocket?.close(NORMAL_CLOSURE, "User disconnected")
        webSocket = null
        isConnected = false
    }

    override fun onOpen(webSocket: WebSocket, response: Response) {
        if (webSocket !== this.webSocket) return
        isConnected = true
        reconnectPolicy.reset()
        mainHandler.post { messageListener.onConnected() }
    }

    override fun onMessage(webSocket: WebSocket, text: String) {
        if (webSocket !== this.webSocket) return
        mainHandler.post { messageListener.onMessageReceived(text) }
    }

    override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
        webSocket.close(NORMAL_CLOSURE, null)
    }

    override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
        if (webSocket !== this.webSocket && !closedByUser) return
        isConnected = false
        mainHandler.post { messageListener.onDisconnected() }
        if (!closedByUser) scheduleReconnect()
    }

    override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
        if (webSocket !== this.webSocket || closedByUser) return
        isConnected = false
        Log.w(TAG, "WebSocket failure", t)
        val message = t.message ?: "Connection lost"
        mainHandler.post { messageListener.onError(message) }
        scheduleReconnect()
    }

    private fun scheduleReconnect() {
        mainHandler.post {
            if (closedByUser) return@post
            val delay = reconnectPolicy.nextDelayMs()
            if (delay == null) {
                messageListener.onError("Couldn't reconnect. Reopen the screen to try again.")
                return@post
            }
            Log.i(TAG, "Reconnecting in ${delay}ms (attempt ${reconnectPolicy.attempts})")
            mainHandler.postDelayed(reconnectRunnable, delay)
        }
    }

    companion object {
        private const val TAG = "WebSocketServices"
        private const val NORMAL_CLOSURE = 1000
    }
}
