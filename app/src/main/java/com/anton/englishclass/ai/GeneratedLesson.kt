package com.anton.englishclass.ai

import com.anton.englishclass.domain.ChallengeType
import com.anton.englishclass.domain.Example
import com.anton.englishclass.domain.ExerciseType
import com.anton.englishclass.domain.ExpressionCard
import org.json.JSONArray
import org.json.JSONObject

data class GeneratedExercise(
    val type: ExerciseType,
    val prompt: String,
    val options: List<String>,
    val correctAnswer: String,
    val acceptableAnswers: List<String>,
    val explanationRu: String,
)

data class GeneratedLesson(
    val titleEn: String,
    val titleRu: String,
    val summaryRu: String,
    val explanationRu: String,
    val expressions: List<ExpressionCard>,
    val examples: List<Example>,
    val exercises: List<GeneratedExercise>,
    val challengeType: ChallengeType,
    val challengePromptEn: String,
    val challengePromptRu: String,
    val challengeHintRu: String,
)

object GeneratedLessonParser {
    fun parse(raw: String): GeneratedLesson? {
        val cleaned = raw.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        if (start < 0 || end <= start) return null

        return runCatching {
            val json = JSONObject(cleaned.substring(start, end + 1))
            val titleEn = json.optString("titleEn").trim()
            val titleRu = json.optString("titleRu").trim()
            if (titleEn.isBlank() || titleRu.isBlank()) return null

            val expressions = parseExpressions(json.optJSONArray("expressions"))
            if (expressions.size < 3) return null
            val examples = parseExamples(json.optJSONArray("examples"))
            if (examples.size < 3) return null
            val exercises = parseExercises(json.optJSONArray("exercises"))
            if (exercises.size < 3) return null

            val challengeType = when (
                json.optString("challengeType").uppercase()
            ) {
                "SPEAKING" -> ChallengeType.SPEAKING
                else -> ChallengeType.WRITING
            }
            val challengeEn = json.optString("challengePromptEn").trim()
            val challengeRu = json.optString("challengePromptRu").trim()
            GeneratedLesson(
                titleEn = titleEn,
                titleRu = titleRu,
                summaryRu = json.optString("summaryRu").trim().ifBlank {
                    "Персональный урок, созданный AI."
                },
                explanationRu = json.optString("explanationRu").trim().ifBlank {
                    "Короткое объяснение темы и практические примеры."
                },
                expressions = expressions.take(5),
                examples = examples.take(5),
                exercises = exercises.take(8),
                challengeType = challengeType,
                challengePromptEn = challengeEn.ifBlank {
                    "Describe a real situation using the grammar from this lesson."
                },
                challengePromptRu = challengeRu.ifBlank {
                    "Опишите реальную ситуацию, используя грамматику этого урока."
                },
                challengeHintRu = json.optString("challengeHintRu").trim().ifBlank {
                    "Используйте три выражения из урока и проверьте окончания глаголов."
                },
            )
        }.getOrNull()
    }

    private fun parseExpressions(array: JSONArray?): List<ExpressionCard> {
        if (array == null) return emptyList()
        return (0 until array.length()).mapNotNull { index ->
            val obj = array.optJSONObject(index) ?: return@mapNotNull null
            val en = obj.optString("en").trim()
            val ru = obj.optString("ru").trim()
            if (en.isBlank() || ru.isBlank()) null else ExpressionCard(en, ru)
        }.distinctBy { it.en }
    }

    private fun parseExamples(array: JSONArray?): List<Example> {
        if (array == null) return emptyList()
        return (0 until array.length()).mapNotNull { index ->
            val obj = array.optJSONObject(index) ?: return@mapNotNull null
            val en = obj.optString("en").trim()
            val ru = obj.optString("ru").trim()
            if (en.isBlank()) null else Example(en, ru, obj.optString("labelRu").takeIf { it.isNotBlank() })
        }.distinctBy { it.en }
    }

    private fun parseExercises(array: JSONArray?): List<GeneratedExercise> {
        if (array == null) return emptyList()
        return (0 until array.length()).mapNotNull { index ->
            val obj = array.optJSONObject(index) ?: return@mapNotNull null
            val type = when (obj.optString("type").uppercase()) {
                "MULTIPLE_CHOICE", "MC" -> ExerciseType.MULTIPLE_CHOICE
                "FILL_BLANK", "FILL" -> ExerciseType.FILL_BLANK
                "TRANSLATE", "TRANSLATION" -> ExerciseType.TRANSLATE
                "COMPLETE_WORD", "WORD" -> ExerciseType.COMPLETE_WORD
                "TRANSLATE_TO_RU", "TRANSLATE_TO_RUSSIAN" -> ExerciseType.TRANSLATE_TO_RU
                else -> return@mapNotNull null
            }
            val prompt = obj.optString("prompt").trim()
            val correct = obj.optString("correctAnswer").trim()
            val explanation = obj.optString("explanationRu").trim()
            if (prompt.isBlank() || correct.isBlank()) return@mapNotNull null

            val acceptable = parseStringArray(obj.optJSONArray("acceptableAnswers"))
            val options = parseStringArray(obj.optJSONArray("options")).toMutableList()
            if (type == ExerciseType.MULTIPLE_CHOICE) {
                if (options.none { it.equals(correct, ignoreCase = true) }) {
                    options += correct
                }
                if (options.size < 2) return@mapNotNull null
            }

            GeneratedExercise(
                type = type,
                prompt = prompt,
                options = options.distinct(),
                correctAnswer = correct,
                acceptableAnswers = acceptable,
                explanationRu = explanation.ifBlank {
                    "Сравните форму с примером в объяснении урока."
                },
            )
        }
    }

    private fun parseStringArray(array: JSONArray?): List<String> {
        if (array == null) return emptyList()
        return (0 until array.length()).mapNotNull { index ->
            array.optString(index).trim().takeIf { it.isNotBlank() }
        }
    }
}
