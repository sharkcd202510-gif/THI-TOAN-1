package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_history")
data class QuizHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val modeTitle: String,
    val studentName: String = "",
    val isExam: Boolean,
    val correctCount: Int,
    val totalCount: Int,
    val starsEarned: Int,
    val timestampMillis: Long = System.currentTimeMillis()
)
