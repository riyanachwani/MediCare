package com.example.patientapp

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.patientapp.chat.ChatAdapter
import com.example.patientapp.chat.ChatViewModel
import com.example.patientapp.data.ChatMessage
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.chip.Chip
import com.google.android.material.floatingactionbutton.FloatingActionButton

/**
 * Chat with MediCare over the real-time channel. Messages go out through the
 * WebSocket and replies appear as they arrive; the transcript and connection
 * live in [ChatViewModel] so they survive rotation.
 */
class ChatActivity : AppCompatActivity(), ChatViewModel.Listener {

    private lateinit var viewModel: ChatViewModel
    private lateinit var adapter: ChatAdapter
    private lateinit var toolbar: MaterialToolbar
    private lateinit var messageList: RecyclerView
    private lateinit var emptyState: View
    private lateinit var input: EditText
    private lateinit var sendButton: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        toolbar = findViewById(R.id.chat_toolbar)
        messageList = findViewById(R.id.chat_messages)
        emptyState = findViewById(R.id.chat_empty_state)
        input = findViewById(R.id.chat_input)
        sendButton = findViewById(R.id.chat_send)

        toolbar.setNavigationOnClickListener { finish() }

        adapter = ChatAdapter()
        messageList.layoutManager = LinearLayoutManager(this).apply { stackFromEnd = true }
        messageList.adapter = adapter

        listOf(R.id.chip_appointment, R.id.chip_medication, R.id.chip_form).forEach { id ->
            val chip = findViewById<Chip>(id)
            chip.setOnClickListener { sendMessage(chip.text.toString()) }
        }

        sendButton.setOnClickListener { sendMessage(input.text.toString()) }
        input.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage(input.text.toString())
                true
            } else {
                false
            }
        }

        viewModel = ViewModelProvider(this)[ChatViewModel::class.java]
        viewModel.listener = this
        viewModel.start(isInternetAvailable())
    }

    private fun sendMessage(text: String) {
        if (text.isBlank()) return
        val delivered = viewModel.send(text)
        input.text?.clear()
        if (!delivered) {
            Toast.makeText(this, R.string.not_connected, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onMessagesChanged(messages: List<ChatMessage>) {
        emptyState.visibility = if (messages.isEmpty()) View.VISIBLE else View.GONE
        messageList.visibility = if (messages.isEmpty()) View.GONE else View.VISIBLE
        adapter.submitList(messages) {
            if (messages.isNotEmpty()) messageList.scrollToPosition(messages.size - 1)
        }
    }

    override fun onConnectionChanged(state: ChatViewModel.ConnectionState) {
        toolbar.subtitle = getString(
            when (state) {
                ChatViewModel.ConnectionState.CONNECTING -> R.string.chat_status_connecting
                ChatViewModel.ConnectionState.CONNECTED -> R.string.chat_status_online
                ChatViewModel.ConnectionState.OFFLINE -> R.string.chat_status_offline
            }
        )
    }

    private fun isInternetAvailable(): Boolean {
        val connectivityManager =
            getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val capabilities =
            connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    override fun onDestroy() {
        if (::viewModel.isInitialized) viewModel.listener = null
        super.onDestroy()
    }
}
