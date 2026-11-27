package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.R
import com.example.audio.VoiceNarratorState
import com.example.data.curriculum.SubjectProgressSummary
import com.example.data.local.OverallStudyStats
import com.example.data.local.SolvedAiProblemEntity
import com.example.data.local.StudyPlanEntity
import com.example.data.local.StudyPlanTaskEntity
import com.example.ui.components.VoiceNarrationBar
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.AiSolveUiState
import com.example.ui.viewmodel.StudyPlanGenUiState
import java.io.File

enum class AiTutorTab {
    SOLVER,
    STUDY_PLAN
}

@Composable
fun AiTutorScreen(
    selectedTab: AiTutorTab,
    onSelectTab: (AiTutorTab) -> Unit,
    promptInput: String,
    capturedBitmap: Bitmap?,
    solveUiState: AiSolveUiState,
    savedSolutions: List<SolvedAiProblemEntity>,
    overallStats: OverallStudyStats,
    subjectSummaries: List<SubjectProgressSummary>,
    studyGoalInput: String,
    studyPlanGenState: StudyPlanGenUiState,
    latestStudyPlan: StudyPlanEntity?,
    latestStudyPlanTasks: List<StudyPlanTaskEntity>,
    voiceState: VoiceNarratorState,
    onPromptChange: (String) -> Unit,
    onImageSelected: (Context, Uri) -> Unit,
    onClearImage: () -> Unit,
    onSolveClick: (String?) -> Unit,
    onLoadSavedSolution: (SolvedAiProblemEntity) -> Unit,
    onDeleteSavedSolution: (Long) -> Unit,
    onStudyGoalChange: (String) -> Unit,
    onGenerateStudyPlan: () -> Unit,
    onTogglePlanTask: (StudyPlanTaskEntity) -> Unit,
    onSpeakText: (String, String) -> Unit,
    onStopVoice: () -> Unit,
    onChangeVoiceRate: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = selectedTab == AiTutorTab.SOLVER,
                onClick = { onSelectTab(AiTutorTab.SOLVER) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("ai_tab_solver")
            ) {
                Text("AI Solver & Camera")
            }
            SegmentedButton(
                selected = selectedTab == AiTutorTab.STUDY_PLAN,
                onClick = { onSelectTab(AiTutorTab.STUDY_PLAN) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("ai_tab_study_plan")
            ) {
                Text("Custom Study Plan")
            }
        }

        if (selectedTab == AiTutorTab.SOLVER) {
            SolverAndCameraContent(
                promptInput = promptInput,
                capturedBitmap = capturedBitmap,
                solveUiState = solveUiState,
                savedSolutions = savedSolutions,
                voiceState = voiceState,
                onPromptChange = onPromptChange,
                onImageSelected = onImageSelected,
                onClearImage = onClearImage,
                onSolveClick = onSolveClick,
                onLoadSavedSolution = onLoadSavedSolution,
                onDeleteSavedSolution = onDeleteSavedSolution,
                onSpeakText = onSpeakText,
                onStopVoice = onStopVoice,
                onChangeVoiceRate = onChangeVoiceRate
            )
        } else {
            StudyPlanContent(
                overallStats = overallStats,
                subjectSummaries = subjectSummaries,
                studyGoalInput = studyGoalInput,
                studyPlanGenState = studyPlanGenState,
                latestStudyPlan = latestStudyPlan,
                latestStudyPlanTasks = latestStudyPlanTasks,
                voiceState = voiceState,
                onStudyGoalChange = onStudyGoalChange,
                onGenerateStudyPlan = onGenerateStudyPlan,
                onTogglePlanTask = onTogglePlanTask,
                onSpeakText = onSpeakText,
                onStopVoice = onStopVoice,
                onChangeVoiceRate = onChangeVoiceRate
            )
        }
    }
}

