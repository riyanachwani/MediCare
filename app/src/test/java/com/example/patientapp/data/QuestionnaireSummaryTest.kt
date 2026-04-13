package com.example.patientapp.data

import org.hl7.fhir.r4.model.Coding
import org.hl7.fhir.r4.model.IntegerType
import org.hl7.fhir.r4.model.Questionnaire
import org.hl7.fhir.r4.model.Questionnaire.QuestionnaireItemType
import org.hl7.fhir.r4.model.QuestionnaireResponse
import org.hl7.fhir.r4.model.StringType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionnaireSummaryTest {

    private val questionnaire = Questionnaire().apply {
        addItem().setLinkId("name").setText("Full Name").setType(QuestionnaireItemType.STRING).setRequired(true)
        addItem().setLinkId("age").setText("Age").setType(QuestionnaireItemType.INTEGER).setRequired(true)
        addItem().setLinkId("gender").setText("Gender").setType(QuestionnaireItemType.CHOICE).setRequired(true)
        addItem().setLinkId("health").setText("Health details").setType(QuestionnaireItemType.GROUP).apply {
            addItem().setLinkId("allergies").setText("Allergies").setType(QuestionnaireItemType.TEXT)
        }
    }

    private fun response(name: String?, age: Int?, gender: String?, allergies: String? = null) =
        QuestionnaireResponse().apply {
            name?.let { addItem().setLinkId("name").addAnswer().setValue(StringType(it)) }
            age?.let { addItem().setLinkId("age").addAnswer().setValue(IntegerType(it)) }
            gender?.let { addItem().setLinkId("gender").addAnswer().setValue(StringType(it)) }
            addItem().setLinkId("health").apply {
                allergies?.let { addItem().setLinkId("allergies").addAnswer().setValue(StringType(it)) }
            }
        }

    @Test
    fun `summary lists questions in form order with their answers`() {
        val lines = QuestionnaireSummary.summarize(questionnaire, response("Riya", 27, "Female", "Penicillin"))
        assertEquals(listOf("Full Name", "Age", "Gender", "Allergies"), lines.map { it.label })
        assertEquals(listOf("Riya", "27", "Female", "Penicillin"), lines.map { it.value })
    }

    @Test
    fun `groups are skipped but their nested questions are included`() {
        val lines = QuestionnaireSummary.summarize(questionnaire, response("Riya", 27, "Female"))
        assertTrue(lines.none { it.linkId == "health" })
        assertNull(lines.first { it.linkId == "allergies" }.value)
    }

    @Test
    fun `missing required answers are reported by label`() {
        assertEquals(
            listOf("Age", "Gender"),
            QuestionnaireSummary.missingRequired(questionnaire, response("Riya", null, null)),
        )
        assertTrue(QuestionnaireSummary.missingRequired(questionnaire, response("Riya", 27, "Male")).isEmpty())
    }

    @Test
    fun `blank text answers count as missing`() {
        assertEquals(listOf("Full Name"), QuestionnaireSummary.missingRequired(questionnaire, response("  ", 30, "Other")))
    }

    @Test
    fun `coded answers show their display text`() {
        assertEquals("Female", QuestionnaireSummary.displayValue(Coding().setCode("female").setDisplay("Female")))
        assertEquals("female", QuestionnaireSummary.displayValue(Coding().setCode("female")))
        assertNull(QuestionnaireSummary.displayValue(null))
    }
}
