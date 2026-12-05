package com.anton.englishclass.database

import androidx.room.ColumnInfo

data class TenseAccuracyRow(
    val moduleId: String,
    val correct: Int,
    val total: Int,
)

data class TenseMistakeCountRow(
    val mistakeType: String,
    val count: Int,
)

data class TenseTotalsRow(
    val correct: Int,
    val total: Int,
)
