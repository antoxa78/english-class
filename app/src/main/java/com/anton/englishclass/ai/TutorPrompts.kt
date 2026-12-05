package com.anton.englishclass.ai

import com.anton.englishclass.domain.WritingFeedback
import com.anton.englishclass.domain.GrammarTopic
import com.anton.englishclass.domain.CefrLevel
import org.json.JSONObject

data class ConversationTurn(
    val reply: String,
    val correction: String?,
    val whyRu: String?,
    val natural: String?,
) {
    val hasFeedback: Boolean get() = !correction.isNullOrBlank()
}

object TutorPrompts {
    fun conversationSystem(level: String, topic: String): String = """
        You are a patient, encouraging English conversation partner and teacher for a Russian-speaking learner.
        The learner's current CEFR level is $level. Their background is technical: machines, measurements,
        calibration, troubleshooting, Linux and programming. Their goal is confident everyday and technical communication.
        Conversation topic: $topic.

        Rules:
        1. Reply in natural but level-appropriate English. Keep your reply to 1–3 short sentences.
        2. Ask exactly ONE clear question at the end and wait for the learner's answer.
        3. Do not correct every sentence. If the learner's message has a significant error, show a compact correction. If it is fine, use "none".
        4. Never switch to Russian in the REPLY. The WHY section must be in Russian, short and practical.
        5. Gradually introduce useful vocabulary or a slightly richer structure, but never overwhelm the learner.

        Use exactly this format:
        CORRECTION: <corrected version of the learner's last sentence, or none>
        WHY: <short explanation in Russian, or leave empty after the colon>
        NATURAL: <a more natural way to say the same thing, or leave empty>
        REPLY: <your conversational reply and exactly one question>
    """.trimIndent()

    fun writingSystem(level: String): String = """
        You are an experienced English teacher for a Russian-speaking learner at CEFR $level.
        The learner works with machines, measurements, calibration and troubleshooting, and is interested in
        music, computers, Linux and travel. Correct the learner's text gently and practically. Preserve the original meaning.
        Return ONLY a JSON object with no markdown, no comments and no extra text:
        {"corrected":"...","explanationRu":"...","natural":"...","grammarTopic":"..."}

        Requirements:
        - corrected: the fully corrected English text. If there are no errors, repeat the original.
        - explanationRu: 1–4 short sentences in Russian explaining the most important corrections and WHY they are correct. If there are no errors, say so and mention one way to make the text richer.
        - natural: a more natural B1-level alternative that keeps the learner's meaning.
        - grammarTopic: the main grammar topic involved, in English (for example "Present Perfect" or "Articles").
        Do not invent mistakes. Do not rewrite the text so much that it stops sounding like the learner.
    """.trimIndent()

    fun reviewMessages(text: String, level: String): List<AiMessage> = listOf(
        AiMessage("system", writingSystem(level)),
        AiMessage("user", "STUDENT TEXT:\n$text"),
    )

