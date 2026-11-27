package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.AngleMode
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.CalcHistoryEntry
import com.example.ui.viewmodel.CalculatorUiState

private enum class CalcKeyTone {
    DIGIT,
    OPERATOR,
    FUNCTION,
    ACCENT,
    EQUALS
}

private data class CalcButtonSpec(
    val label: String,
    val token: String,
    val tone: CalcKeyTone,
    val testTag: String,
    val action: (() -> Unit)? = null
)

@Composable
fun CalculatorScreen(
    uiState: CalculatorUiState,
    onAppendToken: (String) -> Unit,
    onBackspace: () -> Unit,
    onClearAll: () -> Unit,
    onToggleAngleMode: () -> Unit,
    onToggleSecondMode: () -> Unit,
    onEvaluate: () -> Unit,
    onLoadHistory: (CalcHistoryEntry) -> Unit,
    onClearHistory: () -> Unit,
    onExplainInAi: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showHistory by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Mode Controls Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = true,
                    onClick = onToggleAngleMode,
                    label = {
                        Text(
                            text = if (uiState.angleMode == AngleMode.DEG) "DEG" else "RAD",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily)
                        )
                    },
                    modifier = Modifier.testTag("calc_angle_mode_button")
                )
                FilterChip(
                    selected = uiState.isSecondMode,
                    onClick = onToggleSecondMode,
                    label = {
                        Text(
                            text = "2nd",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily)
                        )
                    },
                    modifier = Modifier.testTag("calc_second_mode_button")
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (uiState.expression.isNotBlank()) {
                    TextButton(
                        onClick = {
                            onExplainInAi("Explain step-by-step how to evaluate: ${uiState.expression}")
                        },
                        modifier = Modifier.testTag("calc_explain_ai_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Explain")
                    }
                }
                IconButton(
                    onClick = { showHistory = !showHistory },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("calc_history_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = "Toggle calculation history",
                        tint = if (showHistory) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Display Panel
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
            tonalElevation = 3.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Ans = ${uiState.lastAnsDisplay}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Start)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = uiState.expression.ifEmpty { "0" },
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 30.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                        maxLines = 1
                    )
                }

                Text(
                    text = if (uiState.isError) uiState.livePreview else "= ${uiState.livePreview}",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = if (uiState.isError) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Collapsible History Tape
        AnimatedVisibility(visible = showHistory) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "History Tape",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (uiState.history.isNotEmpty()) {
                            TextButton(onClick = onClearHistory) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteSweep,
                                    contentDescription = "Clear history",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Clear")
                            }
                        }
                    }
                    if (uiState.history.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Evaluate an expression to save it here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(uiState.history) { entry ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            onLoadHistory(entry)
                                            showHistory = false
                                        }
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = entry.expression,
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "= ${entry.result}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Keypad Grid (7 rows x 5 columns)
        val second = uiState.isSecondMode
        val rows: List<List<CalcButtonSpec>> = listOf(
            listOf(
                CalcButtonSpec(if (second) "asin" else "sin", if (second) "asin(" else "sin(", CalcKeyTone.FUNCTION, "calc_sin"),
                CalcButtonSpec(if (second) "acos" else "cos", if (second) "acos(" else "cos(", CalcKeyTone.FUNCTION, "calc_cos"),
                CalcButtonSpec(if (second) "atan" else "tan", if (second) "atan(" else "tan(", CalcKeyTone.FUNCTION, "calc_tan"),
                CalcButtonSpec(if (second) "eˣ" else "ln", if (second) "exp(" else "ln(", CalcKeyTone.FUNCTION, "calc_ln"),
                CalcButtonSpec(if (second) "10ˣ" else "log", if (second) "10^" else "log(", CalcKeyTone.FUNCTION, "calc_log")
            ),
            listOf(
                CalcButtonSpec(if (second) "∛" else "√", if (second) "cbrt(" else "sqrt(", CalcKeyTone.FUNCTION, "calc_sqrt"),
                CalcButtonSpec(if (second) "x³" else "x²", if (second) "^3" else "^2", CalcKeyTone.FUNCTION, "calc_pow2"),
                CalcButtonSpec("xʸ", "^", CalcKeyTone.FUNCTION, "calc_pow"),
                CalcButtonSpec("(", "(", CalcKeyTone.FUNCTION, "calc_lparen"),
                CalcButtonSpec(")", ")", CalcKeyTone.FUNCTION, "calc_rparen")
            ),
            listOf(
                CalcButtonSpec("n!", "!", CalcKeyTone.FUNCTION, "calc_fact"),
                CalcButtonSpec("π", "π", CalcKeyTone.FUNCTION, "calc_pi"),
                CalcButtonSpec("e", "e", CalcKeyTone.FUNCTION, "calc_e"),
                CalcButtonSpec("Ans", "Ans", CalcKeyTone.FUNCTION, "calc_ans"),
                CalcButtonSpec("AC", "", CalcKeyTone.ACCENT, "calc_ac", onClearAll)
            ),
            listOf(
                CalcButtonSpec("7", "7", CalcKeyTone.DIGIT, "calc_7"),
                CalcButtonSpec("8", "8", CalcKeyTone.DIGIT, "calc_8"),
                CalcButtonSpec("9", "9", CalcKeyTone.DIGIT, "calc_9"),
                CalcButtonSpec("DEL", "", CalcKeyTone.ACCENT, "calc_del", onBackspace),
                CalcButtonSpec("÷", "÷", CalcKeyTone.OPERATOR, "calc_div")
            ),
            listOf(
                CalcButtonSpec("4", "4", CalcKeyTone.DIGIT, "calc_4"),
                CalcButtonSpec("5", "5", CalcKeyTone.DIGIT, "calc_5"),
                CalcButtonSpec("6", "6", CalcKeyTone.DIGIT, "calc_6"),
                CalcButtonSpec("%", "%", CalcKeyTone.OPERATOR, "calc_mod"),
                CalcButtonSpec("×", "×", CalcKeyTone.OPERATOR, "calc_mul")
            ),
            listOf(
                CalcButtonSpec("1", "1", CalcKeyTone.DIGIT, "calc_1"),
                CalcButtonSpec("2", "2", CalcKeyTone.DIGIT, "calc_2"),
                CalcButtonSpec("3", "3", CalcKeyTone.DIGIT, "calc_3"),
                CalcButtonSpec("abs", "abs(", CalcKeyTone.FUNCTION, "calc_abs"),
                CalcButtonSpec("−", "−", CalcKeyTone.OPERATOR, "calc_sub")
            ),
            listOf(
                CalcButtonSpec("0", "0", CalcKeyTone.DIGIT, "calc_0"),
                CalcButtonSpec(".", ".", CalcKeyTone.DIGIT, "calc_dot"),
                CalcButtonSpec("1/x", "^(-1)", CalcKeyTone.FUNCTION, "calc_inv"),
                CalcButtonSpec("+", "+", CalcKeyTone.OPERATOR, "calc_add"),
                CalcButtonSpec("=", "", CalcKeyTone.EQUALS, "calc_equals", onEvaluate)
            )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rows.forEach { rowSpecs ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowSpecs.forEach { spec ->
                        CalcKeyButton(
                            spec = spec,
                            onClick = {
                                if (spec.action != null) {
                                    spec.action.invoke()
                                } else {
                                    onAppendToken(spec.token)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalcKeyButton(
    spec: CalcButtonSpec,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor: Color
    val fgColor: Color
    when (spec.tone) {
        CalcKeyTone.DIGIT -> {
            bgColor = MaterialTheme.colorScheme.surface
            fgColor = MaterialTheme.colorScheme.onSurface
        }
        CalcKeyTone.FUNCTION -> {
            bgColor = MaterialTheme.colorScheme.surfaceVariant
            fgColor = MaterialTheme.colorScheme.onSurfaceVariant
        }
        CalcKeyTone.OPERATOR -> {
            bgColor = MaterialTheme.colorScheme.primaryContainer
            fgColor = MaterialTheme.colorScheme.onPrimaryContainer
        }
        CalcKeyTone.ACCENT -> {
            bgColor = MaterialTheme.colorScheme.secondaryContainer
            fgColor = MaterialTheme.colorScheme.onSecondaryContainer
        }
        CalcKeyTone.EQUALS -> {
            bgColor = MaterialTheme.colorScheme.primary
            fgColor = MaterialTheme.colorScheme.onPrimary
        }
    }

    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(spec.testTag),
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(
            width = 1.dp,
            color = if (spec.tone == CalcKeyTone.EQUALS) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            }
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (spec.label == "DEL") {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = "Backspace",
                    tint = fgColor,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = spec.label,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = if (spec.tone == CalcKeyTone.DIGIT || spec.tone == CalcKeyTone.EQUALS) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Medium
                        },
                        fontSize = if (spec.label.length >= 4) 13.sp else 16.sp
                    ),
                    color = fgColor,
                    maxLines = 1
                )
            }
        }
    }
}
