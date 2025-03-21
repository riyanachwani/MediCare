package com.example.patientapp

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentTransaction
import com.google.android.fhir.datacapture.QuestionnaireFragment
import com.google.gson.Gson
import org.hl7.fhir.r4.model.QuestionnaireResponse
import java.io.InputStreamReader
import java.util.*

class DashboardActivity : AppCompatActivity() {

    private lateinit var submitButton: Button
    private lateinit var fetchDataButton: Button
    private lateinit var fhirDataText: TextView
    private val fhirDatabase: MutableMap<String, String> = HashMap() // Simulated FHIR storage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        submitButton = findViewById(R.id.submit_button)
        fetchDataButton = findViewById(R.id.fetch_data_button)
        fhirDataText = findViewById(R.id.fhir_data_text)

        fetchDataButton.visibility = View.GONE
        fhirDataText.visibility = View.GONE

        // ✅ Load FHIR Questionnaire using the correct method
        loadQuestionnaireFragment()

        submitButton.setOnClickListener { submitForm() }
        fetchDataButton.setOnClickListener { fetchDataFromFhir() }
    }

    // ✅ Corrected way to load the questionnaire fragment
    private fun loadQuestionnaireFragment() {
        val questionnaireJson = loadQuestionnaireJson(R.raw.patient_form)

        val questionnaireFragment = QuestionnaireFragment.builder()
            .setQuestionnaire(questionnaireJson) // ✅ Correct way to set JSON
            .build()

        val transaction: FragmentTransaction = supportFragmentManager.beginTransaction()
        transaction.replace(R.id.container, questionnaireFragment)
        transaction.commit()
    }

    // ✅ Load JSON from Resources
    private fun loadQuestionnaireJson(resourceId: Int): String {
        return resources.openRawResource(resourceId).bufferedReader().use { it.readText() }
    }

    // ✅ Submit FHIR Form
    private fun submitForm() {
        val questionnaireFragment =
            supportFragmentManager.findFragmentById(R.id.container) as? QuestionnaireFragment
                ?: return Toast.makeText(this, "Error: Form not found!", Toast.LENGTH_SHORT).show()

        try {
            val questionnaireResponse: QuestionnaireResponse =
                questionnaireFragment.getQuestionnaireResponse()
                    ?: return Toast.makeText(this, "Please fill out the form before submitting!", Toast.LENGTH_SHORT).show()

            val questionnaireResponseJson = Gson().toJson(questionnaireResponse)
            fhirDatabase["patientData"] = questionnaireResponseJson

            Toast.makeText(this, "Form submitted successfully!", Toast.LENGTH_SHORT).show()
            fetchDataButton.visibility = View.VISIBLE
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error retrieving form data!", Toast.LENGTH_SHORT).show()
        }
    }

    // ✅ Fetch stored FHIR Data
    private fun fetchDataFromFhir() {
        val retrievedData = fhirDatabase["patientData"] ?: return Toast.makeText(
            this, "No data found in FHIR Engine!", Toast.LENGTH_SHORT
        ).show()

        fhirDataText.text = "Stored FHIR Data:\n$retrievedData"
        fhirDataText.visibility = View.VISIBLE
    }
}
