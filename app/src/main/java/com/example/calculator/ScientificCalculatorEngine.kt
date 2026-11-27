package com.example.calculator

import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

enum class AngleMode {
    DEG,
    RAD
}

sealed interface CalcEvalResult {
    data class Success(val formatted: String, val rawValue: Double) : CalcEvalResult
    data class Error(val message: String) : CalcEvalResult
}

object ScientificCalculatorEngine {

    fun evaluate(
        expression: String,
        angleMode: AngleMode,
        lastAns: Double = 0.0
    ): CalcEvalResult {
        val cleaned = expression
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("√(", "sqrt(")
            .replace("√", "sqrt")
            .replace("π", "pi")
            .trim()

        if (cleaned.isEmpty()) {
            return CalcEvalResult.Success("0", 0.0)
        }

        return try {
            val tokens = tokenize(cleaned)
            val parser = Parser(tokens, angleMode, lastAns)
            val result = parser.parseExpression()
            if (!parser.isAtEnd()) {
                return CalcEvalResult.Error("Syntax error")
            }
            if (result.isNaN() || result.isInfinite()) {
                return CalcEvalResult.Error("Math error")
            }
            CalcEvalResult.Success(formatNumber(result), result)
        } catch (e: ArithmeticException) {
            CalcEvalResult.Error(e.message ?: "Math error")
        } catch (e: IllegalArgumentException) {
            CalcEvalResult.Error(e.message ?: "Syntax error")
        } catch (_: Exception) {
            CalcEvalResult.Error("Invalid expression")
        }
    }

    private fun formatNumber(value: Double): String {
        val normalized = if (abs(value) < 1e-12) 0.0 else value
        if (abs(normalized) >= 1e12 || (normalized != 0.0 && abs(normalized) < 1e-7)) {
            return "%.6e".format(normalized).replace("e+0", "e").replace("e+", "e")
        }
        val rounded = BigDecimal(normalized, MathContext(12))
            .stripTrailingZeros()
            .toPlainString()
        return if (rounded == "-0") "0" else rounded
    }

    private sealed interface Token {
        data class Num(val value: Double) : Token
        data class Ident(val name: String) : Token
        data class Op(val symbol: Char) : Token
        data object LParen : Token
        data object RParen : Token
    }

    private fun tokenize(input: String): List<Token> {
        val raw = mutableListOf<Token>()
        var i = 0
        while (i < input.length) {
            val c = input[i]
            when {
                c.isWhitespace() -> i++
                c.isDigit() || c == '.' -> {
                    val start = i
                    var hasDot = c == '.'
                    i++
                    while (i < input.length) {
                        val ch = input[i]
                        if (ch.isDigit()) {
                            i++
                        } else if (ch == '.' && !hasDot) {
                            hasDot = true
                            i++
                        } else {
                            break
                        }
                    }
                    val numStr = input.substring(start, i)
                    val value = numStr.toDoubleOrNull()
                        ?: throw IllegalArgumentException("Invalid number")
                    raw.add(Token.Num(value))
                }
                c.isLetter() -> {
                    val start = i
                    i++
                    while (i < input.length && (input[i].isLetter() || input[i].isDigit())) {
                        i++
                    }
                    raw.add(Token.Ident(input.substring(start, i)))
                }
                c == '(' -> {
                    raw.add(Token.LParen)
                    i++
                }
                c == ')' -> {
                    raw.add(Token.RParen)
                    i++
                }
                c in charArrayOf('+', '-', '*', '/', '^', '%', '!') -> {
                    raw.add(Token.Op(c))
                    i++
                }
                else -> throw IllegalArgumentException("Unexpected symbol: $c")
            }
        }

        // Insert implicit multiplication where appropriate (e.g. 2pi, 3(4), )(, 2sin(30))
        val out = mutableListOf<Token>()
        for (idx in raw.indices) {
            val curr = raw[idx]
            if (idx > 0) {
                val prev = raw[idx - 1]
                val prevEndsValue = prev is Token.Num ||
                    prev is Token.RParen ||
                    (prev is Token.Op && prev.symbol == '!') ||
                    (prev is Token.Ident && isConstant(prev.name))
                val currStartsValue = curr is Token.Num ||
                    curr is Token.LParen ||
                    curr is Token.Ident
                if (prevEndsValue && currStartsValue) {
                    out.add(Token.Op('*'))
                }
            }
            out.add(curr)
        }
        return out
    }

    private fun isConstant(name: String): Boolean {
        val lower = name.lowercase()
        return lower == "pi" || lower == "e" || lower == "ans"
    }

    private class Parser(
        private val tokens: List<Token>,
        private val angleMode: AngleMode,
        private val lastAns: Double
    ) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= tokens.size

