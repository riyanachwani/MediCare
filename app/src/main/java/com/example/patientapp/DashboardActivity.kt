package com.example.patientapp

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.ConnectivityManager
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentTransaction
import androidx.lifecycle.lifecycleScope
import com.google.android.fhir.datacapture.QuestionnaireFragment
import com.google.gson.Gson
import kotlinx.coroutines.launch
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import org.hl7.fhir.r4.model.QuestionnaireResponse
import java.io.IOException

class DashboardActivity : AppCompatActivity(), WebSocketMessageListener {

    private lateinit var submitButton: Button
    private lateinit var btnSendMessage: Button
    private lateinit var fetchDataButton: Button
    private lateinit var fhirDataText: TextView
    private lateinit var btnLogout: Button
    private lateinit var fabChat: com.google.android.material.floatingactionbutton.FloatingActionButton
    private lateinit var webSocketService: WebSocketServices
    private lateinit var notificationHelper: NotificationHelper
    private lateinit var sharedPref: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        submitButton = findViewById(R.id.submit_button)
        fetchDataButton = findViewById(R.id.fetch_data_button)
        fhirDataText = findViewById(R.id.fhir_data_text)
        btnLogout = findViewById(R.id.btnLogout)
        fabChat = findViewById(R.id.fabChat)
        btnSendMessage=findViewById(R.id.btnSendMessage)

        fetchDataButton.visibility = View.GONE
        fhirDataText.visibility = View.GONE

        sharedPref = getSharedPreferences("UserSession", MODE_PRIVATE)
        notificationHelper = NotificationHelper(this)
        setupWebSocket()

        loadQuestionnaireFragment()

        submitButton.setOnClickListener { submitForm() }
        fetchDataButton.setOnClickListener { fetchDataFromFhir() }
        btnLogout.setOnClickListener { logoutUser() }
        fabChat.setOnClickListener {
            startActivity(Intent(this, ChatActivity::class.java))
        }

        btnSendMessage.setOnClickListener {
            val message = """{"type":"text","message":"Hello from PatientApp!"}"""

            println("📤 Sending Message: $message") // Log sent message
            webSocketService.sendMessage(message)
        }
    }

    private fun loadQuestionnaireFragment() {
        val questionnaireJson = loadQuestionnaireJson(R.raw.patient_form)

        val questionnaireFragment = QuestionnaireFragment.builder()
            .setQuestionnaire(questionnaireJson)
            .build()

        supportFragmentManager.beginTransaction()
            .replace(R.id.container, questionnaireFragment)
            .commit()
    }

    private fun loadQuestionnaireJson(resourceId: Int): String {
        return resources.openRawResource(resourceId).bufferedReader().use { it.readText() }
    }

    private fun submitForm() {
        val questionnaireFragment =
            supportFragmentManager.findFragmentById(R.id.container) as? QuestionnaireFragment
                ?: return showToast("Error: Form not found!")

        try {
            val questionnaireResponse: QuestionnaireResponse =
                questionnaireFragment.getQuestionnaireResponse()
                    ?: return showToast("Please fill out the form before submitting!")

            val questionnaireResponseJson = Gson().toJson(questionnaireResponse)
            showToast("Form submitted successfully!")
            fetchDataButton.visibility = View.VISIBLE
        } catch (e: Exception) {
            e.printStackTrace()
            showToast("Error retrieving form data!")
        }
    }

    private fun fetchDataFromFhir() {
        val retrievedData = "Sample FHIR Data Response" // Simulated Data
        fhirDataText.text = "Stored FHIR Data:\n$retrievedData"
        fhirDataText.visibility = View.VISIBLE
    }

    private fun logoutUser() {
        val sharedPref = getSharedPreferences("UserSession", MODE_PRIVATE)
        val token = sharedPref.getString("access_token", null) // Retrieve stored token

        if (token.isNullOrEmpty()) {
            showToast("Error: No authentication token found. Please log in again.")
            return
        }

        val client = OkHttpClient()
        val requestBody = "\"logout\"".toRequestBody("application/json".toMediaTypeOrNull())

        val request = Request.Builder()
            .url("https://bdev.hikigaidemo.com/logoutUser")
            .post(requestBody)
            .header("Authorization", "Bearer $token") // Pass token in header
            .header("Content-Type", "application/json")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    showToast("Logout failed: ${e.message}")
                }
            }

            override fun onResponse(call: Call, response: Response) {
                runOnUiThread {
                    if (response.isSuccessful) {
                        showToast("Logged out successfully!")
                        sharedPref.edit().clear().apply() // Clear session data
                        navigateToLogin()
                    } else {
                        showToast("Logout failed: ${response.message}")
                    }
                }
            }
        })
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }


    private fun setupWebSocket() {
        if (!isInternetAvailable()) {
            showToast("No internet connection. Cannot connect to WebSocket.")
            return
        }

        try {
            webSocketService = WebSocketServices(this)
            lifecycleScope.launch {
                webSocketService.connect(Constants.WEBSOCKET_URL)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            showToast("Failed to connect to WebSocket: ${e.message}")
        }
    }

    private fun isInternetAvailable(): Boolean {
        val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val networkInfo = connectivityManager.activeNetworkInfo
        return networkInfo != null && networkInfo.isConnected
    }

    // WebSocketMessageListener implementations
    override fun onConnected() {
        runOnUiThread { showToast("WebSocket Connected") }
    }

    override fun onDisconnected() {
        runOnUiThread { showToast("WebSocket Disconnected") }
    }

    override fun onError(error: String) {
        runOnUiThread { showToast("WebSocket Error: $error") }
    }

    override fun onMessageReceived(message: String) {
        runOnUiThread {
            try {
                println("📩 Raw WebSocket Message: '$message'") // Log every message

                if (message.trim().isEmpty()) {
                    println("⚠ Received empty message, ignoring...")
                    return@runOnUiThread
                }

                // If the message does not start with '{' (not JSON), display it as plain text
                if (!message.trim().startsWith("{")) {
                    showToast("📥 Received: $message (Plain Text)")
                    fhirDataText.visibility = View.VISIBLE
                    fhirDataText.text = "📩 Message: $message"
                    return@runOnUiThread
                }

                // Parse JSON message
                val jsonMessage = org.json.JSONObject(message)
                val receivedText = jsonMessage.optString("message", "")

                if (receivedText.isNotEmpty()) {
                    showToast("📥 Received: $receivedText (JSON)")
                    fhirDataText.visibility = View.VISIBLE
                    fhirDataText.text = "📩 Message: $receivedText"
                } else {
                    showToast("⚠ No valid message content found in JSON!")
                }

            } catch (e: Exception) {
                showToast("⚠ Error processing message: ${e.message}")
                println("❌ JSON Parsing Error: ${e.message}")
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        webSocketService.disconnect()
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
