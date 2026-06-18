package com.example.calculator

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.DecimalFormat

class CalculatorActivity : AppCompatActivity() {

    private lateinit var tvExpression: TextView
    private lateinit var tvResult: TextView
    private lateinit var tvMemory: TextView

    private var currentInput = ""
    private var operator = ""
    private var firstOperand = 0.0
    private var waitingForOperand = false
    private var memory = 0.0

    private lateinit var historyManager: HistoryManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calculator)

        tvExpression = findViewById(R.id.tvExpression)
        tvResult = findViewById(R.id.tvResult)
        tvMemory = findViewById(R.id.tvMemory)

        historyManager = HistoryManager(this)

        setNumberListeners()
        setOperationListeners()
        setSpecialListeners()
        setScientificListeners()
        setMemoryListeners()
        setHistoryListener()

        // Restore state if any (after view inflation)
        if (savedInstanceState != null) {
            currentInput = savedInstanceState.getString("currentInput", "")
            operator = savedInstanceState.getString("operator", "")
            firstOperand = savedInstanceState.getDouble("firstOperand", 0.0)
            waitingForOperand = savedInstanceState.getBoolean("waitingForOperand", false)
            memory = savedInstanceState.getDouble("memory", 0.0)
            updateDisplay()
            updateMemoryIndicator()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("currentInput", currentInput)
        outState.putString("operator", operator)
        outState.putDouble("firstOperand", firstOperand)
        outState.putBoolean("waitingForOperand", waitingForOperand)
        outState.putDouble("memory", memory)
    }

    // Number buttons
    private fun setNumberListeners() {
        val numberIds = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )
        for (id in numberIds) {
            findViewById<Button>(id).setOnClickListener { view ->
                val digit = (view as Button).text.toString()
                appendDigit(digit)
            }
        }
        findViewById<Button>(R.id.btnDot).setOnClickListener { appendDot() }
    }

    private fun setOperationListeners() {
        val opIds = mapOf(
            R.id.btnAdd to "+",
            R.id.btnSubtract to "-",
            R.id.btnMultiply to "×",
            R.id.btnDivide to "÷"
        )
        for ((id, op) in opIds) {
            findViewById<Button>(id).setOnClickListener {
                onOperatorPressed(op)
            }
        }
        findViewById<Button>(R.id.btnEquals).setOnClickListener { computeResult() }
    }

    private fun setSpecialListeners() {
        findViewById<Button>(R.id.btnClear).setOnClickListener { clearAll() }
        findViewById<Button>(R.id.btnClearEntry).setOnClickListener { clearEntry() }
        findViewById<Button>(R.id.btnBackspace).setOnClickListener { backspace() }
        findViewById<Button>(R.id.btnPercent).setOnClickListener { applyPercentage() }
        findViewById<Button>(R.id.btnSign).setOnClickListener { toggleSign() }
    }

    private fun setScientificListeners() {
        findViewById<Button>(R.id.btnSquare).setOnClickListener { applySquare() }
        findViewById<Button>(R.id.btnSqrt).setOnClickListener { applySqrt() }
        findViewById<Button>(R.id.btnReciprocal).setOnClickListener { applyReciprocal() }
    }

    private fun setMemoryListeners() {
        findViewById<Button>(R.id.btnMPlus).setOnClickListener { memoryAdd() }
        findViewById<Button>(R.id.btnMMinus).setOnClickListener { memorySubtract() }
        findViewById<Button>(R.id.btnMR).setOnClickListener { memoryRecall() }
        // Long-press on MR to clear memory
        findViewById<Button>(R.id.btnMR).setOnLongClickListener {
            memoryClear()
            Toast.makeText(this, "Memory cleared", Toast.LENGTH_SHORT).show()
            true
        }
    }

    private fun setHistoryListener() {
        findViewById<Button>(R.id.btnHistory).setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
    }

    // Input handling
    private fun appendDigit(digit: String) {
        if (waitingForOperand) {
            currentInput = digit
            waitingForOperand = false
        } else {
            if (currentInput == "0" && digit != ".") currentInput = digit
            else currentInput += digit
        }
        updateDisplay()
    }

    private fun appendDot() {
        if (waitingForOperand) {
            currentInput = "0."
            waitingForOperand = false
        } else if (!currentInput.contains(".")) {
            currentInput += "."
        }
        updateDisplay()
    }

    private fun backspace() {
        if (currentInput.isNotEmpty()) {
            currentInput = currentInput.dropLast(1)
            if (currentInput.isEmpty()) currentInput = "0"
            updateDisplay()
        }
    }

    private fun clearEntry() {
        currentInput = "0"
        updateDisplay()
    }

    private fun clearAll() {
        currentInput = ""
        operator = ""
        firstOperand = 0.0
        waitingForOperand = false
        tvExpression.text = ""
        tvResult.text = "0"
        memoryClear()   // ✅ clear memory and update indicator
    }

    private fun applyPercentage() {
        if (currentInput.isNotEmpty()) {
            val value = currentInput.toDoubleOrNull() ?: 0.0
            currentInput = formatResult(value / 100.0)
            updateDisplay()
        }
    }

    private fun toggleSign() {
        if (currentInput.isNotEmpty() && currentInput != "0") {
            val value = currentInput.toDoubleOrNull() ?: 0.0
            currentInput = formatResult(-value)
            updateDisplay()
        }
    }

    private fun applySquare() {
        if (currentInput.isNotEmpty()) {
            val value = currentInput.toDoubleOrNull() ?: 0.0
            currentInput = formatResult(value * value)
            updateDisplay()
        }
    }

    private fun applySqrt() {
        if (currentInput.isNotEmpty()) {
            val value = currentInput.toDoubleOrNull() ?: 0.0
            if (value >= 0) {
                currentInput = formatResult(Math.sqrt(value))
            } else {
                currentInput = "Error"
            }
            updateDisplay()
        }
    }

    private fun applyReciprocal() {
        if (currentInput.isNotEmpty()) {
            val value = currentInput.toDoubleOrNull() ?: 0.0
            if (value != 0.0) {
                currentInput = formatResult(1.0 / value)
            } else {
                currentInput = "Error"
            }
            updateDisplay()
        }
    }

    // Memory operations
    private fun memoryAdd() {
        val value = if (currentInput.isNotEmpty()) currentInput.toDoubleOrNull() ?: 0.0 else 0.0
        memory += value
        updateMemoryIndicator()
        Toast.makeText(this, "Added to memory", Toast.LENGTH_SHORT).show()
    }

    private fun memorySubtract() {
        val value = if (currentInput.isNotEmpty()) currentInput.toDoubleOrNull() ?: 0.0 else 0.0
        memory -= value
        updateMemoryIndicator()
        Toast.makeText(this, "Subtracted from memory", Toast.LENGTH_SHORT).show()
    }

    private fun memoryRecall() {
        currentInput = formatResult(memory)
        waitingForOperand = false
        updateDisplay()
        Toast.makeText(this, "Memory recalled", Toast.LENGTH_SHORT).show()
    }

    private fun memoryClear() {
        memory = 0.0
        updateMemoryIndicator()
    }

    private fun updateMemoryIndicator() {
        tvMemory.text = if (memory != 0.0) "M" else ""
    }

    // Core calculation logic
    private fun onOperatorPressed(op: String) {
        if (currentInput.isEmpty() && operator.isNotEmpty()) {
            operator = op
            updateExpression()
            return
        }

        if (currentInput.isNotEmpty()) {
            val value = currentInput.toDoubleOrNull() ?: 0.0
            if (operator.isEmpty()) {
                firstOperand = value
            } else {
                val result = performCalculation(firstOperand, value, operator)
                // Handle error
                if (result.isNaN()) {
                    tvResult.text = "Error"
                    currentInput = "Error"
                    operator = ""
                    firstOperand = 0.0
                    waitingForOperand = true
                    tvExpression.text = ""
                    return
                }
                firstOperand = result
                tvResult.text = formatResult(result)
            }
            currentInput = ""
            operator = op
            waitingForOperand = true
            updateExpression()
        }
    }

    private fun computeResult() {
        if (currentInput.isNotEmpty() && operator.isNotEmpty()) {
            val secondOperand = currentInput.toDoubleOrNull() ?: 0.0
            val result = performCalculation(firstOperand, secondOperand, operator)

            if (result.isNaN()) {
                tvResult.text = "Error"
                currentInput = "Error"
                operator = ""
                firstOperand = 0.0
                waitingForOperand = true
                tvExpression.text = ""
                return
            }

            val resultStr = formatResult(result)
            tvResult.text = resultStr

            // Save to history
            val expr = "${formatResult(firstOperand)} $operator ${formatResult(secondOperand)}"
            addToHistory(expr, resultStr)

            firstOperand = result
            currentInput = resultStr
            operator = ""
            waitingForOperand = true
            tvExpression.text = ""
        }
    }

    private fun addToHistory(expression: String, result: String) {
        val item = HistoryItem(expression, result)
        historyManager.addItem(item)
    }

    private fun performCalculation(a: Double, b: Double, op: String): Double {
        return when (op) {
            "+" -> a + b
            "-" -> a - b
            "×" -> a * b
            "÷" -> if (b != 0.0) a / b else Double.NaN   // ✅ return NaN on division by zero
            else -> b
        }
    }

    private fun formatResult(value: Double): String {
        return if (value.isNaN()) "Error" else {
            val s = "%.8f".format(value).trimEnd('0').trimEnd('.')
            // If scientific notation persists (e.g., 1.234E7), fallback to plain toString
            if (s.contains("E")) value.toString() else s
        }
    }

    private fun updateDisplay() {
        tvResult.text = if (currentInput.isEmpty()) "0" else currentInput
        updateExpression()
    }

    private fun updateExpression() {
        val expression = if (firstOperand != 0.0 || operator.isNotEmpty())
            "${formatResult(firstOperand)} $operator"
        else ""
        tvExpression.text = expression
    }
}