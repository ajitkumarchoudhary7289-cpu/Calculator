package com.example.domain

import org.json.JSONArray
import org.json.JSONObject
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.UUID

data class SmartBillItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val quantity: BigDecimal,
    val unit: String = "",
    val unitPrice: BigDecimal,
    val originalLine: String = ""
) {
    val amount: BigDecimal
        get() = quantity.multiply(unitPrice).setScale(2, RoundingMode.HALF_UP)

    val displayQty: String
        get() {
            val q = SmartTextEngine.formatCleanDecimal(quantity)
            return if (unit.isNotBlank()) "$q $unit" else q
        }
}

data class SmartParseWarning(
    val lineNumber: Int,
    val rawLine: String,
    val message: String
)

data class SmartParseStep(
    val label: String,
    val formula: String,
    val result: BigDecimal
)

data class SmartParseResult(
    val items: List<SmartBillItem>,
    val steps: List<SmartParseStep>,
    val warnings: List<SmartParseWarning>,
    val suggestedDiscountValue: BigDecimal = BigDecimal.ZERO,
    val suggestedDiscountPercent: Boolean = true,
    val suggestedGstPercent: BigDecimal = BigDecimal.ZERO,
    val suggestedAdditionalCharges: BigDecimal = BigDecimal.ZERO
)

data class SmartBillingSummary(
    val subtotal: BigDecimal,
    val discountAmount: BigDecimal,
    val taxableAmount: BigDecimal,
    val gstAmount: BigDecimal,
    val additionalCharges: BigDecimal,
    val grandTotal: BigDecimal,
    val amountPaid: BigDecimal,
    val remainingBalance: BigDecimal
)

object SmartTextEngine {

    private val TWO_SCALE = 2
    private val DIV_SCALE = 10

    // Supported units across English, Hinglish, and Hindi Devanagari
    private val unitAliases: Map<String, String> = mapOf(
        "kg" to "kg", "kgs" to "kg", "kilo" to "kg", "kilos" to "kg",
        "kilogram" to "kg", "kilograms" to "kg", "किलो" to "kg", "किग्रा" to "kg",
        "किलोग्राम" to "kg",
        "g" to "g", "gm" to "g", "gms" to "g", "gram" to "g", "grams" to "g", "ग्राम" to "g",
        "mg" to "mg", "मिग्रा" to "mg",
        "l" to "L", "ltr" to "L", "ltrs" to "L", "liter" to "L", "liters" to "L",
        "litre" to "L", "litres" to "L", "लीटर" to "L", "ली" to "L",
        "ml" to "mL", "मिली" to "mL",
        "pc" to "pc", "pcs" to "pcs", "piece" to "pc", "pieces" to "pcs",
        "पीस" to "pc", "नग" to "pc", "nag" to "pc",
        "pkt" to "pkt", "pkts" to "pkt", "packet" to "pkt", "packets" to "pkt",
        "पैकेट" to "pkt", "pack" to "pack", "packs" to "pack",
        "bag" to "bag", "bags" to "bag", "बोरी" to "bag", "बोरा" to "bag", "bora" to "bag", "bori" to "bag",
        "box" to "box", "boxes" to "box", "डिब्बा" to "box", "dabba" to "box",
        "dozen" to "dozen", "dz" to "dozen", "दर्जन" to "dozen", "darjan" to "dozen",
        "bottle" to "bottle", "bottles" to "bottle", "बोतल" to "bottle",
        "meter" to "m", "meters" to "m", "metre" to "m", "metres" to "m", "m" to "m", "मीटर" to "m",
        "ft" to "ft", "feet" to "ft", "foot" to "ft", "फीट" to "ft",
        "unit" to "unit", "units" to "unit",
        "bundle" to "bundle", "bundles" to "bundle", "बंडल" to "bundle",
        "pair" to "pair", "pairs" to "pair", "जोड़ी" to "pair",
        "can" to "can", "cans" to "can", "tin" to "tin", "tins" to "tin",
        "jar" to "jar", "jars" to "jar", "roll" to "roll", "rolls" to "roll",
        "set" to "set", "sets" to "set",
        "tray" to "tray", "trays" to "tray", "crate" to "crate", "crates" to "crate",
        "cup" to "cup", "cups" to "cup", "plate" to "plate", "plates" to "plate",
        "sheet" to "sheet", "sheets" to "sheet",
        "strip" to "strip", "strips" to "strip", "tablet" to "tab", "tablets" to "tab"
    )

