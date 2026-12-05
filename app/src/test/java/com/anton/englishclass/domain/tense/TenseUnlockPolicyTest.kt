package com.anton.englishclass.domain.tense

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TenseUnlockPolicyTest {
    private fun summary(index: Int, attempts: Int, accuracy: Double): TenseModuleSummary {
        val id = "module_$index"
        return TenseModuleSummary(
            module = TenseModule(
                id = id,
                orderIndex = index,
                level = TenseLevel.BEGINNER,
                kind = TenseKind.TENSE,
                titleEn = "Module $index",
                titleRu = "Модуль $index",
                summaryRu = "",
                explanationRu = "",
                formulaRu = "",
                usage = emptyList(),
                examples = emptyList(),
                timeline = TenseTimeline(TimelineStyle.POINT, 0.3f, 0.3f, "", ""),
                comparison = null,
                estimatedMinutes = 10,
            ),
            attempts = attempts,
            correct = (accuracy * attempts).toInt(),
            accuracy = accuracy,
            mastery = TenseMasteryCalculator.calculate((accuracy * attempts).toInt(), attempts, 0),
            isUnlocked = false,
            reviewDueAt = null,
            reviewStage = 0,
        )
    }

    @Test
    fun firstModuleStartsUnlocked() {
        val unlocked = TenseUnlockPolicy.unlockedModuleIds(
            listOf(summary(0, 0, 0.0), summary(1, 0, 0.0)),
        )
        assertTrue("module_0" in unlocked)
        assertFalse("module_1" in unlocked)
    }

    @Test
    fun nextModuleUnlocksAfterEnoughPractice() {
        val unlocked = TenseUnlockPolicy.unlockedModuleIds(
            listOf(summary(0, 4, 0.8), summary(1, 0, 0.0), summary(2, 0, 0.0)),
        )
        assertTrue("module_1" in unlocked)
        assertFalse("module_2" in unlocked)
    }

    @Test
    fun weakPerformanceKeepsTheNextModuleLocked() {
        val unlocked = TenseUnlockPolicy.unlockedModuleIds(
            listOf(summary(0, 3, 0.5), summary(1, 0, 0.0)),
        )
        assertFalse("module_1" in unlocked)
    }
}
