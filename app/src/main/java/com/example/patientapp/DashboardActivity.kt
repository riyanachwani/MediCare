package com.example.patientapp

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import ca.uhn.fhir.context.FhirContext
import com.example.patientapp.data.QuestionnaireSummary
import com.example.patientapp.data.SessionManager
import com.example.patientapp.data.SubmissionStore
import com.example.patientapp.network.ApiClient
import com.example.patientapp.network.SocketMessage
import com.example.patientapp.network.SocketMessageParser
import com.google.android.fhir.datacapture.QuestionnaireFragment
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import kotlinx.coroutines.launch
import org.hl7.fhir.r4.model.Questionnaire
import org.hl7.fhir.r4.model.QuestionnaireResponse
import java.text.DateFormat
import java.util.Date

class DashboardActivity : AppCompatActivity(), WebSocketMessageListener {

    private lateinit var submitButton: Button
    private lateinit var fetchDataButton: Button
    private lateinit var liveStatus: TextView
    private lateinit var fabChat: ExtendedFloatingActionButton

    private lateinit var session: SessionManager
    private lateinit var submissionStore: SubmissionStore
    private lateinit var notificationHelper: NotificationHelper
    private var webSocketService: WebSocketServices? = null
    private var isVisibleToUser = false

    private val fhirParser by lazy { FhirContext.forR4Cached().newJsonParser() }
    private val questionnaire: Questionnaire by lazy {
        fhirParser.parseResource(Questionnaire::class.java, questionnaireJson)
    }
    private val questionnaireJson: String by lazy {
        resources.openRawResource(R.raw.patient_form).bufferedReader().use { it.readText() }
    }

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) Log.i(TAG, "Notification permission denied; messages will only show in the app")
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        session = SessionManager(this)
        if (!session.isLoggedIn) {
            navigateToStart()
            return
        }

        setContentView(R.layout.activity_dashboard)

        submitButton = findViewById(R.id.submit_button)
        fetchDataButton = findViewById(R.id.fetch_data_button)
        liveStatus = findViewById(R.id.live_status)
        fabChat = findViewById(R.id.fabChat)

        submissionStore = SubmissionStore(filesDir)
        notificationHelper = NotificationHelper(this)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_logout) {
                logoutUser()
                true
            } else {
                false
            }
        }

        val name = session.userEmail?.substringBefore('@')?.takeIf { it.isNotBlank() }
        if (name != null) {
            findViewById<TextView>(R.id.greeting_text).text = getString(R.string.dashboard_greeting, name)
        }

        fetchDataButton.visibility = if (submissionStore.load() != null) View.VISIBLE else View.GONE

        // Only add the form the first time; on rotation the fragment manager restores it with its answers.
        if (savedInstanceState == null) loadQuestionnaireFragment()

        submitButton.setOnClickListener { submitForm() }
        fetchDataButton.setOnClickListener { showSavedSubmission() }
        fabChat.setOnClickListener { startActivity(Intent(this, ChatActivity::class.java)) }

        askForNotificationPermission()
        setupWebSocket()
    }

    private fun loadQuestionnaireFragment() {
        val questionnaireFragment = QuestionnaireFragment.builder()
            .setQuestionnaire(questionnaireJson)
            .build()

        supportFragmentManager.beginTransaction()
            .replace(R.id.container, questionnaireFragment)
            .commit()
    }

    private fun submitForm() {
        val questionnaireFragment =
            supportFragmentManager.findFragmentById(R.id.container) as? QuestionnaireFragment
        if (questionnaireFragment == null) {
            showToast(getString(R.string.form_not_loaded))
            return
        }

        lifecycleScope.launch {
            try {
                val response: QuestionnaireResponse = questionnaireFragment.getQuestionnaireResponse()
                val missing = QuestionnaireSummary.missingRequired(questionnaire, response)
                if (missing.isNotEmpty()) {
                    showToast(getString(R.string.form_missing_answers, missing.joinToString(", ")))
                    return@launch
                }

                val json = fhirParser.encodeResourceToString(response)
                if (submissionStore.save(json)) {
                    showToast(getString(R.string.form_saved))
                    fetchDataButton.visibility = View.VISIBLE
                    showSubmission(response)
                } else {
                    showToast(getString(R.string.form_save_failed))
                }
            } catch (e: Exception) {
                Log.e(TAG, "Could not read the questionnaire response", e)
                showToast(getString(R.string.form_read_failed))
            }
        }
    }

    private fun showSavedSubmission() {
        val json = submissionStore.load()
        if (json == null) {
            showToast(getString(R.string.no_saved_submission))
            fetchDataButton.visibility = View.GONE
            return
        }
        try {
            showSubmission(fhirParser.parseResource(QuestionnaireResponse::class.java, json))
        } catch (e: Exception) {
            Log.e(TAG, "Saved submission is unreadable", e)
            submissionStore.clear()
            fetchDataButton.visibility = View.GONE
            showToast(getString(R.string.saved_submission_unreadable))
        }
    }

    /** Shows the saved answers in a bottom sheet, one labelled row per question. */
    private fun showSubmission(response: QuestionnaireResponse) {
        val view = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_submission, null)
        val rows = view.findViewById<LinearLayout>(R.id.submission_rows)
        QuestionnaireSummary.summarize(questionnaire, response).forEach { line ->
            val row = LayoutInflater.from(this).inflate(R.layout.item_submission_row, rows, false)
            row.findViewById<TextView>(R.id.row_label).text = line.label
            row.findViewById<TextView>(R.id.row_value).text = line.value ?: getString(R.string.not_answered)
            rows.addView(row)
        }
        val savedAt = view.findViewById<TextView>(R.id.submission_saved_at)
        val savedAtMillis = submissionStore.lastSavedAt()
        if (savedAtMillis != null) {
            savedAt.text = getString(
                R.string.saved_at,
                DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(savedAtMillis)),
            )
        } else {
            savedAt.visibility = View.GONE
        }

        BottomSheetDialog(this).apply {
            setContentView(view)
            show()
        }
    }

    /**
     * Logging out always ends the session on this device, even when there is
     * no token or the server can't be reached, so the user is never stuck
     * signed in. The server is told when possible.
     */
    private fun logoutUser() {
        val token = session.accessToken
        if (token != null) {
            ApiClient.postJson(Constants.LOGOUT_PATH, "\"logout\"", token) { result ->
                Log.i(TAG, "Server logout result: $result")
            }
        }
        session.clear()
        submissionStore.clear()
        showToast(getString(R.string.logged_out))
        navigateToStart()
    }

    private fun navigateToStart() {
        val intent = Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }

    private fun askForNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun setupWebSocket() {
        if (!isInternetAvailable()) {
            liveStatus.setText(R.string.live_offline)
            showToast(getString(R.string.offline_realtime))
            return
        }
        webSocketService = WebSocketServices(this).also { it.connect(Constants.WEBSOCKET_URL) }
    }

    private fun isInternetAvailable(): Boolean {
        val connectivityManager =
            getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val capabilities =
            connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    // WebSocketMessageListener: WebSocketServices delivers these on the main thread.
    override fun onConnected() {
        Log.i(TAG, "Real-time connection open")
        liveStatus.setText(R.string.live_connected)
    }

    override fun onDisconnected() {
        Log.i(TAG, "Real-time connection closed")
        liveStatus.setText(R.string.live_offline)
    }

    override fun onError(error: String) {
        Log.w(TAG, "Real-time connection error: $error")
        liveStatus.setText(R.string.live_offline)
    }

    override fun onMessageReceived(message: String) {
        val text = when (val parsed = SocketMessageParser.parse(message)) {
            is SocketMessage.Text -> parsed.text
            is SocketMessage.Unreadable -> {
                Log.w(TAG, "Ignoring unreadable message: ${parsed.raw}")
                return
            }
            SocketMessage.Empty -> return
        }

        if (isVisibleToUser) {
            showToast(getString(R.string.message_received, text))
        } else {
            notificationHelper.showNotification(getString(R.string.notification_title), text)
        }
    }

    override fun onResume() {
        super.onResume()
        isVisibleToUser = true
    }

    override fun onPause() {
        isVisibleToUser = false
        super.onPause()
    }

    override fun onDestroy() {
        webSocketService?.disconnect()
        webSocketService = null
        super.onDestroy()
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val TAG = "DashboardActivity"
    }
}
