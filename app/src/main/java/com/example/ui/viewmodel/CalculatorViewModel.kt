package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.calculator.AngleMode
import com.example.calculator.CalcEvalResult
import com.example.calculator.ScientificCalculatorEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CalcHistoryEntry(
    val expression: String,
    val result: String
)

data class CalculatorUiState(
    val expression: String = "",
    val livePreview: String = "0",
    val isError: Boolean = false,
    val angleMode: AngleMode = AngleMode.DEG,
    val isSecondMode: Boolean = false,
    val lastAns: Double = 0.0,
    val lastAnsDisplay: String = "0",
    val history: List<CalcHistoryEntry> = emptyList()
)

class CalculatorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    fun appendToken(token: String) {
        _uiState.update { state ->
            val updated = state.expression + token
            recomputePreview(state.copy(expression = updated))
        }
    }

    fun backspace() {
        _uiState.update { state ->
            if (state.expression.isEmpty()) return@update state
            val expr = state.expression
            val functions = listOf(
                "asin(", "acos(", "atan(", "sinh(", "cosh(", "tanh(",
                "sqrt(", "cbrt(", "sin(", "cos(", "tan(", "log(", "abs(", "exp(", "ln(", "Ans"
            )
            val matchedSuffix = functions.firstOrNull { expr.endsWith(it) }
            val updated = if (matchedSuffix != null) {
                expr.dropLast(matchedSuffix.length)
            } else {
                expr.dropLast(1)
            }
            recomputePreview(state.copy(expression = updated))
        }
    }

    fun clearAll() {
        _uiState.update { state ->
            state.copy(
                expression = "",
                livePreview = "0",
                isError = false
            )
        }
    }

    fun toggleAngleMode() {
        _uiState.update { state ->
            val nextMode = if (state.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
            recomputePreview(state.copy(angleMode = nextMode))
        }
    }

    fun toggleSecondMode() {
        _uiState.update { it.copy(isSecondMode = !it.isSecondMode) }
    }

    fun evaluateAndCommit() {
        val current = _uiState.value
        if (current.expression.isBlank()) return
        when (val result = ScientificCalculatorEngine.evaluate(current.expression, current.angleMode, current.lastAns)) {
            is CalcEvalResult.Success -> {
                val entry = CalcHistoryEntry(current.expression, result.formatted)
                _uiState.value = current.copy(
                    expression = result.formatted,
                    livePreview = result.formatted,
                    isError = false,
                    lastAns = result.rawValue,
                    lastAnsDisplay = result.formatted,
                    history = (listOf(entry) + current.history).take(25)
                )
            }
            is CalcEvalResult.Error -> {
                _uiState.value = current.copy(
                    livePreview = result.message,
                    isError = true
                )
            }
        }
    }

    fun loadFromHistory(entry: CalcHistoryEntry) {
        _uiState.update { state ->
            recomputePreview(state.copy(expression = entry.expression))
        }
    }

    fun clearHistory() {
        _uiState.update { it.copy(history = emptyList()) }
    }

    private fun recomputePreview(state: CalculatorUiState): CalculatorUiState {
        if (state.expression.isBlank()) {
            return state.copy(livePreview = "0", isError = false)
        }
        return when (val result = ScientificCalculatorEngine.evaluate(state.expression, state.angleMode, state.lastAns)) {
            is CalcEvalResult.Success -> state.copy(livePreview = result.formatted, isError = false)
            is CalcEvalResult.Error -> state.copy(livePreview = "...", isError = false)
        }
    }
}
