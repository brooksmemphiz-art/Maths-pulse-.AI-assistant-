package com.example.data.curriculum

object MathCurriculumRepository {
    val allQuestions: List<QuizQuestion> by lazy {
        quizzesPart1 + quizzesPart2
    }

    val allWalkthroughs: List<TopicWalkthrough> by lazy {
        offlineWalkthroughs
    }

    val allFormulas: List<FormulaEntry> by lazy {
        offlineFormulas
    }

    fun questionsFor(subject: MathSubject?, difficulty: Difficulty?): List<QuizQuestion> {
        return allQuestions.filter { q ->
            (subject == null || q.subject == subject) &&
                (difficulty == null || q.difficulty == difficulty)
        }
    }

    fun walkthroughsFor(subject: MathSubject): List<TopicWalkthrough> =
        allWalkthroughs.filter { it.subject == subject }

    fun formulasFor(subject: MathSubject?): List<FormulaEntry> =
        if (subject == null) allFormulas else allFormulas.filter { it.subject == subject }
}