    private val eachWords = setOf("each", "per", "prati", "प्रति", "har", "ek", "rate", "dar", "दर", "भाव")
    private val discountWords = listOf("discount", "off", "chhoot", "chut", "less", "rebate", "छूट", "डिस्काउंट", "कटौती")
    private val gstWords = listOf("gst", "tax", "igst", "cgst", "sgst", "जीएसटी", "टैक्स", "कर")
    private val chargeWords = listOf(
        "delivery", "shipping", "packing", "charge", "charges", "transport", "freight",
        "bhada", "service", "extra", "handling", "डिलीवरी", "शिपिंग", "पैकिंग", "भाड़ा", "चार्ज", "शुल्क"
    )

    private val numberTokenRegex = Regex("""-?\d+(?:\.\d+)?""")
    private val percentRegex = Regex("""(\d+(?:\.\d+)?)\s*%""")
    private val discountOnRegex = Regex(
        """(\d+(?:\.\d+)?)\s*%\s*(?:discount|off|chhoot|chut|छूट|डिस्काउंट)?\s*(?:on|of|par|पर|का|के)?\s*(?:₹|rs\.?|inr)?\s*(\d+(?:\.\d+)?)""",
        RegexOption.IGNORE_CASE
    )
    private val itemMultiplyRegex = Regex(
        """^(.*?)\s+(\d+(?:\.\d+)?)\s*([a-zA-Z\u0900-\u097F]*)\s*(?:×|x|X|\*|@|at|दर)\s*(?:₹|rs\.?|inr)?\s*(\d+(?:\.\d+)?)\s*(?:₹|rs\.?|inr|rupaye|rupees|रुपये|रुपए|each|per\s+[a-zA-Z\u0900-\u097F]+|per|prati|प्रति|\/.*)?$""",
        RegexOption.IGNORE_CASE
    )
    private val leadingQtyMultiplyRegex = Regex(
        """^(\d+(?:\.\d+)?)\s*([a-zA-Z\u0900-\u097F]*)\s*(?:×|x|X|\*|@)\s*(?:₹|rs\.?|inr)?\s*(\d+(?:\.\d+)?)$""",
        RegexOption.IGNORE_CASE
    )
    private val itemEachRegex = Regex(
        """^(?:(\d+(?:\.\d+)?)\s+)?([a-zA-Z\u0900-\u097F][a-zA-Z\u0900-\u097F\s\-]*?)\s+(?:(?:₹|rs\.?|inr)\s*)?(\d+(?:\.\d+)?)\s*(?:rupaye|rupees|rs\.?|inr|₹|रुपये|रुपए)?\s*(?:each|per|prati|प्रति|har\s*ek|हर\s*एक|rate)$""",
        RegexOption.IGNORE_CASE
    )
    private val itemReverseEachRegex = Regex(
        """^([a-zA-Z\u0900-\u097F][a-zA-Z\u0900-\u097F\s\-]*?)\s+(\d+(?:\.\d+)?)\s*([a-zA-Z\u0900-\u097F]*)\s+(?:₹|rs\.?|inr)\s*(\d+(?:\.\d+)?)(?:\s*(?:each|per|prati|प्रति))?$""",
        RegexOption.IGNORE_CASE
    )
    private val itemPriceOnlyRegex = Regex(
        """^([a-zA-Z\u0900-\u097F][a-zA-Z\u0900-\u097F\s\-]*?)\s*(?:₹|rs\.?|inr)\s*(\d+(?:\.\d+)?)$""",
        RegexOption.IGNORE_CASE
    )
    private val itemQtyOnlyRegex = Regex(
        """^([a-zA-Z\u0900-\u097F][a-zA-Z\u0900-\u097F\s\-]*?)\s+(\d+(?:\.\d+)?)\s*([a-zA-Z\u0900-\u097F]+)$""",
        RegexOption.IGNORE_CASE
    )

