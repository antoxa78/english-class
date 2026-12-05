package com.anton.englishclass.learning

import com.anton.englishclass.domain.WritingFeedback

/**
 * Honest offline grammar checker. It recognises a focused list of high-frequency
 * Russian-speaker errors and never pretends to replace a full language model.
 * All explanations are in Russian because the learner is at A2+.
 */
object LocalFeedbackEngine {
    private data class Note(
        val explanationRu: String,
        val grammarTopic: String,
    )

    private data class Rule(
        val pattern: Regex,
        val replacement: String,
        val explanationRu: String,
        val grammarTopic: String,
    )

    private val rules = listOf(
        Rule(
            Regex("\\bI am not agree\\b", RegexOption.IGNORE_CASE),
            "I don't agree",
            "«I am not agree» — калька с русского. Agree — глагол, поэтому отрицание строится через don't: I don't agree.",
            "Modal verbs / verb forms",
        ),
        Rule(
            Regex("\\bI am agree\\b", RegexOption.IGNORE_CASE),
            "I agree",
            "Agree — глагол, а не прилагательное. Не нужно be: правильно I agree, а не I am agree.",
            "Verb forms",
        ),
        Rule(
            Regex("\\bI am working here since\\b", RegexOption.IGNORE_CASE),
            "I have been working here since",
            "Действие началось в прошлом и продолжается сейчас. Нужен Present Perfect Continuous: have been working, а не am working.",
            "Present Perfect Continuous",
        ),
        Rule(
            Regex("\\bI work here since\\b", RegexOption.IGNORE_CASE),
            "I have been working here since",
            "Since + точка старта, действие продолжается до сих пор. Используйте have been working.",
            "Present Perfect Continuous",
        ),
        Rule(
            Regex("\\bI am living here since\\b", RegexOption.IGNORE_CASE),
            "I have been living here since",
            "Продолжающееся действие с since требует Present Perfect Continuous: have been living.",
            "Present Perfect Continuous",
        ),
        Rule(
            Regex("\\bI am here since\\b", RegexOption.IGNORE_CASE),
            "I have been here since",
            "«Я здесь с…» — действие началось раньше и длится сейчас. Present Perfect: have been.",
            "Present Perfect",
        ),
        Rule(
            Regex("\\bI have saw\\b", RegexOption.IGNORE_CASE),
            "I have seen",
            "После have нужна третья форма глагола: see — saw — seen.",
            "Present Perfect / irregular verbs",
        ),
        Rule(
            Regex("\\bI have went\\b", RegexOption.IGNORE_CASE),
            "I have gone",
            "После have нужна третья форма: go — went — gone.",
            "Present Perfect / irregular verbs",
        ),
        Rule(
            Regex("\\bI have did\\b", RegexOption.IGNORE_CASE),
            "I have done",
            "После have нужна третья форма: do — did — done.",
            "Present Perfect / irregular verbs",
        ),
        Rule(
            Regex("\\bI have wrote\\b", RegexOption.IGNORE_CASE),
            "I have written",
            "После have нужна третья форма: write — wrote — written.",
            "Present Perfect / irregular verbs",
        ),
        Rule(
            Regex("\\bI have took\\b", RegexOption.IGNORE_CASE),
            "I have taken",
            "После have нужна третья форма: take — took — taken.",
            "Present Perfect / irregular verbs",
        ),
        Rule(
            Regex("\\bI have maked\\b", RegexOption.IGNORE_CASE),
            "I have made",
            "Make — неправильный глагол: make — made — made.",
            "Present Perfect / irregular verbs",
        ),
        Rule(
            Regex("\\bI have finded\\b", RegexOption.IGNORE_CASE),
            "I have found",
            "Find — неправильный глагол: find — found — found.",
            "Present Perfect / irregular verbs",
        ),
        Rule(
            Regex("\\bI didn't went\\b", RegexOption.IGNORE_CASE),
            "I didn't go",
            "После didn't используйте базовую форму: didn't go, а не didn't went.",
            "Past Simple",
        ),
        Rule(
            Regex("\\bdidn't saw\\b", RegexOption.IGNORE_CASE),
            "didn't see",
            "После didn't — базовая форма see. Время уже выражено словом didn't.",
            "Past Simple",
        ),
        Rule(
            Regex("\\bdidn't found\\b", RegexOption.IGNORE_CASE),
            "didn't find",
            "После didn't — базовая форма find.",
            "Past Simple",
        ),
        Rule(
            Regex("\\bdidn't took\\b", RegexOption.IGNORE_CASE),
            "didn't take",
            "После didn't — базовая форма take.",
            "Past Simple",
        ),
        Rule(
            Regex("\\bdidn't had\\b", RegexOption.IGNORE_CASE),
            "didn't have",
            "После didn't — have, базовая форма.",
            "Past Simple",
        ),
        Rule(
            Regex("\\bdidn't understood\\b", RegexOption.IGNORE_CASE),
            "didn't understand",
            "После didn't — базовая форма understand.",
            "Past Simple",
        ),
        Rule(
            Regex("\\bdidn't came\\b", RegexOption.IGNORE_CASE),
            "didn't come",
            "После didn't — базовая форма come.",
            "Past Simple",
        ),
        Rule(
            Regex("\\bDid you went\\b", RegexOption.IGNORE_CASE),
            "Did you go",
            "В вопросе с did основной глагол стоит в базовой форме: Did you go?",
            "Past Simple questions",
        ),
        Rule(
            Regex("\\bHe don't\\b", RegexOption.IGNORE_CASE),
            "He doesn't",
            "He/she/it требует does: he doesn't.",
            "Present Simple",
        ),
        Rule(
            Regex("\\bShe don't\\b", RegexOption.IGNORE_CASE),
            "She doesn't",
            "She требует does: she doesn't.",
            "Present Simple",
        ),
        Rule(
            Regex("\\bIt don't\\b", RegexOption.IGNORE_CASE),
            "It doesn't",
            "It требует does: it doesn't.",
            "Present Simple",
        ),
        Rule(
            Regex("\\bmake a photo\\b", RegexOption.IGNORE_CASE),
            "take a photo",
            "По-английски «сделать фото» — take a photo, а не make a photo.",
            "Collocations",
        ),
        Rule(
            Regex("\\bmake photos\\b", RegexOption.IGNORE_CASE),
            "take photos",
            "Устойчивое сочетание: take photos.",
            "Collocations",
        ),
        Rule(
            Regex("\\bon the work\\b", RegexOption.IGNORE_CASE),
            "at work",
            "«На работе» — at work. On the work означало бы «на конкретной работе/объекте» и звучит неестественно.",
            "Prepositions",
        ),
        Rule(
            Regex("\\bsince three years\\b", RegexOption.IGNORE_CASE),
            "for three years",
            "Since — точка старта (since 2021), for — длительность (for three years).",
            "Prepositions for / since",
        ),
        Rule(
            Regex("\\bsince two years\\b", RegexOption.IGNORE_CASE),
            "for two years",
            "С длительностью используйте for: for two years.",
            "Prepositions for / since",
        ),
        Rule(
            Regex("\\bI very like\\b", RegexOption.IGNORE_CASE),
            "I really like",
            "«Очень нравится» — I really like. Very не ставится перед глаголом like.",
            "Adverbs",
        ),
        Rule(
            Regex("\\bI am interesting in\\b", RegexOption.IGNORE_CASE),
            "I am interested in",
            "Интересующийся человек — interested; interesting — интересный для других. I am interested in…",
            "Adjectives -ed / -ing",
        ),
        Rule(
            Regex("\\bdepends from\\b", RegexOption.IGNORE_CASE),
            "depends on",
            "Зависит от — depends on.",
            "Prepositions",
        ),
        Rule(
            Regex("\\blisten music\\b", RegexOption.IGNORE_CASE),
            "listen to music",
            "Listen требует предлог to: listen to music.",
            "Prepositions",
        ),
        Rule(
            Regex("\\bexplain me\\b", RegexOption.IGNORE_CASE),
            "explain to me",
            "Explain something to someone: explain the rule to me.",
            "Verb patterns",
        ),
        Rule(
            Regex("\\bdiscuss about\\b", RegexOption.IGNORE_CASE),
            "discuss",
            "Discuss не требует about: discuss the problem.",
            "Verb patterns",
        ),
        Rule(
            Regex("\\bHow I can\\b", RegexOption.IGNORE_CASE),
            "How can I",
            "В косвенном вопросе — прямой порядок, но в прямом вопросе нужен can перед I: How can I…?",
            "Questions",
        ),
        Rule(
            Regex("\\bcall to me\\b", RegexOption.IGNORE_CASE),
            "call me",
            "Call someone — без to: call me.",
            "Verb patterns",
        ),
        Rule(
            Regex("\\bby the car\\b", RegexOption.IGNORE_CASE),
            "by car",
            "Транспорт: by car, by bus, by train — без артикля.",
            "Articles / prepositions",
        ),
        Rule(
            Regex("\\bmore better\\b", RegexOption.IGNORE_CASE),
            "better",
            "Better уже сравнительная степень; more не нужно.",
            "Comparatives",
        ),
        Rule(
            Regex("\\bthe most fastest\\b", RegexOption.IGNORE_CASE),
            "the fastest",
            "Fastest уже превосходная степень; most лишнее.",
            "Comparatives",
        ),
        Rule(
            Regex("\\bI need learn\\b", RegexOption.IGNORE_CASE),
            "I need to learn",
            "Need в значении «нужно сделать» требует to + verb: need to learn.",
            "Gerunds and infinitives",
        ),
        Rule(
            Regex("\\bI want that you\\b", RegexOption.IGNORE_CASE),
            "I want you to",
            "По-английски не говорят I want that you. Конструкция: want someone to do something.",
            "Verb patterns",
        ),
        Rule(
            Regex("\\bresponsible of\\b", RegexOption.IGNORE_CASE),
            "responsible for",
            "Responsible for something — отвечать за что-то.",
            "Prepositions",
        ),
        Rule(
            Regex("\\bI am boring\\b", RegexOption.IGNORE_CASE),
            "I am bored",
            "Boring — скучный для других; bored — мне скучно. I am bored.",
            "Adjectives -ed / -ing",
        ),
        Rule(
            Regex("\\bI am exciting\\b", RegexOption.IGNORE_CASE),
            "I am excited",
            "Exciting — захватывающий; excited — я в восторге. I am excited.",
            "Adjectives -ed / -ing",
        ),
        Rule(
            Regex("\\bI have 2 years experience\\b", RegexOption.IGNORE_CASE),
            "I have two years of experience",
            "Период опыта: two years of experience. Обратите внимание на of и слово two.",
            "Work English",
        ),
        Rule(
            Regex("\\bI have 3 years experience\\b", RegexOption.IGNORE_CASE),
            "I have three years of experience",
            "Период опыта: three years of experience.",
            "Work English",
        ),
        Rule(
            Regex("\\bI have 5 years experience\\b", RegexOption.IGNORE_CASE),
            "I have five years of experience",
            "Период опыта: five years of experience.",
            "Work English",
        ),
    )

