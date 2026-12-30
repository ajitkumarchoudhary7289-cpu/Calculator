package com.example.domain

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

sealed class EvalResult {
    data class Success(val value: Double, val formatted: String) : EvalResult()
    data class Error(val message: String) : EvalResult()
}

object ExpressionEvaluator {

    fun evaluate(rawExpression: String, useDegrees: Boolean = true): EvalResult {
        val cleaned = normalize(rawExpression)
        if (cleaned.isBlank()) return EvalResult.Error("Enter an expression")

        val balanced = autoCloseBrackets(cleaned)
        return try {
            val parser = Parser(balanced, useDegrees)
            val result = parser.parse()
            if (result.isNaN()) {
                EvalResult.Error("Math error")
            } else if (result.isInfinite()) {
                EvalResult.Error("Cannot divide by zero")
            } else {
                val snapped = snapNearZero(result)
                EvalResult.Success(snapped, formatResult(snapped))
            }
        } catch (e: ArithmeticException) {
            EvalResult.Error(e.message ?: "Math error")
        } catch (e: IllegalArgumentException) {
            EvalResult.Error(e.message ?: "Invalid expression")
        } catch (_: Exception) {
            EvalResult.Error("Invalid expression")
        }
    }

    fun normalize(raw: String): String {
        return raw
            .replace(" ", "")
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("–", "-")
            .replace("sin⁻¹", "asin")
            .replace("cos⁻¹", "acos")
            .replace("tan⁻¹", "atan")
            .replace("√", "sqrt")
            .replace("∛", "cbrt")
    }

    fun autoCloseBrackets(expr: String): String {
        val open = expr.count { it == '(' }
        val close = expr.count { it == ')' }
        return if (open > close) expr + ")".repeat(open - close) else expr
    }

    private fun snapNearZero(v: Double): Double {
        return if (abs(v) < 1e-12) 0.0 else v
    }

