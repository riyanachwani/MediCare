package com.example.patientapp.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ApiResponseParserTest {

    @Test
    fun `reads the access token from a login response`() {
        assertEquals("abc.def", ApiResponseParser.accessToken("""{"access_token":" abc.def ","expires_in":3600}"""))
    }

    @Test
    fun `missing, blank or non string tokens are treated as no token`() {
        assertNull(ApiResponseParser.accessToken("""{"token_type":"Bearer"}"""))
        assertNull(ApiResponseParser.accessToken("""{"access_token":""}"""))
        assertNull(ApiResponseParser.accessToken("""{"access_token":null}"""))
        assertNull(ApiResponseParser.accessToken("""{"access_token":42}"""))
    }

    @Test
    fun `malformed or empty bodies never throw`() {
        assertNull(ApiResponseParser.accessToken("not json"))
        assertNull(ApiResponseParser.accessToken(""))
        assertNull(ApiResponseParser.accessToken(null))
        assertNull(ApiResponseParser.accessToken("[1,2,3]"))
    }

    @Test
    fun `error message prefers the message field of a JSON body`() {
        assertEquals("User already exists", ApiResponseParser.errorMessage("""{"message":"User already exists"}""", 409))
        assertEquals("Invalid grant", ApiResponseParser.errorMessage("""{"error":"Invalid grant"}""", 400))
    }

    @Test
    fun `plain text bodies are shown as they are`() {
        assertEquals("Bad credentials", ApiResponseParser.errorMessage("Bad credentials", 401))
    }

    @Test
    fun `html or empty bodies fall back to the status message`() {
        assertEquals(ApiResponseParser.statusMessage(502), ApiResponseParser.errorMessage("<html>Bad gateway</html>", 502))
        assertEquals(ApiResponseParser.statusMessage(401), ApiResponseParser.errorMessage(null, 401))
        assertEquals(ApiResponseParser.statusMessage(500), ApiResponseParser.errorMessage("""{"code":500}""", 500))
    }

    @Test
    fun `long messages are shortened`() {
        assertEquals(160, ApiResponseParser.errorMessage("x".repeat(500), 400).length)
    }

    @Test
    fun `status messages cover common codes`() {
        assertEquals("Too many attempts. Please wait a moment and try again.", ApiResponseParser.statusMessage(429))
        assertEquals("Something went wrong (error 418). Please try again.", ApiResponseParser.statusMessage(418))
    }

    @Test
    fun `string field reads a top level value`() {
        assertEquals("ok", ApiResponseParser.stringField("""{"status":"ok"}""", "status"))
        assertNull(ApiResponseParser.stringField("""{"status":{"a":1}}""", "status"))
    }
}
