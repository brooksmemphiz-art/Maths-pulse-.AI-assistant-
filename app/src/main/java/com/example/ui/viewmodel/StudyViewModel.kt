package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MathVoiceNarrator
import com.example.audio.VoiceNarratorState
import com.example.data.curriculum.Difficulty
import com.example.data.curriculum.FormulaEntry
import com.example.data.curriculum.MathCurriculumRepository
import com.example.data.curriculum.MathSubject
import com.example.data.curriculum.QuizQuestion
import com.example.data.curriculum.SubjectProgressSummary
import com.example.data.curriculum.TopicWalkthrough
import com.example.data.local.MathPulseDatabase
import com.example.data.local.MathRepository
import com.example.data.local.OverallStudyStats
import com.example.data.local.QuizAttemptEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ActiveQuizState(
    val subjectFilter: MathSubject?,
    val difficultyFilter: Difficulty?,
    val questions: List<QuizQuestion>,
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val isSubmitted: Boolean = false,
    val correctCount: Int = 0,
    val startedAtMillis: Long = System.currentTimeMillis(),
    val isFinished: Boolean = false,
    val showSolutionGuide: Boolean = false
) {
    val currentQuestion: QuizQuestion? get() = questions.getOrNull(currentIndex)
}

class StudyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MathRepository by lazy {
        val dao = MathPulseDatabase.getInstance(application).mathPulseDao()
        MathRepository(dao)
    }

    val voiceNarrator = MathVoiceNarrator(application)
    val voiceState: StateFlow<VoiceNarratorState> = voiceNarrator.state

    val overallStats: StateFlow<OverallStudyStats> = repository.overallStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OverallStudyStats())

    val subjectSummaries: StateFlow<List<SubjectProgressSummary>> = repository.subjectProgressSummaries
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            MathSubject.entries.map {
                SubjectProgressSummary(
                    subject = it,
                    totalQuestionsAvailable = MathCurriculumRepository.questionsFor(it, null).size,
                    attemptedCount = 0,
                    masteredCount = 0,
                    accuracyPercent = 0
                )
            }
        )

    val recentAttempts: StateFlow<List<QuizAttemptEntity>> = repository.quizAttempts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkedFormulaIds: StateFlow<Set<String>> = repository.bookmarkedFormulaIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    // Learn screen subject & walkthrough selection
    private val _selectedLearnSubject = MutableStateFlow(MathSubject.ALGEBRA)
    val selectedLearnSubject: StateFlow<MathSubject> = _selectedLearnSubject.asStateFlow()

    private val _activeWalkthrough = MutableStateFlow<TopicWalkthrough?>(null)
    val activeWalkthrough: StateFlow<TopicWalkthrough?> = _activeWalkthrough.asStateFlow()

    // Formula library filters
    private val _formulaSearchQuery = MutableStateFlow("")
    val formulaSearchQuery: StateFlow<String> = _formulaSearchQuery.asStateFlow()

    private val _formulaSubjectFilter = MutableStateFlow<MathSubject?>(null)
    val formulaSubjectFilter: StateFlow<MathSubject?> = _formulaSubjectFilter.asStateFlow()

    private val _showSavedFormulasOnly = MutableStateFlow(false)
    val showSavedFormulasOnly: StateFlow<Boolean> = _showSavedFormulasOnly.asStateFlow()

    val filteredFormulas: StateFlow<List<FormulaEntry>> = combine(
        _formulaSearchQuery,
        _formulaSubjectFilter,
        _showSavedFormulasOnly,
        bookmarkedFormulaIds
    ) { query, subject, savedOnly, bookmarks ->
        val q = query.trim().lowercase()
        MathCurriculumRepository.formulasFor(subject).filter { entry ->
            val matchesSaved = !savedOnly || bookmarks.contains(entry.id)
            val matchesQuery = q.isEmpty() ||
                entry.name.lowercase().contains(q) ||
                entry.formula.lowercase().contains(q) ||
                entry.whenToUse.lowercase().contains(q) ||
                entry.subject.title.lowercase().contains(q)
            matchesSaved && matchesQuery
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        MathCurriculumRepository.allFormulas
    )

    // Quiz builder & session state
    private val _quizSubjectFilter = MutableStateFlow<MathSubject?>(null)
    val quizSubjectFilter: StateFlow<MathSubject?> = _quizSubjectFilter.asStateFlow()

    private val _quizDifficultyFilter = MutableStateFlow<Difficulty?>(null)
    val quizDifficultyFilter: StateFlow<Difficulty?> = _quizDifficultyFilter.asStateFlow()

    private val _activeQuiz = MutableStateFlow<ActiveQuizState?>(null)
    val activeQuiz: StateFlow<ActiveQuizState?> = _activeQuiz.asStateFlow()

    fun selectLearnSubject(subject: MathSubject) {
        _selectedLearnSubject.value = subject
    }

    fun openWalkthrough(walkthrough: TopicWalkthrough) {
        voiceNarrator.stop()
        _activeWalkthrough.value = walkthrough
    }

    fun closeWalkthrough() {
        voiceNarrator.stop()
        _activeWalkthrough.value = null
    }

    fun updateFormulaSearch(query: String) {
        _formulaSearchQuery.value = query
    }

    fun selectFormulaSubject(subject: MathSubject?) {
        _formulaSubjectFilter.value = subject
    }

    fun toggleSavedFormulasOnly() {
        _showSavedFormulasOnly.update { !it }
    }

    fun toggleFormulaBookmark(formulaId: String) {
        val isCurrentlyBookmarked = bookmarkedFormulaIds.value.contains(formulaId)
        viewModelScope.launch {
            repository.toggleFormulaBookmark(formulaId, isCurrentlyBookmarked)
        }
    }

    fun setQuizSubjectFilter(subject: MathSubject?) {
        _quizSubjectFilter.value = subject
    }

    fun setQuizDifficultyFilter(difficulty: Difficulty?) {
        _quizDifficultyFilter.value = difficulty
    }

    fun startQuiz(subject: MathSubject? = _quizSubjectFilter.value, difficulty: Difficulty? = _quizDifficultyFilter.value) {
        voiceNarrator.stop()
        val pool = MathCurriculumRepository.questionsFor(subject, difficulty)
            .ifEmpty { MathCurriculumRepository.questionsFor(subject, null) }
            .shuffled()
            .take(5)
        if (pool.isNotEmpty()) {
            _activeQuiz.value = ActiveQuizState(
                subjectFilter = subject,
                difficultyFilter = difficulty,
                questions = pool
            )
        }
    }

    fun selectAnswerOption(optionIndex: Int) {
        val current = _activeQuiz.value ?: return
        if (current.isSubmitted || current.isFinished) return
        _activeQuiz.value = current.copy(selectedOptionIndex = optionIndex)
    }

    fun submitCurrentAnswer() {
        val current = _activeQuiz.value ?: return
        val question = current.currentQuestion ?: return
        val selected = current.selectedOptionIndex ?: return
        if (current.isSubmitted) return

        val isCorrect = selected == question.correctIndex
        _activeQuiz.value = current.copy(
            isSubmitted = true,
            correctCount = current.correctCount + if (isCorrect) 1 else 0,
            showSolutionGuide = true
        )

        viewModelScope.launch {
            repository.recordQuestionResult(question.id, question.subject, isCorrect)
        }
    }

    fun toggleSolutionGuide() {
        _activeQuiz.update { state ->
            state?.copy(showSolutionGuide = !state.showSolutionGuide)
        }
    }

    fun nextQuizQuestion() {
        voiceNarrator.stop()
        val current = _activeQuiz.value ?: return
        val nextIndex = current.currentIndex + 1
        if (nextIndex >= current.questions.size) {
            val elapsedSec = ((System.currentTimeMillis() - current.startedAtMillis) / 1000L)
                .toInt()
                .coerceAtLeast(1)
            _activeQuiz.value = current.copy(isFinished = true)
            viewModelScope.launch {
                repository.recordQuizAttempt(
                    subject = current.subjectFilter,
                    difficulty = current.difficultyFilter,
                    score = current.correctCount,
                    totalQuestions = current.questions.size,
                    durationSeconds = elapsedSec
                )
            }
        } else {
            _activeQuiz.value = current.copy(
                currentIndex = nextIndex,
                selectedOptionIndex = null,
                isSubmitted = false,
                showSolutionGuide = false
            )
        }
    }

    fun exitQuiz() {
        voiceNarrator.stop()
        _activeQuiz.value = null
    }

    override fun onCleared() {
        super.onCleared()
        voiceNarrator.shutdown()
    }
}
