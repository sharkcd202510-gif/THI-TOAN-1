package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.EquationToken
import com.example.domain.MathQuestion
import com.example.domain.UserAnswer
import com.example.ui.QuizSessionState
import com.example.ui.components.CompareSignPad
import com.example.ui.components.EquationBuilderPad
import com.example.ui.components.MultipleChoicePad
import com.example.ui.components.NumberPadZeroToTen
import com.example.ui.components.OperatorSignPad
import com.example.ui.components.TrueFalsePad
import com.example.ui.components.tactileClickable
import com.example.ui.theme.Baloo2FontFamily
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CoralRedDark
import com.example.ui.theme.CoralRedLight
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.MintEmeraldDark
import com.example.ui.theme.MintEmeraldLight
import com.example.ui.theme.SkyCobalt
import com.example.ui.theme.SkyCobaltDark
import com.example.ui.theme.SkyCobaltLight
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberLight

@Composable
fun QuizScreen(
    session: QuizSessionState,
    isMusicMuted: Boolean,
    onToggleMusic: () -> Unit,
    onSelectQuestion: (Int) -> Unit,
    onSelectSlot: (Int) -> Unit,
    onSelectChoice: (Int) -> Unit,
    onSelectSign: (String) -> Unit,
    onSelectTrueFalse: (Boolean) -> Unit,
    onNumberInput: (Int) -> Unit,
    onBuilderOpInput: (String) -> Unit,
    onClearSlot: () -> Unit,
    onCheckAnswer: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSubmit: () -> Unit,
    onExitToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showExitDialog by remember { mutableStateOf(false) }
    var showIncompleteSubmitDialog by remember { mutableStateOf(false) }

    val hasAnyAnswer = session.answers.isNotEmpty()
    val requestExit = {
        if (hasAnyAnswer) showExitDialog = true else onExitToHome()
    }

    BackHandler(onBack = requestExit)

    val answeredCount = remember(session.questions, session.answers) {
        session.questions.count { it.isAnswered(session.answers[it.id]) }
    }
    val animatedProgress by animateFloatAsState(
        targetValue = (answeredCount.toFloat() / session.questions.size.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "quiz_progress"
    )
    val isLastQuestion = session.currentIndex == session.questions.lastIndex
    val pillRowState = rememberLazyListState()
    val scrollState = rememberScrollState()
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(session.currentIndex) {
        pillRowState.animateScrollToItem(session.currentIndex)
        scrollState.scrollTo(0)
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Thoát bài làm?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "Nếu thoát bây giờ, bài làm hiện tại sẽ chưa được chấm điểm.",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitDialog = false
                        onExitToHome()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Thoát")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Làm tiếp")
                }
            }
        )
    }

    if (showIncompleteSubmitDialog) {
        val remaining = session.questions.size - answeredCount
        AlertDialog(
            onDismissRequest = { showIncompleteSubmitDialog = false },
            title = { Text("Nộp bài ngay?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "Bé vẫn còn $remaining câu chưa làm. Bé muốn nộp bài luôn hay kiểm tra lại?",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showIncompleteSubmitDialog = false
                        onSubmit()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MintEmerald)
                ) {
                    Text("Nộp bài luôn")
                }
            },
            dismissButton = {
                TextButton(onClick = { showIncompleteSubmitDialog = false }) {
                    Text("Kiểm tra lại")
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = requestExit,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("quiz_close_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Thoát",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                val titleDisplay = if (session.studentName.isNotBlank()) {
                    "${session.modeTitle} • Bé ${session.studentName}"
                } else {
                    session.modeTitle
                }
                Text(
                    text = titleDisplay,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1
                )
                Text(
                    text = "Đã làm $answeredCount / ${session.questions.size} câu",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onToggleMusic,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("quiz_music_toggle")
            ) {
                Icon(
                    imageVector = if (isMusicMuted) Icons.Rounded.MusicOff else Icons.Rounded.MusicNote,
                    contentDescription = stringResource(
                        if (isMusicMuted) R.string.cd_toggle_music_on else R.string.cd_toggle_music_off
                    ),
                    tint = if (isMusicMuted) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        SkyCobalt
                    },
                    modifier = Modifier.size(24.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "Câu ${session.currentIndex + 1}/${session.questions.size}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        // Progress Bar + Interactive Question Pills
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = MintEmerald,
            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        )

        LazyRow(
            state = pillRowState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(session.questions, key = { _, q -> q.id }) { index, q ->
                val isCurrent = index == session.currentIndex
                val isChecked = q.id in session.checkedQuestionIds
                val isAnswered = q.isAnswered(session.answers[q.id])
                val isRight = isChecked && q.isCorrect(session.answers[q.id])
                val bg = when {
                    isCurrent -> SkyCobalt
                    isChecked && isRight -> MintEmeraldLight
                    isChecked && !isRight -> CoralRedLight
                    isAnswered -> SkyCobaltLight
                    else -> MaterialTheme.colorScheme.surface
                }
                val fg = when {
                    isCurrent -> Color.White
                    isChecked && isRight -> MintEmeraldDark
                    isChecked && !isRight -> CoralRedDark
                    isAnswered -> SkyCobaltDark
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                val border = when {
                    isCurrent && isChecked && isRight -> MintEmerald
                    isCurrent && isChecked && !isRight -> CoralRed
                    isCurrent -> SkyCobalt
                    isChecked && isRight -> MintEmerald
                    isChecked && !isRight -> CoralRed
                    isAnswered -> SkyCobalt
                    else -> MaterialTheme.colorScheme.outline
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(bg)
                        .border(2.dp, border, CircleShape)
                        .clickable { onSelectQuestion(index) }
                        .testTag("progress_pill_${index + 1}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${index + 1}",
                        style = MaterialTheme.typography.labelLarge,
                        color = fg,
                        fontSize = 15.sp
                    )
                }
            }
        }

        // Prev / Next / Submit row positioned ABOVE the question card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onPrev,
                enabled = session.currentIndex > 0,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("btn_prev_question"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    2.dp,
                    if (session.currentIndex > 0) SkyCobalt else MaterialTheme.colorScheme.outline
                )
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.btn_prev_question),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            if (isLastQuestion) {
                Button(
                    onClick = {
                        if (answeredCount < session.questions.size) {
                            showIncompleteSubmitDialog = true
                        } else {
                            onSubmit()
                        }
                    },
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp)
                        .testTag("btn_submit_exam"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MintEmerald)
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_submit_exam),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            } else {
                Button(
                    onClick = onNext,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("btn_next_question"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SkyCobalt)
                ) {
                    Text(
                        text = stringResource(R.string.btn_next_question),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                }
            }
        }

        // Question + Touch Pad + Explicit Check Button with smooth directional transition
        AnimatedContent(
            targetState = session.currentIndex,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 640.dp),
            transitionSpec = {
                val forward = targetState >= initialState
                val duration = 175
                val easing = FastOutSlowInEasing
                if (forward) {
                    (slideInHorizontally(tween(duration, easing = easing)) { it / 5 } + fadeIn(tween(duration)))
                        .togetherWith(slideOutHorizontally(tween(duration, easing = easing)) { -it / 5 } + fadeOut(tween(duration / 2)))
                } else {
                    (slideInHorizontally(tween(duration, easing = easing)) { -it / 5 } + fadeIn(tween(duration)))
                        .togetherWith(slideOutHorizontally(tween(duration, easing = easing)) { it / 5 } + fadeOut(tween(duration / 2)))
                }
            },
            label = "question_page_transition"
        ) { pageIndex ->
            if (pageIndex in session.questions.indices) {
                val pageQuestion = session.questions[pageIndex]
                val pageAnswer = session.answers[pageQuestion.id]
                val pageChecked = pageQuestion.id in session.checkedQuestionIds
                val pageCorrect = pageChecked && pageQuestion.isCorrect(pageAnswer)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    QuestionDisplayCard(
                        question = pageQuestion,
                        currentAnswer = pageAnswer,
                        isChecked = pageChecked,
                        isCorrect = pageCorrect,
                        activeSlotIndex = session.activeSlotIndex,
                        onSelectSlot = onSelectSlot
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            val padEnabled = !pageChecked
                            when (pageQuestion) {
                                is MathQuestion.MultipleChoice -> MultipleChoicePad(
                                    options = pageQuestion.options,
                                    selectedIndex = (pageAnswer as? UserAnswer.Choice)?.selectedIndex,
                                    onSelect = onSelectChoice,
                                    enabled = padEnabled
                                )
                                is MathQuestion.NumberFill,
                                is MathQuestion.ArrowChain,
                                is MathQuestion.SortNumbers -> NumberPadZeroToTen(
                                    onNumberTap = onNumberInput,
                                    onClearTap = onClearSlot,
                                    enabled = padEnabled
                                )
                                is MathQuestion.CompareSign -> CompareSignPad(
                                    selectedSign = (pageAnswer as? UserAnswer.Sign)?.sign,
                                    onSelect = onSelectSign,
                                    enabled = padEnabled
                                )
                                is MathQuestion.OperatorFill -> OperatorSignPad(
                                    selectedSign = (pageAnswer as? UserAnswer.Sign)?.sign,
                                    onSelect = onSelectSign,
                                    enabled = padEnabled
                                )
                                is MathQuestion.TrueFalse -> TrueFalsePad(
                                    selectedValue = (pageAnswer as? UserAnswer.TrueFalse)?.value,
                                    onSelect = onSelectTrueFalse,
                                    enabled = padEnabled
                                )
                                is MathQuestion.EquationBuilder -> EquationBuilderPad(
                                    givenNumbers = pageQuestion.givenNumbers,
                                    currentAnswer = pageAnswer as? UserAnswer.EquationBuild,
                                    onNumberTap = onNumberInput,
                                    onOpTap = onBuilderOpInput,
                                    onClearTap = onClearSlot,
                                    enabled = padEnabled
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            val isReadyToCheck = pageQuestion.isAnswered(pageAnswer) && !pageChecked
                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onCheckAnswer()
                                },
                                enabled = isReadyToCheck,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("btn_check_answer"),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MintEmerald,
                                    contentColor = Color.White,
                                    disabledContainerColor = if (pageChecked) {
                                        if (pageCorrect) MintEmeraldLight else CoralRedLight
                                    } else {
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                    },
                                    disabledContentColor = if (pageChecked) {
                                        if (pageCorrect) MintEmeraldDark else CoralRedDark
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            ) {
                                Icon(
                                    imageVector = when {
                                        pageChecked && pageCorrect -> Icons.Rounded.CheckCircle
                                        pageChecked -> Icons.Rounded.Cancel
                                        else -> Icons.AutoMirrored.Rounded.FactCheck
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (pageChecked) {
                                        stringResource(R.string.btn_checked_done)
                                    } else {
                                        stringResource(R.string.btn_check_answer)
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestionDisplayCard(
    question: MathQuestion,
    currentAnswer: UserAnswer?,
    isChecked: Boolean,
    isCorrect: Boolean,
    activeSlotIndex: Int,
    onSelectSlot: (Int) -> Unit
) {
    val cardBorderColor = when {
        isChecked && isCorrect -> MintEmerald
        isChecked && !isCorrect -> CoralRed
        else -> MaterialTheme.colorScheme.outline
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
        border = BorderStroke(if (isChecked) 2.5.dp else 2.dp, cardBorderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Topic tag pill
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
            ) {
                Text(
                    text = question.topic.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (question) {
                is MathQuestion.MultipleChoice -> {
                    if (!question.visualEmoji.isNullOrBlank()) {
                        Text(
                            text = question.visualEmoji,
                            fontSize = 44.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    if (!question.expressionText.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = question.expressionText,
                                style = MaterialTheme.typography.displayMedium,
                                color = SkyCobalt,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp)
                            )
                        }
                    }
                }

                is MathQuestion.NumberFill -> {
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    val valueMap = (currentAnswer as? UserAnswer.NumberSlots)?.values ?: emptyMap()
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        question.tokens.forEach { token ->
                            when (token) {
                                is EquationToken.Text -> {
                                    Box(
                                        modifier = Modifier.height(60.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = token.value,
                                            style = MaterialTheme.typography.displayMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                is EquationToken.Blank -> {
                                    AnswerSlotBox(
                                        text = valueMap[token.index]?.toString() ?: "?",
                                        isFilled = valueMap.containsKey(token.index),
                                        isActive = activeSlotIndex == token.index,
                                        onClick = { onSelectSlot(token.index) },
                                        testTag = "slot_${token.index}"
                                    )
                                }
                            }
                        }
                    }
                }

                is MathQuestion.ArrowChain -> {
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    val valueMap = (currentAnswer as? UserAnswer.NumberSlots)?.values ?: emptyMap()
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Start pill
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = SkyCobaltLight,
                            border = BorderStroke(2.5.dp, SkyCobalt),
                            modifier = Modifier.size(width = 62.dp, height = 62.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = question.startValue.toString(),
                                    style = TextStyle(
                                        fontFamily = Baloo2FontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 30.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = SkyCobaltDark
                                )
                            }
                        }
                        question.steps.forEachIndexed { idx, step ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = step.opLabel,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SunnyAmber,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "──▶",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                AnswerSlotBox(
                                    text = valueMap[idx]?.toString() ?: "?",
                                    isFilled = valueMap.containsKey(idx),
                                    isActive = activeSlotIndex == idx,
                                    onClick = { onSelectSlot(idx) },
                                    testTag = "arrow_slot_$idx"
                                )
                            }
                        }
                    }
                }

                is MathQuestion.SortNumbers -> {
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        question.givenNumbers.forEach { num ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SunnyAmberLight,
                                border = BorderStroke(2.dp, SunnyAmber),
                                modifier = Modifier.size(50.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = num.toString(),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color(0xFF92400E)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    val valueMap = (currentAnswer as? UserAnswer.NumberSlots)?.values ?: emptyMap()
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        question.expectedOrder.indices.forEach { idx ->
                            AnswerSlotBox(
                                text = valueMap[idx]?.toString() ?: "?",
                                isFilled = valueMap.containsKey(idx),
                                isActive = activeSlotIndex == idx,
                                onClick = { onSelectSlot(idx) },
                                testTag = "sort_slot_$idx"
                            )
                            if (idx < question.expectedOrder.lastIndex) {
                                Text(
                                    text = if (question.ascending) "<" else ">",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                is MathQuestion.CompareSign -> {
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    val chosen = (currentAnswer as? UserAnswer.Sign)?.sign
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = question.leftText,
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        AnswerSlotBox(
                            text = chosen ?: "?",
                            isFilled = chosen != null,
                            isActive = true,
                            onClick = {},
                            testTag = "compare_slot"
                        )
                        Text(
                            text = question.rightText,
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                is MathQuestion.OperatorFill -> {
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    val chosen = (currentAnswer as? UserAnswer.Sign)?.sign
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = question.leftNum.toString(),
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        AnswerSlotBox(
                            text = chosen ?: "?",
                            isFilled = chosen != null,
                            isActive = true,
                            onClick = {},
                            testTag = "op_slot"
                        )
                        Text(
                            text = "${question.rightNum} = ${question.resultNum}",
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                is MathQuestion.TrueFalse -> {
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(2.dp, SkyCobalt.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = question.statement,
                            style = MaterialTheme.typography.displayLarge,
                            color = SkyCobalt,
                            modifier = Modifier.padding(horizontal = 28.dp, vertical = 16.dp)
                        )
                    }
                }

                is MathQuestion.EquationBuilder -> {
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Chạm ô trống rồi chọn số và dấu (+ hoặc -) bên dưới",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    val eq = currentAnswer as? UserAnswer.EquationBuild
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AnswerSlotBox(
                            text = eq?.left?.toString() ?: "?",
                            isFilled = eq?.left != null,
                            isActive = activeSlotIndex == 0,
                            onClick = { onSelectSlot(0) },
                            testTag = "eq_slot_0"
                        )
                        AnswerSlotBox(
                            text = eq?.op ?: "+/-",
                            isFilled = eq?.op != null,
                            isActive = activeSlotIndex == 1,
                            onClick = { onSelectSlot(1) },
                            testTag = "eq_slot_1"
                        )
                        AnswerSlotBox(
                            text = eq?.right?.toString() ?: "?",
                            isFilled = eq?.right != null,
                            isActive = activeSlotIndex == 2,
                            onClick = { onSelectSlot(2) },
                            testTag = "eq_slot_2"
                        )
                        Box(
                            modifier = Modifier.height(60.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "=",
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        AnswerSlotBox(
                            text = eq?.result?.toString() ?: "?",
                            isFilled = eq?.result != null,
                            isActive = activeSlotIndex == 3,
                            onClick = { onSelectSlot(3) },
                            testTag = "eq_slot_3"
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = isChecked,
                enter = fadeIn() + scaleIn(initialScale = 0.92f)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                        .testTag("instant_feedback_banner"),
                    shape = RoundedCornerShape(18.dp),
                    color = if (isCorrect) MintEmeraldLight else CoralRedLight,
                    border = BorderStroke(2.dp, if (isCorrect) MintEmerald else CoralRed)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                            contentDescription = null,
                            tint = if (isCorrect) MintEmerald else CoralRed,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isCorrect) {
                                "Đúng rồi! Giỏi lắm!"
                            } else {
                                "Chưa đúng! Đáp án đúng: ${question.formatCorrectAnswer()}"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isCorrect) MintEmeraldDark else CoralRedDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnswerSlotBox(
    text: String,
    isFilled: Boolean,
    isActive: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val targetBg = when {
        isActive -> Color(0xFFFEF08A) // Bright sunny yellow for active input focus
        isFilled -> Color(0xFFBBF7D0) // Crisp mint green when filled
        else -> Color(0xFFDBEAFE)     // Soft sky blue when empty
    }
    val targetBorder = when {
        isActive -> SkyCobalt
        isFilled -> MintEmerald
        else -> Color(0xFF60A5FA)
    }
    val bg by animateColorAsState(targetValue = targetBg, animationSpec = tween(140), label = "slot_bg")
    val borderColor by animateColorAsState(targetValue = targetBorder, animationSpec = tween(140), label = "slot_border")
    val focusScale by animateFloatAsState(
        targetValue = if (isActive) 1.04f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "slot_focus_scale"
    )
    val textColor = when {
        isFilled -> SlateInk
        isActive -> SkyCobaltDark
        else -> Color(0xFF1D4ED8)
    }
    val slotShape = RoundedCornerShape(20.dp)

    Surface(
        modifier = Modifier
            .size(width = 70.dp, height = 68.dp)
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = focusScale
                scaleY = focusScale
            }
            .tactileClickable(shape = slotShape, pressedScale = 0.93f, onClick = onClick)
            .testTag(testTag),
        shape = slotShape,
        color = bg,
        border = BorderStroke(if (isActive) 3.dp else 2.dp, borderColor)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = TextStyle(
                    fontFamily = Baloo2FontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 33.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = textColor,
                textAlign = TextAlign.Center
            )
        }
    }
}