    fun reviewWriting(text: String): WritingFeedback {
        val original = text.trim()
        val result = applyRules(original)
        val corrected = cleanSentence(result.text)
        val notes = result.notes
        val explanation = if (notes.isEmpty()) {
            "Офлайн-проверка не нашла типичных ошибок из встроенного списка. Это не полная проверка: подключите AI, чтобы получить разбор стиля и более сложной грамматики."
        } else {
            notes
                .distinctBy { it.grammarTopic + it.explanationRu }
                .take(3)
                .joinToString("\n\n") { "• ${it.explanationRu}" }
        }
        return WritingFeedback(
            original = original,
            corrected = corrected,
            explanationRu = explanation,
            naturalVersion = naturalize(corrected),
            grammarTopic = notes.firstOrNull()?.grammarTopic ?: "General grammar",
            aiUsed = false,
        )
    }

    /** Returns null when no high-confidence rule fires, so the chat is not interrupted. */
    fun reviewConversation(text: String): WritingFeedback? {
        val original = text.trim()
        if (original.isBlank()) return null
        val result = applyRules(original)
        if (result.notes.isEmpty()) return null
        val corrected = cleanSentence(result.text)
        return WritingFeedback(
            original = original,
            corrected = corrected,
            explanationRu = result.notes
                .distinctBy { it.grammarTopic + it.explanationRu }
                .take(2)
                .joinToString("\n\n") { "• ${it.explanationRu}" },
            naturalVersion = naturalize(corrected),
            grammarTopic = result.notes.first().grammarTopic,
            aiUsed = false,
        )
    }

