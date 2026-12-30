package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.local.SmartBillEntity
import com.example.domain.SmartBillItem
import com.example.domain.SmartTextEngine
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object SmartBillPdfExporter {

    private const val PAGE_WIDTH = 595 // A4 width in pt (72 dpi)
    private const val PAGE_HEIGHT = 842 // A4 height in pt
    private const val MARGIN_X = 34f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2)
    private const val BOTTOM_LIMIT = PAGE_HEIGHT - 56f

    private val NAVY = Color.parseColor("#0A1D42")
    private val ROYAL_BLUE = Color.parseColor("#1D4ED8")
    private val SOFT_BLUE = Color.parseColor("#EFF6FF")
    private val BORDER_COLOR = Color.parseColor("#CBD5E1")
    private val TEXT_DARK = Color.parseColor("#0F172A")
    private val TEXT_MUTED = Color.parseColor("#475569")
    private val STRIPE_BG = Color.parseColor("#F8FAFC")
    private val GREEN_TEXT = Color.parseColor("#15803D")
    private val AMBER_TEXT = Color.parseColor("#B45309")

    private fun loadUnicodeTypeface(context: Context): Typeface {
        return runCatching {
            ResourcesCompat.getFont(context, R.font.noto_sans_devanagari) ?: Typeface.DEFAULT
        }.getOrDefault(Typeface.DEFAULT)
    }

    private fun loadBoldTypeface(context: Context): Typeface {
        val base = loadUnicodeTypeface(context)
        return Typeface.create(base, Typeface.BOLD)
    }

    private fun getPdfOutputDir(context: Context): File {
        val dir = File(context.cacheDir, "pdfs")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun sanitizeFileName(name: String): String {
        val clean = name.trim()
            .replace(Regex("""[^\w\u0900-\u097F\- ]+"""), "")
            .replace(Regex("""\s+"""), "_")
            .take(40)
        return clean.ifBlank { "Smart_Bill" }
    }

    /** Generates an offline single-bill branded A4 PDF with Hindi Unicode support. */
    fun generateBillPdf(
        context: Context,
        bill: SmartBillEntity,
        currencySymbol: String = "₹"
    ): File {
        val regular = loadUnicodeTypeface(context)
        val bold = loadBoldTypeface(context)
        val document = PdfDocument()

        var pageNum = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas

        fun nextPage(): Float {
            drawFooter(canvas, regular, pageNum)
            document.finishPage(page)
            pageNum++
            page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
            canvas = page.canvas
            return drawContinuationHeader(canvas, bold, regular, bill.billTitle)
        }

        val items = SmartTextEngine.itemsFromJson(bill.itemsJson)
        var y = drawBrandHeader(
            canvas = canvas,
            bold = bold,
            regular = regular,
            billTitle = bill.billTitle.ifBlank { "Smart Bill" },
            billIdLabel = if (bill.id > 0L) "BILL #${bill.id}" else "NEW BILL",
            timestamp = bill.timestamp
        )

        y += 14f
        y = drawTableHeader(canvas, bold, y)

        items.forEachIndexed { idx, item ->
            val estimatedRowHeight = measureRowHeight(item, regular)
            if (y + estimatedRowHeight > BOTTOM_LIMIT) {
                y = nextPage()
                y = drawTableHeader(canvas, bold, y)
            }
            y = drawTableRow(canvas, regular, bold, idx + 1, item, currencySymbol, y, idx % 2 == 1)
        }

        if (items.isEmpty()) {
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = TEXT_MUTED
                textSize = 10f
                typeface = regular
            }
            canvas.drawText("No line items recorded.", MARGIN_X + 10f, y + 18f, paint)
            y += 30f
        }

        // Billing summary section
        val summaryHeight = 168f
        if (y + summaryHeight > BOTTOM_LIMIT) {
            y = nextPage()
        }
        y += 14f
        y = drawBillingSummary(canvas, bold, regular, bill, currencySymbol, y)

        // Optional steps breakdown
        if (bill.stepsSummary.isNotBlank()) {
            val lines = bill.stepsSummary.lines().filter { it.isNotBlank() }.take(18)
            val needed = 28f + (lines.size * 14f)
            if (y + needed > BOTTOM_LIMIT) {
                y = nextPage()
            }
            y += 14f
            y = drawStepsSection(canvas, bold, regular, lines, y)
        }

        drawFooter(canvas, regular, pageNum)
        document.finishPage(page)

        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val outFile = File(getPdfOutputDir(context), "${sanitizeFileName(bill.billTitle)}_$stamp.pdf")
        FileOutputStream(outFile).use { document.writeTo(it) }
        document.close()
        return outFile
    }

    /** Generates a single combined A4 PDF report containing multiple saved bills. */
    fun generateBatchReportPdf(
        context: Context,
        bills: List<SmartBillEntity>,
        currencySymbol: String = "₹"
    ): File {
        val regular = loadUnicodeTypeface(context)
        val bold = loadBoldTypeface(context)
        val document = PdfDocument()

        var pageNum = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas

        fun nextPage(): Float {
            drawFooter(canvas, regular, pageNum)
            document.finishPage(page)
            pageNum++
            page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
            canvas = page.canvas
            return drawContinuationHeader(canvas, bold, regular, "Combined Smart Bill Report")
        }

        val combinedGrandTotal = bills.fold(BigDecimal.ZERO) { acc, b ->
            acc.add(b.grandTotal.toBigDecimalOrNull() ?: BigDecimal.ZERO)
        }
        val combinedPaid = bills.fold(BigDecimal.ZERO) { acc, b ->
            acc.add(b.amountPaid.toBigDecimalOrNull() ?: BigDecimal.ZERO)
        }
        val combinedBalance = combinedGrandTotal.subtract(combinedPaid)

        var y = drawBrandHeader(
            canvas = canvas,
            bold = bold,
            regular = regular,
            billTitle = "Combined Report (${bills.size} Bills)",
            billIdLabel = "BATCH REPORT",
            timestamp = System.currentTimeMillis()
        )

        // Executive total strip
        y += 12f
        val boxRect = RectF(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + 48f)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = SOFT_BLUE }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ROYAL_BLUE
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(boxRect, 8f, 8f, bgPaint)
        canvas.drawRoundRect(boxRect, 8f, 8f, borderPaint)

        val lblPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_MUTED
            textSize = 8.5f
            typeface = regular
        }
        val valPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = NAVY
            textSize = 12f
            typeface = bold
        }
        val colW = CONTENT_WIDTH / 3f
        canvas.drawText("TOTAL BILLS VALUE", MARGIN_X + 12f, y + 18f, lblPaint)
        canvas.drawText(SmartTextEngine.formatCurrency(combinedGrandTotal, currencySymbol), MARGIN_X + 12f, y + 36f, valPaint)

        canvas.drawText("TOTAL PAID", MARGIN_X + colW + 12f, y + 18f, lblPaint)
        valPaint.color = GREEN_TEXT
        canvas.drawText(SmartTextEngine.formatCurrency(combinedPaid, currencySymbol), MARGIN_X + colW + 12f, y + 36f, valPaint)

        canvas.drawText("NET BALANCE DUE", MARGIN_X + colW * 2f + 12f, y + 18f, lblPaint)
        valPaint.color = if (combinedBalance > BigDecimal.ZERO) AMBER_TEXT else GREEN_TEXT
        canvas.drawText(SmartTextEngine.formatCurrency(combinedBalance, currencySymbol), MARGIN_X + colW * 2f + 12f, y + 36f, valPaint)
        y += 62f

        bills.forEachIndexed { bIdx, bill ->
            if (y + 110f > BOTTOM_LIMIT) {
                y = nextPage()
            }

            // Section banner for each bill
            val strip = RectF(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + 26f)
            val sPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E2E8F0") }
            canvas.drawRoundRect(strip, 5f, 5f, sPaint)

            val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(bill.timestamp))
            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = NAVY
                textSize = 10f
                typeface = bold
            }
            val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = TEXT_MUTED
                textSize = 8.5f
                typeface = regular
                textAlign = Paint.Align.RIGHT
            }
            drawSingleLineShapedText(canvas, "${bIdx + 1}. ${bill.billTitle}", MARGIN_X + 8f, y + 6f, titlePaint, 300)
            canvas.drawText(dateStr, MARGIN_X + CONTENT_WIDTH - 8f, y + 17f, metaPaint)
            y += 30f

            val items = SmartTextEngine.itemsFromJson(bill.itemsJson)
            y = drawTableHeader(canvas, bold, y)
            items.forEachIndexed { idx, item ->
                val rowH = measureRowHeight(item, regular)
                if (y + rowH > BOTTOM_LIMIT) {
                    y = nextPage()
                    y = drawTableHeader(canvas, bold, y)
                }
                y = drawTableRow(canvas, regular, bold, idx + 1, item, currencySymbol, y, idx % 2 == 1)
            }

            val totalVal = bill.grandTotal.toBigDecimalOrNull() ?: BigDecimal.ZERO
            val discVal = bill.discountAmount.toBigDecimalOrNull() ?: BigDecimal.ZERO
            val gstVal = bill.gstAmount.toBigDecimalOrNull() ?: BigDecimal.ZERO
            val paidVal = bill.amountPaid.toBigDecimalOrNull() ?: BigDecimal.ZERO
            val balVal = bill.remainingBalance.toBigDecimalOrNull() ?: BigDecimal.ZERO

            val summaryLinePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = TEXT_MUTED
                textSize = 8.5f
                typeface = regular
            }
            val summaryBoldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = NAVY
                textSize = 9.5f
                typeface = bold
                textAlign = Paint.Align.RIGHT
            }
            if (y + 30f > BOTTOM_LIMIT) {
                y = nextPage()
            }
            val extras = buildList {
                if (discVal > BigDecimal.ZERO) add("Disc: -${SmartTextEngine.formatCurrency(discVal, currencySymbol)}")
                if (gstVal > BigDecimal.ZERO) add("GST: +${SmartTextEngine.formatCurrency(gstVal, currencySymbol)}")
                if (paidVal > BigDecimal.ZERO) add("Paid: ${SmartTextEngine.formatCurrency(paidVal, currencySymbol)}")
                if (balVal != BigDecimal.ZERO) add("Bal: ${SmartTextEngine.formatCurrency(balVal, currencySymbol)}")
            }.joinToString("  |  ")
            if (extras.isNotBlank()) {
                canvas.drawText(extras, MARGIN_X + 6f, y + 14f, summaryLinePaint)
            }
            canvas.drawText(
                "Grand Total: ${SmartTextEngine.formatCurrency(totalVal, currencySymbol)}",
                MARGIN_X + CONTENT_WIDTH - 6f,
                y + 15f,
                summaryBoldPaint
            )
            y += 28f
        }

        drawFooter(canvas, regular, pageNum)
        document.finishPage(page)

        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val outFile = File(getPdfOutputDir(context), "SmartBills_Report_${bills.size}_$stamp.pdf")
        FileOutputStream(outFile).use { document.writeTo(it) }
        document.close()
        return outFile
    }

    private fun drawBrandHeader(
        canvas: Canvas,
        bold: Typeface,
        regular: Typeface,
        billTitle: String,
        billIdLabel: String,
        timestamp: Long
    ): Float {
        val headerHeight = 96f
        val rect = RectF(0f, 0f, PAGE_WIDTH.toFloat(), headerHeight)
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = NAVY }
        canvas.drawRect(rect, bg)

        val accentBar = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ROYAL_BLUE }
        canvas.drawRect(0f, headerHeight - 5f, PAGE_WIDTH.toFloat(), headerHeight, accentBar)

        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = bold
        }
        val devPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#BFDBFE")
            textSize = 9.5f
            typeface = regular
            letterSpacing = 0.08f
        }
        val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DBEAFE")
            textSize = 9f
            typeface = bold
            textAlign = Paint.Align.RIGHT
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 12.5f
            typeface = bold
        }
        val datePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            textSize = 9f
            typeface = regular
            textAlign = Paint.Align.RIGHT
        }

        canvas.drawText("CALCULATOR PRO MAX", MARGIN_X, 34f, brandPaint)
        canvas.drawText("POWERED BY AJIT TECHNOLOGIES", MARGIN_X, 50f, devPaint)
        canvas.drawText(billIdLabel, PAGE_WIDTH - MARGIN_X, 34f, badgePaint)

        val dateStr = SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.getDefault()).format(Date(timestamp))
        canvas.drawText(dateStr, PAGE_WIDTH - MARGIN_X, 74f, datePaint)

        drawSingleLineShapedText(canvas, billTitle, MARGIN_X, 60f, titlePaint, 340)
        return headerHeight + 8f
    }

    private fun drawContinuationHeader(
        canvas: Canvas,
        bold: Typeface,
        regular: Typeface,
        title: String
    ): Float {
        val h = 42f
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = NAVY }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), h, bg)
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 10f
            typeface = bold
        }
        drawSingleLineShapedText(canvas, "CALCULATOR PRO MAX  •  $title (contd.)", MARGIN_X, 14f, p, CONTENT_WIDTH.toInt())
        val right = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#BFDBFE")
            textSize = 8f
            typeface = regular
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("AJIT TECHNOLOGIES", PAGE_WIDTH - MARGIN_X, 25f, right)
        return h + 14f
    }

    private fun drawTableHeader(canvas: Canvas, bold: Typeface, y: Float): Float {
        val rowH = 24f
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ROYAL_BLUE }
        canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + rowH, bg)

        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 9.2f
            typeface = bold
        }
        val baseY = y + 16f
        canvas.drawText("#", MARGIN_X + 8f, baseY, tp)
        canvas.drawText("Item Name", MARGIN_X + 34f, baseY, tp)
        canvas.drawText("Qty & Unit", MARGIN_X + 265f, baseY, tp)
        tp.textAlign = Paint.Align.RIGHT
        canvas.drawText("Rate", MARGIN_X + 430f, baseY, tp)
        canvas.drawText("Amount", MARGIN_X + CONTENT_WIDTH - 8f, baseY, tp)
        return y + rowH
    }

    private fun measureRowHeight(item: SmartBillItem, regular: Typeface): Float {
        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_DARK
            textSize = 9.5f
            typeface = regular
        }
        val layout = StaticLayout.Builder.obtain(
            item.name, 0, item.name.length, namePaint, 222
        ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()
        return maxOf(24f, layout.height + 12f)
    }

    private fun drawTableRow(
        canvas: Canvas,
        regular: Typeface,
        bold: Typeface,
        index: Int,
        item: SmartBillItem,
        currencySymbol: String,
        y: Float,
        striped: Boolean
    ): Float {
        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_DARK
            textSize = 9.5f
            typeface = regular
        }
        val nameLayout = StaticLayout.Builder.obtain(
            item.name, 0, item.name.length, namePaint, 222
        ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()

        val rowH = maxOf(24f, nameLayout.height + 12f)

        if (striped) {
            val bg = Paint().apply { color = STRIPE_BG }
            canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + rowH, bg)
        }
        val line = Paint().apply {
            color = BORDER_COLOR
            strokeWidth = 0.6f
        }
        canvas.drawLine(MARGIN_X, y + rowH, MARGIN_X + CONTENT_WIDTH, y + rowH, line)

        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_DARK
            textSize = 9.2f
            typeface = regular
        }
        val qtyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_DARK
            textSize = 9.2f
            typeface = regular
        }
        val amtPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = NAVY
            textSize = 9.5f
            typeface = bold
            textAlign = Paint.Align.RIGHT
        }

        val midY = y + 15.5f
        canvas.drawText(index.toString(), MARGIN_X + 8f, midY, textPaint)

        // Draw item name via StaticLayout for full Hindi Devanagari shaping
        canvas.save()
        canvas.translate(MARGIN_X + 34f, y + 6f)
        nameLayout.draw(canvas)
        canvas.restore()

        // Draw qty & unit via StaticLayout too (supports Hindi units like किलो / बोरी)
        drawSingleLineShapedText(canvas, item.displayQty, MARGIN_X + 265f, y + 6f, qtyPaint, 95)

        textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(SmartTextEngine.formatCurrency(item.unitPrice, currencySymbol), MARGIN_X + 430f, midY, textPaint)
        canvas.drawText(SmartTextEngine.formatCurrency(item.amount, currencySymbol), MARGIN_X + CONTENT_WIDTH - 8f, midY, amtPaint)
        return y + rowH
    }

    private fun drawBillingSummary(
        canvas: Canvas,
        bold: Typeface,
        regular: Typeface,
        bill: SmartBillEntity,
        currencySymbol: String,
        startY: Float
    ): Float {
        val boxW = 260f
        val leftX = MARGIN_X + CONTENT_WIDTH - boxW
        var y = startY

        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_MUTED
            textSize = 9.5f
            typeface = regular
        }
        val valuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_DARK
            textSize = 9.5f
            typeface = bold
            textAlign = Paint.Align.RIGHT
        }

        val subtotal = bill.subtotal.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val discount = bill.discountAmount.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val gstAmt = bill.gstAmount.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val charges = bill.additionalCharges.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val grandTotal = bill.grandTotal.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val paid = bill.amountPaid.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val balance = bill.remainingBalance.toBigDecimalOrNull() ?: BigDecimal.ZERO

        fun addRow(label: String, value: String, valueColor: Int = TEXT_DARK) {
            canvas.drawText(label, leftX + 10f, y + 13f, labelPaint)
            valuePaint.color = valueColor
            canvas.drawText(value, leftX + boxW - 10f, y + 13f, valuePaint)
            y += 18f
        }

        addRow("Subtotal", SmartTextEngine.formatCurrency(subtotal, currencySymbol))
        if (discount > BigDecimal.ZERO) {
            val suffix = if (bill.isDiscountPercent) " (${bill.discountValue}%)" else ""
            addRow("Discount$suffix", "- ${SmartTextEngine.formatCurrency(discount, currencySymbol)}", GREEN_TEXT)
        }
        if (gstAmt > BigDecimal.ZERO) {
            addRow("GST (${bill.gstPercent}%)", "+ ${SmartTextEngine.formatCurrency(gstAmt, currencySymbol)}")
        }
        if (charges > BigDecimal.ZERO) {
            addRow("Additional Charges", "+ ${SmartTextEngine.formatCurrency(charges, currencySymbol)}")
        }

        y += 4f
        val grandRect = RectF(leftX, y, leftX + boxW, y + 32f)
        val grandBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = NAVY }
        canvas.drawRoundRect(grandRect, 6f, 6f, grandBg)

        val gtLabel = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DBEAFE")
            textSize = 10f
            typeface = bold
        }
        val gtVal = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 13f
            typeface = bold
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("GRAND TOTAL", leftX + 12f, y + 20f, gtLabel)
        canvas.drawText(SmartTextEngine.formatCurrency(grandTotal, currencySymbol), leftX + boxW - 12f, y + 21f, gtVal)
        y += 40f

        addRow("Amount Paid", SmartTextEngine.formatCurrency(paid, currencySymbol), GREEN_TEXT)
        val balLabel = if (balance < BigDecimal.ZERO) "Change Due" else "Remaining Balance"
        val balColor = if (balance > BigDecimal.ZERO) AMBER_TEXT else GREEN_TEXT
        addRow(balLabel, SmartTextEngine.formatCurrency(balance.abs(), currencySymbol), balColor)

        // Left side payment status badge
        val statusText = when {
            paid >= grandTotal && grandTotal > BigDecimal.ZERO -> "STATUS: PAID IN FULL"
            paid > BigDecimal.ZERO -> "STATUS: PARTIAL PAYMENT"
            else -> "STATUS: PAYMENT DUE"
        }
        val badgeColor = when {
            paid >= grandTotal && grandTotal > BigDecimal.ZERO -> GREEN_TEXT
            else -> ROYAL_BLUE
        }
        val badgeBg = RectF(MARGIN_X, startY + 8f, MARGIN_X + 180f, startY + 38f)
        val bPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = SOFT_BLUE }
        val bsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = badgeColor
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(badgeBg, 6f, 6f, bPaint)
        canvas.drawRoundRect(badgeBg, 6f, 6f, bsPaint)
        val stPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = badgeColor
            textSize = 9.5f
            typeface = bold
        }
        canvas.drawText(statusText, MARGIN_X + 12f, startY + 26f, stPaint)

        return y
    }

    private fun drawStepsSection(
        canvas: Canvas,
        bold: Typeface,
        regular: Typeface,
        lines: List<String>,
        startY: Float
    ): Float {
        var y = startY
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = NAVY
            textSize = 9.5f
            typeface = bold
        }
        canvas.drawText("STEP-BY-STEP CALCULATION", MARGIN_X, y + 10f, titlePaint)
        y += 16f

        val linePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_MUTED
            textSize = 8.3f
            typeface = regular
        }
        lines.forEach { step ->
            drawSingleLineShapedText(canvas, "• $step", MARGIN_X + 4f, y, linePaint, CONTENT_WIDTH.toInt() - 8)
            y += 14f
        }
        return y
    }

    private fun drawFooter(canvas: Canvas, regular: Typeface, pageNum: Int) {
        val linePaint = Paint().apply {
            color = BORDER_COLOR
            strokeWidth = 0.7f
        }
        val footerY = PAGE_HEIGHT - 36f
        canvas.drawLine(MARGIN_X, footerY - 10f, PAGE_WIDTH - MARGIN_X, footerY - 10f, linePaint)

        val p = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_MUTED
            textSize = 8f
            typeface = regular
        }
        canvas.drawText("Generated Offline by Calculator Pro Max • Powered by AJIT TECHNOLOGIES", MARGIN_X, footerY + 4f, p)
        p.textAlign = Paint.Align.RIGHT
        canvas.drawText("Page $pageNum", PAGE_WIDTH - MARGIN_X, footerY + 4f, p)
    }

    private fun drawSingleLineShapedText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        paint: TextPaint,
        maxWidth: Int
    ) {
        if (text.isEmpty() || maxWidth <= 0) return
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, maxWidth)
            .setMaxLines(1)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    /** Zero-permission PDF download/save to Downloads (API 29+ MediaStore, API 24-28 app Downloads). */
    fun savePdfToDownloads(
        context: Context,
        pdfFile: File,
        displayName: String = pdfFile.name
    ): Result<String> = runCatching {
        val safeName = if (displayName.endsWith(".pdf", ignoreCase = true)) displayName else "$displayName.pdf"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, safeName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/CalculatorProMax")
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("Unable to create file in Downloads.")
            resolver.openOutputStream(uri)?.use { out ->
                FileInputStream(pdfFile).use { input -> input.copyTo(out) }
            } ?: throw IllegalStateException("Unable to open Downloads output stream.")
            "Downloads/CalculatorProMax/$safeName"
        } else {
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
            if (!dir.exists()) dir.mkdirs()
            val target = File(dir, safeName)
            pdfFile.copyTo(target, overwrite = true)
            target.absolutePath
        }
    }

    /** Opens Android share sheet for offline PDF sharing via FileProvider. */
    fun sharePdf(context: Context, pdfFile: File, subject: String): Result<Unit> = runCatching {
        val authority = "${context.packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(context, authority, pdfFile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(
                Intent.EXTRA_TEXT,
                "$subject — Generated with Calculator Pro Max (Powered by AJIT TECHNOLOGIES)"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Share PDF Bill")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    /** Sends generated PDF directly to Android's native PrintManager. */
    fun printPdf(context: Context, pdfFile: File, jobName: String): Result<Unit> = runCatching {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            ?: throw IllegalStateException("Print service not available on this device.")
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback?.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(pdfFile.name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                try {
                    FileInputStream(pdfFile).use { input ->
                        FileOutputStream(destination?.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.message)
                }
            }
        }
        printManager.print(jobName, adapter, null)
    }
}
