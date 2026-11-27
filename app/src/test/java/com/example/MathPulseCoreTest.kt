package com.example

import com.example.audio.MathVoiceNarrator
import com.example.calculator.AngleMode
import com.example.calculator.CalcEvalResult
import com.example.calculator.ScientificCalculatorEngine
import com.example.data.curriculum.MathCurriculumRepository
import com.example.data.curriculum.MathSubject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MathPulseCoreTest {

    @Test
    fun calculator_evaluatesScientificExpressionsCorrectly() {
        val precedence = ScientificCalculatorEngine.evaluate("2 + 3 * 4^2", AngleMode.DEG)
        assertTrue(precedence is CalcEvalResult.Success)
        assertEquals("50", (precedence as CalcEvalResult.Success).formatted)

        val trigDeg = ScientificCalculatorEngine.evaluate("sin(30) + cos(60)", AngleMode.DEG)
        assertTrue(trigDeg is CalcEvalResult.Success)
        assertEquals(1.0, (trigDeg as CalcEvalResult.Success).rawValue, 1e-9)

        val trigRad = ScientificCalculatorEngine.evaluate("cos(π)", AngleMode.RAD)
        assertTrue(trigRad is CalcEvalResult.Success)
        assertEquals(-1.0, (trigRad as CalcEvalResult.Success).rawValue, 1e-9)

        val fact = ScientificCalculatorEngine.evaluate("5!", AngleMode.DEG)
        assertEquals("120", (fact as CalcEvalResult.Success).formatted)

        val implicitMul = ScientificCalculatorEngine.evaluate("3(4+5)", AngleMode.DEG)
        assertEquals("27", (implicitMul as CalcEvalResult.Success).formatted)

        val logs = ScientificCalculatorEngine.evaluate("log(1000) + ln(e)", AngleMode.DEG)
        assertEquals(4.0, (logs as CalcEvalResult.Success).rawValue, 1e-9)

        val divZero = ScientificCalculatorEngine.evaluate("10 / 0", AngleMode.DEG)
        assertTrue(divZero is CalcEvalResult.Error)
    }

    @Test
    fun curriculum_coversAllSubjectsWithValidQuizzesAndFormulas() {
        MathSubject.entries.forEach { subject ->
            val questions = MathCurriculumRepository.questionsFor(subject, null)
            assertTrue("Missing questions for ${subject.title}", questions.isNotEmpty())
            questions.forEach { q ->
                assertEquals(4, q.options.size)
                assertTrue(q.correctIndex in 0..3)
                assertTrue(q.steps.isNotEmpty())
            }

            val walkthroughs = MathCurriculumRepository.walkthroughsFor(subject)
            assertTrue("Missing walkthrough for ${subject.title}", walkthroughs.isNotEmpty())

            val formulas = MathCurriculumRepository.formulasFor(subject)
            assertTrue("Missing formulas for ${subject.title}", formulas.isNotEmpty())
        }
    }

    @Test
    fun voiceNarrator_normalizesMathSymbolsForSpeech() {
        val spoken = MathVoiceNarrator.normalizeMathForSpeech("x² + √9 = 5")
        assertTrue(spoken.contains("squared"))
        assertTrue(spoken.contains("square root of"))
    }
}
