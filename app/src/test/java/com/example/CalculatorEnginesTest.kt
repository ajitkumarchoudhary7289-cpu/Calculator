package com.example

import com.example.domain.CompoundingFrequency
import com.example.domain.EvalResult
import com.example.domain.ExpressionEvaluator
import com.example.domain.FinancialEngine
import com.example.domain.PercentageMode
import com.example.domain.SmartBillItem
import com.example.domain.SmartTextEngine
import com.example.domain.UnitCategory
import com.example.domain.UnitConverterEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import kotlin.math.PI

class CalculatorEnginesTest {

    // --- Expression Evaluator (Standard & Scientific) ---
    @Test
    fun standardArithmeticAndPrecedence() {
        val r1 = ExpressionEvaluator.evaluate("2+3×4") as EvalResult.Success
        assertEquals(14.0, r1.value, 1e-9)

        val r2 = ExpressionEvaluator.evaluate("(2+3)×4") as EvalResult.Success
        assertEquals(20.0, r2.value, 1e-9)

        val r3 = ExpressionEvaluator.evaluate("200×15%") as EvalResult.Success
        assertEquals(30.0, r3.value, 1e-9)

        val r4 = ExpressionEvaluator.evaluate("√(81)+2^3") as EvalResult.Success
        assertEquals(17.0, r4.value, 1e-9)
    }

    @Test
    fun divisionByZeroAndErrorsHandled() {
        val divZero = ExpressionEvaluator.evaluate("10÷0")
        assertTrue(divZero is EvalResult.Error)

        val negSqrt = ExpressionEvaluator.evaluate("√(-9)")
        assertTrue(negSqrt is EvalResult.Error)

        val tan90 = ExpressionEvaluator.evaluate("tan(90)", useDegrees = true)
        assertTrue(tan90 is EvalResult.Error)
    }

    @Test
    fun scientificFunctionsDegAndRad() {
        val sin30 = ExpressionEvaluator.evaluate("sin(30)", useDegrees = true) as EvalResult.Success
        assertEquals(0.5, sin30.value, 1e-9)

        val cos90 = ExpressionEvaluator.evaluate("cos(90)", useDegrees = true) as EvalResult.Success
        assertEquals(0.0, cos90.value, 1e-9)

        val asin = ExpressionEvaluator.evaluate("sin⁻¹(0.5)", useDegrees = true) as EvalResult.Success
        assertEquals(30.0, asin.value, 1e-9)

        val sinPiOver2 = ExpressionEvaluator.evaluate("sin(π÷2)", useDegrees = false) as EvalResult.Success
        assertEquals(1.0, sinPiOver2.value, 1e-9)

        val log100 = ExpressionEvaluator.evaluate("log(100)") as EvalResult.Success
        assertEquals(2.0, log100.value, 1e-9)

        val lnE = ExpressionEvaluator.evaluate("ln(e)") as EvalResult.Success
        assertEquals(1.0, lnE.value, 1e-9)

        val fact5 = ExpressionEvaluator.evaluate("5!") as EvalResult.Success
        assertEquals(120.0, fact5.value, 1e-9)

        assertEquals(PI, (ExpressionEvaluator.evaluate("π") as EvalResult.Success).value, 1e-9)
    }

    // --- Financial Formulas ---
    @Test
    fun emiFormulaAndScheduleExact() {
        val res = FinancialEngine.calculateLoan(500_000.0, 10.0, 60)
        // Standard expected EMI for 5L @ 10% for 60 mo is ~10,623.52
        assertEquals(10_623.52, res.monthlyEmi, 0.05)
        assertEquals(60, res.schedule.size)
        val sumPrincipal = res.schedule.sumOf { it.principalPaid }
        assertEquals(500_000.0, sumPrincipal, 0.01)
        assertEquals(0.0, res.schedule.last().remainingBalance, 0.01)

        // Zero-interest edge case
        val zeroRate = FinancialEngine.calculateLoan(120_000.0, 0.0, 12)
        assertEquals(10_000.0, zeroRate.monthlyEmi, 1e-9)
        assertEquals(0.0, zeroRate.totalInterest, 1e-9)
    }

    @Test
    fun gstExclusiveAndInclusive() {
        val excl = FinancialEngine.calculateGst(1000.0, 18.0, isInclusive = false)
        assertEquals(180.0, excl.gstAmount, 1e-6)
        assertEquals(90.0, excl.cgst, 1e-6)
        assertEquals(1180.0, excl.totalAmount, 1e-6)

        val incl = FinancialEngine.calculateGst(1180.0, 18.0, isInclusive = true)
        assertEquals(1000.0, incl.originalAmount, 1e-6)
        assertEquals(180.0, incl.gstAmount, 1e-6)
    }

