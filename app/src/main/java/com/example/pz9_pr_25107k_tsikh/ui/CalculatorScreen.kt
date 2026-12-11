package com.example.pz9_pr_25107k_tsikh.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pz9_pr_25107k_tsikh.R
import com.example.pz9_pr_25107k_tsikh.calculator.CalculatorEngine
import com.example.pz9_pr_25107k_tsikh.calculator.CalculatorError
import com.example.pz9_pr_25107k_tsikh.calculator.CalculatorOperation
import com.example.pz9_pr_25107k_tsikh.calculator.CalculatorState
import com.example.pz9_pr_25107k_tsikh.ui.theme.PZ9pr25107ktsikhTheme

private enum class KeyKind { DIGIT, OPERATION, FUNCTION, RESULT }

private data class CalculatorKeyData(
    val text: String,
    val kind: KeyKind = KeyKind.DIGIT,
    val weight: Float = 1f
)

private val keypadRows = listOf(
    listOf(
        CalculatorKeyData("AC", KeyKind.FUNCTION),
        CalculatorKeyData("%", KeyKind.FUNCTION),
        CalculatorKeyData("⌫", KeyKind.FUNCTION),
        CalculatorKeyData("÷", KeyKind.OPERATION)
    ),
    listOf(
        CalculatorKeyData("7"),
        CalculatorKeyData("8"),
        CalculatorKeyData("9"),
        CalculatorKeyData("×", KeyKind.OPERATION)
    ),
    listOf(
        CalculatorKeyData("4"),
        CalculatorKeyData("5"),
        CalculatorKeyData("6"),
        CalculatorKeyData("−", KeyKind.OPERATION)
    ),
    listOf(
        CalculatorKeyData("1"),
        CalculatorKeyData("2"),
        CalculatorKeyData("3"),
        CalculatorKeyData("+", KeyKind.OPERATION)
    ),
    listOf(
        CalculatorKeyData("0", weight = 2f),
        CalculatorKeyData("."),
        CalculatorKeyData("=", KeyKind.RESULT)
    )
)

/** Экран калькулятора. Состояние создаётся здесь и меняется по нажатиям. */
@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
    var state by remember { mutableStateOf(CalculatorState()) }

    CalculatorContent(
        state = state,
        onKeyClick = { key -> state = handleKeyClick(key, state) },
        modifier = modifier
    )
}

@Composable
private fun CalculatorContent(
    state: CalculatorState,
    onKeyClick: (CalculatorKeyData) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.screen_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(R.string.lab_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = stringResource(R.string.screen_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.weight(1f))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = state.expression,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = state.display,
                style = MaterialTheme.typography.displayLarge,
                fontSize = if (state.display.length > 9) 40.sp else 56.sp,
                fontWeight = FontWeight.Light,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            val errorText = when (state.error) {
                CalculatorError.DIVISION_BY_ZERO ->
                    stringResource(R.string.error_division_by_zero)

                CalculatorError.INVALID_INPUT ->
                    stringResource(R.string.error_invalid_input)

                CalculatorError.OVERFLOW ->
                    stringResource(R.string.error_overflow)

                null -> null
            }
            if (errorText != null) {
                Text(
                    text = errorText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        keypadRows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { key ->
                    CalculatorButton(
                        key = key,
                        onClick = { onKeyClick(key) },
                        modifier = Modifier.weight(key.weight)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun CalculatorButton(
    key: CalculatorKeyData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = when (key.kind) {
        KeyKind.DIGIT -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        )

        KeyKind.FUNCTION -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary
        )

        KeyKind.OPERATION, KeyKind.RESULT -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    }

    Button(
        onClick = onClick,
        modifier = modifier.height(66.dp),
        shape = if (key.kind == KeyKind.DIGIT) RoundedCornerShape(28.dp) else CircleShape,
        colors = colors
    ) {
        Text(
            text = key.text,
            fontSize = 28.sp,
            fontWeight = FontWeight.Normal
        )
    }
}

private fun handleKeyClick(
    key: CalculatorKeyData,
    state: CalculatorState
): CalculatorState = when (key.text) {
    "AC" -> CalculatorEngine.clear(state)
    "⌫" -> CalculatorEngine.backspace(state)
    "%" -> CalculatorEngine.percent(state)
    "=" -> CalculatorEngine.calculate(state)
    "." -> CalculatorEngine.inputDecimal(state)
    else -> CalculatorOperation.fromSymbol(key.text)?.let {
        CalculatorEngine.selectOperation(state, it)
    } ?: CalculatorEngine.inputDigit(state, key.text)
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CalculatorScreenPreview() {
    PZ9pr25107ktsikhTheme {
        CalculatorScreen()
    }
}
