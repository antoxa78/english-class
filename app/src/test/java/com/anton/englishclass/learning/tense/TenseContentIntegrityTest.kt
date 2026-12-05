package com.anton.englishclass.learning.tense

import com.anton.englishclass.domain.tense.TenseExerciseType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TenseContentIntegrityTest {
    @Test
    fun initialLearningUnitsAreComplete() {
        assertEquals(4, TenseContent.modules.size)
        assertTrue(TenseContent.modules.any { it.kind.name == "COMPARISON" })
        TenseContent.modules.forEach { module ->
            assertTrue(module.explanationRu.length > 80)
            assertTrue(module.usage.size >= 3)
            assertTrue(module.examples.size >= 3)
            assertTrue(module.timeline.labelRu.isNotBlank())
            val exercises = TenseContent.exercisesFor(module.id)
            assertTrue("${module.id} needs 5-8 exercises", exercises.size in 5..8)
            assertTrue(exercises.any { it.type == TenseExerciseType.MULTIPLE_CHOICE || it.type == TenseExerciseType.CHOOSE_TENSE })
            assertTrue(exercises.any { it.type == TenseExerciseType.WORD_ORDER })
            assertTrue(exercises.any { it.type == TenseExerciseType.WRITE_ORIGINAL })
            assertTrue(
                "At least five core exercises are needed for Daily Tense Practice",
                exercises.count {
                    it.type != TenseExerciseType.TRANSLATE &&
                        it.type != TenseExerciseType.WRITE_ORIGINAL
                } >= 5,
            )
        }
    }

    @Test
    fun exerciseIdsAndSimilarLinksAreValid() {
        val ids = TenseContent.exercises.map { it.id }.toSet()
        assertEquals(TenseContent.exercises.size, ids.size)
        TenseContent.exercises.forEach { exercise ->
            if (!exercise.isOpenEnded) {
                assertTrue("Missing answer in ${exercise.id}", exercise.correctAnswer.isNotBlank())
            }
            exercise.similarExerciseId?.let {
                assertTrue("Broken similar link in ${exercise.id}", it in ids)
            }
        }
    }

    @Test
    fun comparisonEngineContainsTwoDistinctTimelines() {
        val comparison = TenseContent.modules.first { it.kind.name == "COMPARISON" }.comparison
        assertTrue(comparison != null)
        assertEquals(2, comparison!!.entries.size)
        assertTrue(comparison.entries.all { it.sentenceEn.isNotBlank() && it.whyRu.isNotBlank() })
        assertTrue(comparison.entries.map { it.tenseEn }.distinct().size == 2)
    }

    @Test
    fun roadmapIncludesAllRemainingStages() {
        assertTrue(TenseContent.roadmap.size >= 8)
        assertTrue(TenseContent.roadmap.any { it.titleEn.contains("Present Perfect") })
        assertTrue(TenseContent.roadmap.any { it.titleEn.contains("Future Perfect") })
    }
}
