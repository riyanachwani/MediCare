package com.example.patientapp.data

import org.hl7.fhir.r4.model.BooleanType
import org.hl7.fhir.r4.model.Coding
import org.hl7.fhir.r4.model.DateType
import org.hl7.fhir.r4.model.DecimalType
import org.hl7.fhir.r4.model.IntegerType
import org.hl7.fhir.r4.model.PrimitiveType
import org.hl7.fhir.r4.model.Questionnaire
import org.hl7.fhir.r4.model.QuestionnaireResponse
import org.hl7.fhir.r4.model.Type

/** One answered (or unanswered) question, ready to show on the dashboard. */
data class AnswerLine(val linkId: String, val label: String, val value: String?) {
    val isAnswered: Boolean get() = !value.isNullOrBlank()
}

/**
 * Reads a FHIR QuestionnaireResponse against its Questionnaire: lists each
 * question with its answer in form order, and finds required questions that
 * were left empty, so the app can block an incomplete submission.
 */
object QuestionnaireSummary {

    fun summarize(questionnaire: Questionnaire, response: QuestionnaireResponse): List<AnswerLine> {
        val answers = collectAnswers(response.item)
        return flattenQuestions(questionnaire.item).map { item ->
            AnswerLine(
                linkId = item.linkId,
                label = item.text ?: item.linkId,
                value = answers[item.linkId],
            )
        }
    }

    /** Labels of required questions with no answer, in form order. */
    fun missingRequired(questionnaire: Questionnaire, response: QuestionnaireResponse): List<String> {
        val answers = collectAnswers(response.item)
        return flattenQuestions(questionnaire.item)
            .filter { it.required && answers[it.linkId].isNullOrBlank() }
            .map { it.text ?: it.linkId }
    }

    fun displayValue(value: Type?): String? = when (value) {
        null -> null
        is Coding -> value.display ?: value.code
        is BooleanType -> if (value.booleanValue()) "Yes" else "No"
        is IntegerType -> value.value?.toString()
        is DecimalType -> value.value?.toPlainString()
        is DateType -> value.valueAsString
        is PrimitiveType<*> -> value.valueAsString
        else -> null
    }?.trim()?.takeIf { it.isNotEmpty() }

    private fun flattenQuestions(
        items: List<Questionnaire.QuestionnaireItemComponent>,
    ): List<Questionnaire.QuestionnaireItemComponent> = items.flatMap { item ->
        val self = if (item.type == Questionnaire.QuestionnaireItemType.GROUP ||
            item.type == Questionnaire.QuestionnaireItemType.DISPLAY
        ) emptyList() else listOf(item)
        self + flattenQuestions(item.item)
    }

    private fun collectAnswers(
        items: List<QuestionnaireResponse.QuestionnaireResponseItemComponent>,
    ): Map<String, String> {
        val result = linkedMapOf<String, String>()
        for (item in items) {
            val values = item.answer.mapNotNull { displayValue(it.value) }
            if (values.isNotEmpty()) result[item.linkId] = values.joinToString(", ")
            result.putAll(collectAnswers(item.item))
            item.answer.forEach { answer -> result.putAll(collectAnswers(answer.item)) }
        }
        return result
    }
}