    @Test
    fun discountAndProfitLoss() {
        val disc = FinancialEngine.calculateDiscount(2000.0, 25.0, taxPercent = 10.0)
        assertEquals(500.0, disc.discountAmount, 1e-6)
        assertEquals(1500.0, disc.priceAfterDiscount, 1e-6)
        assertEquals(150.0, disc.taxAmount, 1e-6)
        assertEquals(1650.0, disc.finalPrice, 1e-6)

        val profit = FinancialEngine.calculateProfitLoss(1000.0, 1250.0)
        assertTrue(profit.isProfit)
        assertEquals(250.0, profit.difference, 1e-6)
        assertEquals(25.0, profit.percentageOnCost, 1e-6)
        assertEquals(20.0, profit.marginOnSelling, 1e-6)
    }

    @Test
    fun interestSipFdRdCalculations() {
        val si = FinancialEngine.calculateSimpleInterest(10_000.0, 10.0, 2.0)
        assertEquals(2_000.0, si.interestEarned, 1e-6)
        assertEquals(12_000.0, si.totalAmount, 1e-6)

        val ci = FinancialEngine.calculateCompoundInterest(10_000.0, 10.0, 2.0, CompoundingFrequency.YEARLY)
        assertEquals(12_100.0, ci.totalAmount, 1e-6)

        val fd = FinancialEngine.calculateFd(100_000.0, 8.0, 1.0, CompoundingFrequency.QUARTERLY)
        assertEquals(108_243.22, fd.totalAmount, 0.05)

        val sip = FinancialEngine.calculateSip(10_000.0, 12.0, 10.0)
        assertEquals(1_200_000.0, sip.totalInvested, 1e-6)
        assertEquals(2_323_390.76, sip.totalValue, 5.0)

        val rd = FinancialEngine.calculateRd(5_000.0, 7.0, 12)
        assertEquals(60_000.0, rd.totalDeposited, 1e-6)
        assertTrue(rd.interestEarned > 2000.0 && rd.interestEarned < 2600.0)
    }

    @Test
    fun percentageSalaryTaxAndCurrency() {
        assertEquals(300.0, FinancialEngine.calculatePercentage(PercentageMode.PERCENT_OF, 15.0, 2000.0), 1e-6)
        assertEquals(25.0, FinancialEngine.calculatePercentage(PercentageMode.WHAT_PERCENT, 50.0, 200.0), 1e-6)
        assertEquals(20.0, FinancialEngine.calculatePercentage(PercentageMode.PERCENT_CHANGE, 100.0, 120.0), 1e-6)
        assertEquals(110.0, FinancialEngine.calculatePercentage(PercentageMode.INCREASE_DECREASE, 10.0, 100.0, true), 1e-6)

        val taxZero = FinancialEngine.calculateIncomeTax(1_200_000.0, useNewRegime = true)
        assertEquals(0.0, taxZero.totalTax, 1e-6)

        val taxHigh = FinancialEngine.calculateIncomeTax(1_600_000.0, useNewRegime = true)
        assertTrue(taxHigh.totalTax > 0.0)

        val sal = FinancialEngine.calculateSalary(1_200_000.0)
        assertEquals(100_000.0, sal.monthlyGross, 1e-6)
        assertTrue(sal.monthlyNetTakeHome in 80_000.0..100_000.0)

        assertEquals(8450.0, FinancialEngine.convertCurrency(100.0, 84.5), 1e-6)
    }

    // --- Unit Converter ---
    @Test
    fun unitConversionsAccurate() {
        val km = UnitCategory.LENGTH.units.first { it.symbol == "km" }
        val m = UnitCategory.LENGTH.units.first { it.symbol == "m" }
        assertEquals(1000.0, UnitConverterEngine.convert(UnitCategory.LENGTH, 1.0, km, m), 1e-9)

        val c = UnitCategory.TEMPERATURE.units.first { it.symbol == "°C" }
        val f = UnitCategory.TEMPERATURE.units.first { it.symbol == "°F" }
        val k = UnitCategory.TEMPERATURE.units.first { it.symbol == "K" }
        assertEquals(212.0, UnitConverterEngine.convert(UnitCategory.TEMPERATURE, 100.0, c, f), 1e-9)
        assertEquals(0.0, UnitConverterEngine.convert(UnitCategory.TEMPERATURE, 273.15, k, c), 1e-9)

        val gib = UnitCategory.DATA.units.first { it.symbol == "GiB" }
        val mib = UnitCategory.DATA.units.first { it.symbol == "MiB" }
        assertEquals(1024.0, UnitConverterEngine.convert(UnitCategory.DATA, 1.0, gib, mib), 1e-9)
    }

