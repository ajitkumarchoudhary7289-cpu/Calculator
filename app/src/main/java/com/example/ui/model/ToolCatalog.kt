package com.example.ui.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector

enum class ToolGroup(val label: String) {
    CORE("Core"),
    LOANS("Loans & EMI"),
    TAX_BUSINESS("Tax & Business"),
    INVESTMENTS("Investments & Wealth"),
    UTILITY("Everyday Finance")
}

data class CalcToolInfo(
    val id: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val icon: ImageVector,
    val group: ToolGroup,
    val route: String
)

object ToolCatalog {
    val coreTools = listOf(
        CalcToolInfo(
            id = "standard",
            title = "Standard Calculator",
            shortTitle = "Calculator",
            subtitle = "Arithmetic, brackets, √, x², 1/x",
            icon = Icons.Rounded.Calculate,
            group = ToolGroup.CORE,
            route = "calculator"
        ),
        CalcToolInfo(
            id = "scientific",
            title = "Scientific Calculator",
            shortTitle = "Scientific",
            subtitle = "Trig, inverse, log, ln, factorial",
            icon = Icons.Rounded.Science,
            group = ToolGroup.CORE,
            route = "scientific"
        ),
        CalcToolInfo(
            id = "emi",
            title = "EMI Calculator",
            shortTitle = "EMI Loan",
            subtitle = "Monthly EMI, chart & schedule",
            icon = Icons.Rounded.AccountBalance,
            group = ToolGroup.LOANS,
            route = "emi"
        ),
        CalcToolInfo(
            id = "converter",
            title = "Unit Converter",
            shortTitle = "Converter",
            subtitle = "8 categories: Length to Data",
            icon = Icons.Rounded.SwapHoriz,
            group = ToolGroup.CORE,
            route = "converter"
        ),
        CalcToolInfo(
            id = "smart_text",
            title = "Easy Bill & Smart Text",
            shortTitle = "Easy Bill",
            subtitle = "Add items easily or type text & export PDF",
            icon = Icons.Rounded.ReceiptLong,
            group = ToolGroup.CORE,
            route = "smart_text"
        )
    )

