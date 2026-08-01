package com.example.patientapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.example.patientapp.data.SignupForm
import com.example.patientapp.network.ApiClient
import com.example.patientapp.network.ApiResult
import com.example.patientapp.validation.InputValidator
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import okhttp3.Call
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeParseException

class SignupActivity : AppCompatActivity() {

    private lateinit var btnSignup: Button
    private lateinit var progress: LinearProgressIndicator
    private lateinit var firstName: EditText
    private lateinit var lastName: EditText
    private lateinit var email: EditText
    private lateinit var password: EditText
    private lateinit var mobile: EditText
    private lateinit var dob: EditText
    private lateinit var address1: EditText
    private lateinit var address2: EditText
    private lateinit var city: EditText
    private lateinit var sex: MaterialAutoCompleteTextView
    private lateinit var startTime: EditText

    private lateinit var layouts: Map<SignupForm.Field, TextInputLayout>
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
        progress = findViewById(R.id.signupProgress)

        layouts = mapOf(
            SignupForm.Field.FIRST_NAME to findViewById<TextInputLayout>(R.id.tilFirstName),
            SignupForm.Field.LAST_NAME to findViewById<TextInputLayout>(R.id.tilLastName),
            SignupForm.Field.EMAIL to findViewById<TextInputLayout>(R.id.tilEmail),
            SignupForm.Field.PASSWORD to findViewById<TextInputLayout>(R.id.tilPassword),
            SignupForm.Field.MOBILE to findViewById<TextInputLayout>(R.id.tilMobile),
            SignupForm.Field.DOB to findViewById<TextInputLayout>(R.id.tilDob),
            SignupForm.Field.ADDRESS1 to findViewById<TextInputLayout>(R.id.tilAddress1),
            SignupForm.Field.CITY to findViewById<TextInputLayout>(R.id.tilCity),
            SignupForm.Field.SEX to findViewById<TextInputLayout>(R.id.tilSex),
            SignupForm.Field.START_TIME to findViewById<TextInputLayout>(R.id.tilStartTime),
        )

        // Clear a field's error as soon as its value changes.
        SignupForm.Field.values().forEach { field ->
            val layout = layouts.getValue(field)
            layout.editText?.doAfterTextChanged { layout.error = null }
        }

        sex.setSimpleItems(SignupForm.SEX_OPTIONS.toTypedArray())
        dob.setOnClickListener { showDatePicker() }
        startTime.setOnClickListener { showTimePicker() }
        btnSignup.setOnClickListener { attemptSignup() }
    }

    /** Date of birth comes from a calendar limited to past dates, so the format is always valid. */
    private fun showDatePicker() {
        if (supportFragmentManager.findFragmentByTag(TAG_DOB_PICKER) != null) return

        val constraints = CalendarConstraints.Builder()
            .setEnd(MaterialDatePicker.todayInUtcMilliseconds())
            .setValidator(DateValidatorPointBackward.now())
            .build()
        val current = try {
            LocalDate.parse(dob.text.toString(), InputValidator.DATE_FORMAT)
        } catch (e: DateTimeParseException) {
            null
        }
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(R.string.pick_dob)
            .setCalendarConstraints(constraints)
            .setSelection(
                current?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
                    ?: MaterialDatePicker.todayInUtcMilliseconds()
            )
            .build()
        picker.addOnPositiveButtonClickListener { millis ->
            val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
            dob.setText(date.format(InputValidator.DATE_FORMAT))
        }
        picker.show(supportFragmentManager, TAG_DOB_PICKER)
    }

    private fun showTimePicker() {
        if (supportFragmentManager.findFragmentByTag(TAG_TIME_PICKER) != null) return

        val current = try {
            LocalTime.parse(startTime.text.toString(), InputValidator.TIME_FORMAT)
        } catch (e: DateTimeParseException) {
            LocalTime.of(DEFAULT_START_HOUR, 0)
        }
        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(current.hour)
            .setMinute(current.minute)
            .setTitleText(R.string.pick_start_time)
            .build()
        picker.addOnPositiveButtonClickListener {
            startTime.setText(LocalTime.of(picker.hour, picker.minute).format(InputValidator.TIME_FORMAT))
        }
        picker.show(supportFragmentManager, TAG_TIME_PICKER)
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

    private fun attemptSignup() {
        val form = readForm()
        val errors = form.validate()

        layouts.forEach { (field, layout) -> layout.error = errors[field] }
        val firstInvalid = errors.keys.firstOrNull()
        if (firstInvalid != null) {
            layouts.getValue(firstInvalid).requestFocus()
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
        progress.visibility = if (loading) View.VISIBLE else View.GONE
        btnSignup.text = getString(if (loading) R.string.signup_in_progress else R.string.create_account)
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        signupCall?.cancel()
        super.onDestroy()
    }

    companion object {
        private const val TAG_DOB_PICKER = "dob_picker"
        private const val TAG_TIME_PICKER = "start_time_picker"
        private const val DEFAULT_START_HOUR = 9
    }
}
