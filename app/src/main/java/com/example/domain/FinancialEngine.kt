package com.example.domain

import kotlin.math.abs
import kotlin.math.pow

data class AmortizationRow(
    val month: Int,
    val emi: Double,
    val principalPaid: Double,
    val interestPaid: Double,
    val remainingBalance: Double
)

data class LoanResult(
    val principal: Double,
    val annualRatePercent: Double,
    val tenureMonths: Int,
    val monthlyEmi: Double,
    val totalInterest: Double,
    val totalPayment: Double,
    val schedule: List<AmortizationRow>
)

data class GstResult(
    val originalAmount: Double,
    val gstRatePercent: Double,
    val gstAmount: Double,
    val cgst: Double,
    val sgst: Double,
    val totalAmount: Double,
    val isInclusive: Boolean
)

data class DiscountResult(
    val originalPrice: Double,
    val discountPercent: Double,
    val taxPercent: Double,
    val discountAmount: Double,
    val priceAfterDiscount: Double,
    val taxAmount: Double,
    val finalPrice: Double
)

data class InterestResult(
    val principal: Double,
    val interestEarned: Double,
    val totalAmount: Double,
    val effectiveAnnualYieldPercent: Double
)

data class SipResult(
    val monthlyInvestment: Double,
    val totalInvested: Double,
    val estimatedReturns: Double,
    val totalValue: Double,
    val tenureMonths: Int
)

data class RdResult(
    val monthlyDeposit: Double,
    val totalDeposited: Double,
    val interestEarned: Double,
    val maturityValue: Double,
    val tenureMonths: Int
)

data class ProfitLossResult(
    val costPrice: Double,
    val sellingPrice: Double,
    val difference: Double,
    val isProfit: Boolean,
    val percentageOnCost: Double,
    val marginOnSelling: Double
)

data class SalaryResult(
    val annualGross: Double,
    val monthlyGross: Double,
    val monthlyBasic: Double,
    val monthlyHra: Double,
    val monthlySpecialAllowance: Double,
    val monthlyPfDeduction: Double,
    val monthlyProfessionalTax: Double,
    val monthlyIncomeTax: Double,
    val monthlyTotalDeductions: Double,
    val monthlyNetTakeHome: Double,
    val annualNetTakeHome: Double
)

data class TaxResult(
    val annualIncome: Double,
    val regimeName: String,
    val standardDeduction: Double,
    val otherDeductions: Double,
    val taxableIncome: Double,
    val baseTax: Double,
    val rebate: Double,
    val cess: Double,
    val totalTax: Double,
    val effectiveTaxRatePercent: Double,
    val netIncomeAfterTax: Double
)

enum class CompoundingFrequency(val label: String, val periodsPerYear: Int) {
    YEARLY("Yearly", 1),
    HALF_YEARLY("Half-Yearly", 2),
    QUARTERLY("Quarterly", 4),
    MONTHLY("Monthly", 12)
}

enum class PercentageMode(val label: String) {
    PERCENT_OF("X% of Y"),
    WHAT_PERCENT("X is ?% of Y"),
    PERCENT_CHANGE("% Change"),
    INCREASE_DECREASE("Y ± X%")
}

object FinancialEngine {

    /**
     * Standard reducing-balance EMI formula using Double precision:
     * EMI = P * r * (1 + r)^n / ((1 + r)^n - 1)
     */
    fun calculateLoan(
        principal: Double,
        annualRatePercent: Double,
        tenureMonths: Int
    ): LoanResult {
        require(principal > 0.0) { "Loan amount must be greater than 0" }
        require(annualRatePercent >= 0.0 && annualRatePercent <= 100.0) {
            "Interest rate must be between 0% and 100%"
        }
        require(tenureMonths in 1..600) { "Tenure must be between 1 and 600 months" }

        val monthlyRate = annualRatePercent / 12.0 / 100.0
        val emi = if (monthlyRate == 0.0) {
            principal / tenureMonths.toDouble()
        } else {
            val factor = (1.0 + monthlyRate).pow(tenureMonths.toDouble())
            principal * monthlyRate * factor / (factor - 1.0)
        }

        val schedule = ArrayList<AmortizationRow>(tenureMonths)
        var balance = principal
        var totalInterest = 0.0

        for (month in 1..tenureMonths) {
            val interestForMonth = balance * monthlyRate
            val isLast = month == tenureMonths
            val principalForMonth = if (isLast) balance else (emi - interestForMonth).coerceAtMost(balance)
            val actualPayment = principalForMonth + interestForMonth
            balance = (balance - principalForMonth).coerceAtLeast(0.0)
            totalInterest += interestForMonth

            schedule.add(
                AmortizationRow(
                    month = month,
                    emi = actualPayment,
                    principalPaid = principalForMonth,
                    interestPaid = interestForMonth,
                    remainingBalance = balance
                )
            )
        }

        val totalPayment = principal + totalInterest
        return LoanResult(
            principal = principal,
            annualRatePercent = annualRatePercent,
            tenureMonths = tenureMonths,
            monthlyEmi = emi,
            totalInterest = totalInterest,
            totalPayment = totalPayment,
            schedule = schedule
        )
    }

