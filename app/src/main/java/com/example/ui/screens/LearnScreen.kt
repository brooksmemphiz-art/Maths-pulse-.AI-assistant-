package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.VoiceNarratorState
import com.example.data.curriculum.MathCurriculumRepository
import com.example.data.curriculum.MathSubject
import com.example.data.curriculum.SubjectProgressSummary
import com.example.data.curriculum.TopicWalkthrough
import com.example.data.local.OverallStudyStats
import com.example.ui.components.MasteryRingGauge
import com.example.ui.components.StepByStepSolutionView
import com.example.ui.components.VoiceNarrationBar
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnScreen(
    overallStats: OverallStudyStats,
    subjectSummaries: List<SubjectProgressSummary>,
    activeWalkthrough: TopicWalkthrough?,
    voiceState: VoiceNarratorState,
    onOpenWalkthrough: (TopicWalkthrough) -> Unit,
    onCloseWalkthrough: () -> Unit,
    onSpeakWalkthrough: (TopicWalkthrough) -> Unit,
    onStopVoice: () -> Unit,
    onChangeVoiceRate: (Float) -> Unit,
    onStartSubjectQuiz: (MathSubject) -> Unit,
    onNavigateToCalculator: () -> Unit,
    onNavigateToFormulas: () -> Unit,
    onNavigateToAiCamera: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeWalkthrough != null) {
        BackHandler { onCloseWalkthrough() }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onCloseWalkthrough,
            sheetState = sheetState
        ) {
            WalkthroughDetailContent(
                walkthrough = activeWalkthrough,
                voiceState = voiceState,
                onSpeak = { onSpeakWalkthrough(activeWalkthrough) },
                onStopVoice = onStopVoice,
                onChangeVoiceRate = onChangeVoiceRate,
                onClose = onCloseWalkthrough
            )
        }
    }

    val summaryMap = subjectSummaries.associateBy { it.subject }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        item {
            HeroBannerCard(
                overallStats = overallStats,
                onStartMixedQuiz = { onStartSubjectQuiz(MathSubject.ALGEBRA) },
                onOpenCameraAi = onNavigateToAiCamera
            )
        }

        // Quick Tools Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Study Toolkit",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        QuickToolChip(
                            title = "Camera Solver",
                            subtitle = "Scan any subject",
                            icon = Icons.Rounded.CameraAlt,
                            accent = MaterialTheme.colorScheme.primary,
                            testTag = "quick_tool_camera",
                            onClick = onNavigateToAiCamera
                        )
                    }
                    item {
                        QuickToolChip(
                            title = "Sci Calculator",
                            subtitle = "DEG/RAD + tape",
                            icon = Icons.Rounded.Calculate,
                            accent = MaterialTheme.colorScheme.secondary,
                            testTag = "quick_tool_calc",
                            onClick = onNavigateToCalculator
                        )
                    }
                    item {
                        QuickToolChip(
                            title = "Formula Vault",
                            subtitle = "38+ offline cards",
                            icon = Icons.Rounded.Functions,
                            accent = MaterialTheme.colorScheme.tertiary,
                            testTag = "quick_tool_formulas",
                            onClick = onNavigateToFormulas
                        )
                    }
                }
            }
        }

        // All 7 Mathematics Subjects Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "All Math Subjects",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Offline step-by-step guides, voice lessons & quizzes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(MathSubject.entries, key = { it.id }) { subject ->
            val summary = summaryMap[subject]
            val walkthrough = MathCurriculumRepository.walkthroughsFor(subject).firstOrNull()
            SubjectCurriculumCard(
                subject = subject,
                summary = summary,
                hasWalkthrough = walkthrough != null,
                onOpenGuide = { walkthrough?.let(onOpenWalkthrough) },
                onStartQuiz = { onStartSubjectQuiz(subject) }
            )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun HeroBannerCard(
    overallStats: OverallStudyStats,
    onStartMixedQuiz: () -> Unit,
    onOpenCameraAi: () -> Unit
) {
    val masteryPct = if (overallStats.totalQuestionsInBank > 0) {
        ((overallStats.masteredQuestions * 100f) / overallStats.totalQuestionsInBank).toInt()
    } else 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_math_hero),
                contentDescription = "Geometric mathematics banner",
                modifier = Modifier
                    .matchParentSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xCC0B1220),
                                Color(0xE60B1220)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF22D3EE).copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = "7 SUBJECTS • VOICE + AI READY",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF22D3EE),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "Master Math Step-by-Step",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = "${overallStats.masteredQuestions}/${overallStats.totalQuestionsInBank} mastered • ${overallStats.overallAccuracyPercent}% accuracy",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCBD5E1)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    MasteryRingGauge(
                        progressPercent = masteryPct,
                        trackColor = Color(0xFF1E293B),
                        indicatorColor = Color(0xFF22D3EE)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onStartMixedQuiz,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("hero_practice_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Practice Now")
                    }
                    FilledTonalButton(
                        onClick = onOpenCameraAi,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("hero_ai_scan_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AI & Scan")
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickToolChip(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(156.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SubjectCurriculumCard(
    subject: MathSubject,
    summary: SubjectProgressSummary?,
    hasWalkthrough: Boolean,
    onOpenGuide: () -> Unit,
    onStartQuiz: () -> Unit
) {
    val mastered = summary?.masteredCount ?: 0
    val total = summary?.totalQuestionsAvailable ?: 5
    val progress = if (total > 0) mastered.toFloat() / total.toFloat() else 0f

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(subject.accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = subject.symbol,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = subject.accentColor
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = subject.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subject.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "$mastered/$total",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = subject.accentColor
                )
            }

            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = subject.accentColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (hasWalkthrough) {
                    FilledTonalButton(
                        onClick = onOpenGuide,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("guide_button_${subject.id}")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Step Guide")
                    }
                }
                Button(
                    onClick = onStartQuiz,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("quiz_button_${subject.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Quiz,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Quiz")
                }
            }
        }
    }
}

@Composable
private fun WalkthroughDetailContent(
    walkthrough: TopicWalkthrough,
    voiceState: VoiceNarratorState,
    onSpeak: () -> Unit,
    onStopVoice: () -> Unit,
    onChangeVoiceRate: (Float) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = walkthrough.subject.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = walkthrough.subject.accentColor
                )
                Text(
                    text = walkthrough.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("close_walkthrough_button")
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close guide")
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                text = walkthrough.problemStatement,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(14.dp)
            )
        }

        VoiceNarrationBar(
            tag = "walkthrough_${walkthrough.id}",
            voiceState = voiceState,
            onSpeak = onSpeak,
            onStop = onStopVoice,
            onRateChange = onChangeVoiceRate,
            label = "Listen Step-by-Step"
        )

        StepByStepSolutionView(
            steps = walkthrough.steps,
            keyTakeaway = walkthrough.summaryTip,
            activeStepIndex = if (voiceState.activeTag == "walkthrough_${walkthrough.id}") {
                voiceState.activeStepIndex
            } else null
        )
    }
}
