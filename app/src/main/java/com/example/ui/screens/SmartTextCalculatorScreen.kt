package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SmartBillEntity
import com.example.domain.SmartBillItem
import com.example.domain.SmartTextEngine
import com.example.ui.components.DeveloperFooterBanner
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.viewmodel.SmartTextUiState
import com.example.util.SmartBillPdfExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigDecimal

private data class SmartExamplePreset(val label: String, val text: String)

private val easyPresets = listOf(
    SmartExamplePreset(
        "Grocery",
        "Rice 50 kg × 40\nAloo 20 kg × 25\n10 bags × ₹450\nDelivery 100\nGST 5%"
    ),
    SmartExamplePreset(
        "हिंदी बिल",
        "चावल 50 किलो × 40\nआलू 20 किग्रा × 25\n10 बोरी × ₹450\nडिलीवरी 100"
    ),
    SmartExamplePreset(
        "Notebooks",
        "5 notebooks ₹40 each\n3 pens × 15\n10% discount"
    ),
    SmartExamplePreset(
        "Quick Math",
        "500 + 200 + 300\n1500 × 5\n10% discount on ₹5000"
    )
)

private val commonItemNames = listOf(
    "Rice", "Aloo", "Dal", "Atta", "Sugar", "Oil", "Milk", "Notebook", "Pen"
)

private val quickUnits = listOf("kg", "g", "L", "pc", "bag", "pkt", "box")
private val textHelperTokens = listOf(" × ", " + ", " kg ", " pc ", " ₹", "10% discount", "GST 5%")

