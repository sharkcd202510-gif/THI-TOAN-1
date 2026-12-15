package com.example.ui

import android.app.Application
import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.BackgroundMusicManager
import com.example.audio.SoundEffectsManager
import com.example.data.AppDatabase
import com.example.data.HistoryRepository
import com.example.data.QuizHistoryEntity
import com.example.domain.MathQuestion
import com.example.domain.PracticeTopic
import com.example.domain.QuestionGenerator
import com.example.domain.UserAnswer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object Home : AppScreen
    data object TopicPicker : AppScreen
    data object Quiz : AppScreen
    data object Result : AppScreen
    data object StarBoard : AppScreen
}

@Immutable
data class QuizSessionState(
    val modeTitle: String,
    val studentName: String = "",
    val isExam: Boolean,
    val topic: PracticeTopic?,
    val questions: List<MathQuestion>,
    val currentIndex: Int = 0,
    val answers: Map<String, UserAnswer> = emptyMap(),
    val checkedQuestionIds: Set<String> = emptySet(),
    val activeSlotIndex: Int = 0,
    val isRetryWrongMode: Boolean = false
)

@Immutable
data class QuizResultState(
    val modeTitle: String,
    val studentName: String = "",
    val isExam: Boolean,
    val topic: PracticeTopic?,
    val questions: List<MathQuestion>,
    val answers: Map<String, UserAnswer>,
    val correctCount: Int,
    val starsEarned: Int,
    val wrongQuestions: List<MathQuestion>
)

