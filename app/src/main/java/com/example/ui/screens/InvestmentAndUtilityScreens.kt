package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CompoundingFrequency
import com.example.domain.FinancialEngine
import com.example.domain.PercentageMode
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
fun SimpleInterestContent(
    currencySymbol: String,
    onSave: (String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var principalText by remember { mutableStateOf("100000") }
    var rateText by remember { mutableStateOf("8") }
    var timeText by remember { mutableStateOf("5") }
    var inYears by remember { mutableStateOf(true) }

    val result = remember(principalText, rateText, timeText, inYears) {
        val p = principalText.toDoubleOrNull()
        val r = rateText.toDoubleOrNull()
        val t = timeText.toDoubleOrNull()
        if (p != null && r != null && t != null && p >= 0 && r >= 0 && t >= 0) {
            FinancialEngine.calculateSimpleInterest(p, r, if (inYears) t else t / 12.0)
        } else null
    }

    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
            FinanceInputField("Principal Amount", principalText, { principalText = it }, prefix = "$currencySymbol ")
            FinanceInputField("Annual Interest Rate", rateText, { rateText = it }, suffix = "%")
            FinanceInputField("Time Period", timeText, { timeText = it }, suffix = if (inYears) "Years" else "Months")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = inYears, onClick = { inYears = true }, label = { Text("Years") })
                FilterChip(selected = !inYears, onClick = { inYears = false }, label = { Text("Months") })
            }
        }
    }

    if (result != null) {
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Text("Total Maturity Amount", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
                Text(FormatUtils.formatMoney(result.totalAmount, currencySymbol), fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 30.sp, color = MaterialTheme.colorScheme.onPrimary)
            }
        }
        BreakdownDonutCard("Principal vs Interest", "Principal", result.principal, MaterialTheme.colorScheme.primary, "Interest", result.interestEarned, ProfitEmerald, currencySymbol)
        val summary = "Simple Interest\nPrincipal: ${FormatUtils.formatMoney(result.principal, currencySymbol)}\nInterest: ${FormatUtils.formatMoney(result.interestEarned, currencySymbol)}\nTotal: ${FormatUtils.formatMoney(result.totalAmount, currencySymbol)}"
        ResultActionRow(
            onReset = { principalText = "100000"; rateText = "8"; timeText = "5"; inYears = true },
            onCopy = { FeedbackUtils.copyToClipboard(context, "Simple Interest", summary) },
            onShare = { FeedbackUtils.shareText(context, "Simple Interest", summary) },
            onSave = {
                onSave("Simple Interest", "${FormatUtils.formatMoney(result.principal, currencySymbol)} @ $rateText%", FormatUtils.formatMoney(result.totalAmount, currencySymbol), "Interest: ${FormatUtils.formatMoney(result.interestEarned, currencySymbol)}")
                Toast.makeText(context, "Saved to History", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun CompoundInterestContent(
    isFdMode: Boolean,
    currencySymbol: String,
    onSave: (String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    val title = if (isFdMode) "FD Calculator" else "Compound Interest"
    var principalText by remember { mutableStateOf(if (isFdMode) "200000" else "100000") }
    var rateText by remember { mutableStateOf(if (isFdMode) "7.25" else "10") }
    var yearsText by remember { mutableStateOf("5") }
    var frequency by remember { mutableStateOf(if (isFdMode) CompoundingFrequency.QUARTERLY else CompoundingFrequency.YEARLY) }

    val result = remember(principalText, rateText, yearsText, frequency) {
        val p = principalText.toDoubleOrNull()
        val r = rateText.toDoubleOrNull()
        val y = yearsText.toDoubleOrNull()
        if (p != null && r != null && y != null && p >= 0 && r >= 0 && y >= 0) {
            FinancialEngine.calculateCompoundInterest(p, r, y, frequency)
        } else null
    }

    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
            FinanceInputField(if (isFdMode) "Deposit Amount" else "Principal Amount", principalText, { principalText = it }, prefix = "$currencySymbol ")
            FinanceInputField("Annual Interest Rate", rateText, { rateText = it }, suffix = "%")
            FinanceInputField("Duration", yearsText, { yearsText = it }, suffix = "Years")
            Text("Compounding Frequency", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                CompoundingFrequency.entries.forEach { freq ->
                    FilterChip(selected = frequency == freq, onClick = { frequency = freq }, label = { Text(freq.label) })
                }
            }
        }
    }

    if (result != null) {
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Text("Maturity Value", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
                Text(FormatUtils.formatMoney(result.totalAmount, currencySymbol), fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 30.sp, color = MaterialTheme.colorScheme.onPrimary)
                Text("Effective Annual Yield: ${FormatUtils.formatPercent(result.effectiveAnnualYieldPercent)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
            }
        }
        BreakdownDonutCard("Invested vs Returns", "Principal", result.principal, MaterialTheme.colorScheme.primary, "Interest", result.interestEarned, ProfitEmerald, currencySymbol)
        val summary = "$title (${frequency.label})\nInvested: ${FormatUtils.formatMoney(result.principal, currencySymbol)}\nInterest: ${FormatUtils.formatMoney(result.interestEarned, currencySymbol)}\nMaturity: ${FormatUtils.formatMoney(result.totalAmount, currencySymbol)}"
        ResultActionRow(
            onReset = { principalText = if (isFdMode) "200000" else "100000"; rateText = if (isFdMode) "7.25" else "10"; yearsText = "5" },
            onCopy = { FeedbackUtils.copyToClipboard(context, title, summary) },
            onShare = { FeedbackUtils.shareText(context, title, summary) },
            onSave = {
                onSave(title, "${FormatUtils.formatMoney(result.principal, currencySymbol)} @ $rateText% (${frequency.label})", FormatUtils.formatMoney(result.totalAmount, currencySymbol), "Interest: ${FormatUtils.formatMoney(result.interestEarned, currencySymbol)}")
                Toast.makeText(context, "Saved to History", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun SipCalculatorContent(
    currencySymbol: String,
    onSave: (String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var monthlyText by remember { mutableStateOf("10000") }
    var returnText by remember { mutableStateOf("12") }
    var yearsText by remember { mutableStateOf("10") }

    val result = remember(monthlyText, returnText, yearsText) {
        val m = monthlyText.toDoubleOrNull()
        val r = returnText.toDoubleOrNull()
        val y = yearsText.toDoubleOrNull()
        if (m != null && r != null && y != null && m > 0 && r >= 0 && y > 0) {
            runCatching { FinancialEngine.calculateSip(m, r, y) }.getOrNull()
        } else null
    }

    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
            FinanceInputField("Monthly SIP Investment", monthlyText, { monthlyText = it }, prefix = "$currencySymbol ", testTag = "sip_amount_input")
            FinanceInputField("Expected Annual Return", returnText, { returnText = it }, suffix = "%")
            FinanceInputField("Investment Horizon", yearsText, { yearsText = it }, suffix = "Years")
        }
    }

    if (result != null) {
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Text("Expected Wealth Value", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
                Text(FormatUtils.formatMoney(result.totalValue, currencySymbol), fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 30.sp, color = MaterialTheme.colorScheme.onPrimary)
                Text("${result.tenureMonths} monthly investments", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
            }
        }
        BreakdownDonutCard("Invested vs Wealth Gain", "Invested", result.totalInvested, MaterialTheme.colorScheme.primary, "Returns", result.estimatedReturns, ProfitEmerald, currencySymbol)
        val summary = "SIP Projection\nMonthly: ${FormatUtils.formatMoney(result.monthlyInvestment, currencySymbol)}\nInvested: ${FormatUtils.formatMoney(result.totalInvested, currencySymbol)}\nEst. Returns: ${FormatUtils.formatMoney(result.estimatedReturns, currencySymbol)}\nTotal Value: ${FormatUtils.formatMoney(result.totalValue, currencySymbol)}"
        ResultActionRow(
            onReset = { monthlyText = "10000"; returnText = "12"; yearsText = "10" },
            onCopy = { FeedbackUtils.copyToClipboard(context, "SIP", summary) },
            onShare = { FeedbackUtils.shareText(context, "SIP Projection", summary) },
            onSave = {
                onSave("SIP Calculator", "${FormatUtils.formatMoney(result.monthlyInvestment, currencySymbol)}/mo @ $returnText% (${yearsText}y)", FormatUtils.formatMoney(result.totalValue, currencySymbol), "Gain: ${FormatUtils.formatMoney(result.estimatedReturns, currencySymbol)}")
                Toast.makeText(context, "Saved to History", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun RdCalculatorContent(
    currencySymbol: String,
    onSave: (String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var depositText by remember { mutableStateOf("5000") }
    var rateText by remember { mutableStateOf("7.0") }
    var monthsText by remember { mutableStateOf("60") }

    val result = remember(depositText, rateText, monthsText) {
        val d = depositText.toDoubleOrNull()
        val r = rateText.toDoubleOrNull()
        val m = monthsText.toIntOrNull()
        if (d != null && r != null && m != null && d > 0 && r >= 0 && m in 1..600) {
            FinancialEngine.calculateRd(d, r, m)
        } else null
    }

    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
            FinanceInputField("Monthly Deposit", depositText, { depositText = it }, prefix = "$currencySymbol ")
            FinanceInputField("Annual Interest Rate", rateText, { rateText = it }, suffix = "%")
            FinanceInputField("Tenure", monthsText, { monthsText = it }, suffix = "Months")
        }
    }

    if (result != null) {
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Text("RD Maturity Value", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
                Text(FormatUtils.formatMoney(result.maturityValue, currencySymbol), fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 30.sp, color = MaterialTheme.colorScheme.onPrimary)
            }
        }
        BreakdownDonutCard("Deposits vs Interest", "Deposited", result.totalDeposited, MaterialTheme.colorScheme.primary, "Interest", result.interestEarned, ProfitEmerald, currencySymbol)
        val summary = "RD Calculation (${result.tenureMonths}m)\nDeposited: ${FormatUtils.formatMoney(result.totalDeposited, currencySymbol)}\nInterest: ${FormatUtils.formatMoney(result.interestEarned, currencySymbol)}\nMaturity: ${FormatUtils.formatMoney(result.maturityValue, currencySymbol)}"
        ResultActionRow(
            onReset = { depositText = "5000"; rateText = "7.0"; monthsText = "60" },
            onCopy = { FeedbackUtils.copyToClipboard(context, "RD", summary) },
            onShare = { FeedbackUtils.shareText(context, "RD Calculation", summary) },
            onSave = {
                onSave("RD Calculator", "${FormatUtils.formatMoney(result.monthlyDeposit, currencySymbol)}/mo (${result.tenureMonths}m)", FormatUtils.formatMoney(result.maturityValue, currencySymbol), "Interest: ${FormatUtils.formatMoney(result.interestEarned, currencySymbol)}")
                Toast.makeText(context, "Saved to History", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun PercentageCalculatorContent(
    onSave: (String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var mode by remember { mutableStateOf(PercentageMode.PERCENT_OF) }
    var xText by remember { mutableStateOf("15") }
    var yText by remember { mutableStateOf("2000") }
    var isIncrease by remember { mutableStateOf(true) }

    val computed = remember(mode, xText, yText, isIncrease) {
        val x = xText.toDoubleOrNull()
        val y = yText.toDoubleOrNull()
        if (x != null && y != null) runCatching { FinancialEngine.calculatePercentage(mode, x, y, isIncrease) }.getOrNull()
        else null
    }

    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                PercentageMode.entries.forEach { m ->
                    FilterChip(selected = mode == m, onClick = { mode = m }, label = { Text(m.label) })
                }
            }
            if (mode == PercentageMode.INCREASE_DECREASE) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = isIncrease, onClick = { isIncrease = true }, label = { Text("Increase (+)") })
                    FilterChip(selected = !isIncrease, onClick = { isIncrease = false }, label = { Text("Decrease (-)") })
                }
            }
            FinanceInputField(
                label = when (mode) {
                    PercentageMode.PERCENT_OF -> "Percentage (X)"
                    PercentageMode.WHAT_PERCENT -> "Part Value (X)"
                    PercentageMode.PERCENT_CHANGE -> "Original Value (X)"
                    PercentageMode.INCREASE_DECREASE -> "Percentage (X)"
                },
                value = xText,
                onValueChange = { xText = it }
            )
            FinanceInputField(
                label = when (mode) {
                    PercentageMode.PERCENT_OF -> "Base Value (Y)"
                    PercentageMode.WHAT_PERCENT -> "Total Value (Y)"
                    PercentageMode.PERCENT_CHANGE -> "New Value (Y)"
                    PercentageMode.INCREASE_DECREASE -> "Base Value (Y)"
                },
                value = yText,
                onValueChange = { yText = it }
            )
        }
    }

    if (computed != null) {
        val formatted = if (mode == PercentageMode.WHAT_PERCENT || mode == PercentageMode.PERCENT_CHANGE) {
            FormatUtils.formatPercent(computed)
        } else {
            FormatUtils.formatDecimal(computed, 4)
        }
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Text(mode.label, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
                Text(formatted, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 32.sp, color = MaterialTheme.colorScheme.onPrimary)
            }
        }
        ResultActionRow(
            onReset = { xText = "15"; yText = "2000" },
            onCopy = { FeedbackUtils.copyToClipboard(context, "Percentage", formatted) },
            onShare = { FeedbackUtils.shareText(context, "Percentage Calculation", "${mode.label} ($xText, $yText) = $formatted") },
            onSave = {
                onSave("Percentage", "${mode.label}: $xText, $yText", formatted, "")
                Toast.makeText(context, "Saved to History", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun SalaryCalculatorContent(
    currencySymbol: String,
    onSave: (String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var annualText by remember { mutableStateOf("1200000") }
    var basicPctText by remember { mutableStateOf("40") }
    var pfPctText by remember { mutableStateOf("12") }
    var ptText by remember { mutableStateOf("200") }

    val result = remember(annualText, basicPctText, pfPctText, ptText) {
        val g = annualText.toDoubleOrNull()
        val b = basicPctText.toDoubleOrNull() ?: 40.0
        val pf = pfPctText.toDoubleOrNull() ?: 12.0
        val pt = ptText.toDoubleOrNull() ?: 0.0
        if (g != null && g > 0 && b in 1.0..100.0 && pf >= 0 && pt >= 0) {
            runCatching { FinancialEngine.calculateSalary(g, b, 40.0, pf, pt) }.getOrNull()
        } else null
    }

    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
            FinanceInputField("Annual Gross Salary (CTC)", annualText, { annualText = it }, prefix = "$currencySymbol ")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FinanceInputField("Basic %", basicPctText, { basicPctText = it }, suffix = "%", modifier = Modifier.weight(1f))
                FinanceInputField("PF % of Basic", pfPctText, { pfPctText = it }, suffix = "%", modifier = Modifier.weight(1f))
            }
            FinanceInputField("Monthly Professional Tax", ptText, { ptText = it }, prefix = "$currencySymbol ")
        }
    }

    if (result != null) {
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Text("Monthly Net Take-Home", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
                Text(FormatUtils.formatMoney(result.monthlyNetTakeHome, currencySymbol), fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 30.sp, color = MaterialTheme.colorScheme.onPrimary)
                Text("Annual In-Hand: ${FormatUtils.formatMoney(result.annualNetTakeHome, currencySymbol)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
            }
        }
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Monthly Earnings", style = MaterialTheme.typography.titleMedium)
                ResultMetricRow("Gross Monthly", FormatUtils.formatMoney(result.monthlyGross, currencySymbol))
                ResultMetricRow("Basic Salary", FormatUtils.formatMoney(result.monthlyBasic, currencySymbol))
                ResultMetricRow("HRA", FormatUtils.formatMoney(result.monthlyHra, currencySymbol))
                ResultMetricRow("Special Allowance", FormatUtils.formatMoney(result.monthlySpecialAllowance, currencySymbol))
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Text("Monthly Deductions", style = MaterialTheme.typography.titleMedium)
                ResultMetricRow("Provident Fund (PF)", "- ${FormatUtils.formatMoney(result.monthlyPfDeduction, currencySymbol)}", InterestAmber)
                ResultMetricRow("Professional Tax", "- ${FormatUtils.formatMoney(result.monthlyProfessionalTax, currencySymbol)}", InterestAmber)
                ResultMetricRow("Est. Income Tax", "- ${FormatUtils.formatMoney(result.monthlyIncomeTax, currencySymbol)}", LossRose)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                ResultMetricRow("Total Deductions", FormatUtils.formatMoney(result.monthlyTotalDeductions, currencySymbol), LossRose, true)
            }
        }
        val summary = "Salary Breakdown\nAnnual Gross: ${FormatUtils.formatMoney(result.annualGross, currencySymbol)}\nMonthly Net: ${FormatUtils.formatMoney(result.monthlyNetTakeHome, currencySymbol)}\nMonthly Deductions: ${FormatUtils.formatMoney(result.monthlyTotalDeductions, currencySymbol)}"
        ResultActionRow(
            onReset = { annualText = "1200000"; basicPctText = "40"; pfPctText = "12"; ptText = "200" },
            onCopy = { FeedbackUtils.copyToClipboard(context, "Salary", summary) },
            onShare = { FeedbackUtils.shareText(context, "Salary Breakdown", summary) },
            onSave = {
                onSave("Salary Calculator", "CTC ${FormatUtils.formatMoney(result.annualGross, currencySymbol)}", "Net ${FormatUtils.formatMoney(result.monthlyNetTakeHome, currencySymbol)}/mo", "Deductions: ${FormatUtils.formatMoney(result.monthlyTotalDeductions, currencySymbol)}")
                Toast.makeText(context, "Saved to History", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun CurrencyCalculatorContent(
    onSave: (String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var fromCode by remember { mutableStateOf("USD") }
    var toCode by remember { mutableStateOf("INR") }
    var amountText by remember { mutableStateOf("100") }
    var rateText by remember { mutableStateOf("84.50") }

    val quickPairs = listOf(
        Triple("USD", "INR", "84.50"),
        Triple("EUR", "INR", "91.20"),
        Triple("GBP", "INR", "106.80"),
        Triple("USD", "EUR", "0.92"),
        Triple("AED", "INR", "23.00")
    )

    val amount = amountText.toDoubleOrNull()
    val rate = rateText.toDoubleOrNull()
    val converted = remember(amount, rate) {
        if (amount != null && rate != null && amount >= 0 && rate > 0) {
            FinancialEngine.convertCurrency(amount, rate)
        } else null
    }

    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
            Text(
                "Offline manual exchange rate converter. Edit rate anytime for exact bank/forex quotes.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                quickPairs.forEach { (f, t, r) ->
                    FilterChip(
                        selected = fromCode == f && toCode == t,
                        onClick = { fromCode = f; toCode = t; rateText = r },
                        label = { Text("$f → $t") }
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = fromCode,
                    onValueChange = { if (it.length <= 5) fromCode = it.uppercase() },
                    label = { Text("From") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        val tmp = fromCode; fromCode = toCode; toCode = tmp
                        rate?.takeIf { it > 0 }?.let { rateText = FormatUtils.formatDecimal(1.0 / it, 6) }
                    },
                    modifier = Modifier.testTag("currency_swap_button")
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap currencies")
                }
                OutlinedTextField(
                    value = toCode,
                    onValueChange = { if (it.length <= 5) toCode = it.uppercase() },
                    label = { Text("To") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            FinanceInputField("Amount ($fromCode)", amountText, { amountText = it }, testTag = "currency_amount_input")
            FinanceInputField("Exchange Rate (1 $fromCode = ? $toCode)", rateText, { rateText = it }, testTag = "currency_rate_input")
        }
    }

    if (converted != null) {
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Text("$amountText $fromCode =", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
                Text("${FormatUtils.formatDecimal(converted, 4)} $toCode", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 30.sp, color = MaterialTheme.colorScheme.onPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Manual rate: 1 $fromCode = $rateText $toCode", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
            }
        }
        val summary = "$amountText $fromCode = ${FormatUtils.formatDecimal(converted, 4)} $toCode (Rate: 1 $fromCode = $rateText $toCode)"
        ResultActionRow(
            onReset = { fromCode = "USD"; toCode = "INR"; amountText = "100"; rateText = "84.50" },
            onCopy = { FeedbackUtils.copyToClipboard(context, "Currency", summary) },
            onShare = { FeedbackUtils.shareText(context, "Currency Conversion", summary) },
            onSave = {
                onSave("Currency", "$amountText $fromCode → $toCode", "${FormatUtils.formatDecimal(converted, 4)} $toCode", "Rate: $rateText")
                Toast.makeText(context, "Saved to History", Toast.LENGTH_SHORT).show()
            }
        )
    }
}
