package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppContainer
import com.example.data.local.CalculationHistoryEntity
import com.example.data.preferences.UserSettings
import com.example.domain.EvalResult
import com.example.domain.ExpressionEvaluator
import com.example.domain.UnitCategory
import com.example.domain.UnitConverterEngine
import com.example.domain.UnitDef
import com.example.ui.theme.AppThemePreset
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalculatorUiState(
    val expression: String = "",
    val previewResult: String = "",
    val errorMessage: String? = null,
    val lastEvaluatedExpression: String = "",
    val justEvaluated: Boolean = false
)

data class ConverterUiState(
    val category: UnitCategory = UnitCategory.LENGTH,
    val fromUnit: UnitDef = UnitCategory.LENGTH.units[1], // km
    val toUnit: UnitDef = UnitCategory.LENGTH.units[0],   // m
    val inputValue: String = "1"
) {
    val convertedValue: Double?
        get() {
            val numeric = inputValue.toDoubleOrNull() ?: return null
            return UnitConverterEngine.convert(category, numeric, fromUnit, toUnit)
        }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val container = AppContainer(application)
    private val historyRepository = container.historyRepository
    private val preferencesRepository = container.preferencesRepository

    val settings: StateFlow<UserSettings> = preferencesRepository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSettings()
        )

    val allHistory: StateFlow<List<CalculationHistoryEntity>> = historyRepository.allHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val favorites: StateFlow<List<CalculationHistoryEntity>> = historyRepository.favorites
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val recentHistory: StateFlow<List<CalculationHistoryEntity>> = historyRepository.getRecent(6)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _stdCalcState = MutableStateFlow(CalculatorUiState())
    val stdCalcState: StateFlow<CalculatorUiState> = _stdCalcState.asStateFlow()

    private val _sciCalcState = MutableStateFlow(CalculatorUiState())
    val sciCalcState: StateFlow<CalculatorUiState> = _sciCalcState.asStateFlow()

    private val _converterState = MutableStateFlow(ConverterUiState())
    val converterState: StateFlow<ConverterUiState> = _converterState.asStateFlow()

    // --- Settings Actions ---
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setAccentTheme(theme: AppThemePreset) {
        viewModelScope.launch { preferencesRepository.setAccentTheme(theme) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setHapticsEnabled(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setSoundEnabled(enabled) }
    }

    fun setUseDegrees(useDegrees: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setUseDegrees(useDegrees)
            // Re-evaluate live preview for scientific calculator
            val expr = _sciCalcState.value.expression
            if (expr.isNotBlank()) {
                val preview = ExpressionEvaluator.evaluate(expr, useDegrees)
                _sciCalcState.update {
                    it.copy(
                        previewResult = if (preview is EvalResult.Success) preview.formatted else "",
                        errorMessage = null
                    )
                }
            }
        }
    }

    fun setCurrencySymbol(symbol: String) {
        viewModelScope.launch { preferencesRepository.setCurrencySymbol(symbol) }
    }

    fun togglePinnedTool(toolId: String) {
        viewModelScope.launch { preferencesRepository.togglePinnedTool(toolId) }
    }

    // --- History Actions ---
    fun saveCalculation(
        category: String,
        title: String,
        expression: String,
        result: String,
        details: String = ""
    ) {
        viewModelScope.launch {
            historyRepository.save(
                category = category,
                title = title,
                expression = expression,
                result = result,
                details = details
            )
        }
    }

    fun toggleFavorite(item: CalculationHistoryEntity) {
        viewModelScope.launch {
            historyRepository.setFavorite(item.id, !item.isFavorite)
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            historyRepository.deleteById(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            historyRepository.clearAll()
        }
    }

    // --- Calculator Logic (shared helper for Standard & Scientific) ---
    fun onCalcToken(token: String, isScientific: Boolean) {
        val stateFlow = if (isScientific) _sciCalcState else _stdCalcState
        val useDegrees = settings.value.useDegrees

        stateFlow.update { current ->
            val base = if (current.justEvaluated && isDigitOrConstant(token)) {
                ""
            } else {
                current.expression
            }

            // Avoid double binary operators and leading redundant zeros
            val operators = setOf("+", "-", "×", "÷", "^")
            val newExpr = when {
                token in operators && base.isNotEmpty() && base.last().toString() in operators ->
                    base.dropLast(1) + token
                token == "." && currentNumberHasDot(base) ->
                    base
                token == "()" ->
                    smartBracket(base)
                token == "00" && (base.isEmpty() || base == "0" || base.last().toString() in operators || base.last() == '(') ->
                    if (base.isEmpty() || base == "0") "0" else "${base}0"
                token == "0" && base == "0" ->
                    "0"
                else ->
                    base + token
            }

            updatePreview(
                CalculatorUiState(
                    expression = newExpr,
                    lastEvaluatedExpression = if (current.justEvaluated) "" else current.lastEvaluatedExpression,
                    justEvaluated = false
                ),
                useDegrees
            )
        }
    }

    fun onCalcClear(isScientific: Boolean) {
        val stateFlow = if (isScientific) _sciCalcState else _stdCalcState
        stateFlow.value = CalculatorUiState()
    }

    fun onCalcBackspace(isScientific: Boolean) {
        val stateFlow = if (isScientific) _sciCalcState else _stdCalcState
        val useDegrees = settings.value.useDegrees

        stateFlow.update { current ->
            if (current.expression.isEmpty()) return@update current
            val trimmed = trimLastToken(current.expression)
            updatePreview(
                current.copy(expression = trimmed, errorMessage = null, justEvaluated = false),
                useDegrees
            )
        }
    }

    fun onCalcUnary(op: String, isScientific: Boolean) {
        val stateFlow = if (isScientific) _sciCalcState else _stdCalcState
        val useDegrees = settings.value.useDegrees
        val category = if (isScientific) "Scientific" else "Calculator"
        val title = when (op) {
            "sqrt" -> "Square Root"
            "square" -> "Square"
            "reciprocal" -> "Reciprocal"
            "negate" -> "Sign Flip"
            else -> "Unary"
        }

        val currentExpr = stateFlow.value.expression
        if (currentExpr.isBlank()) return

        if (op == "negate") {
            stateFlow.update { current ->
                val toggled = if (current.expression.startsWith("-(") && current.expression.endsWith(")")) {
                    current.expression.removePrefix("-(").removeSuffix(")")
                } else {
                    "-($currentExpr)"
                }
                updatePreview(current.copy(expression = toggled, justEvaluated = false), useDegrees)
            }
            return
        }

        val wrapped = when (op) {
            "sqrt" -> "√($currentExpr)"
            "square" -> "($currentExpr)^2"
            "reciprocal" -> "1÷($currentExpr)"
            else -> currentExpr
        }

        when (val result = ExpressionEvaluator.evaluate(wrapped, useDegrees)) {
            is EvalResult.Success -> {
                stateFlow.value = CalculatorUiState(
                    expression = result.formatted,
                    previewResult = "",
                    errorMessage = null,
                    lastEvaluatedExpression = wrapped,
                    justEvaluated = true
                )
                saveCalculation(category, title, wrapped, result.formatted)
            }
            is EvalResult.Error -> {
                stateFlow.update { it.copy(errorMessage = result.message, previewResult = "") }
            }
        }
    }

    fun onCalcEquals(isScientific: Boolean) {
        val stateFlow = if (isScientific) _sciCalcState else _stdCalcState
        val useDegrees = settings.value.useDegrees
        val expr = stateFlow.value.expression
        if (expr.isBlank()) return

        val category = if (isScientific) "Scientific" else "Calculator"
        val title = if (isScientific) {
            "Scientific (${if (useDegrees) "DEG" else "RAD"})"
        } else {
            "Standard Calculation"
        }

        when (val eval = ExpressionEvaluator.evaluate(expr, useDegrees)) {
            is EvalResult.Success -> {
                val balanced = ExpressionEvaluator.autoCloseBrackets(expr)
                stateFlow.value = CalculatorUiState(
                    expression = eval.formatted,
                    previewResult = "",
                    errorMessage = null,
                    lastEvaluatedExpression = balanced,
                    justEvaluated = true
                )
                if (balanced != eval.formatted) {
                    saveCalculation(category, title, balanced, eval.formatted)
                }
            }
            is EvalResult.Error -> {
                stateFlow.update {
                    it.copy(errorMessage = eval.message, previewResult = "")
                }
            }
        }
    }

    fun loadExpressionIntoCalculator(expression: String, isScientific: Boolean) {
        val stateFlow = if (isScientific) _sciCalcState else _stdCalcState
        stateFlow.value = updatePreview(
            CalculatorUiState(expression = expression, justEvaluated = false),
            settings.value.useDegrees
        )
    }

    private fun updatePreview(state: CalculatorUiState, useDegrees: Boolean): CalculatorUiState {
        if (state.expression.isBlank()) {
            return state.copy(previewResult = "", errorMessage = null)
        }
        val eval = ExpressionEvaluator.evaluate(state.expression, useDegrees)
        return if (eval is EvalResult.Success && eval.formatted != state.expression) {
            state.copy(previewResult = eval.formatted, errorMessage = null)
        } else {
            state.copy(previewResult = "", errorMessage = null)
        }
    }

    private fun isDigitOrConstant(token: String): Boolean {
        return token.all { it.isDigit() || it == '.' } || token == "π" || token == "e"
    }

    private fun currentNumberHasDot(expr: String): Boolean {
        var i = expr.length - 1
        while (i >= 0) {
            val c = expr[i]
            if (c == '.') return true
            if (!c.isDigit()) return false
            i--
        }
        return false
    }

    private fun smartBracket(expr: String): String {
        val openCount = expr.count { it == '(' }
        val closeCount = expr.count { it == ')' }
        val last = expr.lastOrNull()
        val needsOpen = last == null || last in listOf('+', '-', '×', '÷', '^', '(')
        return if (openCount > closeCount && !needsOpen) "$expr)" else "$expr("
    }

    private fun trimLastToken(expr: String): String {
        val multiTokens = listOf("sin⁻¹(", "cos⁻¹(", "tan⁻¹(", "sin(", "cos(", "tan(", "log(", "ln(", "√(", "cbrt(")
        for (tok in multiTokens) {
            if (expr.endsWith(tok)) return expr.dropLast(tok.length)
        }
        return expr.dropLast(1)
    }

    // --- Converter Logic ---
    fun setConverterCategory(category: UnitCategory) {
        val defaultFrom = category.units.getOrElse(1) { category.units.first() }
        val defaultTo = category.units.first()
        _converterState.value = ConverterUiState(
            category = category,
            fromUnit = defaultFrom,
            toUnit = defaultTo,
            inputValue = "1"
        )
    }

    fun setConverterInput(value: String) {
        if (value.length <= 16) {
            _converterState.update { it.copy(inputValue = value) }
        }
    }

    fun setConverterFromUnit(unit: UnitDef) {
        _converterState.update { it.copy(fromUnit = unit) }
    }

    fun setConverterToUnit(unit: UnitDef) {
        _converterState.update { it.copy(toUnit = unit) }
    }

    fun swapConverterUnits() {
        _converterState.update { it.copy(fromUnit = it.toUnit, toUnit = it.fromUnit) }
    }
}
