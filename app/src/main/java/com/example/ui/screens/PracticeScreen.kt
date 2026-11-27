package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HighlightOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.VoiceNarratorState
import com.example.data.curriculum.Difficulty
import com.example.data.curriculum.MathSubject
import com.example.data.curriculum.QuizQuestion
import com.example.data.curriculum.SubjectProgressSummary
import com.example.data.local.OverallStudyStats
import com.example.data.local.QuizAttemptEntity
import com.example.ui.components.MasteryRingGauge
import com.example.ui.components.StepByStepSolutionView
import com.example.ui.components.SubjectMasteryChart
import com.example.ui.components.VoiceNarrationBar
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.ActiveQuizState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PracticeScreen(
    activeQuiz: ActiveQuizState?,
    selectedSubject: MathSubject?,
    selectedDifficulty: Difficulty?,
    overallStats: OverallStudyStats,
    subjectSummaries: List<SubjectProgressSummary>,
    recentAttempts: List<QuizAttemptEntity>,
    voiceState: VoiceNarratorState,
    onSelectSubjectFilter: (MathSubject?) -> Unit,
    onSelectDifficultyFilter: (Difficulty?) -> Unit,
    onStartQuiz: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onSubmitAnswer: () -> Unit,
    onToggleSolutionGuide: () -> Unit,
    onNextQuestion: () -> Unit,
    onExitQuiz: () -> Unit,
    onSpeakSolution: (QuizQuestion) -> Unit,
    onStopVoice: () -> Unit,
    onChangeVoiceRate: (Float) -> Unit,
    onNavigateToStudyPlan: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeQuiz != null) {
        BackHandler { onExitQuiz() }
        if (activeQuiz.isFinished) {
            QuizCompletedView(
                quizState = activeQuiz,
                onRetake = onStartQuiz,
                onGenerateStudyPlan = {
                    onExitQuiz()
                    onNavigateToStudyPlan()
                },
                onBackToHub = onExitQuiz,
                modifier = modifier
            )
        } else {
            ActiveQuizPlayerView(
                quizState = activeQuiz,
                voiceState = voiceState,
                onSelectOption = onSelectOption,
                onSubmitAnswer = onSubmitAnswer,
                onToggleSolutionGuide = onToggleSolutionGuide,
                onNextQuestion = onNextQuestion,
                onExitQuiz = onExitQuiz,
                onSpeakSolution = onSpeakSolution,
                onStopVoice = onStopVoice,
                onChangeVoiceRate = onChangeVoiceRate,
                modifier = modifier
            )
        }
    } else {
        PracticeHubView(
            selectedSubject = selectedSubject,
            selectedDifficulty = selectedDifficulty,
            overallStats = overallStats,
            subjectSummaries = subjectSummaries,
            recentAttempts = recentAttempts,
            onSelectSubjectFilter = onSelectSubjectFilter,
            onSelectDifficultyFilter = onSelectDifficultyFilter,
            onStartQuiz = onStartQuiz,
            modifier = modifier
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PracticeHubView(
    selectedSubject: MathSubject?,
    selectedDifficulty: Difficulty?,
    overallStats: OverallStudyStats,
    subjectSummaries: List<SubjectProgressSummary>,
    recentAttempts: List<QuizAttemptEntity>,
    onSelectSubjectFilter: (MathSubject?) -> Unit,
    onSelectDifficultyFilter: (Difficulty?) -> Unit,
    onStartQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Quiz Configurator Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Interactive Offline Quiz",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Filter by math subject and difficulty. Includes step-by-step guides & voice walkthroughs.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "Subject",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = selectedSubject == null,
                            onClick = { onSelectSubjectFilter(null) },
                            label = { Text("All Subjects") },
                            modifier = Modifier.testTag("quiz_filter_all_subjects")
                        )
                        MathSubject.entries.forEach { subject ->
                            FilterChip(
                                selected = selectedSubject == subject,
                                onClick = { onSelectSubjectFilter(subject) },
                                label = { Text(subject.shortTitle) },
                                modifier = Modifier.testTag("quiz_filter_${subject.id}")
                            )
                        }
                    }

                    Text(
                        text = "Difficulty",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = selectedDifficulty == null,
                            onClick = { onSelectDifficultyFilter(null) },
                            label = { Text("Mixed") },
                            modifier = Modifier.testTag("quiz_diff_mixed")
                        )
                        Difficulty.entries.forEach { diff ->
                            FilterChip(
                                selected = selectedDifficulty == diff,
                                onClick = { onSelectDifficultyFilter(diff) },
                                label = { Text(diff.label) },
                                modifier = Modifier.testTag("quiz_diff_${diff.name.lowercase()}")
                            )
                        }
                    }

                    Button(
                        onClick = onStartQuiz,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("start_quiz_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Start 5-Question Quiz")
                    }
                }
            }
        }

        // Subject Mastery Analytics Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Progress Analytics",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${overallStats.completedQuizzes} quizzes completed • ${overallStats.overallAccuracyPercent}% overall accuracy",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        MasteryRingGauge(
                            progressPercent = overallStats.overallAccuracyPercent,
                            size = 64.dp,
                            strokeWidth = 7.dp
                        )
                    }

                    SubjectMasteryChart(summaries = subjectSummaries)
                }
            }
        }

        // Recent Quiz History
        item {
            Text(
                text = "Recent Quiz Sessions",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (recentAttempts.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ) {
                    Text(
                        text = "No completed quizzes yet. Start a quiz above to track your accuracy and unlock personalized AI study plans.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(recentAttempts.take(10), key = { it.id }) { attempt ->
                val subjectName = if (attempt.subjectId == "all") {
                    "Mixed All Subjects"
                } else {
                    MathSubject.fromId(attempt.subjectId).title
                }
                val pct = if (attempt.totalQuestions > 0) {
                    (attempt.score * 100) / attempt.totalQuestions
                } else 0
                val formattedDate = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                    .format(Date(attempt.timestamp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = subjectName,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$formattedDate • ${attempt.durationSeconds}s",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${attempt.score}/${attempt.totalQuestions} ($pct%)",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (pct >= 70) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.secondary
                            }
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ActiveQuizPlayerView(
    quizState: ActiveQuizState,
    voiceState: VoiceNarratorState,
    onSelectOption: (Int) -> Unit,
    onSubmitAnswer: () -> Unit,
    onToggleSolutionGuide: () -> Unit,
    onNextQuestion: () -> Unit,
    onExitQuiz: () -> Unit,
    onSpeakSolution: (QuizQuestion) -> Unit,
    onStopVoice: () -> Unit,
    onChangeVoiceRate: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val question = quizState.currentQuestion ?: return
    val progress = (quizState.currentIndex + 1).toFloat() / quizState.questions.size.toFloat()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = question.subject.accentColor.copy(alpha = 0.16f)
            ) {
                Text(
                    text = "${question.subject.shortTitle} • ${question.difficulty.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = question.subject.accentColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Q ${quizState.currentIndex + 1}/${quizState.questions.size}",
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onBackground
                )
                IconButton(
                    onClick = onExitQuiz,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("exit_quiz_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Exit quiz")
                }
            }
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
        ) {
            Text(
                text = question.prompt,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(18.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            question.options.forEachIndexed { idx, optionText ->
                val isSelected = quizState.selectedOptionIndex == idx
                val isCorrectOption = idx == question.correctIndex

                val containerColor = when {
                    !quizState.isSubmitted && isSelected -> MaterialTheme.colorScheme.primaryContainer
                    quizState.isSubmitted && isCorrectOption -> MaterialTheme.colorScheme.tertiaryContainer
                    quizState.isSubmitted && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surface
                }
                val borderColor = when {
                    !quizState.isSubmitted && isSelected -> MaterialTheme.colorScheme.primary
                    quizState.isSubmitted && isCorrectOption -> MaterialTheme.colorScheme.tertiary
                    quizState.isSubmitted && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = !quizState.isSubmitted) { onSelectOption(idx) }
                        .testTag("quiz_option_$idx"),
                    shape = RoundedCornerShape(14.dp),
                    color = containerColor,
                    border = BorderStroke(if (isSelected || (quizState.isSubmitted && isCorrectOption)) 2.dp else 1.dp, borderColor)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${('A' + idx)}.  $optionText",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (quizState.isSubmitted && isCorrectOption) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Correct option",
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        } else if (quizState.isSubmitted && isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.HighlightOff,
                                contentDescription = "Incorrect option",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        if (!quizState.isSubmitted) {
            Button(
                onClick = onSubmitAnswer,
                enabled = quizState.selectedOptionIndex != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("submit_answer_button")
            ) {
                Text("Check Answer")
            }
        } else {
            val isRight = quizState.selectedOptionIndex == question.correctIndex
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = if (isRight) {
                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                } else {
                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isRight) "Correct! Great reasoning." else "Review the steps below:",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(
                        onClick = onToggleSolutionGuide,
                        modifier = Modifier.testTag("toggle_solution_guide_button")
                    ) {
                        Text(if (quizState.showSolutionGuide) "Hide Steps" else "Show Steps")
                        Icon(
                            imageVector = if (quizState.showSolutionGuide) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null
                        )
                    }
                }
            }

            AnimatedVisibility(visible = quizState.showSolutionGuide) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    VoiceNarrationBar(
                        tag = "quiz_${question.id}",
                        voiceState = voiceState,
                        onSpeak = { onSpeakSolution(question) },
                        onStop = onStopVoice,
                        onRateChange = onChangeVoiceRate,
                        label = "Voice Solution"
                    )
                    StepByStepSolutionView(
                        steps = question.steps,
                        keyTakeaway = question.keyTakeaway,
                        activeStepIndex = if (voiceState.activeTag == "quiz_${question.id}") {
                            voiceState.activeStepIndex
                        } else null
                    )
                }
            }

            Button(
                onClick = onNextQuestion,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("next_question_button")
            ) {
                Text(
                    text = if (quizState.currentIndex + 1 >= quizState.questions.size) {
                        "Complete Quiz"
                    } else {
                        "Next Question"
                    }
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun QuizCompletedView(
    quizState: ActiveQuizState,
    onRetake: () -> Unit,
    onGenerateStudyPlan: () -> Unit,
    onBackToHub: () -> Unit,
    modifier: Modifier = Modifier
) {
    val total = quizState.questions.size.coerceAtLeast(1)
    val pct = (quizState.correctCount * 100) / total

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Icon(
            imageVector = Icons.Rounded.EmojiEvents,
            contentDescription = "Quiz complete trophy",
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(56.dp)
        )
        Text(
            text = "Quiz Complete!",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        MasteryRingGauge(
            progressPercent = pct,
            size = 110.dp,
            strokeWidth = 10.dp,
            indicatorColor = if (pct >= 70) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
        )
        Text(
            text = "You answered ${quizState.correctCount} out of $total questions correctly.",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Next Recommended Step",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Your performance has been saved locally. Use AI Study Plans to build a tailored weekly review schedule around your weak areas.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onGenerateStudyPlan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("quiz_done_study_plan_button")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Build Custom AI Study Plan")
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onBackToHub,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("quiz_done_hub_button")
            ) {
                Text("Progress Hub")
            }
            Button(
                onClick = onRetake,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("quiz_done_retake_button")
            ) {
                Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("New Quiz")
            }
        }
    }
}