@Composable
private fun SolverAndCameraContent(
    promptInput: String,
    capturedBitmap: Bitmap?,
    solveUiState: AiSolveUiState,
    savedSolutions: List<SolvedAiProblemEntity>,
    voiceState: VoiceNarratorState,
    onPromptChange: (String) -> Unit,
    onImageSelected: (Context, Uri) -> Unit,
    onClearImage: () -> Unit,
    onSolveClick: (String?) -> Unit,
    onLoadSavedSolution: (SolvedAiProblemEntity) -> Unit,
    onDeleteSavedSolution: (Long) -> Unit,
    onSpeakText: (String, String) -> Unit,
    onStopVoice: () -> Unit,
    onChangeVoiceRate: (Float) -> Unit
) {
    val context = LocalContext.current
    var pendingPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var permissionDeniedNote by remember { mutableStateOf(false) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingPhotoUri
        if (success && uri != null) {
            onImageSelected(context, uri)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedNote = false
            val uri = createTempCameraUri(context)
            pendingPhotoUri = uri
            takePictureLauncher.launch(uri)
        } else {
            permissionDeniedNote = true
        }
    }

    // Zero-permission Android Photo Picker per Google Play policy
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImageSelected(context, uri)
        }
    }

    val quickPrompts = listOf(
        "Solve ∫ x·e^x dx step by step",
        "Balance Fe + O₂ → Fe₂O₃ (Chemistry)",
        "Explain Newton's 2nd Law with an example (Physics)",
        "Solve quadratic 3x² - 7x + 2 = 0"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // AI Tutor Hero Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ai_tutor_banner),
                        contentDescription = "AI Tutor visual prism banner",
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xE60B1220), Color(0xAA1E1B4B))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "All-Subject AI & Camera Solver",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Snap any printed or handwritten question across Math, Physics, Chemistry, Biology, or CS for step-by-step explanations.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCBD5E1)
                        )
                    }
                }
            }
        }

        // Camera Capture & Photo Picker Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = {
                        val hasCam = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasCam) {
                            permissionDeniedNote = false
                            val uri = createTempCameraUri(context)
                            pendingPhotoUri = uri
                            takePictureLauncher.launch(uri)
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("camera_capture_button")
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Camera Scan")
                }

                FilledTonalButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("gallery_pick_button")
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pick Photo")
                }
            }
        }

        if (permissionDeniedNote) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = stringResource(id = R.string.camera_permission_rationale),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        if (capturedBitmap != null) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Image(
                        bitmap = capturedBitmap.asImageBitmap(),
                        contentDescription = "Captured question photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                    IconButton(
                        onClick = onClearImage,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("clear_captured_image_button")
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Remove image",
                                modifier = Modifier.padding(6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Question Prompt & Solve Button
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = promptInput,
                    onValueChange = onPromptChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_prompt_input"),
                    label = { Text("Ask any subject question or add context") },
                    placeholder = { Text("e.g., Find dy/dx for y = ln(x² + 1)") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp)
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickPrompts) { sample ->
                        AssistChip(
                            onClick = { onSolveClick(sample) },
                            label = { Text(sample, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("quick_prompt_chip")
                        )
                    }
                }

                Button(
                    onClick = { onSolveClick(null) },
                    enabled = solveUiState !is AiSolveUiState.Loading && solveUiState !is AiSolveUiState.Streaming,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("solve_ai_button")
                ) {
                    Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (capturedBitmap != null) "Scan & Solve Step-by-Step" else "Solve Step-by-Step")
                }
            }
        }

        // Solution Output Card
        item {
            when (solveUiState) {
                is AiSolveUiState.Idle -> Unit
                is AiSolveUiState.Loading -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            Text("Analyzing question and building step-by-step guide...")
                        }
                    }
                }
                is AiSolveUiState.Streaming -> {
                    AiResponseCard(
                        title = "Solving...",
                        body = solveUiState.text,
                        isStreaming = true,
                        voiceState = voiceState,
                        onSpeak = {},
                        onStopVoice = onStopVoice,
                        onChangeVoiceRate = onChangeVoiceRate
                    )
                }
                is AiSolveUiState.Success -> {
                    AiResponseCard(
                        title = "Step-by-Step Solution",
                        body = solveUiState.text,
                        isStreaming = false,
                        voiceState = voiceState,
                        onSpeak = { onSpeakText("ai_solution", solveUiState.text) },
                        onStopVoice = onStopVoice,
                        onChangeVoiceRate = onChangeVoiceRate
                    )
                }
                is AiSolveUiState.Error -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            text = solveUiState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }

        // Offline Cached Solutions
        item {
            Text(
                text = "Saved Offline Solutions",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (savedSolutions.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ) {
                    Text(
                        text = stringResource(id = R.string.empty_history),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(savedSolutions, key = { it.id }) { item ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onLoadSavedSolution(item) }
                        .testTag("saved_solution_${item.id}"),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.prompt,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.subjectTag} • Tap to open offline",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { onDeleteSavedSolution(item.id) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete saved solution",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun AiResponseCard(
    title: String,
    body: String,
    isStreaming: Boolean,
    voiceState: VoiceNarratorState,
    onSpeak: () -> Unit,
    onStopVoice: () -> Unit,
    onChangeVoiceRate: (Float) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (isStreaming) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                }
            }

            if (!isStreaming) {
                VoiceNarrationBar(
                    tag = "ai_solution",
                    voiceState = voiceState,
                    onSpeak = onSpeak,
                    onStop = onStopVoice,
                    onRateChange = onChangeVoiceRate,
                    label = "Listen"
                )
            }

            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun StudyPlanContent(
    overallStats: OverallStudyStats,
    subjectSummaries: List<SubjectProgressSummary>,
    studyGoalInput: String,
    studyPlanGenState: StudyPlanGenUiState,
    latestStudyPlan: StudyPlanEntity?,
    latestStudyPlanTasks: List<StudyPlanTaskEntity>,
    voiceState: VoiceNarratorState,
    onStudyGoalChange: (String) -> Unit,
    onGenerateStudyPlan: () -> Unit,
    onTogglePlanTask: (StudyPlanTaskEntity) -> Unit,
    onSpeakText: (String, String) -> Unit,
    onStopVoice: () -> Unit,
    onChangeVoiceRate: (Float) -> Unit
) {
    val weakest = subjectSummaries.minByOrNull {
        if (it.attemptedCount == 0) -1 else it.accuracyPercent
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Adaptive Study Plan Generator",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Uses your offline quiz results (${overallStats.completedQuizzes} quizzes, ${overallStats.overallAccuracyPercent}% accuracy" +
                            (weakest?.let { ", focus: ${it.subject.shortTitle}" } ?: "") +
                            ") to craft a personalized 5-day plan saved locally.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = studyGoalInput,
                        onValueChange = onStudyGoalChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("study_goal_input"),
                        label = { Text("Optional goal (e.g., Ace Calculus exam next week)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )

                    Button(
                        onClick = onGenerateStudyPlan,
                        enabled = studyPlanGenState !is StudyPlanGenUiState.Generating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("generate_study_plan_button")
                    ) {
                        if (studyPlanGenState is StudyPlanGenUiState.Generating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Crafting Your Plan...")
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate Custom Study Plan")
                        }
                    }

                    if (studyPlanGenState is StudyPlanGenUiState.Error) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = studyPlanGenState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }

        if (latestStudyPlan != null) {
            item {
                val completed = latestStudyPlanTasks.count { it.isCompleted }
                val total = latestStudyPlanTasks.size.coerceAtLeast(1)
                val progress = completed.toFloat() / total.toFloat()
                val spokenPlan = buildString {
                    append("${latestStudyPlan.title}. ${latestStudyPlan.summary} ")
                    latestStudyPlanTasks.forEach {
                        append("${it.dayLabel}: ${it.taskTitle} for ${it.subjectName}. ${it.description}. ")
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = "Focus: ${latestStudyPlan.focusSubject}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${latestStudyPlan.weeklyGoalMinutes} min/wk",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = latestStudyPlan.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = latestStudyPlan.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = MaterialTheme.colorScheme.tertiary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Text(
                            text = "$completed of ${latestStudyPlanTasks.size} tasks completed (saved offline)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        VoiceNarrationBar(
                            tag = "study_plan",
                            voiceState = voiceState,
                            onSpeak = { onSpeakText("study_plan", spokenPlan) },
                            onStop = onStopVoice,
                            onRateChange = onChangeVoiceRate,
                            label = "Listen to Plan"
                        )
                    }
                }
            }

            items(latestStudyPlanTasks, key = { it.id }) { task ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onTogglePlanTask(task) }
                        .testTag("study_task_${task.id}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (task.isCompleted) {
                        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            checked = task.isCompleted,
                            onCheckedChange = { onTogglePlanTask(task) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${task.dayLabel} • ${task.subjectName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${task.estimatedMinutes} min",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = task.taskTitle,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = task.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

private fun createTempCameraUri(context: Context): Uri {
    val cameraDir = File(context.cacheDir, "camera").apply { mkdirs() }
    val photoFile = File.createTempFile("question_", ".jpg", cameraDir)
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        photoFile
    )
}
