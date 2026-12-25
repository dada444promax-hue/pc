package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalFluentColors

@Composable
fun CalculatorApp() {
    val fluent = LocalFluentColors.current
    var display by remember { mutableStateOf("0") }
    var expression by remember { mutableStateOf("") }
    var storedValue by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetNext by remember { mutableStateOf(false) }

    fun formatNum(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "Error"
        return if (value % 1.0 == 0.0 && value < 1e12 && value > -1e12) {
            value.toLong().toString()
        } else {
            String.format("%.6f", value).trimEnd('0').trimEnd('.')
        }
    }

    fun calculate(a: Double, b: Double, op: String): Double = when (op) {
        "+" -> a + b
        "−" -> a - b
        "×" -> a * b
        "÷" -> if (b == 0.0) Double.NaN else a / b
        else -> b
    }

    fun onKeyPress(key: String) {
        when (key) {
            "C" -> {
                display = "0"
                expression = ""
                storedValue = null
                pendingOp = null
                resetNext = false
            }
            "⌫" -> {
                display = if (display.length > 1 && !resetNext) display.dropLast(1) else "0"
            }
            "±" -> {
                val v = display.toDoubleOrNull() ?: return
                display = formatNum(-v)
            }
            "%" -> {
                val v = display.toDoubleOrNull() ?: return
                display = formatNum(v / 100.0)
            }
            "+", "−", "×", "÷" -> {
                val cur = display.toDoubleOrNull() ?: 0.0
                if (storedValue != null && pendingOp != null && !resetNext) {
                    val res = calculate(storedValue!!, cur, pendingOp!!)
                    storedValue = res
                    display = formatNum(res)
                } else {
                    storedValue = cur
                }
                pendingOp = key
                expression = "${formatNum(storedValue!!)} $key"
                resetNext = true
            }
            "=" -> {
                val cur = display.toDoubleOrNull() ?: 0.0
                if (storedValue != null && pendingOp != null) {
                    val res = calculate(storedValue!!, cur, pendingOp!!)
                    expression = "${formatNum(storedValue!!)} $pendingOp ${formatNum(cur)} ="
                    display = formatNum(res)
                    storedValue = null
                    pendingOp = null
                    resetNext = true
                }
            }
            "." -> {
                if (resetNext) {
                    display = "0."
                    resetNext = false
                } else if (!display.contains(".")) {
                    display += "."
                }
            }
            else -> {
                display = if (display == "0" || resetNext || display == "Error") {
                    resetNext = false
                    key
                } else {
                    (display + key).take(14)
                }
            }
        }
    }

    val rows = listOf(
        listOf("C", "±", "%", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "−"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "⌫", "=")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Readout
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = expression,
                style = MaterialTheme.typography.labelMedium,
                color = fluent.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = display,
                style = MaterialTheme.typography.displayMedium.copy(fontSize = 32.sp, fontWeight = FontWeight.SemiBold),
                color = fluent.textPrimary,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Keypad
        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                row.forEach { key ->
                    val isEq = key == "="
                    val isOp = key in listOf("+", "−", "×", "÷")
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                when {
                                    isEq -> fluent.accent
                                    isOp -> fluent.cardHover
                                    else -> fluent.cardBg
                                }
                            )
                            .border(1.dp, fluent.border, RoundedCornerShape(8.dp))
                            .clickable { onKeyPress(key) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = key,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                            color = if (isEq) fluent.onAccent else fluent.textPrimary
                        )
                    }
                }
            }
        }
    }
}