    fun calculateGst(amount: Double, gstRatePercent: Double, isInclusive: Boolean): GstResult {
        require(amount >= 0.0) { "Amount cannot be negative" }
        require(gstRatePercent >= 0.0 && gstRatePercent <= 100.0) { "Invalid GST rate" }

        return if (isInclusive) {
            val baseAmount = amount / (1.0 + gstRatePercent / 100.0)
            val gstAmount = amount - baseAmount
            GstResult(
                originalAmount = baseAmount,
                gstRatePercent = gstRatePercent,
                gstAmount = gstAmount,
                cgst = gstAmount / 2.0,
                sgst = gstAmount / 2.0,
                totalAmount = amount,
                isInclusive = true
            )
        } else {
            val gstAmount = amount * gstRatePercent / 100.0
            val total = amount + gstAmount
            GstResult(
                originalAmount = amount,
                gstRatePercent = gstRatePercent,
                gstAmount = gstAmount,
                cgst = gstAmount / 2.0,
                sgst = gstAmount / 2.0,
                totalAmount = total,
                isInclusive = false
            )
        }
    }

    fun calculateDiscount(
        originalPrice: Double,
        discountPercent: Double,
        taxPercent: Double = 0.0
    ): DiscountResult {
        require(originalPrice >= 0.0) { "Price cannot be negative" }
        require(discountPercent in 0.0..100.0) { "Discount must be 0%–100%" }
        require(taxPercent in 0.0..100.0) { "Tax must be 0%–100%" }

        val discountAmount = originalPrice * discountPercent / 100.0
        val afterDiscount = originalPrice - discountAmount
        val taxAmount = afterDiscount * taxPercent / 100.0
        val finalPrice = afterDiscount + taxAmount

        return DiscountResult(
            originalPrice = originalPrice,
            discountPercent = discountPercent,
            taxPercent = taxPercent,
            discountAmount = discountAmount,
            priceAfterDiscount = afterDiscount,
            taxAmount = taxAmount,
            finalPrice = finalPrice
        )
    }

    fun calculateSimpleInterest(
        principal: Double,
        annualRatePercent: Double,
        years: Double
    ): InterestResult {
        require(principal >= 0.0) { "Principal cannot be negative" }
        require(annualRatePercent >= 0.0) { "Rate cannot be negative" }
        require(years >= 0.0) { "Time period cannot be negative" }

        val interest = principal * annualRatePercent * years / 100.0
        return InterestResult(
            principal = principal,
            interestEarned = interest,
            totalAmount = principal + interest,
            effectiveAnnualYieldPercent = annualRatePercent
        )
    }

    fun calculateCompoundInterest(
        principal: Double,
        annualRatePercent: Double,
        years: Double,
        frequency: CompoundingFrequency = CompoundingFrequency.YEARLY
    ): InterestResult {
        require(principal >= 0.0) { "Principal cannot be negative" }
        require(annualRatePercent >= 0.0) { "Rate cannot be negative" }
        require(years >= 0.0) { "Time period cannot be negative" }

        val n = frequency.periodsPerYear.toDouble()
        val r = annualRatePercent / 100.0
        val total = principal * (1.0 + r / n).pow(n * years)
        val interest = total - principal
        val effectiveYield = ((1.0 + r / n).pow(n) - 1.0) * 100.0

        return InterestResult(
            principal = principal,
            interestEarned = interest,
            totalAmount = total,
            effectiveAnnualYieldPercent = effectiveYield
        )
    }

