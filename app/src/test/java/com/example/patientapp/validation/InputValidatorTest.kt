package com.example.patientapp.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class InputValidatorTest {

    private val today = LocalDate.of(2026, 12, 13)

    @Test
    fun `email accepts common addresses`() {
        assertTrue(InputValidator.email("riya@example.com").isValid)
        assertTrue(InputValidator.email("  first.last+care@clinic.co.in ").isValid)
    }

    @Test
    fun `email rejects blank and malformed input`() {
        assertEquals("Email is required", InputValidator.email("  ").errorOrNull)
        assertEquals("Enter a valid email address", InputValidator.email("riya@").errorOrNull)
        assertFalse(InputValidator.email("riya.example.com").isValid)
        assertFalse(InputValidator.email("riya@example").isValid)
    }

    @Test
    fun `login password only needs a value`() {
        assertTrue(InputValidator.loginPassword("x").isValid)
        assertEquals("Password is required", InputValidator.loginPassword("").errorOrNull)
    }

    @Test
    fun `new password enforces length, letters and digits`() {
        assertTrue(InputValidator.newPassword("health2026").isValid)
        assertEquals("Use at least 8 characters", InputValidator.newPassword("ab12").errorOrNull)
        assertEquals("Use both letters and numbers", InputValidator.newPassword("onlyletters").errorOrNull)
        assertEquals("Use both letters and numbers", InputValidator.newPassword("12345678").errorOrNull)
        assertEquals("Password can't contain spaces", InputValidator.newPassword("has space 1").errorOrNull)
    }

    @Test
    fun `names allow letters and common punctuation`() {
        assertTrue(InputValidator.name("Riya", "First name").isValid)
        assertTrue(InputValidator.name("D'Souza-Nair", "Last name").isValid)
        assertEquals("First name is required", InputValidator.name(" ", "First name").errorOrNull)
        assertFalse(InputValidator.name("R1ya", "First name").isValid)
        assertFalse(InputValidator.name("a".repeat(51), "First name").isValid)
    }

    @Test
    fun `mobile accepts 10 to 15 digits with optional plus and separators`() {
        assertTrue(InputValidator.mobile("9876543210").isValid)
        assertTrue(InputValidator.mobile("+91 98765-43210").isValid)
        assertFalse(InputValidator.mobile("12345").isValid)
        assertFalse(InputValidator.mobile("98765abc10").isValid)
        assertFalse(InputValidator.mobile("98+76543210").isValid)
        assertEquals("Mobile number is required", InputValidator.mobile("").errorOrNull)
    }

    @Test
    fun `mobile is normalized to digits and leading plus`() {
        assertEquals("+919876543210", InputValidator.normalizeMobile(" +91 98765-43210 "))
    }

    @Test
    fun `date of birth must be a real past date`() {
        assertTrue(InputValidator.dateOfBirth("1998-04-21", today).isValid)
        assertTrue(InputValidator.dateOfBirth("2026-12-13", today).isValid)
        assertEquals("Use the format YYYY-MM-DD", InputValidator.dateOfBirth("21/04/1998", today).errorOrNull)
        assertEquals("Use the format YYYY-MM-DD", InputValidator.dateOfBirth("1998-02-30", today).errorOrNull)
        assertEquals("Date of birth can't be in the future", InputValidator.dateOfBirth("2027-01-01", today).errorOrNull)
        assertEquals("Enter a realistic date of birth", InputValidator.dateOfBirth("1850-01-01", today).errorOrNull)
    }

    @Test
    fun `start time must be 24 hour HH mm`() {
        assertTrue(InputValidator.startTime("09:30").isValid)
        assertTrue(InputValidator.startTime("23:59").isValid)
        assertFalse(InputValidator.startTime("9:30").isValid)
        assertFalse(InputValidator.startTime("25:00").isValid)
        assertEquals("Start time is required", InputValidator.startTime(null).errorOrNull)
    }

    @Test
    fun `oneOf checks the value against the allowed options`() {
        val options = listOf("Female", "Male", "Other")
        assertTrue(InputValidator.oneOf("Male", options, "sex").isValid)
        assertEquals("Choose a sex", InputValidator.oneOf("unknown", options, "sex").errorOrNull)
        assertNull(InputValidator.required("x", "City").errorOrNull)
    }
}