    fun parse(rawInput: String): SmartParseResult {
        val items = mutableListOf<SmartBillItem>()
        val steps = mutableListOf<SmartParseStep>()
        val warnings = mutableListOf<SmartParseWarning>()

        var suggestedDiscountValue = BigDecimal.ZERO
        var suggestedDiscountPercent = true
        var suggestedGstPercent = BigDecimal.ZERO
        var suggestedCharges = BigDecimal.ZERO

        // Support newline-separated or comma/semicolon-separated entries
        val normalizedInput = normalizeDigits(rawInput)
        val rawLines = normalizedInput
            .split(Regex("""[\r\n;]+"""))
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        rawLines.forEachIndexed { idx, originalLine ->
            val lineNum = idx + 1
            val cleaned = cleanLine(originalLine)
            val lower = cleaned.lowercase()

            // 1. Standalone "10% discount on ₹5000" pattern
            val discOnMatch = discountOnRegex.find(cleaned)
            if (discOnMatch != null && (discountWords.any { lower.contains(it) } || lower.contains("%"))) {
                val pct = discOnMatch.groupValues[1].toBigDecimalOrNull()
                val baseAmt = discOnMatch.groupValues[2].toBigDecimalOrNull()
                if (pct != null && baseAmt != null) {
                    val discAmt = baseAmt.multiply(pct)
                        .divide(BigDecimal(100), TWO_SCALE, RoundingMode.HALF_UP)
                    val netAmt = baseAmt.subtract(discAmt).setScale(TWO_SCALE, RoundingMode.HALF_UP)
                    items.add(
                        SmartBillItem(
                            name = "Amount (${formatCleanDecimal(pct)}% off)",
                            quantity = BigDecimal.ONE,
                            unit = "",
                            unitPrice = netAmt,
                            originalLine = originalLine
                        )
                    )
                    steps.add(
                        SmartParseStep(
                            label = "Discount on ₹${formatCleanDecimal(baseAmt)}",
                            formula = "₹${formatCleanDecimal(baseAmt)} − ${formatCleanDecimal(pct)}% (₹${formatCleanDecimal(discAmt)})",
                            result = netAmt
                        )
                    )
                    return@forEachIndexed
                }
            }

            // 2. Bill-level GST directive e.g. "GST 18%" or "12% GST"
            if (gstWords.any { lower.contains(it) } && !lower.contains("×") && !lower.contains("*")) {
                val gstVal = percentRegex.find(cleaned)?.groupValues?.getOrNull(1)?.toBigDecimalOrNull()
                    ?: numberTokenRegex.find(cleaned)?.value?.toBigDecimalOrNull()
                if (gstVal != null && gstVal >= BigDecimal.ZERO && gstVal <= BigDecimal(100)) {
                    suggestedGstPercent = gstVal
                    steps.add(
                        SmartParseStep(
                            label = "GST Applied",
                            formula = "${formatCleanDecimal(gstVal)}% GST on taxable subtotal",
                            result = gstVal
                        )
                    )
                    return@forEachIndexed
                }
            }

            // 3. Bill-level Discount directive e.g. "10% discount" or "discount ₹200"
            if (discountWords.any { lower.contains(it) } && !lower.contains("×") && !lower.contains("*")) {
                val pctMatch = percentRegex.find(cleaned)
                if (pctMatch != null) {
                    val pctVal = pctMatch.groupValues[1].toBigDecimalOrNull()
                    if (pctVal != null && pctVal >= BigDecimal.ZERO && pctVal <= BigDecimal(100)) {
                        suggestedDiscountValue = pctVal
                        suggestedDiscountPercent = true
                        steps.add(
                            SmartParseStep(
                                label = "Bill Discount",
                                formula = "${formatCleanDecimal(pctVal)}% discount on subtotal",
                                result = pctVal
                            )
                        )
                        return@forEachIndexed
                    }
                } else {
                    val numMatch = numberTokenRegex.find(cleaned)
                    val flatDisc = numMatch?.value?.toBigDecimalOrNull()
                    if (flatDisc != null && flatDisc >= BigDecimal.ZERO) {
                        suggestedDiscountValue = flatDisc
                        suggestedDiscountPercent = false
                        steps.add(
                            SmartParseStep(
                                label = "Flat Discount",
                                formula = "₹${formatCleanDecimal(flatDisc)} off subtotal",
                                result = flatDisc
                            )
                        )
                        return@forEachIndexed
                    }
                }
            }

            // 4. Additional charges directive e.g. "Delivery 100", "Packing ₹50"
            if (chargeWords.any { lower.contains(it) } && !lower.contains("×") && !lower.contains("*")) {
                val numMatch = numberTokenRegex.find(cleaned)
                val chargeAmt = numMatch?.value?.toBigDecimalOrNull()
                if (chargeAmt != null && chargeAmt >= BigDecimal.ZERO) {
                    suggestedCharges = suggestedCharges.add(chargeAmt)
                    steps.add(
                        SmartParseStep(
                            label = cleaned.replace(numMatch.value, "").replace("₹", "").trim()
                                .ifBlank { "Extra Charge" },
                            formula = "+ ₹${formatCleanDecimal(chargeAmt)}",
                            result = chargeAmt
                        )
                    )
                    return@forEachIndexed
                }
            }

            // 5. Pure arithmetic expression e.g. "500 + 200 + 300", "2500 + 1800 - 500", "1500 × 5"
            if (isPureMathExpression(cleaned)) {
                val eval = evaluateBigDecimalExpression(cleaned)
                if (eval != null) {
                    val scaled = eval.setScale(TWO_SCALE, RoundingMode.HALF_UP)
                    items.add(
                        SmartBillItem(
                            name = prettifyExpr(cleaned),
                            quantity = BigDecimal.ONE,
                            unit = "",
                            unitPrice = scaled,
                            originalLine = originalLine
                        )
                    )
                    steps.add(
                        SmartParseStep(
                            label = "Calculation",
                            formula = "${prettifyExpr(cleaned)} = ₹${formatCleanDecimal(scaled)}",
                            result = scaled
                        )
                    )
                } else {
                    warnings.add(
                        SmartParseWarning(
                            lineNum,
                            originalLine,
                            "Incomplete or invalid math expression. Check operators or brackets."
                        )
                    )
                }
                return@forEachIndexed
            }

            // 6. Leading qty × rate without item name e.g. "10 bags × ₹450"
            val leadMatch = leadingQtyMultiplyRegex.find(cleaned)
            if (leadMatch != null) {
                val qty = leadMatch.groupValues[1].toBigDecimalOrNull()
                val rawUnit = leadMatch.groupValues[2].trim()
                val rate = leadMatch.groupValues[3].toBigDecimalOrNull()
                if (qty != null && rate != null) {
                    val normalizedUnit = normalizeUnit(rawUnit)
                    val itemName = if (rawUnit.isNotBlank()) {
                        cleanItemName(rawUnit)
                    } else {
                        "Item $lineNum"
                    }
                    val item = SmartBillItem(
                        name = itemName,
                        quantity = qty,
                        unit = normalizedUnit,
                        unitPrice = rate,
                        originalLine = originalLine
                    )
                    items.add(item)
                    steps.add(
                        SmartParseStep(
                            label = item.name,
                            formula = "${item.displayQty} × ₹${formatCleanDecimal(rate)}",
                            result = item.amount
                        )
                    )
                    return@forEachIndexed
                }
            }

            // 7. Standard "Item Qty [Unit] × Rate" e.g. "Rice 50 kg × 40", "10 bags × ₹450", "चावल 20 किलो * 45"
            val mulMatch = itemMultiplyRegex.find(cleaned)
            if (mulMatch != null) {
                val rawName = mulMatch.groupValues[1].trim()
                val qty = mulMatch.groupValues[2].toBigDecimalOrNull()
                val rawUnit = mulMatch.groupValues[3].trim()
                val rate = mulMatch.groupValues[4].toBigDecimalOrNull()
                if (qty != null && rate != null) {
                    val unit = normalizeUnit(rawUnit)
                    val name = when {
                        rawName.isNotBlank() -> cleanItemName(rawName)
                        rawUnit.isNotBlank() && unit.isBlank() -> cleanItemName(rawUnit)
                        else -> "Item $lineNum"
                    }
                    val item = SmartBillItem(
                        name = name,
                        quantity = qty,
                        unit = unit,
                        unitPrice = rate,
                        originalLine = originalLine
                    )
                    items.add(item)
                    steps.add(
                        SmartParseStep(
                            label = name,
                            formula = "${item.displayQty} × ₹${formatCleanDecimal(rate)}",
                            result = item.amount
                        )
                    )
                    return@forEachIndexed
                }
            }

            // 8. "5 notebooks ₹40 each" / "3 pens 15 rs each"
            val eachMatch = itemEachRegex.find(cleaned)
            if (eachMatch != null) {
                val qtyText = eachMatch.groupValues[1]
                val rawName = eachMatch.groupValues[2].trim()
                val rate = eachMatch.groupValues[3].toBigDecimalOrNull()
                if (rate != null) {
                    if (qtyText.isBlank()) {
                        warnings.add(
                            SmartParseWarning(
                                lineNum,
                                originalLine,
                                "Missing quantity for '$rawName'. Please specify how many (e.g., 5 $rawName ₹${formatCleanDecimal(rate)} each)."
                            )
                        )
                    } else {
                        val qty = qtyText.toBigDecimalOrNull() ?: BigDecimal.ONE
                        val item = SmartBillItem(
                            name = cleanItemName(rawName),
                            quantity = qty,
                            unit = "pcs",
                            unitPrice = rate,
                            originalLine = originalLine
                        )
                        items.add(item)
                        steps.add(
                            SmartParseStep(
                                label = item.name,
                                formula = "${item.displayQty} × ₹${formatCleanDecimal(rate)}",
                                result = item.amount
                            )
                        )
                    }
                    return@forEachIndexed
                }
            }

            // 9. "Item 5 kg ₹40" (implicit multiply when currency symbol precedes rate)
            val revEachMatch = itemReverseEachRegex.find(cleaned)
            if (revEachMatch != null) {
                val rawName = revEachMatch.groupValues[1].trim()
                val qty = revEachMatch.groupValues[2].toBigDecimalOrNull()
                val rawUnit = revEachMatch.groupValues[3].trim()
                val rate = revEachMatch.groupValues[4].toBigDecimalOrNull()
                if (qty != null && rate != null) {
                    val unit = normalizeUnit(rawUnit)
                    val item = SmartBillItem(
                        name = cleanItemName(rawName),
                        quantity = qty,
                        unit = unit,
                        unitPrice = rate,
                        originalLine = originalLine
                    )
                    items.add(item)
                    steps.add(
                        SmartParseStep(
                            label = item.name,
                            formula = "${item.displayQty} × ₹${formatCleanDecimal(rate)}",
                            result = item.amount
                        )
                    )
                    return@forEachIndexed
                }
            }

            // 10. Ambiguous: "Rice 50 kg" (missing price) — NEVER guess!
            val qtyOnlyMatch = itemQtyOnlyRegex.find(cleaned)
            if (qtyOnlyMatch != null) {
                val name = cleanItemName(qtyOnlyMatch.groupValues[1])
                val qty = qtyOnlyMatch.groupValues[2]
                val u = qtyOnlyMatch.groupValues[3]
                if (normalizeUnit(u).isNotBlank() || eachWords.contains(u.lowercase())) {
                    warnings.add(
                        SmartParseWarning(
                            lineNum,
                            originalLine,
                            "Price/rate missing for '$name $qty $u'. Try: $name $qty $u × rate"
                        )
                    )
                    return@forEachIndexed
                }
            }

            // 11. Ambiguous: "Rice ₹40" (no quantity — ask for clarification instead of guessing!)
            val priceOnlyMatch = itemPriceOnlyRegex.find(cleaned)
            if (priceOnlyMatch != null) {
                val name = cleanItemName(priceOnlyMatch.groupValues[1])
                val price = priceOnlyMatch.groupValues[2]
                warnings.add(
                    SmartParseWarning(
                        lineNum,
                        originalLine,
                        "Quantity missing for '$name ₹$price'. Try: $name 1 pc × $price"
                    )
                )
                return@forEachIndexed
            }

            // 12. Fallback: try parsing leading qty + item name + trailing price (e.g. "5 notebook 40")
            val looseMatch = Regex("""^(\d+(?:\.\d+)?)\s+([a-zA-Z\u0900-\u097F][a-zA-Z\u0900-\u097F\s]*?)\s+(?:₹|rs\.?|inr)?\s*(\d+(?:\.\d+)?)$""", RegexOption.IGNORE_CASE).find(cleaned)
            if (looseMatch != null) {
                val qty = looseMatch.groupValues[1].toBigDecimalOrNull()
                val rawName = looseMatch.groupValues[2].trim()
                val rate = looseMatch.groupValues[3].toBigDecimalOrNull()
                if (qty != null && rate != null) {
                    val item = SmartBillItem(
                        name = cleanItemName(rawName),
                        quantity = qty,
                        unit = "pcs",
                        unitPrice = rate,
                        originalLine = originalLine
                    )
                    items.add(item)
                    steps.add(
                        SmartParseStep(
                            label = item.name,
                            formula = "${item.displayQty} × ₹${formatCleanDecimal(rate)}",
                            result = item.amount
                        )
                    )
                    return@forEachIndexed
                }
            }

            // 13. Single standalone number -> clarify or add as line item
            val singleNum = cleaned.replace("₹", "").replace(Regex("rs\\.?", RegexOption.IGNORE_CASE), "").trim().toBigDecimalOrNull()
            if (singleNum != null) {
                val amt = singleNum.setScale(TWO_SCALE, RoundingMode.HALF_UP)
                items.add(
                    SmartBillItem(
                        name = "Entry $lineNum",
                        quantity = BigDecimal.ONE,
                        unit = "",
                        unitPrice = amt,
                        originalLine = originalLine
                    )
                )
                steps.add(
                    SmartParseStep(
                        label = "Entry $lineNum",
                        formula = "₹${formatCleanDecimal(amt)}",
                        result = amt
                    )
                )
                return@forEachIndexed
            }

            // 14. Unrecognized / incomplete text -> ask clearly
            warnings.add(
                SmartParseWarning(
                    lineNum,
                    originalLine,
                    "Could not find quantity & price for '$originalLine'. Example: $originalLine 1 kg × 40"
                )
            )
        }

        return SmartParseResult(
            items = items,
            steps = steps,
            warnings = warnings,
            suggestedDiscountValue = suggestedDiscountValue,
            suggestedDiscountPercent = suggestedDiscountPercent,
            suggestedGstPercent = suggestedGstPercent,
            suggestedAdditionalCharges = suggestedCharges
        )
    }