@Immutable
data class AppUiState(
    val currentScreen: AppScreen = AppScreen.Home,
    val lastStudentName: String = "",
    val isMusicMuted: Boolean = false,
    val activeSession: QuizSessionState? = null,
    val lastResult: QuizResultState? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("toan_lop_1_prefs", Context.MODE_PRIVATE)
    private val soundManager = SoundEffectsManager(application)
    private val musicManager = BackgroundMusicManager(application).apply {
        setMuted(prefs.getBoolean(KEY_MUSIC_MUTED, false))
    }

    private val repository: HistoryRepository by lazy {
        val dao = AppDatabase.getInstance(application).quizHistoryDao()
        HistoryRepository(dao)
    }

    private val _uiState = MutableStateFlow(
        AppUiState(
            lastStudentName = prefs.getString(KEY_LAST_STUDENT_NAME, "") ?: "",
            isMusicMuted = prefs.getBoolean(KEY_MUSIC_MUTED, false)
        )
    )
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    val historyList: StateFlow<List<QuizHistoryEntity>> = repository.allHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalStars: StateFlow<Int> = repository.totalStars
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalCompleted: StateFlow<Int> = repository.totalCompleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val perfectCount: StateFlow<Int> = repository.perfectCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    override fun onCleared() {
        super.onCleared()
        soundManager.release()
        musicManager.release()
    }

    fun onAppForeground() {
        musicManager.onForeground()
    }

    fun onAppBackground() {
        musicManager.onBackground()
    }

    fun toggleMusicMute() {
        soundManager.playTap()
        val nextMuted = !_uiState.value.isMusicMuted
        prefs.edit().putBoolean(KEY_MUSIC_MUTED, nextMuted).apply()
        musicManager.setMuted(nextMuted)
        _uiState.update { it.copy(isMusicMuted = nextMuted) }
    }

    fun navigateHome() {
        _uiState.update {
            it.copy(currentScreen = AppScreen.Home, activeSession = null)
        }
    }

    fun openTopicPicker() {
        soundManager.playTap()
        _uiState.update { it.copy(currentScreen = AppScreen.TopicPicker) }
    }

    fun openStarBoard() {
        soundManager.playTap()
        _uiState.update { it.copy(currentScreen = AppScreen.StarBoard) }
    }

    fun startNewExam(studentName: String = _uiState.value.lastStudentName) {
        soundManager.playTap()
        val trimmed = studentName.trim()
        if (trimmed.isNotEmpty()) {
            prefs.edit().putString(KEY_LAST_STUDENT_NAME, trimmed).apply()
        }
        val questions = QuestionGenerator.generateExam()
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.Quiz,
                lastStudentName = trimmed.ifEmpty { it.lastStudentName },
                activeSession = QuizSessionState(
                    modeTitle = "Đề kiểm tra tổng hợp",
                    studentName = trimmed,
                    isExam = true,
                    topic = null,
                    questions = questions
                )
            )
        }
    }

    fun startTopicPractice(topic: PracticeTopic) {
        soundManager.playTap()
        val questions = QuestionGenerator.generateTopicPractice(topic, count = 8)
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.Quiz,
                activeSession = QuizSessionState(
                    modeTitle = "Luyện: ${topic.title}",
                    studentName = "",
                    isExam = false,
                    topic = topic,
                    questions = questions
                )
            )
        }
    }

    fun retryWrongQuestions() {
        soundManager.playTap()
        val wrong = _uiState.value.lastResult?.wrongQuestions ?: return
        if (wrong.isEmpty()) return
        val prev = _uiState.value.lastResult
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.Quiz,
                activeSession = QuizSessionState(
                    modeTitle = "Làm lại câu sai",
                    studentName = prev?.studentName ?: "",
                    isExam = false,
                    topic = prev?.topic,
                    questions = wrong,
                    isRetryWrongMode = true
                )
            )
        }
    }

    fun restartFromLastResult() {
        val res = _uiState.value.lastResult ?: return
        if (res.isExam) {
            startNewExam(res.studentName)
        } else if (res.topic != null) {
            startTopicPractice(res.topic)
        } else {
            startNewExam(res.studentName)
        }
    }

    fun selectQuestionIndex(index: Int) {
        _uiState.update { state ->
            val session = state.activeSession ?: return@update state
            if (index !in session.questions.indices) return@update state
            val nextQ = session.questions[index]
            val initialSlot = firstEmptySlot(nextQ, session.answers[nextQ.id])
            state.copy(
                activeSession = session.copy(
                    currentIndex = index,
                    activeSlotIndex = initialSlot
                )
            )
        }
    }

    fun nextQuestion() {
        val session = _uiState.value.activeSession ?: return
        if (session.currentIndex + 1 < session.questions.size) {
            soundManager.playTap()
            selectQuestionIndex(session.currentIndex + 1)
        }
    }

    fun previousQuestion() {
        val session = _uiState.value.activeSession ?: return
        if (session.currentIndex > 0) {
            soundManager.playTap()
            selectQuestionIndex(session.currentIndex - 1)
        }
    }

    fun selectActiveSlot(slotIndex: Int) {
        _uiState.update { state ->
            val session = state.activeSession ?: return@update state
            val question = session.questions[session.currentIndex]
            if (question.id in session.checkedQuestionIds) return@update state
            state.copy(activeSession = session.copy(activeSlotIndex = slotIndex))
        }
    }

    fun setChoiceAnswer(optionIndex: Int) {
        updateCurrentAnswer { UserAnswer.Choice(optionIndex) }
    }

    fun setSignAnswer(sign: String) {
        updateCurrentAnswer { UserAnswer.Sign(sign) }
    }

    fun setTrueFalseAnswer(value: Boolean) {
        updateCurrentAnswer { UserAnswer.TrueFalse(value) }
    }

    fun inputNumberOnSlot(number: Int) {
        var changed = false

        _uiState.update { state ->
            val session = state.activeSession ?: return@update state
            val question = session.questions[session.currentIndex]
            if (question.id in session.checkedQuestionIds) return@update state

            val slotCount = slotCountFor(question)
            val currentSlot = session.activeSlotIndex.coerceIn(0, (slotCount - 1).coerceAtLeast(0))

            if (question is MathQuestion.EquationBuilder) {
                val prev = (session.answers[question.id] as? UserAnswer.EquationBuild)
                    ?: UserAnswer.EquationBuild()
                val targetSlot = if (currentSlot == 1) {
                    when {
                        prev.left == null -> 0
                        prev.right == null -> 2
                        prev.result == null -> 3
                        else -> 0
                    }
                } else {
                    currentSlot
                }
                val updated = when (targetSlot) {
                    0 -> prev.copy(left = number)
                    2 -> prev.copy(right = number)
                    3 -> prev.copy(result = number)
                    else -> prev.copy(left = number)
                }
                val nextSlot = findNextEmptyEquationSlot(updated, targetSlot)
                val newAnswers = session.answers + (question.id to updated)
                changed = true
                state.copy(
                    activeSession = session.copy(
                        answers = newAnswers,
                        activeSlotIndex = nextSlot
                    )
                )
            } else {
                val prev = (session.answers[question.id] as? UserAnswer.NumberSlots)?.values ?: emptyMap()
                val updated = prev + (currentSlot to number)
                val answerObj = UserAnswer.NumberSlots(updated)
                val nextSlot = findNextEmptyNumericSlot(updated, slotCount, currentSlot)
                val newAnswers = session.answers + (question.id to answerObj)
                changed = true
                state.copy(
                    activeSession = session.copy(
                        answers = newAnswers,
                        activeSlotIndex = nextSlot
                    )
                )
            }
        }

        if (changed) soundManager.playTap()
    }

    fun inputOperatorInBuilder(op: String) {
        var changed = false

        _uiState.update { state ->
            val session = state.activeSession ?: return@update state
            val question = session.questions[session.currentIndex]
            if (question !is MathQuestion.EquationBuilder) return@update state
            if (question.id in session.checkedQuestionIds) return@update state

            val prev = (session.answers[question.id] as? UserAnswer.EquationBuild)
                ?: UserAnswer.EquationBuild()
            val updated = prev.copy(op = op)
            val nextSlot = findNextEmptyEquationSlot(updated, 1)
            val newAnswers = session.answers + (question.id to updated)
            changed = true
            state.copy(
                activeSession = session.copy(
                    answers = newAnswers,
                    activeSlotIndex = nextSlot
                )
            )
        }

        if (changed) soundManager.playTap()
    }

    fun checkCurrentQuestion() {
        var feedbackCorrect: Boolean? = null

        _uiState.update { state ->
            val session = state.activeSession ?: return@update state
            val question = session.questions[session.currentIndex]
            if (question.id in session.checkedQuestionIds) return@update state

            val currentAnswer = session.answers[question.id]
            if (!question.isAnswered(currentAnswer)) return@update state

            feedbackCorrect = question.isCorrect(currentAnswer)
            state.copy(
                activeSession = session.copy(
                    checkedQuestionIds = session.checkedQuestionIds + question.id
                )
            )
        }

        when (feedbackCorrect) {
            true -> soundManager.playCorrect()
            false -> soundManager.playWrong()
            null -> Unit
        }
    }

    fun clearActiveSlot() {
        var changed = false
        _uiState.update { state ->
            val session = state.activeSession ?: return@update state
            val question = session.questions[session.currentIndex]
            if (question.id in session.checkedQuestionIds) return@update state
            val currentSlot = session.activeSlotIndex

            if (question is MathQuestion.EquationBuilder) {
                val prev = (session.answers[question.id] as? UserAnswer.EquationBuild) ?: return@update state
                val updated = when (currentSlot) {
                    0 -> prev.copy(left = null)
                    1 -> prev.copy(op = null)
                    2 -> prev.copy(right = null)
                    3 -> prev.copy(result = null)
                    else -> prev
                }
                changed = true
                val newAnswers = session.answers + (question.id to updated)
                state.copy(activeSession = session.copy(answers = newAnswers))
            } else {
                val prev = (session.answers[question.id] as? UserAnswer.NumberSlots)?.values ?: return@update state
                val updated = prev - currentSlot
                changed = true
                val newAnswers = if (updated.isEmpty()) {
                    session.answers - question.id
                } else {
                    session.answers + (question.id to UserAnswer.NumberSlots(updated))
                }
                state.copy(activeSession = session.copy(answers = newAnswers))
            }
        }
        if (changed) soundManager.playTap()
    }

    fun submitSession() {
        val session = _uiState.value.activeSession ?: return
        val questions = session.questions
        val answers = session.answers
        val wrong = questions.filter { !it.isCorrect(answers[it.id]) }
        val correctCount = questions.size - wrong.size
        val stars = calculateStars(correctCount, questions.size)

        if (stars >= 1) {
            soundManager.playVictory()
        } else {
            soundManager.playWrong()
        }

        val result = QuizResultState(
            modeTitle = session.modeTitle,
            studentName = session.studentName,
            isExam = session.isExam,
            topic = session.topic,
            questions = questions,
            answers = answers,
            correctCount = correctCount,
            starsEarned = stars,
            wrongQuestions = wrong
        )

        _uiState.update {
            it.copy(
                currentScreen = AppScreen.Result,
                activeSession = null,
                lastResult = result
            )
        }

        viewModelScope.launch {
            repository.saveSessionResult(
                modeTitle = session.modeTitle,
                studentName = session.studentName,
                isExam = session.isExam,
                correctCount = correctCount,
                totalCount = questions.size,
                starsEarned = stars
            )
        }
    }

    private fun updateCurrentAnswer(builder: () -> UserAnswer) {
        var changed = false
        _uiState.update { state ->
            val session = state.activeSession ?: return@update state
            val question = session.questions[session.currentIndex]
            if (question.id in session.checkedQuestionIds) return@update state

            val answer = builder()
            val newAnswers = session.answers + (question.id to answer)
            changed = true
            state.copy(
                activeSession = session.copy(
                    answers = newAnswers
                )
            )
        }
        if (changed) soundManager.playTap()
    }

    private fun slotCountFor(q: MathQuestion): Int = when (q) {
        is MathQuestion.ArrowChain -> q.steps.size
        is MathQuestion.SortNumbers -> q.expectedOrder.size
        is MathQuestion.EquationBuilder -> 4
        else -> 1
    }

    private fun firstEmptySlot(q: MathQuestion, answer: UserAnswer?): Int {
        return when (q) {
            is MathQuestion.ArrowChain -> {
                val map = (answer as? UserAnswer.NumberSlots)?.values ?: emptyMap()
                q.steps.indices.firstOrNull { !map.containsKey(it) } ?: 0
            }
            is MathQuestion.SortNumbers -> {
                val map = (answer as? UserAnswer.NumberSlots)?.values ?: emptyMap()
                q.expectedOrder.indices.firstOrNull { !map.containsKey(it) } ?: 0
            }
            is MathQuestion.EquationBuilder -> {
                val eq = answer as? UserAnswer.EquationBuild ?: return 0
                when {
                    eq.left == null -> 0
                    eq.op == null -> 1
                    eq.right == null -> 2
                    eq.result == null -> 3
                    else -> 0
                }
            }
            else -> 0
        }
    }

    private fun findNextEmptyNumericSlot(values: Map<Int, Int>, total: Int, current: Int): Int {
        for (offset in 1..total) {
            val idx = (current + offset) % total
            if (!values.containsKey(idx)) return idx
        }
        return (current + 1) % total
    }

    private fun findNextEmptyEquationSlot(eq: UserAnswer.EquationBuild, current: Int): Int {
        val filled = listOf(eq.left != null, eq.op != null, eq.right != null, eq.result != null)
        for (offset in 1..4) {
            val idx = (current + offset) % 4
            if (!filled[idx]) return idx
        }
        return (current + 1) % 4
    }

    companion object {
        private const val KEY_LAST_STUDENT_NAME = "last_student_name"
        private const val KEY_MUSIC_MUTED = "music_muted"

        fun calculateStars(correct: Int, total: Int): Int {
            if (total <= 0 || correct <= 0) return 0
            val ratio = correct.toFloat() / total.toFloat()
            return when {
                ratio >= 0.85f -> 3
                ratio >= 0.60f -> 2
                else -> 1
            }
        }
    }
}