    /**
     * Standard SIP Future Value (beginning of month contribution):
     * FV = P * [((1 + i)^n - 1) / i] * (1 + i)
     */
    fun calculateSip(
        monthlyInvestment: Double,
        expectedAnnualReturnPercent: Double,
        years: Double
    ): SipResult {
        require(monthlyInvestment > 0.0) { "Monthly SIP must be greater than 0" }
        require(expectedAnnualReturnPercent >= 0.0) { "Return rate cannot be negative" }
        require(years > 0.0) { "Duration must be greater than 0" }

        val months = (years * 12.0).toInt().coerceAtLeast(1)
        val invested = monthlyInvestment * months
        val i = expectedAnnualReturnPercent / 12.0 / 100.0
        val totalValue = if (i == 0.0) {
            invested
        } else {
            monthlyInvestment * (((1.0 + i).pow(months.toDouble()) - 1.0) / i) * (1.0 + i)
        }
        return SipResult(
            monthlyInvestment = monthlyInvestment,
            totalInvested = invested,
            estimatedReturns = totalValue - invested,
            totalValue = totalValue,
            tenureMonths = months
        )
    }

    fun calculateFd(
        principal: Double,
        annualRatePercent: Double,
        years: Double,
        frequency: CompoundingFrequency = CompoundingFrequency.QUARTERLY
    ): InterestResult = calculateCompoundInterest(principal, annualRatePercent, years, frequency)

    /**
     * Recurring Deposit (standard quarterly compounding on each monthly installment):
     * For installment deposited at month k (remaining months = n - k + 1),
     * maturity contribution = P * (1 + r/4)^(4 * remainingMonths / 12)
     */
    fun calculateRd(
        monthlyDeposit: Double,
        annualRatePercent: Double,
        tenureMonths: Int
    ): RdResult {
        require(monthlyDeposit > 0.0) { "Monthly deposit must be greater than 0" }
        require(annualRatePercent >= 0.0) { "Interest rate cannot be negative" }
        require(tenureMonths in 1..600) { "Tenure must be between 1 and 600 months" }

        val r = annualRatePercent / 100.0
        var maturity = 0.0
        for (k in 1..tenureMonths) {
            val remainingQuarters = (tenureMonths - k + 1).toDouble() / 3.0
            maturity += monthlyDeposit * (1.0 + r / 4.0).pow(remainingQuarters)
        }
        val deposited = monthlyDeposit * tenureMonths
        return RdResult(
            monthlyDeposit = monthlyDeposit,
            totalDeposited = deposited,
            interestEarned = maturity - deposited,
            maturityValue = maturity,
            tenureMonths = tenureMonths
        )
    }

    fun calculatePercentage(mode: PercentageMode, x: Double, y: Double, isIncrease: Boolean = true): Double {
        return when (mode) {
            PercentageMode.PERCENT_OF -> (x / 100.0) * y
            PercentageMode.WHAT_PERCENT -> {
                require(y != 0.0) { "Base value cannot be zero" }
                (x / y) * 100.0
            }
            PercentageMode.PERCENT_CHANGE -> {
                require(x != 0.0) { "Initial value cannot be zero" }
                ((y - x) / abs(x)) * 100.0
            }
            PercentageMode.INCREASE_DECREASE -> {
                if (isIncrease) y * (1.0 + x / 100.0) else y * (1.0 - x / 100.0)
            }
        }
    }

    fun calculateProfitLoss(costPrice: Double, sellingPrice: Double): ProfitLossResult {
        require(costPrice > 0.0) { "Cost price must be greater than 0" }
        require(sellingPrice >= 0.0) { "Selling price cannot be negative" }

        val diff = sellingPrice - costPrice
        val isProfit = diff >= 0.0
        val pctOnCost = (diff / costPrice) * 100.0
        val margin = if (sellingPrice > 0.0) (diff / sellingPrice) * 100.0 else 0.0

        return ProfitLossResult(
            costPrice = costPrice,
            sellingPrice = sellingPrice,
            difference = abs(diff),
            isProfit = isProfit,
            percentageOnCost = abs(pctOnCost),
            marginOnSelling = abs(margin)
        )
    }