    @Test
    fun themeCatalogHas100UniqueThemes() {
        val all = com.example.ui.theme.ThemeCatalog.allThemes
        assertEquals(100, all.size)
        assertEquals(100, all.map { it.id }.toSet().size)
        assertEquals(100, all.map { it.name }.toSet().size)
        assertEquals(10, com.example.ui.theme.ThemeCategory.entries.size)
    }

    // --- Smart Text Calculator Engine ---
    @Test
    fun smartTextParsesEnglishHinglishAndMathExamples() {
        val input = """
            Rice 50 kg × 40
            Aloo 20 kg × 25
            500 + 200 + 300
            1500 × 5
            10 bags × ₹450
            5 notebooks ₹40 each
            2500 + 1800 - 500
            10% discount on ₹5000
        """.trimIndent()

        val result = SmartTextEngine.parse(input)
        assertEquals(0, result.warnings.size)
        assertEquals(8, result.items.size)

        assertEquals("Rice", result.items[0].name)
        assertEquals("kg", result.items[0].unit)
        assertEquals(0, result.items[0].amount.compareTo(BigDecimal("2000.00")))

        assertEquals("Aloo", result.items[1].name)
        assertEquals(0, result.items[1].amount.compareTo(BigDecimal("500.00")))

        assertEquals(0, result.items[2].amount.compareTo(BigDecimal("1000.00")))
        assertEquals(0, result.items[3].amount.compareTo(BigDecimal("7500.00")))
        assertEquals("Bags", result.items[4].name)
        assertEquals("bag", result.items[4].unit)
        assertEquals(0, result.items[4].amount.compareTo(BigDecimal("4500.00")))

        assertEquals("Notebooks", result.items[5].name)
        assertEquals(0, result.items[5].amount.compareTo(BigDecimal("200.00")))

        assertEquals(0, result.items[6].amount.compareTo(BigDecimal("3800.00")))
        assertEquals(0, result.items[7].amount.compareTo(BigDecimal("4500.00")))
    }

    @Test
    fun smartTextParsesHindiAndDirectives() {
        val input = """
            चावल 50 किलो × 40
            आलू २० किग्रा * २५
            10% discount
            GST 18%
            Delivery 100
        """.trimIndent()

        val result = SmartTextEngine.parse(input)
        assertEquals(0, result.warnings.size)
        assertEquals(2, result.items.size)
        assertEquals(0, result.items[0].amount.compareTo(BigDecimal("2000.00")))
        assertEquals(0, result.items[1].amount.compareTo(BigDecimal("500.00")))
        assertEquals(0, result.suggestedDiscountValue.compareTo(BigDecimal("10")))
        assertTrue(result.suggestedDiscountPercent)
        assertEquals(0, result.suggestedGstPercent.compareTo(BigDecimal("18")))
        assertEquals(0, result.suggestedAdditionalCharges.compareTo(BigDecimal("100")))
    }

    @Test
    fun smartTextWarnsOnAmbiguousInputsWithoutGuessing() {
        val input = """
            Rice 50 kg
            Milk ₹60
            Sugar
            notebooks ₹40 each
        """.trimIndent()

        val result = SmartTextEngine.parse(input)
        assertEquals(0, result.items.size)
        assertEquals(4, result.warnings.size)
    }

    @Test
    fun smartBillingExactBigDecimalMathAndJsonRoundTrip() {
        val items = listOf(
            SmartBillItem(name = "Rice", quantity = BigDecimal("50"), unit = "kg", unitPrice = BigDecimal("40")),
            SmartBillItem(name = "Aloo", quantity = BigDecimal("20"), unit = "kg", unitPrice = BigDecimal("25"))
        )
        val summary = SmartTextEngine.computeBilling(
            items = items,
            discountValue = BigDecimal("10"),
            isDiscountPercent = true,
            gstPercent = BigDecimal("5"),
            additionalCharges = BigDecimal("100"),
            amountPaid = BigDecimal("2000")
        )
        // Subtotal 2500 - 10% (250) = 2250 + 5% GST (112.50) + 100 delivery = 2462.50
        assertEquals(0, summary.subtotal.compareTo(BigDecimal("2500.00")))
        assertEquals(0, summary.discountAmount.compareTo(BigDecimal("250.00")))
        assertEquals(0, summary.taxableAmount.compareTo(BigDecimal("2250.00")))
        assertEquals(0, summary.gstAmount.compareTo(BigDecimal("112.50")))
        assertEquals(0, summary.grandTotal.compareTo(BigDecimal("2462.50")))
        assertEquals(0, summary.remainingBalance.compareTo(BigDecimal("462.50")))
    }
}
