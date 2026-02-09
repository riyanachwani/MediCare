package com.example.patientapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.patientapp.data.SignupForm
import com.example.patientapp.network.ApiClient
import com.example.patientapp.network.ApiResult
import okhttp3.Call
import org.json.JSONObject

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

    private var signupCall: Call? = null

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

        btnSignup.setOnClickListener { attemptSignup() }
    }

    private fun readForm() = SignupForm(
        firstName = firstName.text.toString(),
        lastName = lastName.text.toString(),
        email = email.text.toString(),
        password = password.text.toString(),
        mobile = mobile.text.toString(),
        dob = dob.text.toString(),
        address1 = address1.text.toString(),
        address2 = address2.text.toString(),
        city = city.text.toString(),
        sex = sex.text.toString(),
        startTime = startTime.text.toString(),
    )

    private fun fieldFor(field: SignupForm.Field): EditText = when (field) {
        SignupForm.Field.FIRST_NAME -> firstName
        SignupForm.Field.LAST_NAME -> lastName
        SignupForm.Field.EMAIL -> email
        SignupForm.Field.PASSWORD -> password
        SignupForm.Field.MOBILE -> mobile
        SignupForm.Field.DOB -> dob
        SignupForm.Field.ADDRESS1 -> address1
        SignupForm.Field.CITY -> city
        SignupForm.Field.SEX -> sex
        SignupForm.Field.START_TIME -> startTime
    }

    private fun attemptSignup() {
        val form = readForm()
        val errors = form.validate()

        SignupForm.Field.values().forEach { field -> fieldFor(field).error = errors[field] }
        val firstInvalid = errors.keys.firstOrNull()
        if (firstInvalid != null) {
            fieldFor(firstInvalid).requestFocus()
            showToast(getString(R.string.signup_fix_fields))
            return
        }
        registerUser(form)
    }

    private fun registerUser(form: SignupForm) {
        val body = JSONObject(form.toPayload()).toString()

        setLoading(true)
        signupCall = ApiClient.postJson(Constants.SIGNUP_PATH, body) { result ->
            setLoading(false)
            when (result) {
                is ApiResult.Success -> {
                    showToast(getString(R.string.signup_success))
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
                is ApiResult.HttpError -> showToast(result.message)
                is ApiResult.NetworkError -> showToast(result.message)
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        btnSignup.isEnabled = !loading
        btnSignup.text = getString(if (loading) R.string.signup_in_progress else R.string.signup)
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        signupCall?.cancel()
        super.onDestroy()
    }
}