        private fun peek(): Token? = tokens.getOrNull(pos)

        private fun consume(): Token = tokens[pos++]

        fun parseExpression(): Double {
            var left = parseTerm()
            while (true) {
                val next = peek()
                if (next is Token.Op && (next.symbol == '+' || next.symbol == '-')) {
                    consume()
                    val right = parseTerm()
                    left = if (next.symbol == '+') left + right else left - right
                } else {
                    break
                }
            }
            return left
        }

        private fun parseTerm(): Double {
            var left = parseUnary()
            while (true) {
                val next = peek()
                if (next is Token.Op && (next.symbol == '*' || next.symbol == '/' || next.symbol == '%')) {
                    consume()
                    val right = parseUnary()
                    left = when (next.symbol) {
                        '*' -> left * right
                        '/' -> {
                            if (right == 0.0) throw ArithmeticException("Division by zero")
                            left / right
                        }
                        '%' -> left % right
                        else -> left
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun parseUnary(): Double {
            val next = peek()
            if (next is Token.Op && (next.symbol == '+' || next.symbol == '-')) {
                consume()
                val value = parseUnary()
                return if (next.symbol == '-') -value else value
            }
            return parsePower()
        }

        private fun parsePower(): Double {
            val base = parsePostfix()
            val next = peek()
            if (next is Token.Op && next.symbol == '^') {
                consume()
                val exponent = parseUnary()
                return base.pow(exponent)
            }
            return base
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (true) {
                val next = peek()
                if (next is Token.Op && next.symbol == '!') {
                    consume()
                    value = factorial(value)
                } else {
                    break
                }
            }
            return value
        }

        private fun parsePrimary(): Double {
            val token = peek() ?: throw IllegalArgumentException("Unexpected end")
            return when (token) {
                is Token.Num -> {
                    consume()
                    token.value
                }
                is Token.LParen -> {
                    consume()
                    val value = parseExpression()
                    val closing = peek()
                    if (closing !is Token.RParen) {
                        throw IllegalArgumentException("Missing ')'")
                    }
                    consume()
                    value
                }
                is Token.Ident -> {
                    consume()
                    val name = token.name.lowercase()
                    when (name) {
                        "pi" -> PI
                        "e" -> kotlin.math.E
                        "ans" -> lastAns
                        else -> {
                            val arg = if (peek() is Token.LParen) {
                                consume()
                                val inside = parseExpression()
                                if (peek() !is Token.RParen) {
                                    throw IllegalArgumentException("Missing ')'")
                                }
                                consume()
                                inside
                            } else {
                                parseUnary()
                            }
                            applyFunction(name, arg)
                        }
                    }
                }
                else -> throw IllegalArgumentException("Unexpected token")
            }
        }

        private fun applyFunction(name: String, x: Double): Double {
            fun toRad(degOrRad: Double): Double =
                if (angleMode == AngleMode.DEG) Math.toRadians(degOrRad) else degOrRad

            fun fromRad(rad: Double): Double =
                if (angleMode == AngleMode.DEG) Math.toDegrees(rad) else rad

            return when (name) {
                "sin" -> sin(toRad(x))
                "cos" -> cos(toRad(x))
                "tan" -> {
                    val rad = toRad(x)
                    if (abs(cos(rad)) < 1e-12) throw ArithmeticException("Undefined tan")
                    tan(rad)
                }
                "asin" -> {
                    if (x < -1.0 || x > 1.0) throw ArithmeticException("Domain error")
                    fromRad(asin(x))
                }
                "acos" -> {
                    if (x < -1.0 || x > 1.0) throw ArithmeticException("Domain error")
                    fromRad(acos(x))
                }
                "atan" -> fromRad(atan(x))
                "sinh" -> sinh(x)
                "cosh" -> cosh(x)
                "tanh" -> tanh(x)
                "ln" -> {
                    if (x <= 0.0) throw ArithmeticException("Domain error")
                    ln(x)
                }
                "log" -> {
                    if (x <= 0.0) throw ArithmeticException("Domain error")
                    log10(x)
                }
                "sqrt" -> {
                    if (x < 0.0) throw ArithmeticException("Domain error")
                    sqrt(x)
                }
                "cbrt" -> cbrt(x)
                "abs" -> abs(x)
                "exp" -> exp(x)
                else -> throw IllegalArgumentException("Unknown function: $name")
            }
        }

        private fun factorial(x: Double): Double {
            if (x < 0 || x > 170 || x % 1.0 != 0.0) {
                throw ArithmeticException("Factorial domain error")
            }
            var acc = 1.0
            for (k in 2..x.toInt()) {
                acc *= k
            }
            return acc
        }
    }
}
