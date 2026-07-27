package com.example.patientapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.example.patientapp.data.SessionManager
import com.example.patientapp.network.ApiClient
import com.example.patientapp.network.ApiResponseParser
import com.example.patientapp.network.ApiResult
import com.example.patientapp.validation.InputValidator
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.textfield.TextInputLayout
import okhttp3.Call
import org.json.JSONObject

class LoginActivity : AppCompatActivity() {

    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var emailLayout: TextInputLayout
    private lateinit var passwordLayout: TextInputLayout
    private lateinit var progress: LinearProgressIndicator
    private lateinit var loginButton: Button
    private lateinit var signupRedirect: TextView
    private lateinit var session: SessionManager

    private var loginCall: Call? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        session = SessionManager(this)
        emailEditText = findViewById(R.id.emailEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        loginButton = findViewById(R.id.loginButton)
        signupRedirect = findViewById(R.id.signupRedirect)
        emailLayout = findViewById(R.id.emailLayout)
        passwordLayout = findViewById(R.id.passwordLayout)
        progress = findViewById(R.id.loginProgress)

        // Clear a field's error as soon as the user starts correcting it.
        emailEditText.doAfterTextChanged { emailLayout.error = null }
        passwordEditText.doAfterTextChanged { passwordLayout.error = null }
        passwordEditText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin()
                true
            } else {
                false
            }
        }

        loginButton.setOnClickListener { attemptLogin() }
        signupRedirect.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }
    }

    private fun attemptLogin() {
        val email = emailEditText.text.toString().trim()
        // Passwords are sent exactly as typed; spaces can be part of a password.
        val password = passwordEditText.text.toString()

        val emailError = InputValidator.email(email).errorOrNull
        val passwordError = InputValidator.loginPassword(password).errorOrNull
        emailLayout.error = emailError
        passwordLayout.error = passwordError
        when {
            emailError != null -> emailEditText.requestFocus()
            passwordError != null -> passwordEditText.requestFocus()
            else -> loginUser(email.lowercase(), password)
        }
    }

    private fun loginUser(email: String, password: String) {
        val body = JSONObject().apply {
            put("username", email)
            put("password", password)
        }.toString()

        setLoading(true)
        loginCall = ApiClient.postJson(Constants.LOGIN_PATH, body) { result ->
            setLoading(false)
            when (result) {
                is ApiResult.Success -> {
                    val token = ApiResponseParser.accessToken(result.body)
                    if (token != null) {
                        session.saveLogin(email, token)
                        showToast(getString(R.string.login_success))
                        val intent = Intent(this, DashboardActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        startActivity(intent)
                        finish()
                    } else {
                        showToast(getString(R.string.login_no_token))
                    }
                }
                is ApiResult.HttpError -> showToast(result.message)
                is ApiResult.NetworkError -> showToast(result.message)
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        loginButton.isEnabled = !loading
        emailEditText.isEnabled = !loading
        passwordEditText.isEnabled = !loading
        progress.visibility = if (loading) View.VISIBLE else View.GONE
        loginButton.text = getString(if (loading) R.string.login_in_progress else R.string.login)
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        loginCall?.cancel()
        super.onDestroy()
    }
}
