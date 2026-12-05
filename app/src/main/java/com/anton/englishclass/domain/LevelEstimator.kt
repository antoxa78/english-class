package com.anton.englishclass.domain

/** Transparent estimate of B1 readiness. It is a guide, never an automatic promotion. */
object LevelEstimator {
    data class Signals(
        val grammarCorrect: Int,
        val grammarTotal: Int,
        val strongWords: Int,
        val listeningCorrect: Int,
        val listeningTotal: Int,
        val writingSessions: Int,
    )

    fun calculate(signals: Signals): LevelReadiness {
        val grammarRaw = if (signals.grammarTotal == 0) 0.0
        else signals.grammarCorrect.toDouble() / signals.grammarTotal
        // Demonstration requires a minimum sample; otherwise the estimate is discounted.
        val grammar = grammarRaw * minOf(1.0, signals.grammarTotal / 30.0) * 100
        val vocabulary = minOf(1.0, signals.strongWords / 40.0) * 100
        val listeningRaw = if (signals.listeningTotal == 0) 0.0
        else signals.listeningCorrect.toDouble() / signals.listeningTotal
        val listening = listeningRaw * minOf(1.0, signals.listeningTotal / 8.0) * 100
        val writing = minOf(1.0, signals.writingSessions / 8.0) * 100

        val percent = (grammar * 0.50 + vocabulary * 0.20 + listening * 0.15 + writing * 0.15)
            .toInt()
            .coerceIn(0, 100)

        val canAdvance = percent >= 80 &&
            signals.grammarTotal >= 30 &&
            grammarRaw >= 0.75 &&
            signals.strongWords >= 20 &&
            signals.writingSessions >= 3

        return LevelReadiness(
            percent = percent,
            grammarScore = grammar.toInt(),
            vocabularyScore = vocabulary.toInt(),
            listeningScore = listening.toInt(),
            writingScore = writing.toInt(),
            canAdvance = canAdvance,
        )
    }
}