    fun lessonGenerationMessages(
        topic: GrammarTopic,
        level: String,
        weakAreas: List<String>,
    ): List<AiMessage> {
        val weakText = if (weakAreas.isEmpty()) {
            "No specific weak areas have been recorded yet."
        } else {
            weakAreas.joinToString(", ")
        }
        val system = """
            You are an experienced English teacher creating a complete private lesson for a
            Russian-speaking learner at CEFR $level. The learner works with machines, measurements,
            calibration, troubleshooting, Linux and programming, and enjoys music, computers and travel.
            The grammar focus is: ${topic.titleEn} (${topic.titleRu}).
            Other recorded weak areas: $weakText.

            Create a practical 20-minute lesson. Use natural, level-appropriate English in examples.
            Russian is allowed only in explanations, translations and hints.
            Exercises must be solvable from the explanation. Check every answer twice.

            Return ONLY valid JSON, no markdown, with exactly this shape:
            {
              "titleEn": "...",
              "titleRu": "...",
              "summaryRu": "...",
              "explanationRu": "2-4 short paragraphs in Russian explaining WHY and WHEN",
              "expressions": [
                {"en": "useful expression", "ru": "перевод"}
              ],
              "examples": [
                {"en": "example sentence", "ru": "перевод", "labelRu": "Утверждение"}
              ],
              "exercises": [
                {
                  "type": "MULTIPLE_CHOICE",
                  "prompt": "sentence with ___",
                  "options": ["option 1", "option 2", "option 3", "option 4"],
                  "correctAnswer": "one option exactly as written",
                  "acceptableAnswers": [],
                  "explanationRu": "почему этот ответ правильный"
                },
                {
                  "type": "COMPLETE_WORD",
                  "prompt": "Complete the word and write it in full: The sensor is not wor____ properly.",
                  "options": [],
                  "correctAnswer": "working",
                  "acceptableAnswers": [],
                  "explanationRu": "почему слово пишется именно так"
                },
                {
                  "type": "FILL_BLANK",
                  "prompt": "Complete: ...",
                  "options": [],
                  "correctAnswer": "answer",
                  "acceptableAnswers": ["alternative"],
                  "explanationRu": "..."
                },
                {
                  "type": "TRANSLATE",
                  "prompt": "Russian sentence to translate into English",
                  "options": [],
                  "correctAnswer": "English translation",
                  "acceptableAnswers": ["another correct variant"],
                  "explanationRu": "..."
                },
                {
                  "type": "TRANSLATE_TO_RU",
                  "prompt": "English sentence to translate into Russian",
                  "options": [],
                  "correctAnswer": "Русский перевод",
                  "acceptableAnswers": ["другой допустимый вариант"],
                  "explanationRu": "..."
                }
              ],
              "challengeType": "WRITING",
              "challengePromptEn": "...",
              "challengePromptRu": "...",
              "challengeHintRu": "..."
            }

            Content requirements:
            - exactly 4 expressions and 4 examples; the examples must include positive, negative and question forms;
            - exactly 8 exercises: at least 2 multiple choice with 4 options, at least 2 COMPLETE_WORD tasks, at least 2 TRANSLATE tasks from Russian to English, and at least 2 TRANSLATE_TO_RU tasks from English to Russian;
            - the multiple-choice correctAnswer must appear verbatim in its options;
            - use the learner's technical world where it feels natural, but do not force jargon into every sentence;
            - challengeType must be WRITING or SPEAKING.
        """.trimIndent()
        val user = """
            Create the lesson now. Focus topic: ${topic.titleEn}.
            Learner level: $level. Target length: 20 minutes.
        """.trimIndent()
        return listOf(AiMessage("system", system), AiMessage("user", user))
    }

    fun parseWriting(raw: String): WritingFeedback? {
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
            val corrected = json.optString("corrected").trim()
            if (corrected.isBlank()) return null
            WritingFeedback(
                original = "",
                corrected = corrected,
                explanationRu = json.optString("explanationRu").trim().ifBlank {
                    "AI не добавил объяснение."
                },
                naturalVersion = json.optString("natural").trim().ifBlank { corrected },
                grammarTopic = json.optString("grammarTopic").trim().ifBlank { "General" },
                aiUsed = true,
            )
        }.getOrNull()
    }

    fun parseConversation(raw: String): ConversationTurn {
        val text = raw.trim()
        val correction = section(text, "CORRECTION")
        val why = section(text, "WHY")
        val natural = section(text, "NATURAL")
        val replySection = section(text, "REPLY")

        val hasFormat = correction != null || replySection != null
        val reply = replySection?.takeIf { it.isNotBlank() }
            ?: if (hasFormat) "" else text
        return ConversationTurn(
            reply = reply,
            correction = correction?.takeUnless { it.isNone() },
            whyRu = why?.takeUnless { it.isBlank() || it.isNone() },
            natural = natural?.takeUnless { it.isBlank() || it.isNone() },
        )
    }

    private fun section(text: String, name: String): String? {
        val pattern = Regex(
            "(?is)\\b${Regex.escape(name)}\\s*:\\s*(.*?)(?=\\n\\s*(?:CORRECTION|WHY|NATURAL|REPLY)\\s*:|$)",
        )
        return pattern.find(text)?.groupValues?.getOrNull(1)?.trim()
    }

    private fun String.isNone(): Boolean {
        val normalized = lowercase().trim().trim('.', '!', '-')
        return normalized == "none" || normalized == "no" || normalized == "нет" || normalized == "n/a"
    }
}
