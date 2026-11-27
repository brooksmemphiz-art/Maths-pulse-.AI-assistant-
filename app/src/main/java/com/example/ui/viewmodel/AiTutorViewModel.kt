package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiTutorService
import com.example.data.curriculum.SubjectProgressSummary
import com.example.data.local.MathPulseDatabase
import com.example.data.local.MathRepository
import com.example.data.local.SolvedAiProblemEntity
import com.example.data.local.StudyPlanEntity
import com.example.data.local.StudyPlanTaskEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.math.max

private const val TAG = "AiTutorViewModel"

sealed interface AiSolveUiState {
    data object Idle : AiSolveUiState
    data object Loading : AiSolveUiState
    data class Streaming(val text: String) : AiSolveUiState
    data class Success(val text: String) : AiSolveUiState
    data class Error(val message: String) : AiSolveUiState
}

sealed interface StudyPlanGenUiState {
    data object Idle : StudyPlanGenUiState
    data object Generating : StudyPlanGenUiState
    data class Error(val message: String) : StudyPlanGenUiState
}

class AiTutorViewModel(application: Application) : AndroidViewModel(application) {

    private val aiService = AiTutorService()

    private val repository: MathRepository by lazy {
        val dao = MathPulseDatabase.getInstance(application).mathPulseDao()
        MathRepository(dao)
    }

    private val _solveUiState = MutableStateFlow<AiSolveUiState>(AiSolveUiState.Idle)
    val solveUiState: StateFlow<AiSolveUiState> = _solveUiState.asStateFlow()

    private val _promptInput = MutableStateFlow("")
    val promptInput: StateFlow<String> = _promptInput.asStateFlow()

    private val _capturedBitmap = MutableStateFlow<Bitmap?>(null)
    val capturedBitmap: StateFlow<Bitmap?> = _capturedBitmap.asStateFlow()

    private val _studyPlanGenState = MutableStateFlow<StudyPlanGenUiState>(StudyPlanGenUiState.Idle)
    val studyPlanGenState: StateFlow<StudyPlanGenUiState> = _studyPlanGenState.asStateFlow()

    private val _studyGoalInput = MutableStateFlow("")
    val studyGoalInput: StateFlow<String> = _studyGoalInput.asStateFlow()

    val savedSolutions: StateFlow<List<SolvedAiProblemEntity>> = repository.solvedAiProblems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val latestStudyPlan: StateFlow<StudyPlanEntity?> = repository.latestStudyPlan
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val latestStudyPlanTasks: StateFlow<List<StudyPlanTaskEntity>> = repository.latestStudyPlanTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updatePromptInput(text: String) {
        _promptInput.value = text
    }

    fun updateStudyGoalInput(text: String) {
        _studyGoalInput.value = text
    }

    fun clearCapturedImage() {
        _capturedBitmap.value = null
    }

    fun loadImageFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val scaled = withContext(Dispatchers.IO) {
                    decodeAndScaleBitmap(context, uri, maxDim = 1280)
                }
                _capturedBitmap.value = scaled
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load selected image", e)
                _solveUiState.value = AiSolveUiState.Error("Could not read the selected image.")
            }
        }
    }

    fun solveProblem(customPrompt: String? = null) {
        val prompt = (customPrompt ?: _promptInput.value).trim()
        val bitmap = _capturedBitmap.value
        if (prompt.isEmpty() && bitmap == null) {
            _solveUiState.value = AiSolveUiState.Error("Enter a question or capture a photo first.")
            return
        }
        if (customPrompt != null) {
            _promptInput.value = customPrompt
        }

        viewModelScope.launch {
            _solveUiState.value = AiSolveUiState.Loading
            val accumulated = StringBuilder()
            try {
                withTimeout(60_000L) {
                    aiService.solveQuestionStream(prompt, bitmap).collect { chunk ->
                        accumulated.append(chunk)
                        _solveUiState.value = AiSolveUiState.Streaming(accumulated.toString())
                    }
                }
                val finalAnswer = accumulated.toString().trim()
                if (finalAnswer.isNotEmpty()) {
                    _solveUiState.value = AiSolveUiState.Success(finalAnswer)
                    repository.saveAiProblem(
                        prompt = prompt.ifBlank { "Camera Question Scan" },
                        subjectTag = if (bitmap != null) "Camera Scan" else "AI Tutor",
                        solutionText = finalAnswer,
                        hasImage = bitmap != null
                    )
                } else {
                    _solveUiState.value = AiSolveUiState.Error("AI returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI problem solving timed out", e)
                _solveUiState.value = AiSolveUiState.Error("Request timed out after 60 seconds. Check your connection and retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI problem solving failed", e)
                _solveUiState.value = AiSolveUiState.Error(
                    e.localizedMessage ?: "Failed to connect to AI Tutor."
                )
            }
        }
    }

    fun loadSavedSolution(item: SolvedAiProblemEntity) {
        _promptInput.value = item.prompt
        _capturedBitmap.value = null
        _solveUiState.value = AiSolveUiState.Success(item.solutionText)
    }

    fun deleteSavedSolution(id: Long) {
        viewModelScope.launch {
            repository.deleteAiProblem(id)
        }
    }

    fun generateStudyPlan(
        summaries: List<SubjectProgressSummary>,
        overallAccuracy: Int,
        completedQuizzes: Int
    ) {
        viewModelScope.launch {
            _studyPlanGenState.value = StudyPlanGenUiState.Generating
            try {
                val plan = withTimeout(60_000L) {
                    aiService.generateCustomStudyPlan(
                        summaries = summaries,
                        overallAccuracy = overallAccuracy,
                        completedQuizzes = completedQuizzes,
                        studentGoal = _studyGoalInput.value.trim()
                    )
                }
                val planEntity = StudyPlanEntity(
                    title = plan.title,
                    summary = plan.summary,
                    focusSubject = plan.focusSubject,
                    weeklyGoalMinutes = plan.weeklyGoalMinutes
                )
                val taskEntities = plan.tasks.map { task ->
                    StudyPlanTaskEntity(
                        planId = 0L,
                        dayLabel = task.dayLabel,
                        subjectName = task.subjectName,
                        taskTitle = task.taskTitle,
                        description = task.description,
                        estimatedMinutes = task.estimatedMinutes,
                        isCompleted = false
                    )
                }
                repository.saveStudyPlan(planEntity, taskEntities)
                _studyPlanGenState.value = StudyPlanGenUiState.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Study plan generation timed out", e)
                _studyPlanGenState.value = StudyPlanGenUiState.Error("Study plan generation timed out after 60s.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Study plan generation failed", e)
                _studyPlanGenState.value = StudyPlanGenUiState.Error(
                    e.localizedMessage ?: "Failed to generate custom study plan."
                )
            }
        }
    }

    fun toggleTaskCompleted(task: StudyPlanTaskEntity) {
        viewModelScope.launch {
            repository.setTaskCompleted(task.id, !task.isCompleted)
        }
    }

    @Suppress("DEPRECATION")
    private fun decodeAndScaleBitmap(context: Context, uri: Uri, maxDim: Int): Bitmap {
        val raw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = false
            }
        } else {
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
        val width = raw.width
        val height = raw.height
        val largest = max(width, height)
        if (largest <= maxDim) return raw
        val scale = maxDim.toFloat() / largest.toFloat()
        val newW = (width * scale).toInt().coerceAtLeast(1)
        val newH = (height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(raw, newW, newH, true)
    }
}
