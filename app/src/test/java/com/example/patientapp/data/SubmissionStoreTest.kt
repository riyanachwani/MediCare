package com.example.patientapp.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class SubmissionStoreTest {

    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun `nothing is loaded before the first save`() {
        val store = SubmissionStore(temp.root)
        assertNull(store.load())
        assertNull(store.lastSavedAt())
    }

    @Test
    fun `a saved submission can be read back and replaced`() {
        val store = SubmissionStore(temp.root)
        assertTrue(store.save("""{"resourceType":"QuestionnaireResponse","id":"1"}"""))
        assertTrue(store.save("""{"resourceType":"QuestionnaireResponse","id":"2"}"""))
        assertEquals("""{"resourceType":"QuestionnaireResponse","id":"2"}""", store.load())
        assertNotNull(store.lastSavedAt())
        assertTrue(temp.root.listFiles()!!.none { it.name.endsWith(".tmp") })
    }

    @Test
    fun `missing directories are created`() {
        val store = SubmissionStore(File(temp.root, "nested/dir"))
        assertTrue(store.save("{}"))
        assertEquals("{}", store.load())
    }

    @Test
    fun `clear removes the submission`() {
        val store = SubmissionStore(temp.root)
        store.save("{}")
        store.clear()
        assertNull(store.load())
    }
}
