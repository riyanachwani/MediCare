package com.example.patientapp.validation

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

/**
 * Pure validation rules shared by the login and signup screens.
 *
 * Every check returns a [ValidationResult] so the UI can show the exact message
 * next to the field instead of a single generic toast.
 */
object InputValidator {

    const val MIN_PASSWORD_LENGTH = 8
    const val MAX_NAME_LENGTH = 50
    const val MAX_AGE_YEARS = 130

    /** Dates are entered and sent to the backend as ISO dates, e.g. 1998-04-21. */
    val DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    /** Appointment start times are 24-hour HH:mm, e.g. 09:30. */
    val TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    private val EMAIL_REGEX =
        Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val NAME_REGEX = Regex("^[\\p{L}][\\p{L} .'-]*$")

    fun required(value: String?, fieldName: String): ValidationResult =
        if (value.isNullOrBlank()) ValidationResult.Invalid("$fieldName is required")
        else ValidationResult.Valid

    fun email(value: String?): ValidationResult {
        val email = value?.trim().orEmpty()
        return when {
            email.isEmpty() -> ValidationResult.Invalid("Email is required")
            !EMAIL_REGEX.matches(email) -> ValidationResult.Invalid("Enter a valid email address")
            else -> ValidationResult.Valid
        }
    }

    /** Login only needs a non-empty password; strength rules apply at signup. */
    fun loginPassword(value: String?): ValidationResult =
        if (value.isNullOrEmpty()) ValidationResult.Invalid("Password is required")
        else ValidationResult.Valid

    fun newPassword(value: String?): ValidationResult {
        val password = value.orEmpty()
        return when {
            password.isEmpty() -> ValidationResult.Invalid("Password is required")
            password.length < MIN_PASSWORD_LENGTH ->
                ValidationResult.Invalid("Use at least $MIN_PASSWORD_LENGTH characters")
            password.any { it.isWhitespace() } ->
                ValidationResult.Invalid("Password can't contain spaces")
            password.none { it.isLetter() } || password.none { it.isDigit() } ->
                ValidationResult.Invalid("Use both letters and numbers")
            else -> ValidationResult.Valid
        }
    }

    fun name(value: String?, fieldName: String): ValidationResult {
        val name = value?.trim().orEmpty()
        return when {
            name.isEmpty() -> ValidationResult.Invalid("$fieldName is required")
            name.length > MAX_NAME_LENGTH ->
                ValidationResult.Invalid("$fieldName must be $MAX_NAME_LENGTH characters or fewer")
            !NAME_REGEX.matches(name) ->
                ValidationResult.Invalid("$fieldName can only contain letters, spaces, . ' and -")
            else -> ValidationResult.Valid
        }
    }

    /** Accepts 10 to 15 digits, optionally starting with + and grouped by spaces or dashes. */
    fun mobile(value: String?): ValidationResult {
        val raw = value?.trim().orEmpty()
        if (raw.isEmpty()) return ValidationResult.Invalid("Mobile number is required")
        val digits = normalizeMobile(raw).removePrefix("+")
        val allowedChars = raw.all { it.isDigit() || it == ' ' || it == '-' || it == '+' }
        val plusOnlyFirst = raw.indexOf('+') <= 0 && raw.count { it == '+' } <= 1
        return if (allowedChars && plusOnlyFirst && digits.length in 10..15) {
            ValidationResult.Valid
        } else {
            ValidationResult.Invalid("Enter a valid mobile number (10 to 15 digits)")
        }
    }

    /** Strips spaces and dashes so the backend always receives digits with an optional +. */
    fun normalizeMobile(value: String): String =
        value.trim().filter { it.isDigit() || it == '+' }

    fun dateOfBirth(value: String?, today: LocalDate = LocalDate.now()): ValidationResult {
        val text = value?.trim().orEmpty()
        if (text.isEmpty()) return ValidationResult.Invalid("Date of birth is required")
        val date = try {
            LocalDate.parse(text, DATE_FORMAT)
        } catch (e: DateTimeParseException) {
            return ValidationResult.Invalid("Use the format YYYY-MM-DD")
        }
        return when {
            date.isAfter(today) -> ValidationResult.Invalid("Date of birth can't be in the future")
            date.isBefore(today.minusYears(MAX_AGE_YEARS.toLong())) ->
                ValidationResult.Invalid("Enter a realistic date of birth")
            else -> ValidationResult.Valid
        }
    }

    fun startTime(value: String?): ValidationResult {
        val text = value?.trim().orEmpty()
        if (text.isEmpty()) return ValidationResult.Invalid("Start time is required")
        return try {
            LocalTime.parse(text, TIME_FORMAT)
            ValidationResult.Valid
        } catch (e: DateTimeParseException) {
            ValidationResult.Invalid("Use 24-hour time, e.g. 09:30")
        }
    }

    fun oneOf(value: String?, options: Collection<String>, fieldName: String): ValidationResult =
        if (value != null && value.trim() in options) ValidationResult.Valid
        else ValidationResult.Invalid("Choose a $fieldName")
}

sealed class ValidationResult {
    object Valid : ValidationResult()
    data class Invalid(val message: String) : ValidationResult()

    val isValid: Boolean get() = this is Valid

    /** The message to show under the field, or null when the input is fine. */
    val errorOrNull: String? get() = (this as? Invalid)?.message
}
