package com.example.patientapp.data

import com.example.patientapp.validation.InputValidator
import com.example.patientapp.validation.ValidationResult

/** Values entered on the signup screen, kept separate from the views so they can be validated and tested. */
data class SignupForm(
    val firstName: String,
    val lastName: String,
    val email: String,
    val password: String,
    val mobile: String,
    val dob: String,
    val address1: String,
    val address2: String,
    val city: String,
    val sex: String,
    val startTime: String,
) {

    /** Field keys used to map validation errors back to input fields. */
    enum class Field { FIRST_NAME, LAST_NAME, EMAIL, PASSWORD, MOBILE, DOB, ADDRESS1, CITY, SEX, START_TIME }

    /** Returns an error message per invalid field; an empty map means the form can be sent. */
    fun validate(): Map<Field, String> {
        val checks = linkedMapOf(
            Field.FIRST_NAME to InputValidator.name(firstName, "First name"),
            Field.LAST_NAME to InputValidator.name(lastName, "Last name"),
            Field.EMAIL to InputValidator.email(email),
            Field.PASSWORD to InputValidator.newPassword(password),
            Field.MOBILE to InputValidator.mobile(mobile),
            Field.DOB to InputValidator.dateOfBirth(dob),
            Field.ADDRESS1 to InputValidator.required(address1, "Address"),
            Field.CITY to InputValidator.required(city, "City"),
            Field.SEX to InputValidator.oneOf(sex, SEX_OPTIONS, "sex"),
            Field.START_TIME to InputValidator.startTime(startTime),
        )
        return checks
            .filterValues { it is ValidationResult.Invalid }
            .mapValues { (_, result) -> result.errorOrNull.orEmpty() }
    }

    /**
     * Builds the body for the patient-creation endpoint. Text is trimmed, the
     * email is lower-cased and the mobile number is reduced to digits, so the
     * backend gets clean values whatever the user typed.
     */
    fun toPayload(): Map<String, String> = linkedMapOf(
        "firstName" to firstName.trim(),
        "lastName" to lastName.trim(),
        "email" to email.trim().lowercase(),
        "password" to password,
        "mobilePhone" to InputValidator.normalizeMobile(mobile),
        "dob" to dob.trim(),
        "address1" to address1.trim(),
        "address2" to address2.trim(),
        "city" to city.trim(),
        "sex" to sex.trim(),
        "startTime" to startTime.trim(),
        "assignedSexAtBirth" to sex.trim(),
        "practiceId" to DemoBooking.PRACTICE_ID,
        "reasonId" to DemoBooking.REASON_ID,
        "providerId" to DemoBooking.PROVIDER_ID,
        "startDate" to DemoBooking.START_DATE,
        "departmentId" to DemoBooking.DEPARTMENT_ID,
        "patientId" to DemoBooking.PATIENT_ID,
        "appointmentId" to DemoBooking.APPOINTMENT_ID,
        "appointmentTypeId" to DemoBooking.APPOINTMENT_TYPE_ID,
    )

    companion object {
        val SEX_OPTIONS = listOf("Female", "Male", "Other")
    }
}

/**
 * Placeholder booking identifiers the demo backend still expects with every
 * signup. Kept in one place so they are easy to replace with real values.
 */
object DemoBooking {
    const val PRACTICE_ID = "samplePractice"
    const val REASON_ID = "sampleReason"
    const val PROVIDER_ID = "sampleProvider"
    const val START_DATE = "2025-03-25T10:00:00"
    const val DEPARTMENT_ID = "dept123"
    const val PATIENT_ID = "pat123"
    const val APPOINTMENT_ID = "app123"
    const val APPOINTMENT_TYPE_ID = "type123"
}