    fun computeBilling(
        items: List<SmartBillItem>,
        discountValue: BigDecimal = BigDecimal.ZERO,
        isDiscountPercent: Boolean = true,
        gstPercent: BigDecimal = BigDecimal.ZERO,
        additionalCharges: BigDecimal = BigDecimal.ZERO,
        amountPaid: BigDecimal = BigDecimal.ZERO
    ): SmartBillingSummary {
        val subtotal = items.fold(BigDecimal.ZERO) { acc, item -> acc.add(item.amount) }
            .setScale(TWO_SCALE, RoundingMode.HALF_UP)

        val safeDiscount = discountValue.max(BigDecimal.ZERO)
        val discountAmount = if (isDiscountPercent) {
            subtotal.multiply(safeDiscount.min(BigDecimal(100)))
                .divide(BigDecimal(100), TWO_SCALE, RoundingMode.HALF_UP)
        } else {
            safeDiscount.min(subtotal).setScale(TWO_SCALE, RoundingMode.HALF_UP)
        }

        val taxableAmount = subtotal.subtract(discountAmount).max(BigDecimal.ZERO)
            .setScale(TWO_SCALE, RoundingMode.HALF_UP)

        val safeGst = gstPercent.max(BigDecimal.ZERO).min(BigDecimal(100))
        val gstAmount = taxableAmount.multiply(safeGst)
            .divide(BigDecimal(100), TWO_SCALE, RoundingMode.HALF_UP)

        val safeCharges = additionalCharges.max(BigDecimal.ZERO).setScale(TWO_SCALE, RoundingMode.HALF_UP)
        val grandTotal = taxableAmount.add(gstAmount).add(safeCharges)
            .setScale(TWO_SCALE, RoundingMode.HALF_UP)

        val safePaid = amountPaid.max(BigDecimal.ZERO).setScale(TWO_SCALE, RoundingMode.HALF_UP)
        val remaining = grandTotal.subtract(safePaid).setScale(TWO_SCALE, RoundingMode.HALF_UP)

        return SmartBillingSummary(
            subtotal = subtotal,
            discountAmount = discountAmount,
            taxableAmount = taxableAmount,
            gstAmount = gstAmount,
            additionalCharges = safeCharges,
            grandTotal = grandTotal,
            amountPaid = safePaid,
            remainingBalance = remaining
        )
    }

