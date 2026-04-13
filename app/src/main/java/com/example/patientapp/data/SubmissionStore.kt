package com.example.patientapp.data

import java.io.File
import java.io.IOException

/**
 * Keeps the most recent questionnaire submission as FHIR JSON in the app's
 * private storage, so it survives restarts and can be shown on the dashboard.
 * Writes go to a temp file first so a crash mid-write can't leave a
 * half-written submission behind.
 */
class SubmissionStore(private val directory: File) {

    private val file get() = File(directory, FILE_NAME)

    fun save(json: String): Boolean = try {
        directory.mkdirs()
        val temp = File(directory, "$FILE_NAME.tmp")
        temp.writeText(json)
        if (file.exists()) file.delete()
        temp.renameTo(file)
    } catch (e: IOException) {
        false
    } catch (e: SecurityException) {
        false
    }

    fun load(): String? = try {
        file.takeIf { it.isFile }?.readText()?.takeIf { it.isNotBlank() }
    } catch (e: IOException) {
        null
    }

    fun lastSavedAt(): Long? = file.takeIf { it.isFile }?.lastModified()

    fun clear() {
        file.delete()
    }

    companion object {
        const val FILE_NAME = "latest_questionnaire_response.json"
    }
}
