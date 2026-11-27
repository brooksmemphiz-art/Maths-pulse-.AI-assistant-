package com.example.data.curriculum

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.SubjectAlgebraColor
import com.example.ui.theme.SubjectArithmeticColor
import com.example.ui.theme.SubjectCalculusColor
import com.example.ui.theme.SubjectGeometryColor
import com.example.ui.theme.SubjectLinearColor
import com.example.ui.theme.SubjectStatsColor
import com.example.ui.theme.SubjectTrigColor

enum class MathSubject(
    val id: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val symbol: String,
    val accentColor: Color
) {
    ARITHMETIC(
        id = "arithmetic",
        title = "Arithmetic & Number Theory",
        shortTitle = "Arithmetic",
        subtitle = "Primes, ratios, fractions & modular math",
        symbol = "÷",
        accentColor = SubjectArithmeticColor
    ),
    ALGEBRA(
        id = "algebra",
        title = "Algebra",
        shortTitle = "Algebra",
        subtitle = "Quadratics, polynomials, logs & systems",
        symbol = "x²",
        accentColor = SubjectAlgebraColor
    ),
    GEOMETRY(
        id = "geometry",
        title = "Geometry",
        shortTitle = "Geometry",
        subtitle = "Triangles, circles, polygons & 3D volumes",
        symbol = "△",
        accentColor = SubjectGeometryColor
    ),
    TRIGONOMETRY(
        id = "trigonometry",
        title = "Trigonometry",
        shortTitle = "Trig",
        subtitle = "Unit circle, identities & wave laws",
        symbol = "sin",
        accentColor = SubjectTrigColor
    ),
    CALCULUS(
        id = "calculus",
        title = "Calculus",
        shortTitle = "Calculus",
        subtitle = "Limits, derivatives & definite integrals",
        symbol = "∫",
        accentColor = SubjectCalculusColor
    ),
    STATISTICS(
        id = "statistics",
        title = "Statistics & Probability",
        shortTitle = "Stats",
        subtitle = "Distributions, combinatorics & Bayes",
        symbol = "σ",
        accentColor = SubjectStatsColor
    ),
    LINEAR_ALGEBRA(
        id = "linear_algebra",
        title = "Linear Algebra",
        shortTitle = "Linear Alg",
        subtitle = "Matrices, determinants, vectors & eigen",
        symbol = "[A]",
        accentColor = SubjectLinearColor
    );

    companion object {
        fun fromId(id: String): MathSubject =
            entries.firstOrNull { it.id == id } ?: ALGEBRA
    }
}

enum class Difficulty(val label: String) {
    EASY("Foundation"),
    MEDIUM("Intermediate"),
    HARD("Challenge")
}

data class SolutionStep(
    val stepNumber: Int,
    val title: String,
    val expression: String,
    val explanation: String
)

data class QuizQuestion(
    val id: String,
    val subject: MathSubject,
    val difficulty: Difficulty,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val steps: List<SolutionStep>,
    val keyTakeaway: String
)

data class TopicWalkthrough(
    val id: String,
    val subject: MathSubject,
    val title: String,
    val problemStatement: String,
    val difficulty: Difficulty,
    val steps: List<SolutionStep>,
    val summaryTip: String
)

data class FormulaEntry(
    val id: String,
    val subject: MathSubject,
    val name: String,
    val formula: String,
    val variablesNote: String,
    val whenToUse: String,
    val workedExample: String
)

data class SubjectProgressSummary(
    val subject: MathSubject,
    val totalQuestionsAvailable: Int,
    val attemptedCount: Int,
    val masteredCount: Int,
    val accuracyPercent: Int
)
