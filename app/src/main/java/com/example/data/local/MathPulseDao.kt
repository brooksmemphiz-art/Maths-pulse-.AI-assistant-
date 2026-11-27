package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface MathPulseDao {
    @Query("SELECT * FROM quiz_attempts ORDER BY timestamp DESC")
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(attempt: QuizAttemptEntity): Long

    @Query("SELECT * FROM question_mastery")
    fun observeQuestionMastery(): Flow<List<QuestionMasteryEntity>>

    @Query("SELECT * FROM question_mastery WHERE questionId = :questionId LIMIT 1")
    suspend fun getQuestionMastery(questionId: String): QuestionMasteryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuestionMastery(entity: QuestionMasteryEntity)

    @Query("SELECT formulaId FROM bookmarked_formulas")
    fun observeBookmarkedFormulaIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(entity: BookmarkedFormulaEntity)

    @Query("DELETE FROM bookmarked_formulas WHERE formulaId = :formulaId")
    suspend fun deleteBookmark(formulaId: String)

    @Query("SELECT * FROM solved_ai_problems ORDER BY createdAt DESC LIMIT 30")
    fun observeSolvedAiProblems(): Flow<List<SolvedAiProblemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSolvedAiProblem(entity: SolvedAiProblemEntity): Long

    @Query("DELETE FROM solved_ai_problems WHERE id = :id")
    suspend fun deleteSolvedAiProblem(id: Long)

    @Query("SELECT * FROM study_plans ORDER BY createdAt DESC LIMIT 1")
    fun observeLatestStudyPlan(): Flow<StudyPlanEntity?>

    @Query("SELECT * FROM study_plan_tasks WHERE planId = :planId ORDER BY id ASC")
    fun observeTasksForPlan(planId: Long): Flow<List<StudyPlanTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyPlan(plan: StudyPlanEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyPlanTasks(tasks: List<StudyPlanTaskEntity>)

    @Query("UPDATE study_plan_tasks SET isCompleted = :completed WHERE id = :taskId")
    suspend fun updateTaskCompletion(taskId: Long, completed: Boolean)

    @Transaction
    suspend fun saveFullStudyPlan(plan: StudyPlanEntity, tasks: List<StudyPlanTaskEntity>) {
        val planId = insertStudyPlan(plan)
        insertStudyPlanTasks(tasks.map { it.copy(planId = planId) })
    }
}