    fun formatResult(value: Double): String {
        if (value.isNaN()) return "Error"
        if (value.isInfinite()) return "∞"
        if (value == 0.0) return "0"

        val absVal = abs(value)
        if (absVal >= 1e15 || (absVal > 0 && absVal < 1e-10)) {
            return String.format(java.util.Locale.US, "%.8E", value)
                .replace(Regex("0+E"), "E")
                .replace(".E", "E")
        }

        val roundedInt = value.roundToLong()
        if (absVal < 1e14 && abs(value - roundedInt) < 1e-11) {
            return roundedInt.toString()
        }

        return try {
            BigDecimal.valueOf(value)
                .setScale(10, RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString()
        } catch (_: Exception) {
            value.toString()
        }
    }

    fun factorial(n: Double): Double {
        if (n < 0 || n.isNaN() || n.isInfinite()) {
            throw ArithmeticException("Invalid factorial")
        }
        val rounded = n.roundToLong()
        if (abs(n - rounded) > 1e-9) {
            throw ArithmeticException("Factorial needs integer")
        }
        if (rounded > 170L) {
            throw ArithmeticException("Overflow")
        }
        var acc = 1.0
        for (i in 2L..rounded) {
            acc *= i.toDouble()
        }
        return acc
    }

    private class Parser(private val input: String, private val useDegrees: Boolean) {
        private var pos = 0

        private fun peek(): Char? = if (pos < input.length) input[pos] else null

        private fun consume(): Char = input[pos++]

        private fun match(expected: Char): Boolean {
            if (peek() == expected) {
                pos++
                return true
            }
            return false
        }

        fun parse(): Double {
            val value = parseExpression()
            if (pos < input.length) {
                throw IllegalArgumentException("Unexpected token '${input[pos]}'")
            }
            return value
        }

        // expression = term (('+' | '-') term)*
        private fun parseExpression(): Double {
            var value = parseTerm()
            while (true) {
                when (peek()) {
                    '+' -> {
                        consume()
                        value += parseTerm()
                    }
                    '-' -> {
                        consume()
                        value -= parseTerm()
                    }
                    else -> return value
                }
            }
        }

        // term = unary (('*' | '/' | implicit-mul) unary)*
        private fun parseTerm(): Double {
            var value = parseUnary()
            while (true) {
                val ch = peek()
                when {
                    ch == '*' -> {
                        consume()
                        value *= parseUnary()
                    }
                    ch == '/' -> {
                        consume()
                        val denom = parseUnary()
                        if (abs(denom) == 0.0) {
                            throw ArithmeticException("Cannot divide by zero")
                        }
                        value /= denom
                    }
                    ch == '(' || ch == 'π' || (ch != null && ch.isLetter()) -> {
                        value *= parseUnary()
                    }
                    else -> return value
                }
            }
        }

        // unary = ('+' | '-') unary | power
        private fun parseUnary(): Double {
            return when (peek()) {
                '+' -> {
                    consume()
                    parseUnary()
                }
                '-' -> {
                    consume()
                    -parseUnary()
                }
                else -> parsePower()
            }
        }

        // power = postfix ('^' unary)?
        private fun parsePower(): Double {
            val base = parsePostfix()
            return if (match('^')) {
                val expVal = parseUnary()
                val res = base.pow(expVal)
                if (res.isNaN()) throw ArithmeticException("Invalid power")
                res
            } else {
                base
            }
        }

        // postfix = primary ('!' | '%')*
        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (true) {
                when (peek()) {
                    '!' -> {
                        consume()
                        value = factorial(value)
                    }
                    '%' -> {
                        consume()
                        value /= 100.0
                    }
                    else -> return value
                }
            }
        }

        // primary = number | constant | function '(' expr ')' | '(' expr ')'
        private fun parsePrimary(): Double {
            val ch = peek() ?: throw IllegalArgumentException("Incomplete expression")

            if (ch == '(') {
                consume()
                val inner = parseExpression()
                if (!match(')')) {
                    throw IllegalArgumentException("Missing closing bracket")
                }
                return inner
            }

            if (ch == 'π') {
                consume()
                return PI
            }

            if (ch.isDigit() || ch == '.') {
                return parseNumber()
            }

            if (ch.isLetter()) {
                val ident = parseIdentifier()
                if (ident == "e") return Math.E
                if (ident == "pi") return PI
                return applyFunction(ident)
            }

            throw IllegalArgumentException("Unexpected '$ch'")
        }

        private fun parseNumber(): Double {
            val start = pos
            var dotCount = 0
            while (pos < input.length) {
                val c = input[pos]
                if (c.isDigit()) {
                    pos++
                } else if (c == '.' && dotCount == 0) {
                    dotCount++
                    pos++
                } else if ((c == 'E' || c == 'e') && pos + 1 < input.length &&
                    (input[pos + 1].isDigit() || input[pos + 1] == '+' || input[pos + 1] == '-')
                ) {
                    // Only treat 'e' as scientific notation if not followed by letter
                    if (c == 'e' && pos + 1 < input.length && input[pos + 1].isLetter()) break
                    pos++
                    if (input[pos] == '+' || input[pos] == '-') pos++
                } else {
                    break
                }
            }
            val token = input.substring(start, pos)
            if (token == ".") throw IllegalArgumentException("Invalid number")
            return token.toDoubleOrNull() ?: throw IllegalArgumentException("Invalid number '$token'")
        }

        private fun parseIdentifier(): String {
            val start = pos
            while (pos < input.length && input[pos].isLetter()) {
                pos++
            }
            return input.substring(start, pos).lowercase()
        }

        private fun applyFunction(name: String): Double {
            val arg = if (match('(')) {
                val v = parseExpression()
                if (!match(')')) throw IllegalArgumentException("Missing closing bracket")
                v
            } else {
                parseUnary()
            }

            val angleRad = if (useDegrees) Math.toRadians(arg) else arg

            return when (name) {
                "sin" -> {
                    if (useDegrees && abs(arg % 180.0) < 1e-12) 0.0 else sin(angleRad)
                }
                "cos" -> {
                    if (useDegrees && abs((abs(arg) % 180.0) - 90.0) < 1e-12) 0.0 else cos(angleRad)
                }
                "tan" -> {
                    if (useDegrees && abs((abs(arg) % 180.0) - 90.0) < 1e-12) {
                        throw ArithmeticException("Undefined tangent")
                    }
                    val c = cos(angleRad)
                    if (abs(c) < 1e-12) throw ArithmeticException("Undefined tangent")
                    sin(angleRad) / c
                }
                "asin" -> {
                    if (arg < -1.0 || arg > 1.0) throw ArithmeticException("Domain error [-1, 1]")
                    val rad = asin(arg)
                    if (useDegrees) Math.toDegrees(rad) else rad
                }
                "acos" -> {
                    if (arg < -1.0 || arg > 1.0) throw ArithmeticException("Domain error [-1, 1]")
                    val rad = acos(arg)
                    if (useDegrees) Math.toDegrees(rad) else rad
                }
                "atan" -> {
                    val rad = atan(arg)
                    if (useDegrees) Math.toDegrees(rad) else rad
                }
                "log" -> {
                    if (arg <= 0.0) throw ArithmeticException("Log domain error")
                    log10(arg)
                }
                "ln" -> {
                    if (arg <= 0.0) throw ArithmeticException("Ln domain error")
                    ln(arg)
                }
                "sqrt" -> {
                    if (arg < 0.0) throw ArithmeticException("Negative square root")
                    sqrt(arg)
                }
                "cbrt" -> cbrt(arg)
                "abs" -> abs(arg)
                "exp" -> exp(arg)
                else -> throw IllegalArgumentException("Unknown function '$name'")
            }
        }
    }
}