    fun calculateSalary(
        annualGross: Double,
        basicPercent: Double = 40.0,
        hraPercentOfBasic: Double = 40.0,
        pfPercentOfBasic: Double = 12.0,
        monthlyProfessionalTax: Double = 200.0,
        annualOtherDeductions: Double = 0.0
    ): SalaryResult {
        require(annualGross > 0.0) { "Annual salary must be greater than 0" }
        require(basicPercent in 1.0..100.0) { "Basic % must be 1–100%" }

        val monthlyGross = annualGross / 12.0
        val monthlyBasic = monthlyGross * (basicPercent / 100.0)
        val monthlyHra = monthlyBasic * (hraPercentOfBasic / 100.0)
        val monthlySpecial = (monthlyGross - monthlyBasic - monthlyHra).coerceAtLeast(0.0)
        val monthlyPf = monthlyBasic * (pfPercentOfBasic / 100.0)

        val taxResult = calculateIncomeTax(
            annualIncome = annualGross,
            useNewRegime = true,
            otherDeductions = annualOtherDeductions
        )
        val monthlyTax = taxResult.totalTax / 12.0
        val totalMonthlyDeductions = monthlyPf + monthlyProfessionalTax + monthlyTax
        val monthlyNet = (monthlyGross - totalMonthlyDeductions).coerceAtLeast(0.0)

        return SalaryResult(
            annualGross = annualGross,
            monthlyGross = monthlyGross,
            monthlyBasic = monthlyBasic,
            monthlyHra = monthlyHra,
            monthlySpecialAllowance = monthlySpecial,
            monthlyPfDeduction = monthlyPf,
            monthlyProfessionalTax = monthlyProfessionalTax,
            monthlyIncomeTax = monthlyTax,
            monthlyTotalDeductions = totalMonthlyDeductions,
            monthlyNetTakeHome = monthlyNet,
            annualNetTakeHome = monthlyNet * 12.0
        )
    }

    /**
     * Progressive slab Income Tax Calculator (FY 2025-26 New Regime & Old Regime slabs)
     * with Standard Deduction, Section 87A rebate, and 4% Health & Education Cess.
     */
    fun calculateIncomeTax(
        annualIncome: Double,
        useNewRegime: Boolean = true,
        otherDeductions: Double = 0.0
    ): TaxResult {
        require(annualIncome >= 0.0) { "Income cannot be negative" }
        require(otherDeductions >= 0.0) { "Deductions cannot be negative" }

        val standardDeduction = if (useNewRegime) 75_000.0 else 50_000.0
        val appliedOtherDeductions = if (useNewRegime) 0.0 else otherDeductions
        val taxableIncome = (annualIncome - standardDeduction - appliedOtherDeductions).coerceAtLeast(0.0)

        val baseTax = if (useNewRegime) {
            calculateSlabs(
                taxableIncome,
                listOf(
                    400_000.0 to 0.00,
                    800_000.0 to 0.05,
                    1_200_000.0 to 0.10,
                    1_600_000.0 to 0.15,
                    2_000_000.0 to 0.20,
                    2_400_000.0 to 0.25,
                    Double.MAX_VALUE to 0.30
                )
            )
        } else {
            calculateSlabs(
                taxableIncome,
                listOf(
                    250_000.0 to 0.00,
                    500_000.0 to 0.05,
                    1_000_000.0 to 0.20,
                    Double.MAX_VALUE to 0.30
                )
            )
        }

        val rebate = if (useNewRegime && taxableIncome <= 1_200_000.0) {
            baseTax.coerceAtMost(60_000.0)
        } else if (!useNewRegime && taxableIncome <= 500_000.0) {
            baseTax.coerceAtMost(12_500.0)
        } else {
            0.0
        }

        val taxAfterRebate = (baseTax - rebate).coerceAtLeast(0.0)
        val cess = taxAfterRebate * 0.04
        val totalTax = taxAfterRebate + cess
        val effectiveRate = if (annualIncome > 0.0) (totalTax / annualIncome) * 100.0 else 0.0

        return TaxResult(
            annualIncome = annualIncome,
            regimeName = if (useNewRegime) "New Regime" else "Old Regime",
            standardDeduction = standardDeduction,
            otherDeductions = appliedOtherDeductions,
            taxableIncome = taxableIncome,
            baseTax = baseTax,
            rebate = rebate,
            cess = cess,
            totalTax = totalTax,
            effectiveTaxRatePercent = effectiveRate,
            netIncomeAfterTax = (annualIncome - totalTax).coerceAtLeast(0.0)
        )
    }

    private fun calculateSlabs(income: Double, slabs: List<Pair<Double, Double>>): Double {
        var remaining = income
        var lower = 0.0
        var tax = 0.0
        for ((upper, rate) in slabs) {
            if (remaining <= 0.0) break
            val width = upper - lower
            val slice = remaining.coerceAtMost(width)
            tax += slice * rate
            remaining -= slice
            lower = upper
        }
        return tax
    }

    fun convertCurrency(amount: Double, exchangeRate: Double): Double {
        require(amount >= 0.0) { "Amount cannot be negative" }
        require(exchangeRate > 0.0) { "Exchange rate must be greater than 0" }
        return amount * exchangeRate
    }
}