    /** Exact BigDecimal expression evaluator (+, -, *, /, %, brackets). */
    fun evaluateBigDecimalExpression(raw: String): BigDecimal? {
        val expr = normalizeDigits(raw)
            .replace("₹", "")
            .replace(Regex("rs\\.?", RegexOption.IGNORE_CASE), "")
            .replace(Regex("inr", RegexOption.IGNORE_CASE), "")
            .replace("×", "*")
            .replace("x", "*")
            .replace("X", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(" ", "")
        if (expr.isBlank()) return null

        return try {
            val parser = BigDecimalParser(expr)
            parser.parse()
        } catch (_: Exception) {
            null
        }
    }

    private fun isPureMathExpression(text: String): Boolean {
        val stripped = text
            .replace("₹", "")
            .replace(Regex("rs\\.?", RegexOption.IGNORE_CASE), "")
            .replace(Regex("inr", RegexOption.IGNORE_CASE), "")
            .replace(" ", "")
        if (stripped.isEmpty()) return false
        val hasOperator = stripped.any { it in charArrayOf('+', '-', '*', '×', 'x', 'X', '/', '÷', '−') }
        val allowed = stripped.all {
            it.isDigit() || it in charArrayOf('.', '+', '-', '*', '×', 'x', 'X', '/', '÷', '−', '(', ')', '%')
        }
        return hasOperator && allowed
    }

    private fun normalizeDigits(input: String): String {
        val devanagari = "०१२३४५६७८९"
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val idx = devanagari.indexOf(ch)
            sb.append(if (idx >= 0) ('0' + idx) else ch)
        }
        return sb.toString()
    }

