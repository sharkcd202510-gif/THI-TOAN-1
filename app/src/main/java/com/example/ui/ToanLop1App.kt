package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.StarBoardScreen
import com.example.ui.screens.TopicPickerScreen

@Composable
fun ToanLop1App(
    viewModel: MainViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val historyList by viewModel.historyList.collectAsStateWithLifecycle()
    val totalStars by viewModel.totalStars.collectAsStateWithLifecycle()
    val totalCompleted by viewModel.totalCompleted.collectAsStateWithLifecycle()
    val perfectCount by viewModel.perfectCount.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.onAppForeground()
                Lifecycle.Event.ON_PAUSE -> viewModel.onAppBackground()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    AnimatedContent(
        targetState = uiState.currentScreen,
        transitionSpec = {
            val isBackToHome = targetState == AppScreen.Home && initialState != AppScreen.Home
            val duration = 190
            val easing = FastOutSlowInEasing
            if (isBackToHome) {
                (slideInHorizontally(tween(duration, easing = easing)) { -it / 6 } + fadeIn(tween(duration)))
                    .togetherWith(slideOutHorizontally(tween(duration, easing = easing)) { it / 6 } + fadeOut(tween(duration / 2)))
            } else {
                (slideInHorizontally(tween(duration, easing = easing)) { it / 6 } + fadeIn(tween(duration)))
                    .togetherWith(slideOutHorizontally(tween(duration, easing = easing)) { -it / 6 } + fadeOut(tween(duration / 2)))
            }
        },
        label = "screen_transition"
    ) { screen ->
        when (screen) {
            AppScreen.Home -> {
                HomeScreen(
                    totalStars = totalStars,
                    lastStudentName = uiState.lastStudentName,
                    isMusicMuted = uiState.isMusicMuted,
                    onToggleMusic = viewModel::toggleMusicMute,
                    onStartExam = viewModel::startNewExam,
                    onOpenTopics = viewModel::openTopicPicker,
                    onOpenStarBoard = viewModel::openStarBoard
                )
            }
            AppScreen.TopicPicker -> {
                TopicPickerScreen(
                    onSelectTopic = viewModel::startTopicPractice,
                    onBack = viewModel::navigateHome
                )
            }
            AppScreen.Quiz -> {
                val session = uiState.activeSession
                if (session != null) {
                    QuizScreen(
                        session = session,
                        isMusicMuted = uiState.isMusicMuted,
                        onToggleMusic = viewModel::toggleMusicMute,
                        onSelectQuestion = viewModel::selectQuestionIndex,
                        onSelectSlot = viewModel::selectActiveSlot,
                        onSelectChoice = viewModel::setChoiceAnswer,
                        onSelectSign = viewModel::setSignAnswer,
                        onSelectTrueFalse = viewModel::setTrueFalseAnswer,
                        onNumberInput = viewModel::inputNumberOnSlot,
                        onBuilderOpInput = viewModel::inputOperatorInBuilder,
                        onClearSlot = viewModel::clearActiveSlot,
                        onCheckAnswer = viewModel::checkCurrentQuestion,
                        onPrev = viewModel::previousQuestion,
                        onNext = viewModel::nextQuestion,
                        onSubmit = viewModel::submitSession,
                        onExitToHome = viewModel::navigateHome
                    )
                }
            }
            AppScreen.Result -> {
                val result = uiState.lastResult
                if (result != null) {
                    ResultScreen(
                        result = result,
                        onRetryWrong = viewModel::retryWrongQuestions,
                        onRestartNew = viewModel::restartFromLastResult,
                        onBackHome = viewModel::navigateHome
                    )
                }
            }
            AppScreen.StarBoard -> {
                StarBoardScreen(
                    historyList = historyList,
                    totalStars = totalStars,
                    totalCompleted = totalCompleted,
                    perfectCount = perfectCount,
                    onStartFirstExam = { viewModel.startNewExam(uiState.lastStudentName) },
                    onBack = viewModel::navigateHome
                )
            }
        }
    }
}
