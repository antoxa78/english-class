package com.anton.englishclass.ai

import com.anton.englishclass.domain.ChallengeType
import com.anton.englishclass.domain.ExerciseType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GeneratedLessonParserTest {
    private val validJson = """
        ```json
        {
          "titleEn": "Precision in the Workshop",
          "titleRu": "Точность в мастерской",
          "summaryRu": "Практический урок о Present Perfect.",
          "explanationRu": "Present Perfect связывает результат с настоящим. Мы используем have/has + V3. Это важно, когда время не названо.",
          "expressions": [
            {"en": "I have just checked it.", "ru": "Я только что это проверил."},
            {"en": "Have you calibrated it yet?", "ru": "Ты уже откалибровал это?"},
            {"en": "We haven't replaced the sensor.", "ru": "Мы ещё не заменили датчик."},
            {"en": "It has been a long shift.", "ru": "Это была долгая смена."}
          ],
          "examples": [
            {"en": "I have found the loose wire.", "ru": "Я нашёл плохой контакт.", "labelRu": "Утверждение"},
            {"en": "The sensor hasn't been checked.", "ru": "Датчик не проверен.", "labelRu": "Отрицание"},
            {"en": "Have you finished the report?", "ru": "Ты закончил отчёт?", "labelRu": "Вопрос"},
            {"en": "She has already left.", "ru": "Она уже ушла.", "labelRu": "Утверждение"}
          ],
          "exercises": [
            {
              "type": "MULTIPLE_CHOICE",
              "prompt": "I ___ the sensor.",
              "options": ["check", "have checked", "checking", "checked"],
              "correctAnswer": "have checked",
              "acceptableAnswers": [],
              "explanationRu": "Результат важен сейчас, поэтому Present Perfect."
            },
            {
              "type": "FILL_BLANK",
              "prompt": "Complete: She ___ (finish) the calibration.",
              "options": [],
              "correctAnswer": "has finished",
              "acceptableAnswers": [],
              "explanationRu": "She + has + V3."
            },
            {
              "type": "TRANSLATE",
              "prompt": "Я ещё не проверил насос.",
              "options": [],
              "correctAnswer": "I haven't checked the pump.",
              "acceptableAnswers": ["I have not checked the pump."],
              "explanationRu": "Yet и результат в настоящем."
            },
            {
              "type": "MULTIPLE_CHOICE",
              "prompt": "They ___ already left.",
              "options": ["has", "have", "are", "did"],
              "correctAnswer": "have",
              "acceptableAnswers": [],
              "explanationRu": "They + have."
            }
          ],
          "challengeType": "SPEAKING",
          "challengePromptEn": "Describe what you have fixed today.",
          "challengePromptRu": "Опишите, что вы починили сегодня.",
          "challengeHintRu": "Используйте have/has + V3."
        }
        ```
    """.trimIndent()

    @Test
    fun parsesValidAiLesson() {
        val lesson = GeneratedLessonParser.parse(validJson)
        assertNotNull(lesson)
        lesson!!
        assertEquals("Precision in the Workshop", lesson.titleEn)
        assertEquals(4, lesson.expressions.size)
        assertEquals(4, lesson.examples.size)
        assertEquals(4, lesson.exercises.size)
        assertEquals(ChallengeType.SPEAKING, lesson.challengeType)
        assertEquals(2, lesson.exercises.count { it.type == ExerciseType.MULTIPLE_CHOICE })
    }

    @Test
    fun acceptsMarkdownFences() {
        assertNotNull(GeneratedLessonParser.parse(validJson))
    }

    @Test
    fun rejectsTextWithoutJson() {
        assertEquals(null, GeneratedLessonParser.parse("Sorry, I cannot create that lesson."))
    }

    @Test
    fun keepsMultipleChoiceAnswerInOptions() {
        val missingOption = validJson.replace(
            "\"options\": [\"has\", \"have\", \"are\", \"did\"]",
            "\"options\": [\"has\", \"are\", \"did\"]",
        )
        val lesson = GeneratedLessonParser.parse(missingOption)
        assertNotNull(lesson)
        val exercise = lesson!!.exercises.last()
        assertTrue(exercise.options.contains(exercise.correctAnswer))
    }
}
