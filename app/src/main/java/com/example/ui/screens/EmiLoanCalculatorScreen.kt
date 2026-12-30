package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.FinancialEngine
import com.example.ui.components.BreakdownDonutCard
import com.example.ui.components.DeveloperFooterBanner
import com.example.ui.components.FinanceInputField
import com.example.ui.components.ResultActionRow
import com.example.ui.components.ResultMetricRow
import com.example.ui.theme.InterestAmber
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.util.FeedbackUtils
import com.example.util.FormatUtils

data class LoanPreset(
    val title: String,
    val defaultAmount: String,
    val defaultRate: String,
    val defaultTenure: String,
    val defaultInYears: Boolean,
    val note: String
)

fun loanPresetFor(loanTypeId: String): LoanPreset = when (loanTypeId) {
    "personal_loan" -> LoanPreset(
        title = "Personal Loan Calculator",
        defaultAmount = "300000",
        defaultRate = "12.5",
        defaultTenure = "3",
        defaultInYears = true,
        note = "Typical personal loan rates: 10% – 18% p.a."
    )
    "home_loan" -> LoanPreset(
        title = "Home Loan Calculator",
        defaultAmount = "4500000",
        defaultRate = "8.75",
        defaultTenure = "20",
        defaultInYears = true,
        note = "Typical home loan tenure: 15 – 30 years."
    )
    "car_loan" -> LoanPreset(
        title = "Car Loan Calculator",
        defaultAmount = "800000",
        defaultRate = "9.2",
        defaultTenure = "5",
        defaultInYears = true,
        note = "Typical auto loan tenure: 3 – 7 years."
    )
    "bike_loan" -> LoanPreset(
        title = "Bike Loan Calculator",
        defaultAmount = "120000",
        defaultRate = "10.8",
        defaultTenure = "36",
        defaultInYears = false,
        note = "Typical two-wheeler loan tenure: 12 – 48 months."
    )
    else -> LoanPreset(
        title = "EMI Calculator",
        defaultAmount = "500000",
        defaultRate = "9.5",
        defaultTenure = "5",
        defaultInYears = true,
        note = "Standard reducing-balance EMI formula (double precision)."
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmiLoanCalculatorScreen(
    loanTypeId: String,
    currencySymbol: String,
    onSaveHistory: (category: String, title: String, expression: String, result: String, details: String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val preset = remember(loanTypeId) { loanPresetFor(loanTypeId) }

    var amountText by remember(loanTypeId) { mutableStateOf(preset.defaultAmount) }
    var rateText by remember(loanTypeId) { mutableStateOf(preset.defaultRate) }
    var tenureText by remember(loanTypeId) { mutableStateOf(preset.defaultTenure) }
    var isYears by remember(loanTypeId) { mutableStateOf(preset.defaultInYears) }
    var showSchedule by remember { mutableStateOf(false) }

    val amount = amountText.toDoubleOrNull()
    val rate = rateText.toDoubleOrNull()
    val rawTenure = tenureText.toDoubleOrNull()
    val tenureMonths = rawTenure?.let { if (isYears) (it * 12).toInt() else it.toInt() }

    val amountError = if (amountText.isNotBlank() && (amount == null || amount <= 0)) "Enter valid loan amount > 0" else null
    val rateError = if (rateText.isNotBlank() && (rate == null || rate < 0 || rate > 100)) "Rate must be 0%–100%" else null
    val tenureError = if (tenureText.isNotBlank() && (tenureMonths == null || tenureMonths !in 1..600)) "1–600 months allowed" else null

    val loanResult = remember(amount, rate, tenureMonths) {
        if (amount != null && rate != null && tenureMonths != null &&
            amount > 0 && rate in 0.0..100.0 && tenureMonths in 1..600
        ) {
            runCatching { FinancialEngine.calculateLoan(amount, rate, tenureMonths) }.getOrNull()
        } else null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(preset.title) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("emi_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("emi_calculator_screen")
        ) {
            // Input Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = preset.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FinanceInputField(
                            label = "Loan Amount",
                            value = amountText,
                            onValueChange = { amountText = it },
                            prefix = "$currencySymbol ",
                            errorText = amountError,
                            testTag = "emi_amount_input"
                        )
                        FinanceInputField(
                            label = "Annual Interest Rate",
                            value = rateText,
                            onValueChange = { rateText = it },
                            suffix = "% p.a.",
                            errorText = rateError,
                            testTag = "emi_rate_input"
                        )
                        FinanceInputField(
                            label = "Loan Tenure",
                            value = tenureText,
                            onValueChange = { tenureText = it },
                            suffix = if (isYears) "Years" else "Months",
                            errorText = tenureError,
                            testTag = "emi_tenure_input"
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = isYears,
                                onClick = {
                                    if (!isYears) {
                                        rawTenure?.let { tenureText = FormatUtils.formatDecimal(it / 12.0, 2) }
                                        isYears = true
                                    }
                                },
                                label = { Text("Years") },
                                modifier = Modifier.testTag("emi_unit_years")
                            )
                            FilterChip(
                                selected = !isYears,
                                onClick = {
                                    if (isYears) {
                                        rawTenure?.let { tenureText = (it * 12).toInt().toString() }
                                        isYears = false
                                    }
                                },
                                label = { Text("Months") },
                                modifier = Modifier.testTag("emi_unit_months")
                            )
                        }
                    }
                }
            }

            if (loanResult != null) {
                // Hero Monthly EMI Card
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Text(
                                text = "Monthly EMI",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = FormatUtils.formatMoney(loanResult.monthlyEmi, currencySymbol),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 32.sp,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.testTag("emi_result_value")
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${loanResult.tenureMonths} monthly installments at ${FormatUtils.formatDecimal(loanResult.annualRatePercent, 2)}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                // Breakdown Metrics
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Payment Breakdown", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            ResultMetricRow(
                                label = "Principal Amount",
                                value = FormatUtils.formatMoney(loanResult.principal, currencySymbol)
                            )
                            ResultMetricRow(
                                label = "Total Interest Payable",
                                value = FormatUtils.formatMoney(loanResult.totalInterest, currencySymbol),
                                valueColor = InterestAmber
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            ResultMetricRow(
                                label = "Total Payment (Principal + Interest)",
                                value = FormatUtils.formatMoney(loanResult.totalPayment, currencySymbol),
                                valueColor = MaterialTheme.colorScheme.primary,
                                isBold = true
                            )
                            val firstRow = loanResult.schedule.firstOrNull()
                            if (firstRow != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Month 1 Split: Principal ${FormatUtils.formatMoney(firstRow.principalPaid, currencySymbol)}  •  Interest ${FormatUtils.formatMoney(firstRow.interestPaid, currencySymbol)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Donut Chart
                item {
                    BreakdownDonutCard(
                        title = "Principal vs Interest Chart",
                        primaryLabel = "Principal",
                        primaryAmount = loanResult.principal,
                        primaryColor = MaterialTheme.colorScheme.primary,
                        secondaryLabel = "Interest",
                        secondaryAmount = loanResult.totalInterest,
                        secondaryColor = InterestAmber,
                        currencySymbol = currencySymbol
                    )
                }

                // Actions: Reset, Copy, Share, Save
                item {
                    val summary = buildString {
                        appendLine(preset.title)
                        appendLine("Loan Amount: ${FormatUtils.formatMoney(loanResult.principal, currencySymbol)}")
                        appendLine("Interest Rate: ${FormatUtils.formatDecimal(loanResult.annualRatePercent, 2)}% p.a.")
                        appendLine("Tenure: ${loanResult.tenureMonths} months")
                        appendLine("Monthly EMI: ${FormatUtils.formatMoney(loanResult.monthlyEmi, currencySymbol)}")
                        appendLine("Total Interest: ${FormatUtils.formatMoney(loanResult.totalInterest, currencySymbol)}")
                        append("Total Payment: ${FormatUtils.formatMoney(loanResult.totalPayment, currencySymbol)}")
                    }
                    ResultActionRow(
                        onReset = {
                            amountText = preset.defaultAmount
                            rateText = preset.defaultRate
                            tenureText = preset.defaultTenure
                            isYears = preset.defaultInYears
                        },
                        onCopy = { FeedbackUtils.copyToClipboard(context, preset.title, summary) },
                        onShare = { FeedbackUtils.shareText(context, preset.title, summary) },
                        onSave = {
                            onSaveHistory(
                                "Finance",
                                preset.title,
                                "${FormatUtils.formatMoney(loanResult.principal, currencySymbol)} @ ${loanResult.annualRatePercent}% (${loanResult.tenureMonths}m)",
                                "EMI ${FormatUtils.formatMoney(loanResult.monthlyEmi, currencySymbol)}/mo",
                                "Total Interest: ${FormatUtils.formatMoney(loanResult.totalInterest, currencySymbol)}"
                            )
                            android.widget.Toast.makeText(context, "Saved to History", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                // Amortization Schedule Toggle
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Amortization Schedule (${loanResult.schedule.size} mo)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            TextButton(
                                onClick = { showSchedule = !showSchedule },
                                modifier = Modifier.testTag("toggle_schedule_button")
                            ) {
                                Text(if (showSchedule) "Hide" else "View")
                                Icon(
                                    if (showSchedule) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = null
                                )
                            }
                        }
                    }
                }

                if (showSchedule) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text("Mo", modifier = Modifier.weight(0.6f), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Text("Principal", modifier = Modifier.weight(1.2f), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            Text("Interest", modifier = Modifier.weight(1.1f), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            Text("Balance", modifier = Modifier.weight(1.3f), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }
                    }
                    items(loanResult.schedule, key = { it.month }) { row ->
                        Surface(
                            color = if (row.month % 2 == 0) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "${row.month}",
                                    modifier = Modifier.weight(0.6f),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = FormatUtils.formatDecimal(row.principalPaid, 0),
                                    modifier = Modifier.weight(1.2f),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.End,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = FormatUtils.formatDecimal(row.interestPaid, 0),
                                    modifier = Modifier.weight(1.1f),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.End,
                                    color = InterestAmber
                                )
                                Text(
                                    text = FormatUtils.formatDecimal(row.remainingBalance, 0),
                                    modifier = Modifier.weight(1.3f),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }
                }
            }

            item { DeveloperFooterBanner() }
        }
    }
}
