package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.DeveloperFooterBanner
import com.example.ui.model.ToolCatalog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceToolDetailScreen(
    toolId: String,
    currencySymbol: String,
    onSaveHistory: (category: String, title: String, expression: String, result: String, details: String) -> Unit,
    onBack: () -> Unit
) {
    // Loan variants use the full EMI + Amortization + Chart screen
    if (toolId in setOf("emi", "personal_loan", "home_loan", "car_loan", "bike_loan")) {
        EmiLoanCalculatorScreen(
            loanTypeId = toolId,
            currencySymbol = currencySymbol,
            onSaveHistory = onSaveHistory,
            onBack = onBack
        )
        return
    }

    val toolTitle = ToolCatalog.findById(toolId)?.title ?: "Financial Calculator"
    val saveFn: (String, String, String, String) -> Unit = { title, expr, res, details ->
        onSaveHistory("Finance", title, expr, res, details)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(toolTitle) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("finance_detail_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .testTag("finance_tool_$toolId")
        ) {
            when (toolId) {
                "gst" -> GstCalculatorContent(currencySymbol, saveFn)
                "discount" -> DiscountCalculatorContent(currencySymbol, saveFn)
                "simple_interest" -> SimpleInterestContent(currencySymbol, saveFn)
                "compound_interest" -> CompoundInterestContent(isFdMode = false, currencySymbol = currencySymbol, onSave = saveFn)
                "sip" -> SipCalculatorContent(currencySymbol, saveFn)
                "fd" -> CompoundInterestContent(isFdMode = true, currencySymbol = currencySymbol, onSave = saveFn)
                "rd" -> RdCalculatorContent(currencySymbol, saveFn)
                "percentage" -> PercentageCalculatorContent(saveFn)
                "profit_loss" -> ProfitLossCalculatorContent(currencySymbol, saveFn)
                "salary" -> SalaryCalculatorContent(currencySymbol, saveFn)
                "tax" -> TaxCalculatorContent(currencySymbol, saveFn)
                "currency" -> CurrencyCalculatorContent(saveFn)
            }
            DeveloperFooterBanner()
        }
    }
}
