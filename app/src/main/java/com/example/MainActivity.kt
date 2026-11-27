package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.configureAppCheck
import com.example.ui.components.MathPulseTopBar
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.AiTutorTab
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.FormulaLibraryScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.theme.MathPulseTheme
import com.example.ui.viewmodel.AiTutorViewModel
import com.example.ui.viewmodel.CalculatorViewModel
import com.example.ui.viewmodel.StudyViewModel

private enum class AppDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    LEARN("learn", "Learn", Icons.Rounded.School, Icons.Outlined.School),
    PRACTICE("practice", "Practice", Icons.Rounded.Quiz, Icons.Outlined.Quiz),
    CALCULATOR("calculator", "Calc", Icons.Rounded.Calculate, Icons.Outlined.Calculate),
    FORMULAS("formulas", "Formulas", Icons.Rounded.Functions, Icons.Outlined.Functions),
    AI_TUTOR("ai_tutor", "AI Tutor", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before rendering UI or creating ViewModels.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            var isDarkTheme by rememberSaveable { mutableStateOf(true) }

            MathPulseTheme(darkTheme = isDarkTheme) {
                MathPulseAppShell(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = { isDarkTheme = !isDarkTheme }
                )
            }
        }
    }
}

@Composable
private fun MathPulseAppShell(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    studyViewModel: StudyViewModel = viewModel(),
    calculatorViewModel: CalculatorViewModel = viewModel(),
    aiTutorViewModel: AiTutorViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppDestination.LEARN.route

    var aiTutorTab by rememberSaveable { mutableStateOf(AiTutorTab.SOLVER) }

    val overallStats by studyViewModel.overallStats.collectAsStateWithLifecycle()
    val subjectSummaries by studyViewModel.subjectSummaries.collectAsStateWithLifecycle()
    val recentAttempts by studyViewModel.recentAttempts.collectAsStateWithLifecycle()
    val activeWalkthrough by studyViewModel.activeWalkthrough.collectAsStateWithLifecycle()
    val voiceState by studyViewModel.voiceState.collectAsStateWithLifecycle()

    val formulaSearchQuery by studyViewModel.formulaSearchQuery.collectAsStateWithLifecycle()
    val formulaSubjectFilter by studyViewModel.formulaSubjectFilter.collectAsStateWithLifecycle()
    val showSavedFormulasOnly by studyViewModel.showSavedFormulasOnly.collectAsStateWithLifecycle()
    val filteredFormulas by studyViewModel.filteredFormulas.collectAsStateWithLifecycle()
    val bookmarkedFormulaIds by studyViewModel.bookmarkedFormulaIds.collectAsStateWithLifecycle()

    val quizSubjectFilter by studyViewModel.quizSubjectFilter.collectAsStateWithLifecycle()
    val quizDifficultyFilter by studyViewModel.quizDifficultyFilter.collectAsStateWithLifecycle()
    val activeQuiz by studyViewModel.activeQuiz.collectAsStateWithLifecycle()

    val calcUiState by calculatorViewModel.uiState.collectAsStateWithLifecycle()

    val aiPromptInput by aiTutorViewModel.promptInput.collectAsStateWithLifecycle()
    val aiCapturedBitmap by aiTutorViewModel.capturedBitmap.collectAsStateWithLifecycle()
    val aiSolveUiState by aiTutorViewModel.solveUiState.collectAsStateWithLifecycle()
    val aiSavedSolutions by aiTutorViewModel.savedSolutions.collectAsStateWithLifecycle()
    val studyGoalInput by aiTutorViewModel.studyGoalInput.collectAsStateWithLifecycle()
    val studyPlanGenState by aiTutorViewModel.studyPlanGenState.collectAsStateWithLifecycle()
    val latestStudyPlan by aiTutorViewModel.latestStudyPlan.collectAsStateWithLifecycle()
    val latestStudyPlanTasks by aiTutorViewModel.latestStudyPlanTasks.collectAsStateWithLifecycle()

    fun navigateTo(dest: AppDestination) {
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MathPulseTopBar(
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = onToggleTheme,
                        modifier = Modifier.widthIn(max = 840.dp)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = AppDestination.LEARN.route
                        ) {
                            composable(AppDestination.LEARN.route) {
                                LearnScreen(
                                    overallStats = overallStats,
                                    subjectSummaries = subjectSummaries,
                                    activeWalkthrough = activeWalkthrough,
                                    voiceState = voiceState,
                                    onOpenWalkthrough = studyViewModel::openWalkthrough,
                                    onCloseWalkthrough = studyViewModel::closeWalkthrough,
                                    onSpeakWalkthrough = { wt ->
                                        studyViewModel.voiceNarrator.speakSteps(
                                            tag = "walkthrough_${wt.id}",
                                            steps = wt.steps,
                                            summary = wt.summaryTip
                                        )
                                    },
                                    onStopVoice = studyViewModel.voiceNarrator::stop,
                                    onChangeVoiceRate = studyViewModel.voiceNarrator::setSpeechRate,
                                    onStartSubjectQuiz = { subject ->
                                        studyViewModel.setQuizSubjectFilter(subject)
                                        studyViewModel.startQuiz(subject = subject, difficulty = null)
                                        navigateTo(AppDestination.PRACTICE)
                                    },
                                    onNavigateToCalculator = { navigateTo(AppDestination.CALCULATOR) },
                                    onNavigateToFormulas = { navigateTo(AppDestination.FORMULAS) },
                                    onNavigateToAiCamera = {
                                        aiTutorTab = AiTutorTab.SOLVER
                                        navigateTo(AppDestination.AI_TUTOR)
                                    }
                                )
                            }

                            composable(AppDestination.PRACTICE.route) {
                                PracticeScreen(
                                    activeQuiz = activeQuiz,
                                    selectedSubject = quizSubjectFilter,
                                    selectedDifficulty = quizDifficultyFilter,
                                    overallStats = overallStats,
                                    subjectSummaries = subjectSummaries,
                                    recentAttempts = recentAttempts,
                                    voiceState = voiceState,
                                    onSelectSubjectFilter = studyViewModel::setQuizSubjectFilter,
                                    onSelectDifficultyFilter = studyViewModel::setQuizDifficultyFilter,
                                    onStartQuiz = { studyViewModel.startQuiz() },
                                    onSelectOption = studyViewModel::selectAnswerOption,
                                    onSubmitAnswer = studyViewModel::submitCurrentAnswer,
                                    onToggleSolutionGuide = studyViewModel::toggleSolutionGuide,
                                    onNextQuestion = studyViewModel::nextQuizQuestion,
                                    onExitQuiz = studyViewModel::exitQuiz,
                                    onSpeakSolution = { question ->
                                        studyViewModel.voiceNarrator.speakSteps(
                                            tag = "quiz_${question.id}",
                                            steps = question.steps,
                                            summary = question.keyTakeaway
                                        )
                                    },
                                    onStopVoice = studyViewModel.voiceNarrator::stop,
                                    onChangeVoiceRate = studyViewModel.voiceNarrator::setSpeechRate,
                                    onNavigateToStudyPlan = {
                                        aiTutorTab = AiTutorTab.STUDY_PLAN
                                        navigateTo(AppDestination.AI_TUTOR)
                                    }
                                )
                            }

                            composable(AppDestination.CALCULATOR.route) {
                                CalculatorScreen(
                                    uiState = calcUiState,
                                    onAppendToken = calculatorViewModel::appendToken,
                                    onBackspace = calculatorViewModel::backspace,
                                    onClearAll = calculatorViewModel::clearAll,
                                    onToggleAngleMode = calculatorViewModel::toggleAngleMode,
                                    onToggleSecondMode = calculatorViewModel::toggleSecondMode,
                                    onEvaluate = calculatorViewModel::evaluateAndCommit,
                                    onLoadHistory = calculatorViewModel::loadFromHistory,
                                    onClearHistory = calculatorViewModel::clearHistory,
                                    onExplainInAi = { prompt ->
                                        aiTutorTab = AiTutorTab.SOLVER
                                        aiTutorViewModel.updatePromptInput(prompt)
                                        navigateTo(AppDestination.AI_TUTOR)
                                        aiTutorViewModel.solveProblem(prompt)
                                    }
                                )
                            }

                            composable(AppDestination.FORMULAS.route) {
                                FormulaLibraryScreen(
                                    searchQuery = formulaSearchQuery,
                                    selectedSubject = formulaSubjectFilter,
                                    showSavedOnly = showSavedFormulasOnly,
                                    formulas = filteredFormulas,
                                    bookmarkedIds = bookmarkedFormulaIds,
                                    voiceState = voiceState,
                                    onSearchQueryChange = studyViewModel::updateFormulaSearch,
                                    onSelectSubject = studyViewModel::selectFormulaSubject,
                                    onToggleSavedOnly = studyViewModel::toggleSavedFormulasOnly,
                                    onToggleBookmark = studyViewModel::toggleFormulaBookmark,
                                    onSpeakFormula = { formula ->
                                        val speechText = "${formula.name}. Formula: ${formula.formula}. " +
                                            "Variables: ${formula.variablesNote}. When to use: ${formula.whenToUse}."
                                        studyViewModel.voiceNarrator.speakText(
                                            tag = "formula_${formula.id}",
                                            rawText = speechText
                                        )
                                    },
                                    onStopVoice = studyViewModel.voiceNarrator::stop
                                )
                            }

                            composable(AppDestination.AI_TUTOR.route) {
                                AiTutorScreen(
                                    selectedTab = aiTutorTab,
                                    onSelectTab = { aiTutorTab = it },
                                    promptInput = aiPromptInput,
                                    capturedBitmap = aiCapturedBitmap,
                                    solveUiState = aiSolveUiState,
                                    savedSolutions = aiSavedSolutions,
                                    overallStats = overallStats,
                                    subjectSummaries = subjectSummaries,
                                    studyGoalInput = studyGoalInput,
                                    studyPlanGenState = studyPlanGenState,
                                    latestStudyPlan = latestStudyPlan,
                                    latestStudyPlanTasks = latestStudyPlanTasks,
                                    voiceState = voiceState,
                                    onPromptChange = aiTutorViewModel::updatePromptInput,
                                    onImageSelected = aiTutorViewModel::loadImageFromUri,
                                    onClearImage = aiTutorViewModel::clearCapturedImage,
                                    onSolveClick = aiTutorViewModel::solveProblem,
                                    onLoadSavedSolution = aiTutorViewModel::loadSavedSolution,
                                    onDeleteSavedSolution = aiTutorViewModel::deleteSavedSolution,
                                    onStudyGoalChange = aiTutorViewModel::updateStudyGoalInput,
                                    onGenerateStudyPlan = {
                                        aiTutorViewModel.generateStudyPlan(
                                            summaries = subjectSummaries,
                                            overallAccuracy = overallStats.overallAccuracyPercent,
                                            completedQuizzes = overallStats.completedQuizzes
                                        )
                                    },
                                    onTogglePlanTask = aiTutorViewModel::toggleTaskCompleted,
                                    onSpeakText = { tag, text ->
                                        studyViewModel.voiceNarrator.speakText(tag = tag, rawText = text)
                                    },
                                    onStopVoice = studyViewModel.voiceNarrator::stop,
                                    onChangeVoiceRate = studyViewModel.voiceNarrator::setSpeechRate
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
