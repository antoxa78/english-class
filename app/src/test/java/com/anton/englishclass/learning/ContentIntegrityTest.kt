package com.anton.englishclass.learning

import com.anton.englishclass.domain.ExerciseType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentIntegrityTest {
    @Test
    fun lessonGrammarTopicsExist() {
        val ids = GrammarContent.topics.map { it.id }.toSet()
        LessonContent.lessons.forEach { lesson ->
            assertTrue("Missing grammar topic ${lesson.grammarTopicId}", lesson.grammarTopicId in ids)
        }
    }

    @Test
    fun idsAreUnique() {
        assertEquals(GrammarContent.topics.size, GrammarContent.topics.map { it.id }.toSet().size)
        assertEquals(LessonContent.lessons.size, LessonContent.lessons.map { it.id }.toSet().size)
        assertEquals(VocabularyContent.words.size, VocabularyContent.words.map { it.id }.toSet().size)
        assertEquals(ExpressionContent.expressions.size, ExpressionContent.expressions.map { it.id }.toSet().size)

        val exerciseIds = GrammarContent.topics.flatMap { it.exercises } +
            LessonContent.lessons.flatMap { it.exercises }
        assertEquals(exerciseIds.size, exerciseIds.map { it.id }.toSet().size)
    }

    @Test
    fun eachLessonIsACompleteLearningUnit() {
        LessonContent.lessons.forEach { lesson ->
            assertEquals(
                "Lesson ${lesson.id} should have three expressions",
                3,
                lesson.expressions.size,
            )
            assertTrue("Lesson ${lesson.id} needs examples", lesson.examples.size >= 3)
            assertTrue("Lesson ${lesson.id} needs exercises", lesson.exercises.size >= 3)
            assertTrue(lesson.explanationRu.isNotBlank())
            assertTrue(lesson.challengePromptEn.isNotBlank())
            assertTrue(lesson.challengePromptRu.isNotBlank())
        }
    }

    @Test
    fun eachGrammarTopicIsComplete() {
        assertEquals(20, GrammarContent.topics.size)
        val failures = mutableListOf<String>()
        GrammarContent.topics.forEach { topic ->
            if (topic.explanationRu.length <= 80) failures += "${topic.id}: explanation"
            if (topic.structures.size < 3) failures += "${topic.id}: structures"
            if (topic.usage.isEmpty()) failures += "${topic.id}: usage"
            if (topic.examples.size < 3) failures += "${topic.id}: examples"
            if (topic.commonMistakes.size < 3) failures += "${topic.id}: mistakes"
            if (topic.exercises.size < 3) failures += "${topic.id}: exercises"
            if (!topic.examples.any { it.labelRu == "Утверждение" } ||
                !topic.examples.any { it.labelRu == "Отрицание" } ||
                !topic.examples.any { it.labelRu == "Вопрос" }
            ) {
                failures += "${topic.id}: positive/negative/question examples"
            }
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    @Test
    fun multipleChoiceHasCorrectOption() {
        val allExercises = GrammarContent.topics.flatMap { it.exercises } +
            LessonContent.lessons.flatMap { it.exercises }
        allExercises.filter { it.type == ExerciseType.MULTIPLE_CHOICE }.forEach { exercise ->
            assertTrue(
                "Correct option missing in ${exercise.id}",
                exercise.options.contains(exercise.correctAnswer),
            )
            assertTrue("Options missing in ${exercise.id}", exercise.options.size >= 2)
        }
    }

    @Test
    fun everyVocabularyCategoryHasWords() {
        val categories = VocabularyCategories.all.map { it.key }.toSet()
        assertEquals(8, categories.size)
        categories.forEach { key ->
            val count = VocabularyContent.words.count { it.category == key }
            assertEquals("Category $key", 10, count)
        }
        VocabularyContent.words.forEach { word ->
            assertTrue("IPA missing for ${word.id}", word.ipa.startsWith("/"))
            assertTrue("Translation missing for ${word.id}", word.translationRu.isNotBlank())
            assertTrue("Example missing for ${word.id}", word.exampleEn.isNotBlank())
        }
    }

    @Test
    fun consecutiveLessonsDoNotRepeatExpressions() {
        LessonContent.lessons.zipWithNext().forEach { (first, second) ->
            val firstExpressions = first.expressions.map { it.en }.toSet()
            val secondExpressions = second.expressions.map { it.en }.toSet()
            assertTrue(
                "Lessons ${first.id} and ${second.id} repeat expressions",
                (firstExpressions intersect secondExpressions).isEmpty(),
            )
            val firstPrompts = first.exercises.map { it.prompt }.toSet()
            val secondPrompts = second.exercises.map { it.prompt }.toSet()
            assertTrue(
                "Lessons ${first.id} and ${second.id} repeat exercises",
                (firstPrompts intersect secondPrompts).isEmpty(),
            )
        }
    }
}
