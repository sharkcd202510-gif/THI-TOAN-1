package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizHistoryDao {
    @Query("SELECT * FROM quiz_history ORDER BY timestampMillis DESC")
    fun observeAllHistory(): Flow<List<QuizHistoryEntity>>

    @Query("SELECT COALESCE(SUM(starsEarned), 0) FROM quiz_history")
    fun observeTotalStars(): Flow<Int>

    @Query("SELECT COUNT(*) FROM quiz_history")
    fun observeTotalCompleted(): Flow<Int>

    @Query("SELECT COUNT(*) FROM quiz_history WHERE correctCount = totalCount AND totalCount > 0")
    fun observePerfectCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entry: QuizHistoryEntity)
}
