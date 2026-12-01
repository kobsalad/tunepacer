package com.tunepacer.ui.components

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import com.tunepacer.MAX_PACE_SECONDS_PER_MILE
import com.tunepacer.MIN_PACE_SECONDS_PER_MILE

@Composable
fun PaceInput(
    label: String,
    seconds: Int,
    minSeconds: Int = MIN_PACE_SECONDS_PER_MILE,
    maxSeconds: Int = MAX_PACE_SECONDS_PER_MILE,
    onSecondsChange: (Int) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    var digits by remember {
        val total = seconds.coerceAtLeast(0)
        val m = total / 60
        val s = total % 60
        mutableStateOf(if (m == 0 && s == 0) "" else "$m${"%02d".format(s)}".dropWhile { it == '0' })
    }

    var isFocused by remember { mutableStateOf(false) }

    val currentCalculatedSec = remember(digits) {
        paceSecondsForDigits(digits) ?: 0
    }

    LaunchedEffect(seconds) {
        if (!isFocused && seconds != currentCalculatedSec) {
            val total = seconds.coerceAtLeast(0)
            val m = total / 60
            val s = total % 60
            digits = if (m == 0 && s == 0) "" else "$m${"%02d".format(s)}".dropWhile { it == '0' }
        }
    }

    val displayText = if (isFocused) {
        val displayM = if (digits.length > 2) digits.dropLast(2) else "0"
        val displayS = if (digits.length >= 2) digits.takeLast(2) else digits.padStart(2, '0')
        "$displayM:$displayS"
    } else {
        val total = currentCalculatedSec
        val m = total / 60
        val s = total % 60
        "$m:${"%02d".format(s)}"
    }

    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            label,
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = TextFieldValue(
                text = displayText,
                selection = TextRange(displayText.length)
            ),
            onValueChange = { newValue ->
                val cleanDigits = newValue.text.filter { it.isDigit() }

                if (newValue.text.length < displayText.length) {
                    val updatedDigits = if (digits.isNotEmpty()) digits.dropLast(1) else ""
                    digits = updatedDigits
                    paceSecondsForDigits(updatedDigits)?.let { seconds ->
                        if (seconds in minSeconds..maxSeconds) onSecondsChange(seconds)
                    }
                } else if (
                    cleanDigits.length <= 4
                ) {
                    val updatedDigits = cleanDigits.dropWhile { it == '0' }
                    digits = updatedDigits
                    paceSecondsForDigits(updatedDigits)?.let { seconds ->
                        if (seconds in minSeconds..maxSeconds) onSecondsChange(seconds)
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            modifier = Modifier
                .weight(1f)
                .onFocusChanged { focusState ->
                    val wasFocused = isFocused
                    isFocused = focusState.isFocused
                    if (wasFocused && !focusState.isFocused) {
                        val enteredSeconds = paceSecondsForDigits(digits)
                        val total = enteredSeconds ?: seconds
                        val normalizedSeconds = total.coerceIn(minSeconds, maxSeconds)
                        digits = normalizedSeconds.toPaceDigits()
                        onSecondsChange(normalizedSeconds)
                        if (enteredSeconds != null && normalizedSeconds != enteredSeconds) {
                            Toast.makeText(
                                context,
                                "Pace must be between ${minSeconds.toPaceString()} and ${maxSeconds.toPaceString()} per mile.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
        )
    }
}

private fun paceSecondsForDigits(digits: String): Int? {
    val minutes = if (digits.length > 2) digits.dropLast(2).toIntOrNull() ?: return null else 0
    val seconds = if (digits.length >= 2) {
        digits.takeLast(2).toIntOrNull() ?: return null
    } else {
        digits.toIntOrNull() ?: 0
    }
    return minutes * 60 + seconds
}

private fun Int.toPaceDigits(): String {
    val minutes = this / 60
    val seconds = this % 60
    return if (minutes == 0 && seconds == 0) "" else "$minutes${"%02d".format(seconds)}".dropWhile { it == '0' }
}

private fun Int.toPaceString(): String = "%d:%02d".format(this / 60, this % 60)

@Composable
fun NumericInput(
    label: String?,
    value: String,
    defaultValue: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isDecimal: Boolean = false,
    quantityLabel: String? = label,
    minValue: Float? = null,
    maxValue: Float? = null,
    minIntegerValue: Int? = null,
    maxIntegerValue: Int? = null
) {
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    var textValue by remember { mutableStateOf(TextFieldValue(value)) }
    var isFocused by remember { mutableStateOf(false) }

    LaunchedEffect(value, isFocused) {
        if (!isFocused && value != textValue.text) {
            textValue = TextFieldValue(value, selection = TextRange(value.length))
        }
    }

    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth()
    ) {
        if (label != null) {
            Text(
                label,
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = textValue,
            onValueChange = { input ->
                var hasDecimal = false
                val filtered = buildString {
                    input.text.forEach { ch ->
                        if (ch.isDigit()) {
                            append(ch)
                        } else if (isDecimal && ch == '.' && !hasDecimal) {
                            hasDecimal = true
                            append(ch)
                        }
                    }
                }
                val cursor = input.text.take(input.selection.start).count { ch ->
                    ch.isDigit() || (isDecimal && ch == '.')
                }.coerceAtMost(filtered.length)
                textValue = TextFieldValue(filtered, selection = TextRange(cursor))

                if (isDecimal) {
                    filtered.toFloatOrNull()?.let { parsed ->
                        if (
                            parsed.isFinite() &&
                            parsed > 0f &&
                            (minValue == null || parsed >= minValue) &&
                            (maxValue == null || parsed <= maxValue)
                        ) {
                            onValueChange(filtered)
                        }
                    }
                } else {
                    filtered.toIntOrNull()?.let { parsed ->
                        if (
                            parsed > 0 &&
                            (minIntegerValue == null || parsed >= minIntegerValue) &&
                            (maxIntegerValue == null || parsed <= maxIntegerValue)
                        ) {
                            onValueChange(filtered)
                        }
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isDecimal) KeyboardType.Decimal else KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            modifier = Modifier
                .then(if (label == null) Modifier.fillMaxWidth() else Modifier.weight(1f))
                .onFocusChanged { focusState ->
                    isFocused = focusState.isFocused
                    if (!focusState.isFocused) {
                        if (isDecimal) {
                            val parsed = textValue.text.toFloatOrNull()
                            val correctedValue = parsed?.takeIf { it.isFinite() }?.let {
                                when {
                                    minValue != null && it < minValue -> minValue
                                    maxValue != null && it > maxValue -> maxValue
                                    it <= 0f && minValue == null -> null
                                    else -> it
                                }
                            }
                            val normalized = correctedValue?.toString()
                                ?: if (parsed == null || !parsed.isFinite() || parsed <= 0f) defaultValue else null
                            if (normalized != null) {
                                textValue = TextFieldValue(normalized)
                                onValueChange(normalized)
                                if (parsed != null && parsed.isFinite() && correctedValue != null && correctedValue != parsed) {
                                    Toast.makeText(
                                        context,
                                        "${quantityLabel ?: "Value"} must be between ${minValue?.formatLimit() ?: "any"} and ${maxValue?.formatLimit() ?: "any"}.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        } else {
                            val parsed = textValue.text.toIntOrNull()
                            val correctedValue = parsed?.let {
                                when {
                                    minIntegerValue != null && it < minIntegerValue -> minIntegerValue
                                    maxIntegerValue != null && it > maxIntegerValue -> maxIntegerValue
                                    it <= 0 && minIntegerValue == null -> null
                                    else -> it
                                }
                            }
                            val normalized = correctedValue?.toString()
                                ?: if (parsed == null || parsed <= 0) defaultValue else null
                            if (normalized != null) {
                                textValue = TextFieldValue(normalized)
                                onValueChange(normalized)
                                if (parsed != null && correctedValue != null && correctedValue != parsed) {
                                    Toast.makeText(
                                        context,
                                        "${quantityLabel ?: "Value"} must be between ${minIntegerValue ?: "any"} and ${maxIntegerValue ?: "any"}.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    }
                }
        )
    }

}

private fun Float.formatLimit(): String =
    if (this % 1f == 0f) toInt().toString() else toString()
