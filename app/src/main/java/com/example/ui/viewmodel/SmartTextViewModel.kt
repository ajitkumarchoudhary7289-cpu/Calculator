package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppContainer
import com.example.data.local.SmartBillEntity
import com.example.domain.SmartBillItem
import com.example.domain.SmartBillingSummary
import com.example.domain.SmartParseResult
import com.example.domain.SmartParseStep
import com.example.domain.SmartParseWarning
import com.example.domain.SmartTextEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SmartTextUiState(
    val billId: Long? = null,
    val billTitle: String = "",
    val rawInput: String = "",
    val livePreview: SmartParseResult? = null,
    val items: List<SmartBillItem> = emptyList(),
    val steps: List<SmartParseStep> = emptyList(),
    val warnings: List<SmartParseWarning> = emptyList(),
    val discountValueText: String = "",
    val isDiscountPercent: Boolean = true,
    val gstPercentText: String = "",
    val additionalChargesText: String = "",
    val amountPaidText: String = "",
    val billingSummary: SmartBillingSummary = SmartTextEngine.computeBilling(emptyList()),
    val hasCalculated: Boolean = false,
    val statusMessage: String? = null,
    val lastSavedTimestamp: Long? = null
)

class SmartTextViewModel(application: Application) : AndroidViewModel(application) {
    private val container = AppContainer(application)
    private val billRepo = container.smartBillRepository

    private val _uiState = MutableStateFlow(SmartTextUiState())
    val uiState: StateFlow<SmartTextUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedBillIds = MutableStateFlow<Set<Long>>(emptySet())
    val selectedBillIds: StateFlow<Set<Long>> = _selectedBillIds.asStateFlow()

