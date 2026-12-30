package com.example.ui.navigation

object AppRoutes {
    const val HOME = "home"
    const val CALCULATOR = "calculator"
    const val FINANCE = "finance"
    const val HISTORY = "history"
    const val SETTINGS = "settings"

    const val SCIENTIFIC = "scientific"
    const val CONVERTER = "converter"
    const val EMI = "emi"
    const val THEMES = "themes"
    const val SMART_TEXT = "smart_text"
    const val SMART_BILL_HISTORY = "smart_bill_history"
    const val FINANCE_TOOL = "finance_tool/{toolId}"

    fun financeToolRoute(toolId: String): String = "finance_tool/$toolId"
}
