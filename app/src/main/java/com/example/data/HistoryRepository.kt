package com.example.data

import kotlinx.coroutines.flow.Flow

class HistoryRepository(private val dao: QuizHistoryDao) {
    val allHistory: Flow<List<QuizHistoryEntity>> = dao.observeAllHistory()
    val totalStars: Flow<Int> = dao.observeTotalStars()
    val totalCompleted: Flow<Int> = dao.observeTotalCompleted()
    val perfectCount: Flow<Int> = dao.observePerfectCount()

    suspend fun saveSessionResult(
        modeTitle: String,
        studentName: String,
        isExam: Boolean,
        correctCount: Int,
        totalCount: Int,
        starsEarned: Int
    ) {
        dao.insertHistory(
            QuizHistoryEntity(
                modeTitle = modeTitle,
                studentName = studentName,
                isExam = isExam,
                correctCount = correctCount,
                totalCount = totalCount,
                starsEarned = starsEarned
            )
        )
    }
}