    val allBills: StateFlow<List<SmartBillEntity>> = billRepo.allBills
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredBills: StateFlow<List<SmartBillEntity>> = combine(allBills, _searchQuery) { bills, q ->
        if (q.isBlank()) {
            bills
        } else {
            val needle = q.trim().lowercase()
            bills.filter { bill ->
                bill.billTitle.lowercase().contains(needle) ||
                    bill.rawInputText.lowercase().contains(needle) ||
                    bill.itemsJson.lowercase().contains(needle) ||
                    bill.grandTotal.contains(needle)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onRawInputChanged(text: String) {
        val preview = if (text.isBlank()) null else SmartTextEngine.parse(text)
        _uiState.update {
            it.copy(
                rawInput = text,
                livePreview = preview,
                statusMessage = null
            )
        }
    }

    fun calculateFromText(autoSave: Boolean = true) {
        val current = _uiState.value
        val text = current.rawInput.trim()
        if (text.isEmpty()) {
            _uiState.update {
                it.copy(
                    statusMessage = "Please type items or math first."
                )
            }
            return
        }

        val parsed = SmartTextEngine.parse(text)
        val discountValText = when {
            parsed.suggestedDiscountValue > BigDecimal.ZERO -> SmartTextEngine.formatCleanDecimal(parsed.suggestedDiscountValue)
            current.discountValueText.isNotBlank() && current.items.isNotEmpty() -> current.discountValueText
            else -> ""
        }
        val discountIsPct = if (parsed.suggestedDiscountValue > BigDecimal.ZERO) {
            parsed.suggestedDiscountPercent
        } else {
            current.isDiscountPercent
        }
        val gstText = when {
            parsed.suggestedGstPercent > BigDecimal.ZERO -> SmartTextEngine.formatCleanDecimal(parsed.suggestedGstPercent)
            current.gstPercentText.isNotBlank() && current.items.isNotEmpty() -> current.gstPercentText
            else -> ""
        }
        val chargesText = when {
            parsed.suggestedAdditionalCharges > BigDecimal.ZERO -> SmartTextEngine.formatCleanDecimal(parsed.suggestedAdditionalCharges)
            current.additionalChargesText.isNotBlank() && current.items.isNotEmpty() -> current.additionalChargesText
            else -> ""
        }

        val defaultTitle = current.billTitle.ifBlank {
            generateDefaultTitle(parsed.items)
        }

        val summary = computeSummary(
            items = parsed.items,
            discountText = discountValText,
            isDiscountPercent = discountIsPct,
            gstText = gstText,
            chargesText = chargesText,
            paidText = current.amountPaidText
        )

        val updated = current.copy(
            billId = if (current.items.isEmpty()) null else current.billId,
            billTitle = defaultTitle,
            items = parsed.items,
            steps = parsed.steps,
            warnings = parsed.warnings,
            discountValueText = discountValText,
            isDiscountPercent = discountIsPct,
            gstPercentText = gstText,
            additionalChargesText = chargesText,
            billingSummary = summary,
            hasCalculated = true,
            livePreview = parsed,
            statusMessage = when {
                parsed.items.isEmpty() && parsed.warnings.isNotEmpty() ->
                    "Need price or qty for ${parsed.warnings.size} line(s)."
                parsed.warnings.isNotEmpty() ->
                    "Added ${parsed.items.size} item(s). Please check ${parsed.warnings.size} line(s)."
                else -> "Bill ready & saved!"
            }
        )
        _uiState.value = updated

        if (autoSave && parsed.items.isNotEmpty()) {
            persistState(updated, silent = true)
        }
    }

    /** One-tap example loader that fills text AND calculates immediately. */
    fun applyPresetAndCalculate(presetText: String) {
        onRawInputChanged(presetText)
        calculateFromText(autoSave = true)
    }

    fun clearAll() {
        _uiState.value = SmartTextUiState()
    }

    fun setBillTitle(title: String) {
        _uiState.update { it.copy(billTitle = title) }
    }

    fun addItem(name: String, quantityText: String, unit: String, rateText: String) {
        val qty = quantityText.trim().toBigDecimalOrNull() ?: return
        val rate = rateText.trim().toBigDecimalOrNull() ?: return
        if (qty <= BigDecimal.ZERO || rate < BigDecimal.ZERO) return
        val itemName = name.trim().ifBlank { "Item ${_uiState.value.items.size + 1}" }
        val newItem = SmartBillItem(
            name = itemName,
            quantity = qty,
            unit = unit.trim(),
            unitPrice = rate,
            originalLine = "$itemName $qty ${unit.trim()} × $rate".trim()
        )
        updateItemsAndRecalculate(_uiState.value.items + newItem, autoSave = true)
    }

    fun updateItem(id: String, name: String, quantityText: String, unit: String, rateText: String) {
        val qty = quantityText.trim().toBigDecimalOrNull() ?: return
        val rate = rateText.trim().toBigDecimalOrNull() ?: return
        if (qty <= BigDecimal.ZERO || rate < BigDecimal.ZERO) return
        val updatedList = _uiState.value.items.map { item ->
            if (item.id == id) {
                item.copy(
                    name = name.trim().ifBlank { item.name },
                    quantity = qty,
                    unit = unit.trim(),
                    unitPrice = rate
                )
            } else item
        }
        updateItemsAndRecalculate(updatedList, autoSave = true)
    }

    /** Instant +1 / -1 quantity adjustment right inside the bill row. */
    fun adjustItemQuantity(id: String, delta: BigDecimal) {
        val updatedList = _uiState.value.items.mapNotNull { item ->
            if (item.id == id) {
                val nextQty = item.quantity.add(delta)
                if (nextQty <= BigDecimal.ZERO) null else item.copy(quantity = nextQty)
            } else item
        }
        updateItemsAndRecalculate(updatedList, autoSave = true)
    }

    fun deleteItem(id: String) {
        val updatedList = _uiState.value.items.filterNot { it.id == id }
        updateItemsAndRecalculate(updatedList, autoSave = updatedList.isNotEmpty())
    }

    fun setDiscount(valueText: String, isPercent: Boolean) {
        _uiState.update { state ->
            val summary = computeSummary(
                items = state.items,
                discountText = valueText,
                isDiscountPercent = isPercent,
                gstText = state.gstPercentText,
                chargesText = state.additionalChargesText,
                paidText = state.amountPaidText
            )
            state.copy(
                discountValueText = valueText,
                isDiscountPercent = isPercent,
                billingSummary = summary
            )
        }
    }

    fun setGst(gstText: String) {
        _uiState.update { state ->
            val summary = computeSummary(
                items = state.items,
                discountText = state.discountValueText,
                isDiscountPercent = state.isDiscountPercent,
                gstText = gstText,
                chargesText = state.additionalChargesText,
                paidText = state.amountPaidText
            )
            state.copy(gstPercentText = gstText, billingSummary = summary)
        }
    }

    fun setAdditionalCharges(chargesText: String) {
        _uiState.update { state ->
            val summary = computeSummary(
                items = state.items,
                discountText = state.discountValueText,
                isDiscountPercent = state.isDiscountPercent,
                gstText = state.gstPercentText,
                chargesText = chargesText,
                paidText = state.amountPaidText
            )
            state.copy(additionalChargesText = chargesText, billingSummary = summary)
        }
    }

    fun setAmountPaid(paidText: String) {
        _uiState.update { state ->
            val summary = computeSummary(
                items = state.items,
                discountText = state.discountValueText,
                isDiscountPercent = state.isDiscountPercent,
                gstText = state.gstPercentText,
                chargesText = state.additionalChargesText,
                paidText = paidText
            )
            state.copy(amountPaidText = paidText, billingSummary = summary)
        }
    }

    fun persistCurrentBill() {
        val state = _uiState.value
        if (state.items.isEmpty()) {
            _uiState.update { it.copy(statusMessage = "Add at least one item before saving.") }
            return
        }
        persistState(state, silent = false)
    }

    fun loadBill(bill: SmartBillEntity) {
        val items = SmartTextEngine.itemsFromJson(bill.itemsJson)
        val preview = if (bill.rawInputText.isNotBlank()) SmartTextEngine.parse(bill.rawInputText) else null
        val summary = computeSummary(
            items = items,
            discountText = bill.discountValue.takeIf { it != "0" } ?: "",
            isDiscountPercent = bill.isDiscountPercent,
            gstText = bill.gstPercent.takeIf { it != "0" } ?: "",
            chargesText = bill.additionalCharges.takeIf { it != "0" } ?: "",
            paidText = bill.amountPaid.takeIf { it != "0" } ?: ""
        )
        val steps = items.map { item ->
            com.example.domain.SmartParseStep(
                label = item.name,
                formula = if (item.unit.isNotBlank()) {
                    "${item.displayQty} × ₹${SmartTextEngine.formatCleanDecimal(item.unitPrice)}"
                } else {
                    "${SmartTextEngine.formatCleanDecimal(item.quantity)} × ₹${SmartTextEngine.formatCleanDecimal(item.unitPrice)}"
                },
                result = item.amount
            )
        }
        _uiState.value = SmartTextUiState(
            billId = bill.id,
            billTitle = bill.billTitle,
            rawInput = bill.rawInputText,
            livePreview = preview,
            items = items,
            steps = steps,
            warnings = emptyList(),
            discountValueText = bill.discountValue.takeIf { it != "0" } ?: "",
            isDiscountPercent = bill.isDiscountPercent,
            gstPercentText = bill.gstPercent.takeIf { it != "0" } ?: "",
            additionalChargesText = bill.additionalCharges.takeIf { it != "0" } ?: "",
            amountPaidText = bill.amountPaid.takeIf { it != "0" } ?: "",
            billingSummary = summary,
            hasCalculated = true,
            statusMessage = "Loaded bill for editing.",
            lastSavedTimestamp = bill.timestamp
        )
    }

    fun buildCurrentEntitySnapshot(): SmartBillEntity {
        val s = _uiState.value
        val title = s.billTitle.trim().ifBlank { generateDefaultTitle(s.items) }
        val stepsSummary = s.steps.joinToString("\n") {
            "${it.label}: ${it.formula} = ${SmartTextEngine.formatCleanDecimal(it.result)}"
        }
        return SmartBillEntity(
            id = s.billId ?: 0L,
            billTitle = title,
            rawInputText = s.rawInput,
            itemsJson = SmartTextEngine.itemsToJson(s.items),
            discountValue = s.discountValueText.trim().ifBlank { "0" },
            isDiscountPercent = s.isDiscountPercent,
            gstPercent = s.gstPercentText.trim().ifBlank { "0" },
            additionalCharges = s.additionalChargesText.trim().ifBlank { "0" },
            amountPaid = s.amountPaidText.trim().ifBlank { "0" },
            subtotal = s.billingSummary.subtotal.toPlainString(),
            discountAmount = s.billingSummary.discountAmount.toPlainString(),
            gstAmount = s.billingSummary.gstAmount.toPlainString(),
            grandTotal = s.billingSummary.grandTotal.toPlainString(),
            remainingBalance = s.billingSummary.remainingBalance.toPlainString(),
            stepsSummary = stepsSummary,
            timestamp = System.currentTimeMillis()
        )
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    // --- History Search & Multi-select ---
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleSelectBill(id: Long) {
        _selectedBillIds.update { current ->
            if (id in current) current - id else current + id
        }
    }

    fun selectAllVisibleBills() {
        val ids = filteredBills.value.map { it.id }.toSet()
        _selectedBillIds.value = ids
    }

    fun clearSelection() {
        _selectedBillIds.value = emptySet()
    }

    fun deleteBill(id: Long) {
        viewModelScope.launch {
            billRepo.deleteById(id)
            _selectedBillIds.update { it - id }
            if (_uiState.value.billId == id) {
                _uiState.update { it.copy(billId = null) }
            }
        }
    }

    private fun updateItemsAndRecalculate(items: List<SmartBillItem>, autoSave: Boolean = false) {
        val state = _uiState.value
        val summary = computeSummary(
            items = items,
            discountText = state.discountValueText,
            isDiscountPercent = state.isDiscountPercent,
            gstText = state.gstPercentText,
            chargesText = state.additionalChargesText,
            paidText = state.amountPaidText
        )
        val steps = items.map { item ->
            SmartParseStep(
                label = item.name,
                formula = if (item.unit.isNotBlank()) {
                    "${item.displayQty} × ₹${SmartTextEngine.formatCleanDecimal(item.unitPrice)}"
                } else {
                    "${SmartTextEngine.formatCleanDecimal(item.quantity)} × ₹${SmartTextEngine.formatCleanDecimal(item.unitPrice)}"
                },
                result = item.amount
            )
        }
        val updated = state.copy(
            items = items,
            steps = steps,
            billingSummary = summary,
            hasCalculated = items.isNotEmpty() || state.hasCalculated,
            billTitle = state.billTitle.ifBlank { generateDefaultTitle(items) }
        )
        _uiState.value = updated
        if (autoSave && items.isNotEmpty()) {
            persistState(updated, silent = true)
        }
    }

    private fun computeSummary(
        items: List<SmartBillItem>,
        discountText: String,
        isDiscountPercent: Boolean,
        gstText: String,
        chargesText: String,
        paidText: String
    ): SmartBillingSummary {
        return SmartTextEngine.computeBilling(
            items = items,
            discountValue = discountText.trim().toBigDecimalOrNull() ?: BigDecimal.ZERO,
            isDiscountPercent = isDiscountPercent,
            gstPercent = gstText.trim().toBigDecimalOrNull() ?: BigDecimal.ZERO,
            additionalCharges = chargesText.trim().toBigDecimalOrNull() ?: BigDecimal.ZERO,
            amountPaid = paidText.trim().toBigDecimalOrNull() ?: BigDecimal.ZERO
        )
    }

    private fun persistState(state: SmartTextUiState, silent: Boolean) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val title = state.billTitle.trim().ifBlank { generateDefaultTitle(state.items) }
            val stepsSummary = state.steps.joinToString("\n") {
                "${it.label}: ${it.formula} = ${SmartTextEngine.formatCleanDecimal(it.result)}"
            }
            val entity = SmartBillEntity(
                id = state.billId ?: 0L,
                billTitle = title,
                rawInputText = state.rawInput,
                itemsJson = SmartTextEngine.itemsToJson(state.items),
                discountValue = state.discountValueText.trim().ifBlank { "0" },
                isDiscountPercent = state.isDiscountPercent,
                gstPercent = state.gstPercentText.trim().ifBlank { "0" },
                additionalCharges = state.additionalChargesText.trim().ifBlank { "0" },
                amountPaid = state.amountPaidText.trim().ifBlank { "0" },
                subtotal = state.billingSummary.subtotal.toPlainString(),
                discountAmount = state.billingSummary.discountAmount.toPlainString(),
                gstAmount = state.billingSummary.gstAmount.toPlainString(),
                grandTotal = state.billingSummary.grandTotal.toPlainString(),
                remainingBalance = state.billingSummary.remainingBalance.toPlainString(),
                stepsSummary = stepsSummary,
                timestamp = now
            )
            val savedId = billRepo.saveBill(entity)
            val finalId = if (entity.id > 0L) entity.id else savedId
            _uiState.update {
                it.copy(
                    billId = finalId,
                    billTitle = title,
                    lastSavedTimestamp = now,
                    statusMessage = if (silent) it.statusMessage else "Bill saved to history."
                )
            }
        }
    }

    private fun generateDefaultTitle(items: List<SmartBillItem>): String {
        val datePart = SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date())
        return if (items.isEmpty()) {
            "Smart Bill ($datePart)"
        } else {
            val first = items.first().name.take(18)
            if (items.size == 1) "$first Bill" else "$first + ${items.size - 1} items"
        }
    }
}
