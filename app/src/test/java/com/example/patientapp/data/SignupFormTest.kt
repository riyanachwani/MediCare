package com.example.patientapp.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SignupFormTest {

    private val valid = SignupForm(
        firstName = " Riya ",
        lastName = "Nachwani",
        email = " Riya@Example.COM ",
        password = "health2026",
        mobile = "+91 98765-43210",
        dob = "1998-04-21",
        address1 = "12 MG Road",
        address2 = "",
        city = "Indore",
        sex = "Female",
        startTime = "09:30",
    )

    @Test
    fun `a complete form has no errors`() {
        assertTrue(valid.validate().isEmpty())
    }

    @Test
    fun `every invalid field is reported`() {
        val errors = valid.copy(
            firstName = "",
            email = "nope",
            password = "short",
            mobile = "123",
            dob = "2999-01-01",
            city = " ",
            sex = "",
            startTime = "7pm",
        ).validate()

        assertEquals(
            setOf(
                SignupForm.Field.FIRST_NAME,
                SignupForm.Field.EMAIL,
                SignupForm.Field.PASSWORD,
                SignupForm.Field.MOBILE,
                SignupForm.Field.DOB,
                SignupForm.Field.CITY,
                SignupForm.Field.SEX,
                SignupForm.Field.START_TIME,
            ),
            errors.keys,
        )
        assertEquals("City is required", errors[SignupForm.Field.CITY])
    }

    @Test
    fun `address line 2 is optional`() {
        assertTrue(valid.copy(address2 = "").validate().isEmpty())
    }

    @Test
    fun `payload is trimmed and normalized`() {
        val payload = valid.toPayload()
        assertEquals("Riya", payload["firstName"])
        assertEquals("riya@example.com", payload["email"])
        assertEquals("+919876543210", payload["mobilePhone"])
        assertEquals("health2026", payload["password"])
    }

    @Test
    fun `assigned sex at birth follows the selected sex`() {
        assertEquals("Male", valid.copy(sex = "Male").toPayload()["assignedSexAtBirth"])
        assertEquals("Female", valid.toPayload()["assignedSexAtBirth"])
    }

    @Test
    fun `payload keeps the booking ids the backend expects`() {
        val payload = valid.toPayload()
        assertEquals(DemoBooking.PRACTICE_ID, payload["practiceId"])
        assertEquals(DemoBooking.APPOINTMENT_TYPE_ID, payload["appointmentTypeId"])
        assertEquals(20, payload.size)
    }
}