    private fun cleanLine(line: String): String {
        return line
            .replace(Regex("""^\d+[.)]\s+"""), "") // strip bullet numbers like "1. "
            .replace(Regex("""^[-•]\s+"""), "")
            .replace(",", "")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    private fun cleanItemName(raw: String): String {
        val cleaned = raw
            .replace(Regex("""\s+"""), " ")
            .trim()
            .trim('-', ':', '=', '@')
            .trim()
        if (cleaned.isEmpty()) return "Item"
        return cleaned.split(" ").joinToString(" ") { word ->
            if (word.isNotEmpty() && word[0].isLetter() && word[0].code < 128) {
                word.replaceFirstChar { it.uppercase() }
            } else {
                word
            }
        }
    }

    private fun normalizeUnit(raw: String): String {
        if (raw.isBlank()) return ""
        return unitAliases[raw.lowercase()] ?: ""
    }

    private fun prettifyExpr(raw: String): String {
        return raw.replace("*", "×").replace("/", "÷").replace(Regex("""\s+"""), " ").trim()
    }

    fun formatCleanDecimal(value: BigDecimal): String {
        return value.stripTrailingZeros().toPlainString().ifBlank { "0" }
    }

    fun formatCurrency(value: BigDecimal, symbol: String = "₹"): String {
        val scaled = value.setScale(TWO_SCALE, RoundingMode.HALF_UP)
        val df = java.text.DecimalFormat("#,##0.00")
        return "$symbol${df.format(scaled)}"
    }

    fun itemsToJson(items: List<SmartBillItem>): String {
        val arr = JSONArray()
        items.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("name", item.name)
                put("quantity", item.quantity.toPlainString())
                put("unit", item.unit)
                put("unitPrice", item.unitPrice.toPlainString())
                put("originalLine", item.originalLine)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    fun itemsFromJson(json: String): List<SmartBillItem> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                SmartBillItem(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    name = obj.optString("name", "Item"),
                    quantity = obj.optString("quantity", "1").toBigDecimalOrNull() ?: BigDecimal.ONE,
                    unit = obj.optString("unit", ""),
                    unitPrice = obj.optString("unitPrice", "0").toBigDecimalOrNull() ?: BigDecimal.ZERO,
                    originalLine = obj.optString("originalLine", "")
                )
            }
        }.getOrDefault(emptyList())
    }

    private class BigDecimalParser(private val s: String) {
        private var pos = 0
        private fun peek(): Char? = if (pos < s.length) s[pos] else null
        private fun next(): Char = s[pos++]

        fun parse(): BigDecimal {
            val v = parseExpr()
            if (pos < s.length) throw IllegalArgumentException("Unexpected char")
            return v
        }

        private fun parseExpr(): BigDecimal {
            var v = parseTerm()
            while (true) {
                when (peek()) {
                    '+' -> { next(); v = v.add(parseTerm()) }
                    '-' -> { next(); v = v.subtract(parseTerm()) }
                    else -> return v
                }
            }
        }

        private fun parseTerm(): BigDecimal {
            var v = parseUnary()
            while (true) {
                when (peek()) {
                    '*' -> { next(); v = v.multiply(parseUnary()) }
                    '/' -> {
                        next()
                        val d = parseUnary()
                        if (d.compareTo(BigDecimal.ZERO) == 0) throw ArithmeticException("Divide by zero")
                        v = v.divide(d, DIV_SCALE, RoundingMode.HALF_UP)
                    }
                    else -> return v
                }
            }
        }

        private fun parseUnary(): BigDecimal {
            return when (peek()) {
                '+' -> { next(); parseUnary() }
                '-' -> { next(); parseUnary().negate() }
                else -> parsePostfix()
            }
        }

        private fun parsePostfix(): BigDecimal {
            var v = parsePrimary()
            while (peek() == '%') {
                next()
                v = v.divide(BigDecimal(100), DIV_SCALE, RoundingMode.HALF_UP)
            }
            return v
        }

        private fun parsePrimary(): BigDecimal {
            if (peek() == '(') {
                next()
                val v = parseExpr()
                if (peek() != ')') throw IllegalArgumentException("Missing ')'")
                next()
                return v
            }
            val start = pos
            while (peek()?.let { it.isDigit() || it == '.' } == true) pos++
            if (start == pos) throw IllegalArgumentException("Number expected")
            return s.substring(start, pos).toBigDecimal()
        }
    }
}
