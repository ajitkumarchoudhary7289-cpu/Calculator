package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.FinancialEngine
import com.example.ui.components.BreakdownDonutCard
import com.example.ui.components.FinanceInputField
import com.example.ui.components.ResultActionRow
import com.example.ui.components.ResultMetricRow
import com.example.ui.theme.InterestAmber
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LossRose
import com.example.ui.theme.ProfitEmerald
import com.example.util.FeedbackUtils
import com.example.util.FormatUtils

@Composable
fun GstCalculatorContent(
    currencySymbol: String,
    onSave: (String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var amountText by remember { mutableStateOf("10000") }
    var rateText by remember { mutableStateOf("18") }
    var isInclusive by remember { mutableStateOf(false) }
    val presets = listOf("5", "12", "18", "28")

    val amount = amountText.toDoubleOrNull()
    val rate = rateText.toDoubleOrNull()
    val result = remember(amount, rate, isInclusive) {
        if (amount != null && rate != null && amount >= 0 && rate in 0.0..100.0) {
            runCatching { FinancialEngine.calculateGst(amount, rate, isInclusive) }.getOrNull()
        } else null
    }

    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !isInclusive, onClick = { isInclusive = false }, label = { Text("Add GST (+)") }, modifier = Modifier.testTag("gst_add_mode"))
                FilterChip(selected = isInclusive, onClick = { isInclusive = true }, label = { Text("Remove GST (-)") }, modifier = Modifier.testTag("gst_remove_mode"))
            }
            FinanceInputField("Amount", amountText, { amountText = it }, prefix = "$currencySymbol ", testTag = "gst_amount_input")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                presets.forEach { slab ->
                    FilterChip(
                        selected = rateText == slab,
                        onClick = { rateText = slab },
                        label = { Text("$slab%") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            FinanceInputField("Custom GST Rate", rateText, { rateText = it }, suffix = "%", testTag = "gst_rate_input")
        }
    }

    if (result != null) {
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Text(if (isInclusive) "Net Price (Excl. GST)" else "Total Price (Incl. GST)", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
                Text(
                    text = FormatUtils.formatMoney(if (isInclusive) result.originalAmount else result.totalAmount, currencySymbol),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
            Column(modifier = Modifier.padding(16.dp)) {
                ResultMetricRow("Base Amount (Excl. GST)", FormatUtils.formatMoney(result.originalAmount, currencySymbol))
                ResultMetricRow("CGST (${FormatUtils.formatDecimal(result.gstRatePercent / 2, 2)}%)", FormatUtils.formatMoney(result.cgst, currencySymbol))
                ResultMetricRow("SGST (${FormatUtils.formatDecimal(result.gstRatePercent / 2, 2)}%)", FormatUtils.formatMoney(result.sgst, currencySymbol))
                ResultMetricRow("Total GST (${FormatUtils.formatDecimal(result.gstRatePercent, 2)}%)", FormatUtils.formatMoney(result.gstAmount, currencySymbol), InterestAmber, true)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                ResultMetricRow("Grand Total", FormatUtils.formatMoney(result.totalAmount, currencySymbol), MaterialTheme.colorScheme.primary, true)
            }
        }
        val summary = "GST ${result.gstRatePercent}% (${if (isInclusive) "Inclusive" else "Exclusive"})\nBase: ${FormatUtils.formatMoney(result.originalAmount, currencySymbol)}\nGST: ${FormatUtils.formatMoney(result.gstAmount, currencySymbol)} (CGST/SGST: ${FormatUtils.formatMoney(result.cgst, currencySymbol)} each)\nTotal: ${FormatUtils.formatMoney(result.totalAmount, currencySymbol)}"
        ResultActionRow(
            onReset = { amountText = "10000"; rateText = "18"; isInclusive = false },
            onCopy = { FeedbackUtils.copyToClipboard(context, "GST Calculation", summary) },
            onShare = { FeedbackUtils.shareText(context, "GST Calculation", summary) },
            onSave = {
                onSave("GST Calculator", "${FormatUtils.formatMoney(amount ?: 0.0, currencySymbol)} @ ${result.gstRatePercent}%", FormatUtils.formatMoney(result.totalAmount, currencySymbol), "GST: ${FormatUtils.formatMoney(result.gstAmount, currencySymbol)}")
                Toast.makeText(context, "Saved to History", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun DiscountCalculatorContent(
    currencySymbol: String,
    onSave: (String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var priceText by remember { mutableStateOf("2499") }
    var discountText by remember { mutableStateOf("25") }
    var taxText by remember { mutableStateOf("0") }

    val result = remember(priceText, discountText, taxText) {
        val p = priceText.toDoubleOrNull()
        val d = discountText.toDoubleOrNull()
        val t = taxText.toDoubleOrNull() ?: 0.0
        if (p != null && d != null && p >= 0 && d in 0.0..100.0 && t in 0.0..100.0) {
            FinancialEngine.calculateDiscount(p, d, t)
        } else null
    }

    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
            FinanceInputField("Original Price", priceText, { priceText = it }, prefix = "$currencySymbol ", testTag = "discount_price_input")
            FinanceInputField("Discount Percentage", discountText, { discountText = it }, suffix = "%", testTag = "discount_percent_input")
            FinanceInputField("Additional Sales Tax (Optional)", taxText, { taxText = it }, suffix = "%")
        }
    }

    if (result != null) {
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Text("Final Payable Price", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
                Text(FormatUtils.formatMoney(result.finalPrice, currencySymbol), fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 30.sp, color = MaterialTheme.colorScheme.onPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text("You Save ${FormatUtils.formatMoney(result.discountAmount, currencySymbol)}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f))
            }
        }
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
            Column(modifier = Modifier.padding(16.dp)) {
                ResultMetricRow("Original Price", FormatUtils.formatMoney(result.originalPrice, currencySymbol))
                ResultMetricRow("Discount (${FormatUtils.formatDecimal(result.discountPercent, 1)}%)", "- ${FormatUtils.formatMoney(result.discountAmount, currencySymbol)}", ProfitEmerald)
                ResultMetricRow("Price After Discount", FormatUtils.formatMoney(result.priceAfterDiscount, currencySymbol))
                if (result.taxAmount > 0) ResultMetricRow("Tax (${FormatUtils.formatDecimal(result.taxPercent, 1)}%)", "+ ${FormatUtils.formatMoney(result.taxAmount, currencySymbol)}", InterestAmber)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                ResultMetricRow("Final Price", FormatUtils.formatMoney(result.finalPrice, currencySymbol), MaterialTheme.colorScheme.primary, true)
            }
        }
        val summary = "Original: ${FormatUtils.formatMoney(result.originalPrice, currencySymbol)}\nDiscount: ${result.discountPercent}% (${FormatUtils.formatMoney(result.discountAmount, currencySymbol)} saved)\nFinal Price: ${FormatUtils.formatMoney(result.finalPrice, currencySymbol)}"
        ResultActionRow(
            onReset = { priceText = "2499"; discountText = "25"; taxText = "0" },
            onCopy = { FeedbackUtils.copyToClipboard(context, "Discount", summary) },
            onShare = { FeedbackUtils.shareText(context, "Discount Result", summary) },
            onSave = {
                onSave("Discount Calculator", "${FormatUtils.formatMoney(result.originalPrice, currencySymbol)} - ${result.discountPercent}%", FormatUtils.formatMoney(result.finalPrice, currencySymbol), "Saved ${FormatUtils.formatMoney(result.discountAmount, currencySymbol)}")
                Toast.makeText(context, "Saved to History", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun ProfitLossCalculatorContent(
    currencySymbol: String,
    onSave: (String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var costText by remember { mutableStateOf("1200") }
    var sellText by remember { mutableStateOf("1560") }

    val result = remember(costText, sellText) {
        val cp = costText.toDoubleOrNull()
        val sp = sellText.toDoubleOrNull()
        if (cp != null && sp != null && cp > 0 && sp >= 0) {
            FinancialEngine.calculateProfitLoss(cp, sp)
        } else null
    }

    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
            FinanceInputField("Cost Price (CP)", costText, { costText = it }, prefix = "$currencySymbol ", testTag = "pl_cost_input")
            FinanceInputField("Selling Price (SP)", sellText, { sellText = it }, prefix = "$currencySymbol ", testTag = "pl_sell_input")
        }
    }

    if (result != null) {
        val accent = if (result.isProfit) ProfitEmerald else LossRose
        val label = if (result.isProfit) "Net Profit" else "Net Loss"
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.16f))) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Text(label, style = MaterialTheme.typography.titleMedium, color = accent)
                Text(FormatUtils.formatMoney(result.difference, currencySymbol), fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 30.sp, color = accent)
                Text("${FormatUtils.formatDecimal(result.percentageOnCost, 2)}% on Cost Price", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }
        }
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
            Column(modifier = Modifier.padding(16.dp)) {
                ResultMetricRow("Cost Price", FormatUtils.formatMoney(result.costPrice, currencySymbol))
                ResultMetricRow("Selling Price", FormatUtils.formatMoney(result.sellingPrice, currencySymbol))
                ResultMetricRow("$label % (Markup)", FormatUtils.formatPercent(result.percentageOnCost), accent, true)
                ResultMetricRow("Profit/Loss Margin on SP", FormatUtils.formatPercent(result.marginOnSelling))
            }
        }
        val summary = "CP: ${FormatUtils.formatMoney(result.costPrice, currencySymbol)}, SP: ${FormatUtils.formatMoney(result.sellingPrice, currencySymbol)}\n$label: ${FormatUtils.formatMoney(result.difference, currencySymbol)} (${FormatUtils.formatPercent(result.percentageOnCost)})"
        ResultActionRow(
            onReset = { costText = "1200"; sellText = "1560" },
            onCopy = { FeedbackUtils.copyToClipboard(context, "Profit & Loss", summary) },
            onShare = { FeedbackUtils.shareText(context, "Profit & Loss", summary) },
            onSave = {
                onSave("Profit & Loss", "CP ${FormatUtils.formatDecimal(result.costPrice, 0)} → SP ${FormatUtils.formatDecimal(result.sellingPrice, 0)}", "$label ${FormatUtils.formatMoney(result.difference, currencySymbol)}", FormatUtils.formatPercent(result.percentageOnCost))
                Toast.makeText(context, "Saved to History", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun TaxCalculatorContent(
    currencySymbol: String,
    onSave: (String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var incomeText by remember { mutableStateOf("1400000") }
    var deductionsText by remember { mutableStateOf("150000") }
    var useNewRegime by remember { mutableStateOf(true) }

    val income = incomeText.toDoubleOrNull()
    val deductions = deductionsText.toDoubleOrNull() ?: 0.0

    val activeTax = remember(income, deductions, useNewRegime) {
        if (income != null && income >= 0 && deductions >= 0) {
            FinancialEngine.calculateIncomeTax(income, useNewRegime, deductions)
        } else null
    }
    val compareTax = remember(income, deductions, useNewRegime) {
        if (income != null && income >= 0 && deductions >= 0) {
            FinancialEngine.calculateIncomeTax(income, !useNewRegime, deductions)
        } else null
    }

    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = useNewRegime, onClick = { useNewRegime = true }, label = { Text("New Regime") })
                FilterChip(selected = !useNewRegime, onClick = { useNewRegime = false }, label = { Text("Old Regime") })
            }
            FinanceInputField("Annual Gross Income", incomeText, { incomeText = it }, prefix = "$currencySymbol ", testTag = "tax_income_input")
            if (!useNewRegime) {
                FinanceInputField("Deductions (80C, 80D, HRA)", deductionsText, { deductionsText = it }, prefix = "$currencySymbol ")
            } else {
                Text(
                    "Standard Deduction of ${currencySymbol}75,000 applied automatically. Rebate up to ₹12L taxable income.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (activeTax != null) {
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Text("Total Tax (${activeTax.regimeName})", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
                Text(FormatUtils.formatMoney(activeTax.totalTax, currencySymbol), fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 30.sp, color = MaterialTheme.colorScheme.onPrimary)
                Text("Effective Rate: ${FormatUtils.formatPercent(activeTax.effectiveTaxRatePercent)} • Monthly: ${FormatUtils.formatMoney(activeTax.totalTax / 12.0, currencySymbol)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
            }
        }
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
            Column(modifier = Modifier.padding(16.dp)) {
                ResultMetricRow("Standard Deduction", FormatUtils.formatMoney(activeTax.standardDeduction, currencySymbol))
                if (activeTax.otherDeductions > 0) ResultMetricRow("Other Deductions", FormatUtils.formatMoney(activeTax.otherDeductions, currencySymbol))
                ResultMetricRow("Taxable Income", FormatUtils.formatMoney(activeTax.taxableIncome, currencySymbol))
                ResultMetricRow("Slab Base Tax", FormatUtils.formatMoney(activeTax.baseTax, currencySymbol))
                if (activeTax.rebate > 0) ResultMetricRow("Section 87A Rebate", "- ${FormatUtils.formatMoney(activeTax.rebate, currencySymbol)}", ProfitEmerald)
                ResultMetricRow("Health & Education Cess (4%)", FormatUtils.formatMoney(activeTax.cess, currencySymbol))
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                ResultMetricRow("Net Annual Income", FormatUtils.formatMoney(activeTax.netIncomeAfterTax, currencySymbol), MaterialTheme.colorScheme.primary, true)
                if (compareTax != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${compareTax.regimeName} estimate: ${FormatUtils.formatMoney(compareTax.totalTax, currencySymbol)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
        BreakdownDonutCard(
            title = "Post-Tax Income vs Tax",
            primaryLabel = "Net Income",
            primaryAmount = activeTax.netIncomeAfterTax,
            primaryColor = MaterialTheme.colorScheme.primary,
            secondaryLabel = "Total Tax",
            secondaryAmount = activeTax.totalTax,
            secondaryColor = InterestAmber,
            currencySymbol = currencySymbol
        )
        val summary = "Income Tax (${activeTax.regimeName})\nIncome: ${FormatUtils.formatMoney(activeTax.annualIncome, currencySymbol)}\nTaxable: ${FormatUtils.formatMoney(activeTax.taxableIncome, currencySymbol)}\nTotal Tax: ${FormatUtils.formatMoney(activeTax.totalTax, currencySymbol)} (${FormatUtils.formatPercent(activeTax.effectiveTaxRatePercent)})"
        ResultActionRow(
            onReset = { incomeText = "1400000"; deductionsText = "150000"; useNewRegime = true },
            onCopy = { FeedbackUtils.copyToClipboard(context, "Income Tax", summary) },
            onShare = { FeedbackUtils.shareText(context, "Income Tax Result", summary) },
            onSave = {
                onSave("Income Tax", "${activeTax.regimeName} • ${FormatUtils.formatMoney(activeTax.annualIncome, currencySymbol)}", "Tax ${FormatUtils.formatMoney(activeTax.totalTax, currencySymbol)}", FormatUtils.formatPercent(activeTax.effectiveTaxRatePercent))
                Toast.makeText(context, "Saved to History", Toast.LENGTH_SHORT).show()
            }
        )
    }
}
