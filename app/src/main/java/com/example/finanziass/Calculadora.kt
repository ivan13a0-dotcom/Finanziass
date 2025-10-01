package com.example.finanziass

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import kotlin.math.abs

class CalculadoraFragment : Fragment() {

    private lateinit var tvResultado: TextView
    private lateinit var tvExpresion: TextView
    private lateinit var keysContainer: LinearLayout
    private lateinit var btnEqual: MaterialButton

    private var currentInput = ""
    private var operand: Double? = null
    private var lastOperator: String? = null
    private var lastEqualsOperand: Double? = null
    private var isNewOperation = true

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val root = inflater.inflate(R.layout.activity_calculadora, container, false)

        tvResultado   = root.findViewById(R.id.tvResultado)
        tvExpresion   = root.findViewById(R.id.tvExpresion)
        keysContainer = root.findViewById(R.id.keysContainer)
        btnEqual      = root.findViewById(R.id.btnEqual)

        attachButtonListeners(keysContainer)
        btnEqual.setOnClickListener { onButton("=") } // refuerzo explícito

        updateDisplay("0")
        tvExpresion.text = ""
        return root
    }

    private fun attachButtonListeners(parent: ViewGroup) {
        for (i in 0 until parent.childCount) {
            val v = parent.getChildAt(i)
            when (v) {
                is MaterialButton -> v.setOnClickListener { onButton(v.text.toString()) }
                is ViewGroup -> attachButtonListeners(v)
            }
        }
    }

    private fun onButton(t: String) {
        when (t) {
            "AC" -> clearAll()
            "⌫"  -> backspace()
            "+", "-", "×", "÷" -> setOperator(t)
            "="  -> equals()
            "%"  -> percent()
            "±"  -> toggleSign()
            "."  -> appendDot()
            else -> appendDigit(t)
        }
    }

    private fun clearAll() {
        currentInput = ""
        operand = null
        lastOperator = null
        lastEqualsOperand = null
        isNewOperation = true
        tvExpresion.text = ""
        updateDisplay("0")
    }

    private fun backspace() {
        if (currentInput.isNotEmpty()) {
            currentInput = currentInput.dropLast(1)
            updateDisplay(if (currentInput.isEmpty()) "0" else currentInput)
        }
    }

    private fun appendDigit(d: String) {
        if (isNewOperation) {
            currentInput = ""
            isNewOperation = false
        }
        if (currentInput == "0") currentInput = ""
        currentInput += d
        updateDisplay(currentInput)
    }

    private fun appendDot() {
        if (isNewOperation) {
            currentInput = "0"
            isNewOperation = false
        }
        if (!currentInput.contains(".")) {
            currentInput = if (currentInput.isEmpty()) "0." else currentInput + "."
            updateDisplay(currentInput)
        }
    }

    private fun toggleSign() {
        if (isNewOperation && currentInput.isEmpty()) {
            currentInput = "0"
            isNewOperation = false
        }
        if (currentInput.isEmpty()) return
        currentInput = if (currentInput.startsWith("-")) {
            currentInput.removePrefix("-")
        } else {
            "-$currentInput"
        }
        updateDisplay(currentInput)
    }

    private fun setOperator(op: String) {
        if (currentInput.isEmpty() && operand != null) {
            lastOperator = op
            renderExpr()
            return
        }
        if (operand != null && lastOperator != null && currentInput.isNotEmpty()) {
            val right = currentInput.toDoubleOrNull() ?: return
            val res = applyOp(operand!!, right, lastOperator!!)
            operand = res
            updateDisplay(format(res))
        } else if (currentInput.isNotEmpty()) {
            operand = currentInput.toDoubleOrNull()
        }
        lastOperator = op
        currentInput = ""
        isNewOperation = false
        lastEqualsOperand = null
        renderExpr()
    }

    private fun equals() {
        if (lastOperator == null) {
            if (currentInput.isEmpty() && operand != null) updateDisplay(format(operand!!))
            return
        }
        val right: Double = when {
            currentInput.isNotEmpty() -> {
                val v = currentInput.toDouble()
                lastEqualsOperand = v
                v
            }
            lastEqualsOperand != null -> lastEqualsOperand!!
            else -> operand ?: return
        }
        if (operand == null) operand = currentInput.toDoubleOrNull() ?: 0.0

        val res = applyOp(operand!!, right, lastOperator!!)
        operand = res
        currentInput = ""
        isNewOperation = true
        updateDisplay(format(res))
        renderExpr(final = true)
    }

    /** % estilo calculadora: a ⊕ b% = a ⊕ (a*b/100), y si no hay a: b/100 */
    private fun percent() {
        val a = operand
        val b = currentInput.toDoubleOrNull()
        val value = when {
            a != null && lastOperator != null && b != null -> a * b / 100.0
            currentInput.isNotEmpty() -> (currentInput.toDouble() / 100.0)
            else -> return
        }
        currentInput = format(value)
        updateDisplay(currentInput)
    }

    private fun applyOp(a: Double, b: Double, op: String): Double =
        when (op) {
            "+" -> a + b
            "-" -> a - b
            "×" -> a * b
            "÷" -> if (b == 0.0) Double.NaN else a / b
            else -> b
        }

    private fun renderExpr(final: Boolean = false) {
        val op = lastOperator ?: ""
        val left = operand?.let { format(it) } ?: ""
        tvExpresion.text = if (final) "" else "$left $op"
    }

    private fun updateDisplay(value: String) { tvResultado.text = value }

    private fun format(v: Double): String {
        if (v.isNaN() || v.isInfinite()) return "Error"
        return if (abs(v) % 1.0 == 0.0) v.toLong().toString()
        else String.format("%.8f", v).trimEnd('0').trimEnd('.')
    }
}
