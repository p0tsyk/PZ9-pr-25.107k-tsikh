package com.example.pz9_pr_25107k_tsikh

import com.example.pz9_pr_25107k_tsikh.calculator.CalculatorEngine
import com.example.pz9_pr_25107k_tsikh.calculator.CalculatorError
import com.example.pz9_pr_25107k_tsikh.calculator.CalculatorOperation
import com.example.pz9_pr_25107k_tsikh.calculator.CalculatorState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExampleUnitTest {

    private fun type(
        digits: String,
        start: CalculatorState = CalculatorState()
    ): CalculatorState =
        digits.fold(start) { state, digit -> CalculatorEngine.inputDigit(state, digit.toString()) }

    @Test
    fun additionWorks() {
        var state = type("12")
        state = CalculatorEngine.selectOperation(state, CalculatorOperation.ADD)
        state = type("7", state)
        state = CalculatorEngine.calculate(state)

        assertEquals("19", state.display)
        assertEquals("12 + 7 =", state.expression)
        assertNull(state.error)
    }

    @Test
    fun subtractionMultiplicationAndDivisionWork() {
        assertEquals("5", calculate("12", CalculatorOperation.SUBTRACT, "7").display)
        assertEquals("84", calculate("12", CalculatorOperation.MULTIPLY, "7").display)
        assertEquals("4", calculate("12", CalculatorOperation.DIVIDE, "3").display)
    }

    @Test
    fun divisionByZeroShowsError() {
        val state = calculate("12", CalculatorOperation.DIVIDE, "0")
        assertEquals(CalculatorError.DIVISION_BY_ZERO, state.error)
    }

    @Test
    fun decimalAndFloatingPointArtifactsAreHandled() {
        val state = calculate("0.1", CalculatorOperation.ADD, "0.2")
        assertEquals("0.3", state.display)
    }

    @Test
    fun percentWithoutOperationDividesByHundred() {
        val state = CalculatorEngine.percent(type("50"))
        assertEquals("0.5", state.display)
    }

    @Test
    fun percentWithAdditionUsesFirstOperand() {
        var state = type("200")
        state = CalculatorEngine.selectOperation(state, CalculatorOperation.ADD)
        state = type("10", state)
        state = CalculatorEngine.percent(state)

        assertEquals("220", state.display)
        assertEquals("200 + 10% =", state.expression)
    }

    @Test
    fun chainedOperationsUseIntermediateResult() {
        var state = type("2")
        state = CalculatorEngine.selectOperation(state, CalculatorOperation.ADD)
        state = type("3", state)
        state = CalculatorEngine.selectOperation(state, CalculatorOperation.MULTIPLY)
        state = type("4", state)
        state = CalculatorEngine.calculate(state)

        assertEquals("20", state.display)
    }

    @Test
    fun backspaceAndClearWork() {
        var state = type("123")
        state = CalculatorEngine.backspace(state)
        assertEquals("12", state.display)

        state = CalculatorEngine.clear(state)
        assertEquals("0", state.display)
        assertEquals("", state.expression)
        assertNull(state.error)
    }

    @Test
    fun enteringDigitsAfterErrorStartsNewCalculation() {
        var state = calculate("12", CalculatorOperation.DIVIDE, "0")
        state = CalculatorEngine.inputDigit(state, "5")
        assertEquals("5", state.display)
        assertNull(state.error)
    }

    private fun calculate(
        first: String,
        operation: CalculatorOperation,
        second: String
    ): CalculatorState {
        var state = first.fold(CalculatorState()) { s, digit ->
            CalculatorEngine.inputDigit(s, digit.toString())
        }
        if (first.contains('.')) {
            state = state.copy(display = first, waitingForOperand = false)
        }
        state = CalculatorEngine.selectOperation(state, operation)
        state = second.fold(state) { s, digit ->
            CalculatorEngine.inputDigit(s, digit.toString())
        }
        if (second.contains('.')) {
            state = state.copy(display = second, waitingForOperand = false)
        }
        return CalculatorEngine.calculate(state)
    }
}
