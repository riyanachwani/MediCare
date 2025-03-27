package com.example.patientapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import org.json.JSONObject
import java.io.IOException
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody

class SignupActivity : AppCompatActivity() {

    private lateinit var btnSignup: Button
    private lateinit var firstName: EditText
    private lateinit var lastName: EditText
    private lateinit var email: EditText
    private lateinit var password: EditText
    private lateinit var mobile: EditText
    private lateinit var dob: EditText
    private lateinit var address1: EditText
    private lateinit var address2: EditText
    private lateinit var city: EditText
    private lateinit var sex: EditText
    private lateinit var startTime: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        firstName = findViewById(R.id.etFirstName)
        lastName = findViewById(R.id.etLastName)
        email = findViewById(R.id.etEmail)
        password = findViewById(R.id.etPassword)
        mobile = findViewById(R.id.etMobile)
        dob = findViewById(R.id.etDob)
        address1 = findViewById(R.id.etAddress1)
        address2 = findViewById(R.id.etAddress2)
        city = findViewById(R.id.etCity)
        sex = findViewById(R.id.etSex)
        startTime = findViewById(R.id.etStartTime)
        btnSignup = findViewById(R.id.btnSignup)

        btnSignup.setOnClickListener {
            registerUser()
        }
    }

    private fun registerUser() {
        val json = JSONObject().apply {
            put("firstName", firstName.text.toString())
            put("lastName", lastName.text.toString())
            put("email", email.text.toString())
            put("password", password.text.toString())
            put("mobilePhone", mobile.text.toString())
            put("dob", dob.text.toString())
            put("address1", address1.text.toString())
            put("address2", address2.text.toString())
            put("city", city.text.toString())
            put("sex", sex.text.toString())
            put("startTime", startTime.text.toString())
            put("practiceId", "samplePractice")
            put("reasonId", "sampleReason")
            put("providerId", "sampleProvider")
            put("startDate", "2025-03-25T10:00:00")
            put("departmentId", "dept123")
            put("patientId", "pat123")
            put("appointmentId", "app123")
            put("appointmentTypeId", "type123")
            put("assignedSexAtBirth", "Female")
        }

        val body = json.toString().toRequestBody("application/json".toMediaTypeOrNull())

        val request = Request.Builder()
            .url("https://bdev.hikigaidemo.com/createAthenaPatient")
            .post(body)
            .header("Content-Type", "application/json")
            .build()

        val client = OkHttpClient()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@SignupActivity, "Signup failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                runOnUiThread {
                    if (response.isSuccessful) {
                        Toast.makeText(this@SignupActivity, "Signup successful!", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this@SignupActivity, LoginActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(this@SignupActivity, "Signup failed: ${response.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        })
    }
}
