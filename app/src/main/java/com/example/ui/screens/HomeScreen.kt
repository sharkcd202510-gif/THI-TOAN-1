package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.PlayfulActionCard
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.SkyCobalt
import com.example.ui.theme.SkyCobaltDark
import com.example.ui.theme.StarGold
import com.example.ui.theme.SunnyAmber

@Composable
fun HomeScreen(
    totalStars: Int,
    lastStudentName: String,
    isMusicMuted: Boolean,
    onToggleMusic: () -> Unit,
    onStartExam: (String) -> Unit,
    onOpenTopics: () -> Unit,
    onOpenStarBoard: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showNameDialog by remember { mutableStateOf(false) }
    var nameInput by remember(lastStudentName) { mutableStateOf(lastStudentName) }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = SkyCobalt,
                    modifier = Modifier.size(34.dp)
                )
            },
            title = {
                Text(
                    text = "Bé tên là gì?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SkyCobalt,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Nhập tên của bé để ghi lên bài kiểm tra và Bảng Sao nhé!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { if (it.length <= 24) nameInput = it },
                        placeholder = { Text("Ví dụ: Minh Anh, Bông...") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                showNameDialog = false
                                onStartExam(nameInput)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("student_name_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showNameDialog = false
                        onStartExam(nameInput)
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SkyCobalt),
                    modifier = Modifier.testTag("btn_confirm_start_exam")
                ) {
                    Text("BẮT ĐẦU LÀM BÀI", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) {
                    Text("Huỷ")
                }
            }
        )
    }

    val bgTop = MaterialTheme.colorScheme.surfaceVariant
    val bgBottom = MaterialTheme.colorScheme.background
    val bgBrush = remember(bgTop, bgBottom) {
        Brush.verticalGradient(colors = listOf(bgTop, bgBottom))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 580.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header with Title & Star Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.home_subtitle),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface,
                            border = androidx.compose.foundation.BorderStroke(
                                1.5.dp,
                                MaterialTheme.colorScheme.outline
                            )
                        ) {
                            IconButton(
                                onClick = onToggleMusic,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_music_toggle")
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
                                    }
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            border = androidx.compose.foundation.BorderStroke(2.dp, StarGold)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = "Tổng số sao",
                                    tint = StarGold,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$totalStars",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Playful Hero Banner Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .border(2.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(28.dp)),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 3.dp
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_classroom_1797307516983),
                            contentDescription = stringResource(R.string.cd_hero_illustration),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(186.dp),
                            contentScale = ContentScale.Crop
                        )
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(10.dp),
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = SunnyAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Chạm để học Toán thật vui!",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 3 Primary Actions ONLY (per minimal Grade 1 spec)
                PlayfulActionCard(
                    title = stringResource(R.string.btn_take_exam),
                    subtitle = stringResource(R.string.btn_take_exam_sub),
                    icon = Icons.Rounded.PlayArrow,
                    containerColor = SkyCobalt,
                    contentColor = Color.White,
                    accentBorderColor = SkyCobaltDark,
                    testTag = "btn_take_exam",
                    onClick = {
                        nameInput = lastStudentName
                        showNameDialog = true
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                PlayfulActionCard(
                    title = stringResource(R.string.btn_practice_topics),
                    subtitle = stringResource(R.string.btn_practice_topics_sub),
                    icon = Icons.Rounded.Category,
                    containerColor = SunnyAmber,
                    contentColor = Color.White,
                    accentBorderColor = Color(0xFFB45309),
                    testTag = "btn_practice_topics",
                    onClick = onOpenTopics
                )

                Spacer(modifier = Modifier.height(16.dp))

                PlayfulActionCard(
                    title = stringResource(R.string.btn_star_board),
                    subtitle = stringResource(R.string.btn_star_board_sub),
                    icon = Icons.Rounded.EmojiEvents,
                    containerColor = MintEmerald,
                    contentColor = Color.White,
                    accentBorderColor = Color(0xFF15803D),
                    testTag = "btn_star_board",
                    onClick = onOpenStarBoard
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
