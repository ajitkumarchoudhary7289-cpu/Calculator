package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SmartBillEntity
import com.example.domain.SmartTextEngine
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.util.FormatUtils
import com.example.util.SmartBillPdfExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigDecimal

@Composable
fun SmartBillHistoryScreen(
    bills: List<SmartBillEntity>,
    searchQuery: String,
    selectedIds: Set<Long>,
    currencySymbol: String,
    onSearchChange: (String) -> Unit,
    onToggleSelect: (Long) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onOpenBill: (SmartBillEntity) -> Unit,
    onDeleteBill: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isExporting by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<SmartBillEntity?>(null) }
    var pdfActionBill by remember { mutableStateOf<SmartBillEntity?>(null) }

    fun runSinglePdf(bill: SmartBillEntity, mode: String) {
        isExporting = true
        scope.launch {
            val res = withContext(Dispatchers.IO) {
                runCatching { SmartBillPdfExporter.generateBillPdf(context, bill, currencySymbol) }
            }
            res.fold(
                onSuccess = { file ->
                    when (mode) {
                        "download" -> withContext(Dispatchers.IO) {
                            SmartBillPdfExporter.savePdfToDownloads(context, file)
                        }.onSuccess {
                            Toast.makeText(context, "Saved PDF: $it", Toast.LENGTH_LONG).show()
                        }.onFailure {
                            Toast.makeText(context, "Save failed: ${it.message}", Toast.LENGTH_SHORT).show()
                        }
                        "share" -> SmartBillPdfExporter.sharePdf(context, file, bill.billTitle)
                        "print" -> SmartBillPdfExporter.printPdf(context, file, bill.billTitle)
                    }
                },
                onFailure = {
                    Toast.makeText(context, "PDF error: ${it.message}", Toast.LENGTH_SHORT).show()
                }
            )
            isExporting = false
        }
    }

    fun runBatchPdf(mode: String) {
        val selected = bills.filter { it.id in selectedIds }
        if (selected.isEmpty()) return
        isExporting = true
        scope.launch {
            val res = withContext(Dispatchers.IO) {
                runCatching { SmartBillPdfExporter.generateBatchReportPdf(context, selected, currencySymbol) }
            }
            res.fold(
                onSuccess = { file ->
                    when (mode) {
                        "download" -> withContext(Dispatchers.IO) {
                            SmartBillPdfExporter.savePdfToDownloads(context, file)
                        }.onSuccess {
                            Toast.makeText(context, "Combined report saved: $it", Toast.LENGTH_LONG).show()
                        }.onFailure {
                            Toast.makeText(context, "Save failed: ${it.message}", Toast.LENGTH_SHORT).show()
                        }
                        "share" -> SmartBillPdfExporter.sharePdf(
                            context, file, "Smart Bills Report (${selected.size} bills)"
                        )
                        "print" -> SmartBillPdfExporter.printPdf(
                            context, file, "Smart Bills Report (${selected.size} bills)"
                        )
                    }
                },
                onFailure = {
                    Toast.makeText(context, "Report error: ${it.message}", Toast.LENGTH_SHORT).show()
                }
            )
            isExporting = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("smart_bill_history_screen")
    ) {
        // Header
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
                IconButton(onClick = onBack, modifier = Modifier.testTag("smart_history_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Smart Bill History",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "${bills.size} saved offline bill(s)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isExporting) {
                    CircularProgressIndicator(modifier = Modifier.padding(end = 8.dp).size(20.dp), strokeWidth = 2.dp)
                }
                if (bills.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            if (selectedIds.size == bills.size) onClearSelection() else onSelectAll()
                        },
                        modifier = Modifier.testTag("smart_history_select_all_btn")
                    ) {
                        Icon(
                            imageVector = if (selectedIds.size == bills.size) Icons.Rounded.Close else Icons.Rounded.SelectAll,
                            contentDescription = if (selectedIds.size == bills.size) "Clear selection" else "Select all"
                        )
                    }
                }
            }
        }

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search bill title, items, or text...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
            trailingIcon = if (searchQuery.isNotEmpty()) {
                {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                    }
                }
            } else null,
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("smart_history_search_input")
        )

        // Multi-Select Batch Report Action Bar
        AnimatedVisibility(visible = selectedIds.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${selectedIds.size} selected • Export as 1 PDF Report",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        TextButton(onClick = onClearSelection) { Text("Clear") }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = { runBatchPdf("download") },
                            enabled = !isExporting,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("batch_pdf_save_btn")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Save PDF", fontSize = 12.sp, maxLines = 1)
                        }
                        Button(
                            onClick = { runBatchPdf("share") },
                            enabled = !isExporting,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("batch_pdf_share_btn")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Share", fontSize = 12.sp, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { runBatchPdf("print") },
                            enabled = !isExporting,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("batch_pdf_print_btn")
                        ) {
                            Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Print", fontSize = 12.sp, maxLines = 1)
                        }
                    }
                }
            }
        }

        if (bills.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize().padding(32.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Rounded.ReceiptLong,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (searchQuery.isBlank()) "No Smart Bills Saved Yet" else "No Matching Bills",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Every calculation in Smart Text mode automatically saves here offline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(bills, key = { it.id }) { bill ->
                    val isSelected = bill.id in selectedIds
                    val itemCount = remember(bill.itemsJson) {
                        SmartTextEngine.itemsFromJson(bill.itemsJson).size
                    }
                    val grandTotal = bill.grandTotal.toBigDecimalOrNull() ?: BigDecimal.ZERO
                    val balance = bill.remainingBalance.toBigDecimalOrNull() ?: BigDecimal.ZERO

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            else MaterialTheme.colorScheme.surfaceContainer
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenBill(bill) }
                            .testTag("smart_history_item_${bill.id}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { onToggleSelect(bill.id) },
                                    modifier = Modifier.testTag("smart_history_check_${bill.id}")
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = bill.billTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${FormatUtils.formatTimestamp(bill.timestamp)} • $itemCount item(s)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = SmartTextEngine.formatCurrency(grandTotal, currencySymbol),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (balance > BigDecimal.ZERO) {
                                        Text(
                                            text = "Due ${SmartTextEngine.formatCleanDecimal(balance)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFB45309)
                                        )
                                    }
                                }
                            }

                            if (bill.rawInputText.isNotBlank()) {
                                Text(
                                    text = bill.rawInputText.replace("\n", " • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 6.dp)
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                TextButton(onClick = { onOpenBill(bill) }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Open & Edit")
                                }
                                TextButton(onClick = { pdfActionBill = bill }) {
                                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("PDF")
                                }
                                IconButton(
                                    onClick = { deleteCandidate = bill },
                                    modifier = Modifier.testTag("smart_history_delete_${bill.id}")
                                ) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete bill",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pdfActionBill?.let { bill ->
        AlertDialog(
            onDismissRequest = { pdfActionBill = null },
            title = { Text("Export PDF", fontWeight = FontWeight.Bold) },
            text = { Text("Choose an action for \"${bill.billTitle}\".") },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = {
                        pdfActionBill = null
                        runSinglePdf(bill, "download")
                    }) { Text("Save") }
                    TextButton(onClick = {
                        pdfActionBill = null
                        runSinglePdf(bill, "print")
                    }) { Text("Print") }
                    Button(onClick = {
                        pdfActionBill = null
                        runSinglePdf(bill, "share")
                    }) { Text("Share") }
                }
            },
            dismissButton = {
                TextButton(onClick = { pdfActionBill = null }) { Text("Cancel") }
            }
        )
    }

    deleteCandidate?.let { bill ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("Delete Bill?") },
            text = { Text("Delete \"${bill.billTitle}\" permanently from offline history?") },
            confirmButton = {
                Button(onClick = {
                    onDeleteBill(bill.id)
                    deleteCandidate = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) { Text("Cancel") }
            }
        )
    }
}
