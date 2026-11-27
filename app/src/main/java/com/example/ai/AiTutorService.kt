package com.example.ai

import android.graphics.Bitmap
import com.example.data.curriculum.SubjectProgressSummary
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapNotNull
import org.json.JSONObject

data class GeneratedStudyPlanTask(
    val dayLabel: String,
    val subjectName: String,
    val taskTitle: String,
    val description: String,
    val estimatedMinutes: Int
)

data class GeneratedStudyPlan(
    val title: String,
    val summary: String,
    val focusSubject: String,
    val weeklyGoalMinutes: Int,
    val tasks: List<GeneratedStudyPlanTask>
)

class AiTutorService {

    private val solverModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    "You are MathPulse AI Tutor, a clear, encouraging academic tutor for students across all subjects " +
                        "(Mathematics, Physics, Chemistry, Biology, Computer Science, Economics, History, Literature). " +
                        "When solving a problem, structure your response cleanly with:\n" +
                        "1. Subject & Key Concept\n" +
                        "2. Step-by-Step Solution (numbered clear steps showing formulas and substitutions)\n" +
                        "3. Final Answer\n" +
                        "4. Quick Tip to avoid common mistakes.\n" +
                        "Keep explanations crisp, easy to read aloud, and mathematically rigorous."
                )
            }
        )
    }

    private val studyPlanSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short motivational study plan title"),
            "summary" to Schema.string(description = "2-sentence overview tailored to the student's current scores"),
            "focusSubject" to Schema.string(description = "Primary math subject needing the most attention"),
            "weeklyGoalMinutes" to Schema.integer(description = "Total recommended study minutes for the week"),
            "tasks" to Schema.array(
                description = "5 to 7 actionable study tasks ordered by priority",
                items = Schema.obj(
                    properties = mapOf(
                        "dayLabel" to Schema.string(description = "Day label e.g. Day 1, Day 2"),
                        "subjectName" to Schema.string(description = "Math subject name"),
                        "taskTitle" to Schema.string(description = "Concise actionable task title"),
                        "description" to Schema.string(description = "Specific drills, formulas to review, and practice goal"),
                        "estimatedMinutes" to Schema.integer(description = "Recommended minutes for this task")
                    )
                )
            )
        )
    )

    private val studyPlanModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = studyPlanSchema
            }
        )
    }

    fun solveQuestionStream(prompt: String, bitmap: Bitmap?): Flow<String> {
        val inputContent = content {
            if (bitmap != null) {
                image(bitmap)
            }
            val effectivePrompt = prompt.ifBlank {
                "Read the question in this image carefully across whatever subject it belongs to, and provide a clear step-by-step solution and final answer."
            }
            text(effectivePrompt)
        }
        return solverModel.generateContentStream(inputContent).mapNotNull { chunk ->
            chunk.text
        }
    }

    suspend fun generateCustomStudyPlan(
        summaries: List<SubjectProgressSummary>,
        overallAccuracy: Int,
        completedQuizzes: Int,
        studentGoal: String
    ): GeneratedStudyPlan {
        val performanceReport = summaries.joinToString(separator = "\n") { s ->
            "- ${s.subject.title}: ${s.masteredCount}/${s.totalQuestionsAvailable} mastered, " +
                "${s.attemptedCount} attempted, ${s.accuracyPercent}% accuracy"
        }
        val prompt = """
            Create a personalized 5-day mathematics study plan for a student based on their offline quiz performance.

            Overall Stats:
            - Completed Quizzes: $completedQuizzes
            - Overall Accuracy: $overallAccuracy%
            - Student Goal / Focus Note: ${studentGoal.ifBlank { "Build balanced mastery across weak topics" }}

            Per-Subject Performance:
            $performanceReport

            Prioritize subjects with lower accuracy or zero attempts while maintaining momentum in stronger subjects.
            Provide 5 concrete daily tasks with realistic study times (15 to 45 minutes each).
        """.trimIndent()

        val response = studyPlanModel.generateContent(prompt)
        val rawJson = response.text
            ?: throw IllegalStateException("AI returned an empty study plan.")

        val json = JSONObject(rawJson)
        val tasksArray = json.getJSONArray("tasks")
        val tasks = (0 until tasksArray.length()).map { i ->
            val obj = tasksArray.getJSONObject(i)
            GeneratedStudyPlanTask(
                dayLabel = obj.getString("dayLabel"),
                subjectName = obj.getString("subjectName"),
                taskTitle = obj.getString("taskTitle"),
                description = obj.getString("description"),
                estimatedMinutes = obj.optInt("estimatedMinutes", 25)
            )
        }
        return GeneratedStudyPlan(
            title = json.getString("title"),
            summary = json.getString("summary"),
            focusSubject = json.getString("focusSubject"),
            weeklyGoalMinutes = json.optInt("weeklyGoalMinutes", 150),
            tasks = tasks
        )
    }
}
