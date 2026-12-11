package com.example.pz9_pr_25107k_tsikh.calculator

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.abs

/** Арифметические операции калькулятора. */
enum class CalculatorOperation(val symbol: String) {
    ADD("+"),
    SUBTRACT("−"),
    MULTIPLY("×"),
    DIVIDE("÷");

    fun apply(left: Double, right: Double): Double = when (this) {
        ADD -> left + right
        SUBTRACT -> left - right
        MULTIPLY -> left * right
        DIVIDE -> left / right
    }

    companion object {
        fun fromSymbol(symbol: String): CalculatorOperation? =
            entries.firstOrNull { it.symbol == symbol }
    }
}

/** Ошибки, которые показывает калькулятор. */
enum class CalculatorError {
    DIVISION_BY_ZERO,
    INVALID_INPUT,
    OVERFLOW
}

/** Полное состояние калькулятора: экран, выражение, операнды и ошибка. */
data class CalculatorState(
    val display: String = "0",
    val expression: String = "",
    val firstOperand: Double? = null,
    val operation: CalculatorOperation? = null,
    val waitingForOperand: Boolean = true,
    val error: CalculatorError? = null
)

/**
 * Логика калькулятора без ссылок на UI — её удобно проверять юнит-тестами.
 * Реализованы четыре стандартные операции, проценты, очистка, удаление
 * последнего символа и обработка ошибок.
 */
object CalculatorEngine {

    private const val MAX_DIGITS = 12
    private const val MAX_VALUE = 1e15

    /** Число без «хвостов» вида 0.30000000000000004. */
    fun formatNumber(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "0"
        if (abs(value) >= MAX_VALUE) return "0"

        val plain = BigDecimal.valueOf(value)
            .setScale(10, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString()

        return if (plain.length > MAX_DIGITS + 4) {
            String.format(Locale.US, "%.4E", value)
        } else {
            plain
        }
    }

    fun inputDigit(state: CalculatorState, digit: String): CalculatorState {
        val base = state.withoutError()
        if (digit.length != 1 || digit[0] !in '0'..'9') return base
        if (base.display.replace(".", "").length >= MAX_DIGITS) return base

        val next = if (base.waitingForOperand || base.display == "0") digit else base.display + digit
        return base.copy(display = next, waitingForOperand = false)
    }

    fun inputDecimal(state: CalculatorState): CalculatorState {
        val base = state.withoutError()
        if (base.waitingForOperand) {
            return base.copy(display = "0.", waitingForOperand = false)
        }
        if (base.display.contains('.')) return base
        return base.copy(display = "$base.display.", waitingForOperand = false)
    }

    /** Выбор операции: если операция уже была, вычисляется промежуточный результат. */
    fun selectOperation(state: CalculatorState, operation: CalculatorOperation): CalculatorState {
        val base = state.withoutError()
        val current = base.display.toDoubleOrNull()
            ?: return base.copy(error = CalculatorError.INVALID_INPUT)

        val operand = if (base.operation != null && !base.waitingForOperand) {
            val previous = base.firstOperand ?: current
            applyOperation(base.operation!!, previous, current)
                ?: return errorState(base.operation!!, current)
        } else {
            current
        }

        return base.copy(
            display = formatNumber(operand),
            expression = "${formatNumber(operand)} ${operation.symbol}",
            firstOperand = operand,
            operation = operation,
            waitingForOperand = true,
            error = null
        )
    }

    /** Знак равенства: выполняет отложенную операцию. */
    fun calculate(state: CalculatorState): CalculatorState {
        val operation = state.operation ?: return state
        val first = state.firstOperand ?: return state
        if (state.error != null) return state

        val second = state.display.toDoubleOrNull()
            ?: return state.copy(error = CalculatorError.INVALID_INPUT)

        val result = applyOperation(operation, first, second)
            ?: return errorState(operation, second)

        return state.copy(
            display = formatNumber(result),
            expression = "${formatNumber(first)} ${operation.symbol} ${formatNumber(second)} =",
            firstOperand = null,
            operation = null,
            waitingForOperand = true,
            error = null
        )
    }

    /**
     * Особая функция — проценты.
     * Без операции: 50 % -> 0.5.
     * С операцией: 200 + 10 % -> 220, 200 × 10 % -> 20.
     */
    fun percent(state: CalculatorState): CalculatorState {
        val base = state.withoutError()
        val current = base.display.toDoubleOrNull()
            ?: return base.copy(error = CalculatorError.INVALID_INPUT)

        val operation = base.operation
        val first = base.firstOperand

        if (operation != null && first != null && !base.waitingForOperand) {
            val percentValue = when (operation) {
                CalculatorOperation.ADD, CalculatorOperation.SUBTRACT -> first * current / 100.0
                CalculatorOperation.MULTIPLY, CalculatorOperation.DIVIDE -> current / 100.0
            }
            val result = applyOperation(operation, first, percentValue)
                ?: return errorState(operation, percentValue)

            return base.copy(
                display = formatNumber(result),
                expression = "${formatNumber(first)} ${operation.symbol} ${formatNumber(current)}% =",
                firstOperand = null,
                operation = null,
                waitingForOperand = true,
                error = null
            )
        }

        val value = current / 100.0
        return base.copy(
            display = formatNumber(value),
            expression = "${formatNumber(current)}% =",
            waitingForOperand = false,
            error = null
        )
    }

    fun backspace(state: CalculatorState): CalculatorState {
        val base = state.withoutError()
        if (base.waitingForOperand) return base

        val shortened = base.display.dropLast(1)
        return if (shortened.isEmpty() || shortened == "-") {
            base.copy(display = "0", waitingForOperand = true)
        } else {
            base.copy(display = shortened)
        }
    }

    fun clear(state: CalculatorState): CalculatorState = CalculatorState()

    private fun applyOperation(
        operation: CalculatorOperation,
        left: Double,
        right: Double
    ): Double? {
        if (operation == CalculatorOperation.DIVIDE && right == 0.0) return null
        val result = operation.apply(left, right)
        if (result.isNaN() || result.isInfinite() || abs(result) >= MAX_VALUE) return null
        return result
    }

    private fun errorState(operation: CalculatorOperation, right: Double): CalculatorState {
        val error = if (operation == CalculatorOperation.DIVIDE && right == 0.0) {
            CalculatorError.DIVISION_BY_ZERO
        } else {
            CalculatorError.OVERFLOW
        }
        return CalculatorState(error = error)
    }

    private fun CalculatorState.withoutError(): CalculatorState =
        if (error != null) CalculatorState() else this
}
