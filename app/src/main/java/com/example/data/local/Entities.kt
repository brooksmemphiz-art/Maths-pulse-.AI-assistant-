package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: String, // "all" or MathSubject.id
    val difficultyName: String, // "all" or Difficulty.name
    val score: Int,
    val totalQuestions: Int,
    val durationSeconds: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "question_mastery")
data class QuestionMasteryEntity(
    @PrimaryKey val questionId: String,
    val subjectId: String,
    val attempts: Int,
    val correctCount: Int,
    val lastCorrect: Boolean,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarked_formulas")
data class BookmarkedFormulaEntity(
    @PrimaryKey val formulaId: String,
    val bookmarkedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "solved_ai_problems")
data class SolvedAiProblemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val prompt: String,
    val subjectTag: String,
    val solutionText: String,
    val hasImage: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_plans")
data class StudyPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val summary: String,
    val focusSubject: String,
    val weeklyGoalMinutes: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_plan_tasks")
data class StudyPlanTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: Long,
    val dayLabel: String,
    val subjectName: String,
    val taskTitle: String,
    val description: String,
    val estimatedMinutes: Int,
    val isCompleted: Boolean = false
)