    val financeTools = listOf(
        // Featured EMI
        CalcToolInfo(
            id = "emi",
            title = "EMI Calculator",
            shortTitle = "EMI",
            subtitle = "Loan EMI, breakdown & chart",
            icon = Icons.Rounded.AccountBalance,
            group = ToolGroup.LOANS,
            route = "emi"
        ),
        // 1-4 Loans
        CalcToolInfo(
            id = "personal_loan",
            title = "Personal Loan",
            shortTitle = "Personal Loan",
            subtitle = "Unsecured loan EMI & schedule",
            icon = Icons.Rounded.Person,
            group = ToolGroup.LOANS,
            route = "finance_tool/personal_loan"
        ),
        CalcToolInfo(
            id = "home_loan",
            title = "Home Loan",
            shortTitle = "Home Loan",
            subtitle = "Mortgage EMI up to 30+ years",
            icon = Icons.Rounded.HomeWork,
            group = ToolGroup.LOANS,
            route = "finance_tool/home_loan"
        ),
        CalcToolInfo(
            id = "car_loan",
            title = "Car Loan",
            shortTitle = "Car Loan",
            subtitle = "Auto financing with interest chart",
            icon = Icons.Rounded.DirectionsCar,
            group = ToolGroup.LOANS,
            route = "finance_tool/car_loan"
        ),
        CalcToolInfo(
            id = "bike_loan",
            title = "Bike Loan",
            shortTitle = "Bike Loan",
            subtitle = "Two-wheeler EMI & total cost",
            icon = Icons.Rounded.TwoWheeler,
            group = ToolGroup.LOANS,
            route = "finance_tool/bike_loan"
        ),
        // 5-6 Tax & Discount
        CalcToolInfo(
            id = "gst",
            title = "GST Calculator",
            shortTitle = "GST",
            subtitle = "5%, 12%, 18%, 28% & custom",
            icon = Icons.Rounded.ReceiptLong,
            group = ToolGroup.TAX_BUSINESS,
            route = "finance_tool/gst"
        ),
        CalcToolInfo(
            id = "discount",
            title = "Discount Calculator",
            shortTitle = "Discount",
            subtitle = "Savings, sale price & tax",
            icon = Icons.Rounded.LocalOffer,
            group = ToolGroup.TAX_BUSINESS,
            route = "finance_tool/discount"
        ),
        // 7-11 Interest & Investments
        CalcToolInfo(
            id = "simple_interest",
            title = "Simple Interest",
            shortTitle = "Simple Int.",
            subtitle = "Fast linear interest earnings",
            icon = Icons.Rounded.Paid,
            group = ToolGroup.INVESTMENTS,
            route = "finance_tool/simple_interest"
        ),
        CalcToolInfo(
            id = "compound_interest",
            title = "Compound Interest",
            shortTitle = "Compound Int.",
            subtitle = "Yearly to monthly compounding",
            icon = Icons.Rounded.TrendingUp,
            group = ToolGroup.INVESTMENTS,
            route = "finance_tool/compound_interest"
        ),
        CalcToolInfo(
            id = "sip",
            title = "SIP Calculator",
            shortTitle = "SIP",
            subtitle = "Mutual fund wealth projection",
            icon = Icons.Rounded.ShowChart,
            group = ToolGroup.INVESTMENTS,
            route = "finance_tool/sip"
        ),
        CalcToolInfo(
            id = "fd",
            title = "FD Calculator",
            shortTitle = "FD",
            subtitle = "Fixed deposit maturity & yield",
            icon = Icons.Rounded.Savings,
            group = ToolGroup.INVESTMENTS,
            route = "finance_tool/fd"
        ),
        CalcToolInfo(
            id = "rd",
            title = "RD Calculator",
            shortTitle = "RD",
            subtitle = "Recurring deposit maturity value",
            icon = Icons.Rounded.AccountBalanceWallet,
            group = ToolGroup.INVESTMENTS,
            route = "finance_tool/rd"
        ),
        // 12-16 Everyday & Business Finance
        CalcToolInfo(
            id = "percentage",
            title = "Percentage Calculator",
            shortTitle = "Percentage",
            subtitle = "4 modes: % of, change & ratio",
            icon = Icons.Rounded.Percent,
            group = ToolGroup.UTILITY,
            route = "finance_tool/percentage"
        ),
        CalcToolInfo(
            id = "profit_loss",
            title = "Profit & Loss",
            shortTitle = "Profit / Loss",
            subtitle = "Margin, markup & net difference",
            icon = Icons.Rounded.TrendingUp,
            group = ToolGroup.TAX_BUSINESS,
            route = "finance_tool/profit_loss"
        ),
        CalcToolInfo(
            id = "salary",
            title = "Salary Calculator",
            shortTitle = "Salary",
            subtitle = "CTC breakdown & net take-home",
            icon = Icons.Rounded.Work,
            group = ToolGroup.UTILITY,
            route = "finance_tool/salary"
        ),
        CalcToolInfo(
            id = "tax",
            title = "Income Tax Calculator",
            shortTitle = "Tax",
            subtitle = "New & Old Regime slab comparison",
            icon = Icons.Rounded.ReceiptLong,
            group = ToolGroup.TAX_BUSINESS,
            route = "finance_tool/tax"
        ),
        CalcToolInfo(
            id = "currency",
            title = "Currency Calculator",
            shortTitle = "Currency",
            subtitle = "Manual rate converter & swap",
            icon = Icons.Rounded.CurrencyExchange,
            group = ToolGroup.UTILITY,
            route = "finance_tool/currency"
        )
    )

    val allSearchableTools: List<CalcToolInfo> =
        (coreTools.filter { it.id != "emi" } + financeTools).distinctBy { it.id }

    fun findById(id: String): CalcToolInfo? = allSearchableTools.find { it.id == id }
}