    private data class RuleResult(val text: String, val notes: List<Note>)

    private fun applyRules(input: String): RuleResult {
        var text = input
        val notes = mutableListOf<Note>()
        for (rule in rules) {
            if (rule.pattern.containsMatchIn(text)) {
                val updated = rule.pattern.replace(text, rule.replacement)
                if (updated != text) {
                    text = updated
                    notes += Note(rule.explanationRu, rule.grammarTopic)
                }
            }
        }
        text = text
            .replace(Regex("\\s+"), " ")
            .replace(Regex("\\bi\\b"), "I")
            .trim()
        return RuleResult(text, notes)
    }

    private fun cleanSentence(text: String): String {
        if (text.isBlank()) return text
        val withCapital = text.replaceFirstChar { it.uppercase() }
        return if (withCapital.last() in listOf('.', '!', '?')) withCapital else "$withCapital."
    }

    private fun naturalize(text: String): String = text
        .replace(Regex("\\bI want to\\b", RegexOption.IGNORE_CASE), "I'd like to")
        .replace(Regex("\\bvery good\\b", RegexOption.IGNORE_CASE), "excellent")
        .replace(Regex("\\bvery bad\\b", RegexOption.IGNORE_CASE), "really bad")
        .replace(Regex("\\bI think that\\b", RegexOption.IGNORE_CASE), "I think")
        .replace(Regex("\\bI would like to say\\b", RegexOption.IGNORE_CASE), "I'd like to say")
}
