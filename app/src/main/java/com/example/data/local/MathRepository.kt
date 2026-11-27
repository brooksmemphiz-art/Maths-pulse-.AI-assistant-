package com.example.data.local

import com.example.data.curriculum.Difficulty
import com.example.data.curriculum.MathCurriculumRepository
import com.example.data.curriculum.MathSubject
import com.example.data.curriculum.SubjectProgressSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class MathRepository(private val dao: MathPulseDao) {

    val quizAttempts: Flow<List<QuizAttemptEntity>> = dao.observeQuizAttempts()

    val questionMastery: Flow<List<QuestionMasteryEntity>> = dao.observeQuestionMastery()

    val bookmarkedFormulaIds: Flow<Set<String>> =
        dao.observeBookmarkedFormulaIds().map { it.toSet() }

    val solvedAiProblems: Flow<List<SolvedAiProblemEntity>> = dao.observeSolvedAiProblems()

    val latestStudyPlan: Flow<StudyPlanEntity?> = dao.observeLatestStudyPlan()

    @Suppress("OPT_IN_USAGE")
    val latestStudyPlanTasks: Flow<List<StudyPlanTaskEntity>> =
        latestStudyPlan.flatMapLatest { plan ->
            if (plan == null) flowOf(emptyList()) else dao.observeTasksForPlan(plan.id)
        }

    val subjectProgressSummaries: Flow<List<SubjectProgressSummary>> =
        questionMastery.map { masteryList ->
            val byId = masteryList.associateBy { it.questionId }
            MathSubject.entries.map { subject ->
                val subjectQuestions = MathCurriculumRepository.questionsFor(subject, null)
                val matched = subjectQuestions.mapNotNull { byId[it.id] }
                val totalAttempts = matched.sumOf { it.attempts }
                val totalCorrect = matched.sumOf { it.correctCount }
                val mastered = matched.count { it.lastCorrect }
                val accuracy = if (totalAttempts > 0) ((totalCorrect * 100f) / totalAttempts).toInt() else 0
                SubjectProgressSummary(
                    subject = subject,
                    totalQuestionsAvailable = subjectQuestions.size,
                    attemptedCount = matched.size,
                    masteredCount = mastered,
                    accuracyPercent = accuracy
                )
            }
        }

    val overallStats: Flow<OverallStudyStats> =
        combine(quizAttempts, questionMastery) { attempts, mastery ->
            val totalQuizzes = attempts.size
            val totalAttemptedQuestions = mastery.sumOf { it.attempts }
            val totalCorrectAnswers = mastery.sumOf { it.correctCount }
            val masteredQuestions = mastery.count { it.lastCorrect }
            val accuracy = if (totalAttemptedQuestions > 0) {
                ((totalCorrectAnswers * 100f) / totalAttemptedQuestions).toInt()
            } else 0
            OverallStudyStats(
                completedQuizzes = totalQuizzes,
                masteredQuestions = masteredQuestions,
                totalQuestionsInBank = MathCurriculumRepository.allQuestions.size,
                overallAccuracyPercent = accuracy
            )
        }

    suspend fun recordQuestionResult(questionId: String, subject: MathSubject, isCorrect: Boolean) {
        val existing = dao.getQuestionMastery(questionId)
        val updated = if (existing == null) {
            QuestionMasteryEntity(
                questionId = questionId,
                subjectId = subject.id,
                attempts = 1,
                correctCount = if (isCorrect) 1 else 0,
                lastCorrect = isCorrect
            )
        } else {
            existing.copy(
                attempts = existing.attempts + 1,
                correctCount = existing.correctCount + if (isCorrect) 1 else 0,
                lastCorrect = isCorrect,
                updatedAt = System.currentTimeMillis()
            )
        }
        dao.upsertQuestionMastery(updated)
    }

    suspend fun recordQuizAttempt(
        subject: MathSubject?,
        difficulty: Difficulty?,
        score: Int,
        totalQuestions: Int,
        durationSeconds: Int
    ) {
        dao.insertQuizAttempt(
            QuizAttemptEntity(
                subjectId = subject?.id ?: "all",
                difficultyName = difficulty?.name ?: "all",
                score = score,
                totalQuestions = totalQuestions,
                durationSeconds = durationSeconds
            )
        )
    }

    suspend fun toggleFormulaBookmark(formulaId: String, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            dao.deleteBookmark(formulaId)
        } else {
            dao.insertBookmark(BookmarkedFormulaEntity(formulaId = formulaId))
        }
    }

    suspend fun saveAiProblem(
        prompt: String,
        subjectTag: String,
        solutionText: String,
        hasImage: Boolean
    ) {
        dao.insertSolvedAiProblem(
            SolvedAiProblemEntity(
                prompt = prompt,
                subjectTag = subjectTag,
                solutionText = solutionText,
                hasImage = hasImage
            )
        )
    }

    suspend fun deleteAiProblem(id: Long) {
        dao.deleteSolvedAiProblem(id)
    }

    suspend fun saveStudyPlan(plan: StudyPlanEntity, tasks: List<StudyPlanTaskEntity>) {
        dao.saveFullStudyPlan(plan, tasks)
    }

    suspend fun setTaskCompleted(taskId: Long, completed: Boolean) {
        dao.updateTaskCompletion(taskId, completed)
    }
}

data class OverallStudyStats(
    val completedQuizzes: Int = 0,
    val masteredQuestions: Int = 0,
    val totalQuestionsInBank: Int = 35,
    val overallAccuracyPercent: Int = 0
)
