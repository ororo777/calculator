package com.example.mubarakcalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*
import com.example.mubarakcalculator.ui.theme.MubarakCalculatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MubarakCalculatorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Black
                ) {
                    CalculatorScreen()
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen() {
    var currentValue by remember { mutableStateOf("0") }
    var storedValue by remember { mutableStateOf<Double?>(null) }
    var pendingOperator by remember { mutableStateOf<String?>(null) }
    var isNewInput by remember { mutableStateOf(true) }
    var isDegreeMode by remember { mutableStateOf(true) }
    var is2ndActive by remember { mutableStateOf(false) }

    fun formatResult(value: Double): String {
        if (value.isNaN()) return "Error"
        if (value.isInfinite()) return "Infinity"
        
        return if (value == value.toLong().toDouble()) {
            value.toLong().toString()
        } else {
            // Limit decimal places and remove trailing zeros
            val s = "%.8f".format(value).trimEnd('0').trimEnd('.')
            if (s.length > 12) "%.4e".format(value) else s
        }
    }

    fun calculate(v1: Double, v2: Double, op: String): Double {
        return when (op) {
            "+" -> v1 + v2
            "−" -> v1 - v2
            "×" -> v1 * v2
            "÷" -> if (v2 != 0.0) v1 / v2 else Double.NaN
            "x^y" -> v1.pow(v2)
            else -> v2
        }
    }

    fun factorial(n: Double): Double {
        if (n < 0 || n != n.toLong().toDouble()) return Double.NaN
        if (n > 170) return Double.POSITIVE_INFINITY
        if (n == 0.0) return 1.0
        var res = 1.0
        for (i in 1..n.toLong()) res *= i
        return res
    }

    val onAction: (String) -> Unit = { action ->
        when (action) {
            "C" -> {
                currentValue = "0"
                storedValue = null
                pendingOperator = null
                isNewInput = true
            }
            "±" -> {
                if (currentValue != "0") {
                    currentValue = if (currentValue.startsWith("-")) {
                        currentValue.substring(1)
                    } else {
                        "-$currentValue"
                    }
                }
            }
            "%" -> {
                val value = currentValue.toDoubleOrNull() ?: 0.0
                currentValue = formatResult(value / 100.0)
            }
            "sin", "cos", "tan", "asin", "acos", "atan", "√", "x²", "log", "ln", "10^x", "e^x", "n!", "1/x" -> {
                val value = currentValue.toDoubleOrNull() ?: 0.0
                val result = when (action) {
                    "sin" -> sin(if (isDegreeMode) Math.toRadians(value) else value)
                    "cos" -> cos(if (isDegreeMode) Math.toRadians(value) else value)
                    "tan" -> tan(if (isDegreeMode) Math.toRadians(value) else value)
                    "asin" -> {
                        val r = asin(value)
                        if (isDegreeMode) Math.toDegrees(r) else r
                    }
                    "acos" -> {
                        val r = acos(value)
                        if (isDegreeMode) Math.toDegrees(r) else r
                    }
                    "atan" -> {
                        val r = atan(value)
                        if (isDegreeMode) Math.toDegrees(r) else r
                    }
                    "√" -> sqrt(value)
                    "x²" -> value * value
                    "log" -> log10(value)
                    "ln" -> ln(value)
                    "10^x" -> 10.0.pow(value)
                    "e^x" -> exp(value)
                    "n!" -> factorial(value)
                    "1/x" -> if (value != 0.0) 1.0 / value else Double.NaN
                    else -> 0.0
                }
                currentValue = formatResult(result)
                isNewInput = true
                is2ndActive = false
            }
            "2nd" -> {
                is2ndActive = !is2ndActive
            }
            "π" -> {
                currentValue = formatResult(PI)
                isNewInput = true
            }
            "e" -> {
                currentValue = formatResult(E)
                isNewInput = true
            }
            "DEG", "RAD" -> {
                isDegreeMode = !isDegreeMode
            }
            "÷", "×", "−", "+", "x^y" -> {
                val value = currentValue.toDoubleOrNull() ?: 0.0
                if (storedValue == null) {
                    storedValue = value
                } else if (pendingOperator != null && !isNewInput) {
                    storedValue = calculate(storedValue!!, value, pendingOperator!!)
                    currentValue = formatResult(storedValue!!)
                }
                pendingOperator = action
                isNewInput = true
            }
            "=" -> {
                val value = currentValue.toDoubleOrNull() ?: 0.0
                if (storedValue != null && pendingOperator != null) {
                    val result = calculate(storedValue!!, value, pendingOperator!!)
                    currentValue = formatResult(result)
                    storedValue = null
                    pendingOperator = null
                    isNewInput = true
                }
            }
            "." -> {
                if (isNewInput) {
                    currentValue = "0."
                    isNewInput = false
                } else if (!currentValue.contains(".")) {
                    currentValue += "."
                }
            }
            else -> { // Digits 0-9
                if (isNewInput) {
                    currentValue = action
                    isNewInput = false
                } else {
                    if (currentValue == "0") currentValue = action
                    else currentValue += action
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        // Display
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.BottomEnd
        ) {
            Text(
                text = currentValue,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Light
                ),
                color = Color.White,
                textAlign = TextAlign.End,
                maxLines = 2,
                softWrap = true,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // Keypad
        val buttons = listOf(
            listOf("2nd", if (isDegreeMode) "DEG" else "RAD", if (is2ndActive) "asin" else "sin", if (is2ndActive) "acos" else "cos"),
            listOf(if (is2ndActive) "atan" else "tan", if (is2ndActive) "10^x" else "log", if (is2ndActive) "e^x" else "ln", "x^y"),
            listOf("x²", "√", "π", "e"),
            listOf("C", "±", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "=", if (is2ndActive) "n!" else "1/x")
        )

        buttons.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { label ->
                    val modifier = Modifier.weight(1f)
                    
                    CalculatorButton(
                        label = label,
                        onClick = { onAction(label) },
                        modifier = modifier.aspectRatio(1.4f),
                        is2ndActive = is2ndActive
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun CalculatorButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    is2ndActive: Boolean = false
) {
    val backgroundColor = when (label) {
        "2nd" -> if (is2ndActive) Color(0xFFFF9F0A) else Color(0xFF505050)
        "C", "±", "%" -> Color(0xFFA5A5A5) // Light gray
        "÷", "×", "−", "+", "=", "x^y" -> Color(0xFFFF9F0A) // Orange
        "sin", "cos", "tan", "asin", "acos", "atan", "DEG", "RAD", "x²", "log", "ln", "10^x", "e^x", "π", "e", "√", "n!", "1/x" -> Color(0xFF505050) // Gray for scientific
        else -> Color(0xFF333333) // Dark gray
    }
    val contentColor = when (label) {
        "C", "±", "%" -> Color.Black
        else -> Color.White
    }

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = CircleShape,
        color = backgroundColor,
        contentColor = contentColor
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = label,
                fontSize = if (label.length > 2) 18.sp else 24.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
