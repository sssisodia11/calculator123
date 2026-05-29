package com.calculator

import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    private lateinit var expressionText: TextView
    private lateinit var resultText: TextView

    private var currentNumber = ""
    private var currentOperator = ""
    private var firstNumber = ""
    private var justEvaluated = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        expressionText = findViewById(R.id.expressionText)
        resultText = findViewById(R.id.resultText)

        val buttonIds = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9,
            R.id.btnDot, R.id.btnClear, R.id.btnNegate, R.id.btnPercent,
            R.id.btnDivide, R.id.btnMultiply, R.id.btnSubtract, R.id.btnAdd, R.id.btnEquals
        )

        for (id in buttonIds) {
            findViewById<Button>(id).setOnClickListener { v ->
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                onButtonClick(v)
            }
        }
    }

    private fun onButtonClick(view: View) {
        when (view.id) {
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9 -> {
                val digit = (view as Button).text.toString()
                if (justEvaluated) {
                    currentNumber = ""
                    firstNumber = ""
                    currentOperator = ""
                    expressionText.text = ""
                    justEvaluated = false
                }
                currentNumber += digit
                resultText.text = currentNumber
            }
            R.id.btnDot -> {
                if (!currentNumber.contains(".")) {
                    if (currentNumber.isEmpty()) currentNumber = "0"
                    currentNumber += "."
                    resultText.text = currentNumber
                }
            }
            R.id.btnClear -> {
                currentNumber = ""
                firstNumber = ""
                currentOperator = ""
                expressionText.text = ""
                resultText.text = "0"
                justEvaluated = false
            }
            R.id.btnNegate -> {
                if (currentNumber.isNotEmpty() && currentNumber != "0") {
                    currentNumber = if (currentNumber.startsWith("-")) {
                        currentNumber.drop(1)
                    } else {
                        "-$currentNumber"
                    }
                    resultText.text = currentNumber
                }
            }
            R.id.btnPercent -> {
                if (currentNumber.isNotEmpty()) {
                    val value = currentNumber.toDouble() / 100.0
                    currentNumber = formatNumber(value)
                    resultText.text = currentNumber
                }
            }
            R.id.btnDivide, R.id.btnMultiply, R.id.btnSubtract, R.id.btnAdd -> {
                val operator = (view as Button).text.toString()
                if (currentNumber.isNotEmpty()) {
                    if (firstNumber.isEmpty()) {
                        firstNumber = currentNumber
                    } else if (!justEvaluated) {
                        val result = evaluate(firstNumber, currentNumber, currentOperator)
                        firstNumber = formatNumber(result)
                        resultText.text = firstNumber
                    }
                    currentOperator = when (operator) {
                        "÷" -> "/"
                        "×" -> "*"
                        "−" -> "-"
                        else -> operator
                    }
                    expressionText.text = "${formatDisplay(firstNumber)} $operator"
                    currentNumber = ""
                    justEvaluated = false
                }
            }
            R.id.btnEquals -> {
                if (firstNumber.isNotEmpty() && currentNumber.isNotEmpty() && currentOperator.isNotEmpty()) {
                    val result = evaluate(firstNumber, currentNumber, currentOperator)
                    expressionText.text = "${formatDisplay(firstNumber)} ${getOperatorSymbol(currentOperator)} ${formatDisplay(currentNumber)} ="
                    resultText.text = formatNumber(result)
                    currentNumber = formatNumber(result)
                    firstNumber = ""
                    currentOperator = ""
                    justEvaluated = true
                }
            }
        }
    }

    private fun evaluate(first: String, second: String, op: String): Double {
        val a = first.toDouble()
        val b = second.toDouble()
        return when (op) {
            "+" -> a + b
            "-" -> a - b
            "*" -> a * b
            "/" -> if (b != 0.0) a / b else Double.NaN
            else -> 0.0
        }
    }

    private fun formatNumber(value: Double): String {
        return if (value == value.toLong().toDouble()) {
            value.toLong().toString()
        } else {
            DecimalFormat("#.########").format(value)
        }
    }

    private fun formatDisplay(value: String): String {
        val d = value.toDouble()
        return if (d == d.toLong().toDouble()) d.toLong().toString() else value
    }

    private fun getOperatorSymbol(op: String): String {
        return when (op) {
            "/" -> "÷"
            "*" -> "×"
            "-" -> "−"
            else -> op
        }
    }
}