@Composable
fun SmartTextCalculatorScreen(
    state: SmartTextUiState,
    currencySymbol: String,
    onRawInputChange: (String) -> Unit,
    onCalculate: () -> Unit,
    onApplyPreset: (String) -> Unit,
    onClearAll: () -> Unit,
    onBillTitleChange: (String) -> Unit,
    onAddItem: (name: String, qty: String, unit: String, rate: String) -> Unit,
    onUpdateItem: (id: String, name: String, qty: String, unit: String, rate: String) -> Unit,
    onAdjustItemQty: (id: String, delta: BigDecimal) -> Unit,
    onDeleteItem: (id: String) -> Unit,
    onDiscountChange: (value: String, isPercent: Boolean) -> Unit,
    onGstChange: (String) -> Unit,
    onAdditionalChargesChange: (String) -> Unit,
    onAmountPaidChange: (String) -> Unit,
    onSaveChanges: () -> Unit,
    onBuildBillSnapshot: () -> SmartBillEntity,
    onConsumeStatus: () -> Unit,
    onOpenHistory: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val keyboard = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()

    // 0 = Easy Add (default, zero syntax needed), 1 = Type Text (Smart Auto-Calc)
    var selectedTab by remember { mutableIntStateOf(0) }

    // Easy Add form inputs
    var quickName by remember { mutableStateOf("") }
    var quickQty by remember { mutableStateOf("1") }
    var quickUnit by remember { mutableStateOf("kg") }
    var quickRate by remember { mutableStateOf("") }

    // Progressive disclosure toggles
    var showExtras by remember {
        mutableStateOf(
            state.discountValueText.isNotBlank() ||
                state.gstPercentText.isNotBlank() ||
                state.additionalChargesText.isNotBlank() ||
                state.amountPaidText.isNotBlank()
        )
    }
    var showSteps by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<SmartBillItem?>(null) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var isExportingPdf by remember { mutableStateOf(false) }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (!msg.isNullOrBlank()) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            onConsumeStatus()
        }
    }

    // Automatically open Extras card if parsed text detected GST/discount/charges
    LaunchedEffect(state.gstPercentText, state.discountValueText, state.additionalChargesText) {
        if (state.gstPercentText.isNotBlank() || state.discountValueText.isNotBlank() || state.additionalChargesText.isNotBlank()) {
            showExtras = true
        }
    }

    fun exportPdfAction(mode: String) {
        if (state.items.isEmpty()) {
            Toast.makeText(context, "Add at least one item first.", Toast.LENGTH_SHORT).show()
            return
        }
        isExportingPdf = true
        val snapshot = onBuildBillSnapshot()
        scope.launch {
            val pdfResult = withContext(Dispatchers.IO) {
                runCatching { SmartBillPdfExporter.generateBillPdf(context, snapshot, currencySymbol) }
            }
            pdfResult.fold(
                onSuccess = { file ->
                    when (mode) {
                        "download" -> {
                            withContext(Dispatchers.IO) {
                                SmartBillPdfExporter.savePdfToDownloads(context, file)
                            }.fold(
                                onSuccess = { Toast.makeText(context, "Saved PDF: $it", Toast.LENGTH_LONG).show() },
                                onFailure = { Toast.makeText(context, "Save failed: ${it.message}", Toast.LENGTH_LONG).show() }
                            )
                        }
                        "share" -> {
                            SmartBillPdfExporter.sharePdf(context, file, snapshot.billTitle)
                                .onFailure { Toast.makeText(context, "Share failed: ${it.message}", Toast.LENGTH_SHORT).show() }
                        }
                        "print" -> {
                            SmartBillPdfExporter.printPdf(context, file, snapshot.billTitle)
                                .onFailure { Toast.makeText(context, "Print failed: ${it.message}", Toast.LENGTH_SHORT).show() }
                        }
                    }
                },
                onFailure = { Toast.makeText(context, "PDF error: ${it.message}", Toast.LENGTH_LONG).show() }
            )
            isExportingPdf = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("smart_text_screen")
    ) {
        // Clean, Friendly Header
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("smart_text_back_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Easy Bill Mode",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Add items easily or type text",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                if (state.items.isNotEmpty() || state.rawInput.isNotBlank()) {
                    IconButton(
                        onClick = { showClearConfirm = true },
                        modifier = Modifier.testTag("smart_clear_btn")
                    ) {
                        Icon(
                            Icons.Rounded.DeleteSweep,
                            contentDescription = "New bill / Clear",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onOpenHistory,
                    modifier = Modifier.testTag("smart_text_history_btn")
                ) {
                    Icon(
                        Icons.Rounded.History,
                        contentDescription = "Saved Bills",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Scrollable Body
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            // Simple 2-Tab Switcher: Easy Add | Type Text
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                    ) {
                        ModeTabButton(
                            label = "Easy Add",
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            testTag = "tab_easy_add",
                            modifier = Modifier.weight(1f)
                        )
                        ModeTabButton(
                            label = "Type Text",
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            testTag = "tab_type_text",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Active Input Mode Card
            item {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "easy_mode_tab"
                ) { tab ->
                    if (tab == 0) {
                        EasyAddItemCard(
                            name = quickName,
                            qty = quickQty,
                            unit = quickUnit,
                            rate = quickRate,
                            currencySymbol = currencySymbol,
                            onNameChange = { quickName = it },
                            onQtyChange = { quickQty = it },
                            onUnitChange = { quickUnit = it },
                            onRateChange = { quickRate = it },
                            onAddClick = {
                                val parsedQty = quickQty.trim().toBigDecimalOrNull()
                                val parsedRate = quickRate.trim().toBigDecimalOrNull()
                                when {
                                    parsedQty == null || parsedQty <= BigDecimal.ZERO ->
                                        Toast.makeText(context, "Enter quantity (e.g. 1, 2, 5)", Toast.LENGTH_SHORT).show()
                                    parsedRate == null || parsedRate < BigDecimal.ZERO ->
                                        Toast.makeText(context, "Enter rate / price (e.g. 40)", Toast.LENGTH_SHORT).show()
                                    else -> {
                                        onAddItem(quickName, quickQty, quickUnit, quickRate)
                                        quickName = ""
                                        quickQty = "1"
                                        quickRate = ""
                                        keyboard?.hide()
                                        Toast.makeText(context, "Item added!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        )
                    } else {
                        SmartTypeTextCard(
                            rawInput = state.rawInput,
                            livePreview = state.livePreview,
                            currencySymbol = currencySymbol,
                            onRawInputChange = onRawInputChange,
                            onCalculate = {
                                keyboard?.hide()
                                onCalculate()
                            },
                            onPresetClick = { preset ->
                                keyboard?.hide()
                                onApplyPreset(preset.text)
                            }
                        )
                    }
                }
            }

            // Friendly Clarification Warning (only when needed)
            if (state.warnings.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7ED)),
                        border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.WarningAmber,
                                    contentDescription = "Needs info",
                                    tint = Color(0xFFB45309),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Please add missing price or quantity",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF92400E)
                                )
                            }
                            state.warnings.forEach { w ->
                                Text(
                                    text = "• ${w.message}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF78350F)
                                )
                            }
                            TextButton(
                                onClick = { selectedTab = 0 },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("Add easily with boxes instead →", color = Color(0xFF92400E), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Bill Items Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (state.items.isEmpty()) "Your Bill" else "Your Bill (${state.items.size} items)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (state.items.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                    modifier = Modifier
                                        .clickable { showRenameDialog = true }
                                        .testTag("smart_bill_title_chip")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = state.billTitle.ifBlank { "Name Bill" }.take(16),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            Icons.Rounded.Edit,
                                            contentDescription = "Rename bill",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (state.items.isEmpty()) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 22.dp, horizontal = 12.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                ) {
                                    Icon(
                                        Icons.Rounded.ReceiptLong,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "No items added yet",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Enter an item & rate above, or switch to Type Text and tap an example.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.height(8.dp))
                            state.items.forEachIndexed { idx, item ->
                                if (idx > 0) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                }
                                EasyBillItemRow(
                                    item = item,
                                    index = idx,
                                    currencySymbol = currencySymbol,
                                    onTapEdit = { editingItem = item },
                                    onDecrease = { onAdjustItemQty(item.id, BigDecimal("-1")) },
                                    onIncrease = { onAdjustItemQty(item.id, BigDecimal.ONE) },
                                    onDelete = { onDeleteItem(item.id) }
                                )
                            }
                        }
                    }
                }
            }

            // Collapsible Optional Billing Controls (Discount, GST, Delivery, Paid)
            if (state.items.isNotEmpty()) {
                item {
                    val s = state.billingSummary
                    val extrasSummary = buildList {
                        if (s.discountAmount > BigDecimal.ZERO) add("Disc -${SmartTextEngine.formatCleanDecimal(s.discountAmount)}")
                        if (s.gstAmount > BigDecimal.ZERO) add("GST +${SmartTextEngine.formatCleanDecimal(s.gstAmount)}")
                        if (s.additionalCharges > BigDecimal.ZERO) add("Extra +${SmartTextEngine.formatCleanDecimal(s.additionalCharges)}")
                        if (s.amountPaid > BigDecimal.ZERO) add("Paid ${SmartTextEngine.formatCleanDecimal(s.amountPaid)}")
                    }.joinToString(" • ")

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 44.dp)
                                    .clickable { showExtras = !showExtras }
                                    .testTag("toggle_extras_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        Icons.Rounded.Tune,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Discount, GST & Payment",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = extrasSummary.ifBlank { "Optional — tap to add" },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = if (showExtras) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = if (showExtras) "Hide options" else "Show options"
                                )
                            }

                            AnimatedVisibility(visible = showExtras) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(top = 12.dp)
                                ) {
                                    EasySummaryRow("Subtotal", SmartTextEngine.formatCurrency(s.subtotal, currencySymbol))

                                    // Discount
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedTextField(
                                            value = state.discountValueText,
                                            onValueChange = { onDiscountChange(it, state.isDiscountPercent) },
                                            label = { Text(if (state.isDiscountPercent) "Discount (%)" else "Discount ($currencySymbol)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f).testTag("smart_discount_input")
                                        )
                                        FilterChip(
                                            selected = state.isDiscountPercent,
                                            onClick = { onDiscountChange(state.discountValueText, true) },
                                            label = { Text("%") }
                                        )
                                        FilterChip(
                                            selected = !state.isDiscountPercent,
                                            onClick = { onDiscountChange(state.discountValueText, false) },
                                            label = { Text(currencySymbol) }
                                        )
                                    }

                                    // GST quick chips
                                    Text(
                                        text = "GST Slab",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(listOf("0", "5", "12", "18", "28")) { slab ->
                                            val selected = state.gstPercentText == slab || (slab == "0" && state.gstPercentText.isBlank())
                                            FilterChip(
                                                selected = selected,
                                                onClick = { onGstChange(if (slab == "0") "" else slab) },
                                                label = { Text(if (slab == "0") "No GST" else "$slab%") }
                                            )
                                        }
                                    }

                                    // Delivery / Extra
                                    OutlinedTextField(
                                        value = state.additionalChargesText,
                                        onValueChange = onAdditionalChargesChange,
                                        label = { Text("Delivery / Extra Charges ($currencySymbol)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("smart_charges_input")
                                    )

                                    // Amount Paid + 1-tap Paid Full
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedTextField(
                                            value = state.amountPaidText,
                                            onValueChange = onAmountPaidChange,
                                            label = { Text("Amount Paid ($currencySymbol)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f).testTag("smart_paid_input")
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                onAmountPaidChange(SmartTextEngine.formatCleanDecimal(s.grandTotal))
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.heightIn(min = 52.dp)
                                        ) {
                                            Text("Full", maxLines = 1)
                                        }
                                    }

                                    if (s.amountPaid > BigDecimal.ZERO) {
                                        val balLabel = if (s.remainingBalance < BigDecimal.ZERO) "Change Due" else "Remaining Balance"
                                        val balColor = if (s.remainingBalance > BigDecimal.ZERO) Color(0xFFB45309) else Color(0xFF15803D)
                                        EasySummaryRow(
                                            label = balLabel,
                                            value = SmartTextEngine.formatCurrency(s.remainingBalance.abs(), currencySymbol),
                                            valueColor = balColor,
                                            bold = true
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Collapsible Step-by-Step Breakdown
            if (state.steps.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 40.dp)
                                    .clickable { showSteps = !showSteps }
                            ) {
                                Text(
                                    text = "View Step-by-Step Math (${state.steps.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = if (showSteps) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = if (showSteps) "Hide steps" else "Show steps"
                                )
                            }
                            AnimatedVisibility(visible = showSteps) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                    state.steps.forEach { step ->
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(step.label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                                Text(step.formula, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Text(
                                                text = "= ${SmartTextEngine.formatCleanDecimal(step.result)}",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { DeveloperFooterBanner() }
        }

        // Sticky Bottom Grand Total & Instant PDF Bar (always visible when bill has items!)
        AnimatedVisibility(visible = state.items.isNotEmpty()) {
            val s = state.billingSummary
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 10.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0A1D42), Color(0xFF1D4ED8))
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "GRAND TOTAL",
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFBFDBFE),
                                fontSize = 10.sp,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = SmartTextEngine.formatCurrency(s.grandTotal, currencySymbol),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 21.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("smart_grand_total")
                            )
                            if (s.amountPaid > BigDecimal.ZERO && s.remainingBalance > BigDecimal.ZERO) {
                                Text(
                                    text = "Due: ${SmartTextEngine.formatCurrency(s.remainingBalance, currencySymbol)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFDE68A)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = { exportPdfAction("download") },
                                enabled = !isExportingPdf,
                                modifier = Modifier.testTag("smart_download_pdf_btn")
                            ) {
                                Icon(
                                    Icons.Rounded.Download,
                                    contentDescription = "Save PDF",
                                    tint = Color.White
                                )
                            }
                            IconButton(
                                onClick = { exportPdfAction("print") },
                                enabled = !isExportingPdf,
                                modifier = Modifier.testTag("smart_print_pdf_btn")
                            ) {
                                Icon(
                                    Icons.Rounded.Print,
                                    contentDescription = "Print PDF",
                                    tint = Color.White
                                )
                            }
                            Button(
                                onClick = {
                                    onSaveChanges()
                                    exportPdfAction("share")
                                },
                                enabled = !isExportingPdf,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF0A1D42)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("smart_share_pdf_btn")
                            ) {
                                if (isExportingPdf) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = Color(0xFF0A1D42)
                                    )
                                } else {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("PDF", fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit full item dialog
    editingItem?.let { item ->
        EasyItemEditorDialog(
            title = "Edit Item",
            initialName = item.name,
            initialQty = SmartTextEngine.formatCleanDecimal(item.quantity),
            initialUnit = item.unit,
            initialRate = SmartTextEngine.formatCleanDecimal(item.unitPrice),
            onDismiss = { editingItem = null },
            onConfirm = { name, qty, unit, rate ->
                onUpdateItem(item.id, name, qty, unit, rate)
                editingItem = null
            }
        )
    }

    // Rename bill dialog
    if (showRenameDialog) {
        var titleDraft by remember { mutableStateOf(state.billTitle) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Bill Name / Customer") },
            text = {
                OutlinedTextField(
                    value = titleDraft,
                    onValueChange = { titleDraft = it },
                    label = { Text("e.g. Ramesh Kirana Bill") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onBillTitleChange(titleDraft)
                    onSaveChanges()
                    showRenameDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Clear confirmation dialog
    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Start New Bill?") },
            text = { Text("This clears the current screen. Saved bills stay safe in History.") },
            confirmButton = {
                Button(onClick = {
                    onClearAll()
                    quickName = ""
                    quickQty = "1"
                    quickRate = ""
                    showClearConfirm = false
                }) { Text("Clear") }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ModeTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun EasyAddItemCard(
    name: String,
    qty: String,
    unit: String,
    rate: String,
    currencySymbol: String,
    onNameChange: (String) -> Unit,
    onQtyChange: (String) -> Unit,
    onUnitChange: (String) -> Unit,
    onRateChange: (String) -> Unit,
    onAddClick: () -> Unit
) {
    val qtyVal = qty.trim().toBigDecimalOrNull() ?: BigDecimal.ZERO
    val rateVal = rate.trim().toBigDecimalOrNull() ?: BigDecimal.ZERO
    val liveAmount = qtyVal.multiply(rateVal)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            // Quick common item name chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(commonItemNames) { chip ->
                    FilterChip(
                        selected = name.equals(chip, ignoreCase = true),
                        onClick = { onNameChange(chip) },
                        label = { Text(chip, fontSize = 12.sp, maxLines = 1) }
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Item Name (e.g. Rice / आलू)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("easy_item_name")
            )

            // Qty & Rate side by side
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = qty,
                    onValueChange = onQtyChange,
                    label = { Text("Quantity") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).testTag("easy_item_qty")
                )
                OutlinedTextField(
                    value = rate,
                    onValueChange = onRateChange,
                    label = { Text("Rate ($currencySymbol)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).testTag("easy_item_rate")
                )
            }

            // Quick Unit Pills
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(quickUnits) { u ->
                    FilterChip(
                        selected = unit == u,
                        onClick = { onUnitChange(u) },
                        label = { Text(u, fontSize = 12.sp) }
                    )
                }
            }

            // Live single-line amount preview
            if (qtyVal > BigDecimal.ZERO && rateVal > BigDecimal.ZERO) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "${SmartTextEngine.formatCleanDecimal(qtyVal)} $unit × $currencySymbol${SmartTextEngine.formatCleanDecimal(rateVal)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "= ${SmartTextEngine.formatCurrency(liveAmount, currencySymbol)}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Button(
                onClick = onAddClick,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("easy_add_item_submit_btn")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add to Bill", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
private fun SmartTypeTextCard(
    rawInput: String,
    livePreview: com.example.domain.SmartParseResult?,
    currencySymbol: String,
    onRawInputChange: (String) -> Unit,
    onCalculate: () -> Unit,
    onPresetClick: (SmartExamplePreset) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Text(
                text = "Tap an example or type in Hindi / Hinglish / English:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(easyPresets) { preset ->
                    FilterChip(
                        selected = false,
                        onClick = { onPresetClick(preset) },
                        label = { Text(preset.label, maxLines = 1) },
                        leadingIcon = {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.testTag("preset_${preset.label.lowercase().replace(" ", "_")}")
                    )
                }
            }

            OutlinedTextField(
                value = rawInput,
                onValueChange = onRawInputChange,
                placeholder = { Text("Rice 50 kg × 40\nAloo 20 kg × 25\n500 + 200") },
                minLines = 3,
                maxLines = 7,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 104.dp)
                    .testTag("smart_text_input")
            )

            // One-tap symbol helpers so users never hunt on the keyboard
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(textHelperTokens) { token ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable { onRawInputChange(rawInput + token) }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Text(token.trim(), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                    }
                }
            }

            if (livePreview != null && livePreview.items.isNotEmpty()) {
                val sub = livePreview.items.fold(BigDecimal.ZERO) { acc, i -> acc.add(i.amount) }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Found ${livePreview.items.size} item(s)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = SmartTextEngine.formatCurrency(sub, currencySymbol),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Button(
                onClick = onCalculate,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("smart_calculate_btn")
            ) {
                Icon(Icons.Rounded.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Calculate Bill", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
private fun EasyBillItemRow(
    item: SmartBillItem,
    index: Int,
    currencySymbol: String,
    onTapEdit: () -> Unit,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onTapEdit)
            .padding(vertical = 8.dp)
            .testTag("bill_row_$index")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.displayQty} × $currencySymbol${SmartTextEngine.formatCleanDecimal(item.unitPrice)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = SmartTextEngine.formatCurrency(item.amount, currencySymbol),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.primary
            )
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_bill_row_$index")
            ) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete item",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Easy inline quantity stepper & edit pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = onDecrease,
                modifier = Modifier.testTag("qty_minus_$index")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity", modifier = Modifier.size(16.dp))
                }
            }
            Text(
                text = item.displayQty,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            IconButton(
                onClick = onIncrease,
                modifier = Modifier.testTag("qty_plus_$index")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = "Increase quantity",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = onTapEdit) {
                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Edit", fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun EasySummaryRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    bold: Boolean = false
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = if (bold) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = if (bold) 16.sp else 14.sp,
            color = valueColor
        )
    }
}

@Composable
private fun EasyItemEditorDialog(
    title: String,
    initialName: String,
    initialQty: String,
    initialUnit: String,
    initialRate: String,
    onDismiss: () -> Unit,
    onConfirm: (name: String, qty: String, unit: String, rate: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var qty by remember { mutableStateOf(initialQty) }
    var unit by remember { mutableStateOf(initialUnit) }
    var rate by remember { mutableStateOf(initialRate) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = qty,
                        onValueChange = { qty = it; errorText = null },
                        label = { Text("Qty") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = rate,
                    onValueChange = { rate = it; errorText = null },
                    label = { Text("Rate") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorText != null) {
                    Text(errorText!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val q = qty.trim().toBigDecimalOrNull()
                    val r = rate.trim().toBigDecimalOrNull()
                    when {
                        q == null || q <= BigDecimal.ZERO -> errorText = "Enter quantity > 0"
                        r == null || r < BigDecimal.ZERO -> errorText = "Enter rate >= 0"
                        else -> onConfirm(name, qty, unit, rate)
                    }
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
