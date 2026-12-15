package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.UserAnswer
import com.example.ui.theme.Baloo2FontFamily
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CoralRedLight
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.MintEmeraldLight
import com.example.ui.theme.SkyCobalt
import com.example.ui.theme.SkyCobaltDark
import com.example.ui.theme.SkyCobaltLight
import com.example.ui.theme.SunnyAmber

@Composable
fun NumberPadZeroToTen(
    onNumberTap: (Int) -> Unit,
    onClearTap: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.55f),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (n in 0..5) {
                NumericKey(
                    label = n.toString(),
                    enabled = enabled,
                    onClick = { onNumberTap(n) },
                    testTag = "num_key_$n",
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (n in 6..10) {
                NumericKey(
                    label = n.toString(),
                    enabled = enabled,
                    onClick = { onNumberTap(n) },
                    testTag = "num_key_$n",
                    modifier = Modifier.weight(1f)
                )
            }
            val clearShape = RoundedCornerShape(18.dp)
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(58.dp)
                    .minimumInteractiveComponentSize()
                    .tactileClickable(
                        enabled = enabled,
                        shape = clearShape,
                        pressedScale = 0.92f,
                        onClick = onClearTap
                    )
                    .testTag("num_key_clear"),
                shape = clearShape,
                color = CoralRedLight,
                border = BorderStroke(2.dp, CoralRed.copy(alpha = 0.55f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = stringResource(R.string.btn_clear),
                        tint = CoralRed,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun NumericKey(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        modifier = modifier
            .height(58.dp)
            .minimumInteractiveComponentSize()
            .tactileClickable(
                enabled = enabled,
                shape = shape,
                pressedScale = 0.91f,
                onClick = onClick
            )
            .testTag(testTag),
        shape = shape,
        color = Color(0xFFFFFDF7),
        border = BorderStroke(2.dp, SkyCobalt.copy(alpha = 0.65f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = Baloo2FontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = SkyCobaltDark
            )
        }
    }
}

@Composable
fun MultipleChoicePad(
    options: List<String>,
    selectedIndex: Int?,
    onSelect: (Int) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val letters = listOf("A", "B", "C", "D")
    val cardShape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        for (row in 0 until 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (col in 0 until 2) {
                    val idx = row * 2 + col
                    if (idx < options.size) {
                        val isSelected = selectedIndex == idx
                        val cardAlpha = if (enabled || isSelected) 1f else 0.55f
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(68.dp)
                                .minimumInteractiveComponentSize()
                                .alpha(cardAlpha)
                                .tactileClickable(
                                    enabled = enabled,
                                    shape = cardShape,
                                    pressedScale = 0.95f,
                                    onClick = { onSelect(idx) }
                                )
                                .testTag("choice_card_${letters[idx]}"),
                            shape = cardShape,
                            color = if (isSelected) SkyCobaltLight else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (isSelected) 3.dp else 2.dp,
                                color = if (isSelected) SkyCobalt else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) SkyCobalt
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = letters[idx],
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = options[idx],
                                    style = TextStyle(
                                        fontFamily = Baloo2FontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 27.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = if (isSelected) SkyCobaltDark else MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CompareSignPad(
    selectedSign: String?,
    onSelect: (String) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val signs = listOf(">", "<", "=")
    val keyShape = RoundedCornerShape(22.dp)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        signs.forEach { sign ->
            val isSelected = selectedSign == sign
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(72.dp)
                    .minimumInteractiveComponentSize()
                    .alpha(if (enabled || isSelected) 1f else 0.55f)
                    .tactileClickable(
                        enabled = enabled,
                        shape = keyShape,
                        pressedScale = 0.93f,
                        onClick = { onSelect(sign) }
                    )
                    .testTag("sign_key_$sign"),
                shape = keyShape,
                color = if (isSelected) SkyCobalt else Color(0xFFFFFDF7),
                border = BorderStroke(
                    2.5.dp,
                    if (isSelected) SkyCobalt else SkyCobalt.copy(alpha = 0.65f)
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = sign,
                        style = TextStyle(
                            fontFamily = Baloo2FontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 38.sp
                        ),
                        color = if (isSelected) Color.White else SkyCobaltDark
                    )
                }
            }
        }
    }
}

@Composable
fun OperatorSignPad(
    selectedSign: String?,
    onSelect: (String) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val signs = listOf("+", "-")
    val keyShape = RoundedCornerShape(22.dp)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        signs.forEach { sign ->
            val isSelected = selectedSign == sign
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(74.dp)
                    .minimumInteractiveComponentSize()
                    .alpha(if (enabled || isSelected) 1f else 0.55f)
                    .tactileClickable(
                        enabled = enabled,
                        shape = keyShape,
                        pressedScale = 0.94f,
                        onClick = { onSelect(sign) }
                    )
                    .testTag("op_key_$sign"),
                shape = keyShape,
                color = if (isSelected) SunnyAmber else Color(0xFFFFFDF7),
                border = BorderStroke(
                    2.5.dp,
                    if (isSelected) SunnyAmber else SunnyAmber.copy(alpha = 0.7f)
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = sign,
                        style = TextStyle(
                            fontFamily = Baloo2FontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 42.sp
                        ),
                        color = if (isSelected) Color.White else Color(0xFF92400E)
                    )
                }
            }
        }
    }
}

@Composable
fun TrueFalsePad(
    selectedValue: Boolean?,
    onSelect: (Boolean) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val keyShape = RoundedCornerShape(22.dp)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        val trueSelected = selectedValue == true
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(76.dp)
                .minimumInteractiveComponentSize()
                .alpha(if (enabled || trueSelected) 1f else 0.55f)
                .tactileClickable(
                    enabled = enabled,
                    shape = keyShape,
                    pressedScale = 0.94f,
                    onClick = { onSelect(true) }
                )
                .testTag("btn_true"),
            shape = keyShape,
            color = if (trueSelected) MintEmerald else MintEmeraldLight,
            border = BorderStroke(2.5.dp, MintEmerald)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = if (trueSelected) Color.White else MintEmerald,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.btn_true),
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (trueSelected) Color.White else MintEmerald,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        val falseSelected = selectedValue == false
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(76.dp)
                .minimumInteractiveComponentSize()
                .alpha(if (enabled || falseSelected) 1f else 0.55f)
                .tactileClickable(
                    enabled = enabled,
                    shape = keyShape,
                    pressedScale = 0.94f,
                    onClick = { onSelect(false) }
                )
                .testTag("btn_false"),
            shape = keyShape,
            color = if (falseSelected) CoralRed else CoralRedLight,
            border = BorderStroke(2.5.dp, CoralRed)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Cancel,
                    contentDescription = null,
                    tint = if (falseSelected) Color.White else CoralRed,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.btn_false),
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (falseSelected) Color.White else CoralRed,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun EquationBuilderPad(
    givenNumbers: List<Int>,
    currentAnswer: UserAnswer.EquationBuild?,
    onNumberTap: (Int) -> Unit,
    onOpTap: (String) -> Unit,
    onClearTap: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val usedCounts = mutableMapOf<Int, Int>()
    listOfNotNull(currentAnswer?.left, currentAnswer?.right, currentAnswer?.result).forEach {
        usedCounts[it] = (usedCounts[it] ?: 0) + 1
    }

    val numShape = RoundedCornerShape(18.dp)
    val opShape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.55f),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            givenNumbers.forEachIndexed { idx, num ->
                val isUsed = (usedCounts[num] ?: 0) > 0
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp)
                        .minimumInteractiveComponentSize()
                        .tactileClickable(
                            enabled = enabled,
                            shape = numShape,
                            pressedScale = 0.92f,
                            onClick = { onNumberTap(num) }
                        )
                        .testTag("builder_num_$idx"),
                    shape = numShape,
                    color = if (isUsed) SkyCobaltLight else Color(0xFFFFFDF7),
                    border = BorderStroke(
                        2.dp,
                        if (isUsed) SkyCobalt else SkyCobalt.copy(alpha = 0.65f)
                    )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = num.toString(),
                            style = TextStyle(
                                fontFamily = Baloo2FontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = SkyCobaltDark
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("+", "-").forEach { op ->
                val isSelected = currentAnswer?.op == op
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .minimumInteractiveComponentSize()
                        .tactileClickable(
                            enabled = enabled,
                            shape = opShape,
                            pressedScale = 0.92f,
                            onClick = { onOpTap(op) }
                        )
                        .testTag("builder_op_$op"),
                    shape = opShape,
                    color = if (isSelected) SunnyAmber else MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(2.dp, SunnyAmber)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = op,
                            style = TextStyle(
                                fontFamily = Baloo2FontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 30.sp
                            ),
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .minimumInteractiveComponentSize()
                    .tactileClickable(
                        enabled = enabled,
                        shape = opShape,
                        pressedScale = 0.92f,
                        onClick = onClearTap
                    )
                    .testTag("builder_clear"),
                shape = opShape,
                color = CoralRedLight,
                border = BorderStroke(2.dp, CoralRed.copy(alpha = 0.6f))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = stringResource(R.string.btn_clear),
                        tint = CoralRed,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_clear),
                        style = MaterialTheme.typography.titleMedium,
                        color = CoralRed
                    )
                }
            }
        }
    }
}
