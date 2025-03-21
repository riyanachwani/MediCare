package com.example.patientapp

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.*
//import com.anthropic.models.messages.MessageParam
//import com.anthropic.core.JsonValue
//import com.fasterxml.jackson.core.type.TypeReference
import io.modelcontextprotocol.kotlin.sdk.client.Client

class ChatActivity : AppCompatActivity() {

    private lateinit var mcpClient: Client
    private lateinit var chatTextView: TextView // ✅ UI Element to Display Chat Response

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

    }

}