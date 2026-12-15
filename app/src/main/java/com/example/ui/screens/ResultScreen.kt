package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.QuizResultState
import com.example.ui.components.StarRatingRow
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CoralRedDark
import com.example.ui.theme.CoralRedLight
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.MintEmeraldDark
import com.example.ui.theme.MintEmeraldLight
import com.example.ui.theme.SkyCobalt
import com.example.ui.theme.SlateInk
import com.example.ui.theme.StarGold
import com.example.ui.theme.SunnyAmber

@Composable
fun ResultScreen(
    result: QuizResultState,
    onRetryWrong: () -> Unit,
    onRestartNew: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackHome)

    val total = result.questions.size
    val nameSuffix = if (result.studentName.isNotBlank()) ", ${result.studentName} ơi" else ""
    val praiseTitle = when (result.starsEarned) {
        3 -> if (result.correctCount == total) "Xuất sắc 100%$nameSuffix!" else "Giỏi lắm$nameSuffix!"
        2 -> "Làm tốt lắm$nameSuffix!"
        1 -> "Cố gắng thêm chút nữa nhé!"
        else -> "Bé hãy thử lại nhé!"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                // Summary Score & Stars Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp,
                    border = BorderStroke(2.5.dp, StarGold)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val headerText = if (result.studentName.isNotBlank()) {
                            "${result.modeTitle} • Bé ${result.studentName}"
                        } else {
                            result.modeTitle
                        }
                        Text(
                            text = headerText,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        StarRatingRow(
                            earnedStars = result.starsEarned,
                            starSize = 40.dp
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = praiseTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = SkyCobalt,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MintEmeraldLight
                        ) {
                            Text(
                                text = "Đúng ${result.correctCount} / $total câu • +${result.starsEarned} sao",
                                style = MaterialTheme.typography.titleLarge,
                                color = MintEmerald,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (result.wrongQuestions.isNotEmpty()) {
                            Button(
                                onClick = onRetryWrong,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("btn_retry_wrong"),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SunnyAmber)
                            ) {
                                Icon(Icons.Rounded.Replay, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${stringResource(R.string.btn_retry_wrong)} (${result.wrongQuestions.size} câu)",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onRestartNew,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("btn_new_exam"),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SkyCobalt)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.btn_new_exam),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            OutlinedButton(
                                onClick = onBackHome,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("btn_back_home"),
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(2.dp, SkyCobalt)
                            ) {
                                Icon(Icons.Rounded.Home, contentDescription = null, tint = SkyCobalt)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.btn_back_home),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SkyCobalt
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Chi tiết từng câu hỏi",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            itemsIndexed(result.questions, key = { _, q -> q.id }) { index, question ->
                val userAnswer = result.answers[question.id]
                val isCorrect = question.isCorrect(userAnswer)
                val borderColor = if (isCorrect) MintEmerald.copy(alpha = 0.6f) else CoralRed.copy(alpha = 0.65f)

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(2.dp, borderColor)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (isCorrect) MintEmeraldLight else CoralRedLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                        contentDescription = null,
                                        tint = if (isCorrect) MintEmerald else CoralRed,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Câu ${index + 1} • ${question.topic.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isCorrect) MintEmeraldLight else CoralRedLight
                            ) {
                                Text(
                                    text = if (isCorrect) "Đúng" else "Sai",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isCorrect) MintEmerald else CoralRed,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = question.summaryText(),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                color = if (isCorrect) MintEmeraldLight else CoralRedLight
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "Bé chọn",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isCorrect) MintEmeraldDark else CoralRedDark
                                    )
                                    Text(
                                        text = question.formatUserAnswer(userAnswer),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SlateInk,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (!isCorrect) {
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    color = MintEmeraldLight
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "Đáp án đúng",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MintEmerald
                                        )
                                        Text(
                                            text = question.formatCorrectAnswer(),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color(0xFF14532D),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
