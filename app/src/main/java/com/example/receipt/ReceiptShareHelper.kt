package com.example.receipt

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.local.entity.BillWithItems
import com.example.data.local.entity.FormApplicationEntity
import com.example.data.model.AppLanguage
import com.example.data.model.PaymentMode
import com.example.data.model.ShopProfile
import com.example.localization.formatDateTime
import com.example.localization.formatRupees
import com.example.localization.stringsFor
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

enum class PrintPaperFormat {
    STANDARD_A5,
    THERMAL_SLIP
}

object ReceiptShareHelper {

    fun printReceipt(
        context: Context,
        billWithItems: BillWithItems,
        shopProfile: ShopProfile,
        paperFormat: PrintPaperFormat = PrintPaperFormat.STANDARD_A5
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "${shopProfile.shopName}_${billWithItems.bill.invoiceNumber}"
        val adapter = BillPrintDocumentAdapter(
            context = context,
            billWithItems = billWithItems,
            shopProfile = shopProfile,
            paperFormat = paperFormat
        )
        val attributesBuilder = PrintAttributes.Builder()
            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
        if (paperFormat == PrintPaperFormat.THERMAL_SLIP) {
            attributesBuilder.setMediaSize(
                PrintAttributes.MediaSize(
                    "THERMAL_80MM",
                    "Thermal 80mm",
                    3150, // ~80mm in mils
                    6500
                )
            )
        } else {
            attributesBuilder.setMediaSize(PrintAttributes.MediaSize.ISO_A5)
        }
        printManager.print(jobName, adapter, attributesBuilder.build())
    }

    fun generateAndSharePdf(
        context: Context,
        billWithItems: BillWithItems,
        shopProfile: ShopProfile,
        paperFormat: PrintPaperFormat = PrintPaperFormat.STANDARD_A5
    ) {
        val file = generateReceiptPdf(context, billWithItems, shopProfile, paperFormat)
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val strings = stringsFor(shopProfile.language)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_SUBJECT,
                "${shopProfile.shopName} - ${billWithItems.bill.invoiceNumber}"
            )
            putExtra(
                Intent.EXTRA_TEXT,
                "${strings.billReceiptTitle}: ${billWithItems.bill.invoiceNumber} (${formatRupees(billWithItems.bill.totalAmount)})"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, strings.sharePdfReceipt))
    }

    private fun generateReceiptPdf(
        context: Context,
        billWithItems: BillWithItems,
        shop: ShopProfile,
        paperFormat: PrintPaperFormat
    ): File {
        val pageWidth = if (paperFormat == PrintPaperFormat.THERMAL_SLIP) 226 else 420
        val estimatedHeight = if (paperFormat == PrintPaperFormat.THERMAL_SLIP) {
            390 + (billWithItems.items.size * 26)
        } else {
            480 + (billWithItems.items.size * 28)
        }
        val pageHeight = maxOf(if (paperFormat == PrintPaperFormat.THERMAL_SLIP) 400 else 595, estimatedHeight)

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = document.startPage(pageInfo)

        drawReceiptOnCanvas(
            context = context,
            canvas = page.canvas,
            pageWidth = pageWidth,
            pageHeight = pageHeight,
            billWithItems = billWithItems,
            shop = shop,
            paperFormat = paperFormat
        )

        document.finishPage(page)

        val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val file = File(dir, "${billWithItems.bill.invoiceNumber}.pdf")
        FileOutputStream(file).use { out ->
            document.writeTo(out)
        }
        document.close()
        return file
    }

    internal fun drawReceiptOnCanvas(
        context: Context,
        canvas: Canvas,
        pageWidth: Int,
        pageHeight: Int,
        billWithItems: BillWithItems,
        shop: ShopProfile,
        paperFormat: PrintPaperFormat
    ) {
        val logoBitmap = runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.img_shop_logo)
        }.getOrNull()

        if (paperFormat == PrintPaperFormat.THERMAL_SLIP) {
            drawThermalReceipt(canvas, pageWidth, pageHeight, billWithItems, shop, logoBitmap)
        } else {
            drawStandardReceipt(canvas, pageWidth, pageHeight, billWithItems, shop, logoBitmap)
        }
        logoBitmap?.recycle()
    }

    private fun drawStandardReceipt(
        canvas: Canvas,
        pageWidth: Int,
        pageHeight: Int,
        billWithItems: BillWithItems,
        shop: ShopProfile,
        logoBitmap: Bitmap?
    ) {
        val strings = stringsFor(shop.language)
        val bill = billWithItems.bill
        val margin = 24f

        val indigoPaint = Paint().apply { color = Color.parseColor("#1E3A8A") }
        val saffronPaint = Paint().apply { color = Color.parseColor("#EA580C") }
        val whiteCardPaint = Paint().apply {
            color = Color.WHITE
            isAntiAlias = true
        }
        val whitePaint = Paint().apply {
            color = Color.WHITE
            isAntiAlias = true
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val titlePaint = Paint().apply {
            color = Color.parseColor("#181C24")
            textSize = 12f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#334155")
            textSize = 10.5f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val monoBoldPaint = Paint().apply {
            color = Color.parseColor("#181C24")
            textSize = 11f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val dividerPaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1f
        }

        // Top Header Banner
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 104f, indigoPaint)
        canvas.drawRect(0f, 104f, pageWidth.toFloat(), 109f, saffronPaint)

        var textStartX = margin
        if (logoBitmap != null) {
            val badgeRect = RectF(margin, 16f, margin + 88f, 88f)
            canvas.drawRoundRect(badgeRect, 10f, 10f, whiteCardPaint)
            val pad = 6f
            val innerWidth = badgeRect.width() - pad * 2
            val innerHeight = badgeRect.height() - pad * 2
            val scale = minOf(innerWidth / logoBitmap.width, innerHeight / logoBitmap.height)
            val drawW = logoBitmap.width * scale
            val drawH = logoBitmap.height * scale
            val left = badgeRect.left + (badgeRect.width() - drawW) / 2f
            val top = badgeRect.top + (badgeRect.height() - drawH) / 2f
            canvas.drawBitmap(logoBitmap, null, RectF(left, top, left + drawW, top + drawH), null)
            textStartX = badgeRect.right + 14f
        }

        whitePaint.textSize = 16f
        canvas.drawText(shop.shopName.uppercase(), textStartX, 38f, whitePaint)

        whitePaint.textSize = 9.5f
        whitePaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val subLineParts = buildList {
            if (shop.ownerName.isNotBlank()) add(shop.ownerName)
            if (shop.phone.isNotBlank()) add("Mob: ${shop.phone}")
            if (shop.cscId.isNotBlank()) add("CSC: ${shop.cscId}")
        }
        if (subLineParts.isNotEmpty()) {
            canvas.drawText(subLineParts.joinToString(" | "), textStartX, 56f, whitePaint)
        }
        if (shop.address.isNotBlank()) {
            canvas.drawText(shop.address, textStartX, 74f, whitePaint)
        }

        // Receipt badge
        var y = 132f
        titlePaint.textSize = 13f
        titlePaint.color = Color.parseColor("#1E3A8A")
        canvas.drawText(strings.billReceiptTitle, margin, y, titlePaint)

        bodyPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("${strings.invoiceNo}: ${bill.invoiceNumber}", pageWidth - margin, y, bodyPaint)
        bodyPaint.textAlign = Paint.Align.LEFT

        y += 18f
        bodyPaint.textSize = 9.5f
        canvas.drawText("${strings.dateLabel}: ${formatDateTime(bill.createdAt)}", margin, y, bodyPaint)

        y += 14f
        canvas.drawLine(margin, y, pageWidth - margin, y, dividerPaint)

        // Customer details
        y += 20f
        titlePaint.color = Color.parseColor("#181C24")
        titlePaint.textSize = 11f
        canvas.drawText("${strings.billTo}: ${bill.customerNameSnapshot}", margin, y, titlePaint)
        y += 16f
        bodyPaint.textSize = 10f
        canvas.drawText("Mobile: ${bill.customerPhoneSnapshot}", margin, y, bodyPaint)

        // Table Header
        y += 22f
        val tableHeaderBg = Paint().apply { color = Color.parseColor("#F1F5F9") }
        canvas.drawRect(margin, y - 14f, pageWidth - margin, y + 8f, tableHeaderBg)
        titlePaint.textSize = 10f
        canvas.drawText(strings.itemHeader, margin + 6f, y, titlePaint)
        titlePaint.textAlign = Paint.Align.CENTER
        canvas.drawText(strings.qtyHeader, pageWidth - 115f, y, titlePaint)
        titlePaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(strings.amountHeader, pageWidth - margin - 6f, y, titlePaint)
        titlePaint.textAlign = Paint.Align.LEFT

        // Line items
        y += 24f
        bodyPaint.textSize = 10.5f
        for (item in billWithItems.items) {
            val trimmedName = if (item.serviceName.length > 34) {
                item.serviceName.take(31) + "..."
            } else {
                item.serviceName
            }
            canvas.drawText(trimmedName, margin + 6f, y, bodyPaint)
            bodyPaint.textAlign = Paint.Align.CENTER
            canvas.drawText(item.quantity.toString(), pageWidth - 115f, y, bodyPaint)
            bodyPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText(formatRupees(item.lineTotal), pageWidth - margin - 6f, y, bodyPaint)
            bodyPaint.textAlign = Paint.Align.LEFT
            y += 20f
            canvas.drawLine(margin + 4f, y - 12f, pageWidth - margin - 4f, y - 12f, dividerPaint)
        }

        // Totals Block
        y += 12f
        val totalsLabelX = pageWidth - 190f
        titlePaint.textSize = 11.5f
        canvas.drawText(strings.totalAmount, totalsLabelX, y, titlePaint)
        monoBoldPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(formatRupees(bill.totalAmount), pageWidth - margin - 6f, y, monoBoldPaint)

        y += 18f
        bodyPaint.textSize = 10.5f
        canvas.drawText(strings.amountPaidLabel, totalsLabelX, y, bodyPaint)
        bodyPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(formatRupees(bill.paidAmount), pageWidth - margin - 6f, y, bodyPaint)
        bodyPaint.textAlign = Paint.Align.LEFT

        if (bill.pendingAmount > 0.01) {
            y += 18f
            val udhaarPaint = Paint().apply {
                color = Color.parseColor("#B91C1C")
                textSize = 11f
                isAntiAlias = true
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            canvas.drawText(strings.remainingUdhaar, totalsLabelX, y, udhaarPaint)
            udhaarPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText(formatRupees(bill.pendingAmount), pageWidth - margin - 6f, y, udhaarPaint)
        }

        // Stamp & Mode
        y += 28f
        val mode = PaymentMode.entries.firstOrNull { it.name == bill.paymentMode } ?: PaymentMode.CASH
        val statusText = when {
            bill.pendingAmount <= 0.01 -> strings.paid
            bill.paidAmount <= 0.01 -> strings.udhaar
            else -> strings.partial
        }
        val statusColor = when {
            bill.pendingAmount <= 0.01 -> Color.parseColor("#15803D")
            else -> Color.parseColor("#B91C1C")
        }
        val stampPaint = Paint().apply {
            color = statusColor
            style = Paint.Style.STROKE
            strokeWidth = 2f
            isAntiAlias = true
        }
        canvas.drawRoundRect(margin, y - 18f, margin + 106f, y + 10f, 6f, 6f, stampPaint)
        val stampTextPaint = Paint().apply {
            color = statusColor
            textSize = 11f
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(statusText, margin + 53f, y, stampTextPaint)

        bodyPaint.textSize = 9.5f
        canvas.drawText("${strings.paymentMode}: ${mode.label(shop.language)}", margin + 122f, y, bodyPaint)

        if (bill.notes.isNotBlank()) {
            y += 28f
            canvas.drawText("${strings.notes}: ${bill.notes}", margin, y, bodyPaint)
        }

        // Footer
        val footerY = (pageHeight - 36).toFloat()
        canvas.drawLine(margin, footerY - 14f, pageWidth - margin, footerY - 14f, dividerPaint)
        bodyPaint.textAlign = Paint.Align.CENTER
        bodyPaint.textSize = 9.5f
        canvas.drawText(strings.thankYouReceipt, pageWidth / 2f, footerY + 2f, bodyPaint)
    }

    private fun drawThermalReceipt(
        canvas: Canvas,
        pageWidth: Int,
        pageHeight: Int,
        billWithItems: BillWithItems,
        shop: ShopProfile,
        logoBitmap: Bitmap?
    ) {
        val strings = stringsFor(shop.language)
        val bill = billWithItems.bill
        val margin = 12f
        val centerX = pageWidth / 2f

        val boldCenter = Paint().apply {
            color = Color.BLACK
            textSize = 11f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val regularCenter = Paint().apply {
            color = Color.BLACK
            textSize = 8.2f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        val regularLeft = Paint().apply {
            color = Color.BLACK
            textSize = 8.5f
            isAntiAlias = true
        }
        val boldLeft = Paint().apply {
            color = Color.BLACK
            textSize = 9f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val boldRight = Paint().apply {
            color = Color.BLACK
            textSize = 9f
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val dashPaint = Paint().apply {
            color = Color.DKGRAY
            strokeWidth = 0.8f
        }

        var y = 14f
        if (logoBitmap != null) {
            val maxW = 90f
            val maxH = 54f
            val scale = minOf(maxW / logoBitmap.width, maxH / logoBitmap.height)
            val w = logoBitmap.width * scale
            val h = logoBitmap.height * scale
            canvas.drawBitmap(
                logoBitmap,
                null,
                RectF(centerX - w / 2f, y, centerX + w / 2f, y + h),
                null
            )
            y += h + 10f
        }

        canvas.drawText(shop.shopName.uppercase(), centerX, y, boldCenter)
        y += 12f
        if (shop.phone.isNotBlank()) {
            canvas.drawText("Mob: ${shop.phone}", centerX, y, regularCenter)
            y += 11f
        }
        if (shop.cscId.isNotBlank()) {
            canvas.drawText("CSC ID: ${shop.cscId}", centerX, y, regularCenter)
            y += 11f
        }
        if (shop.address.isNotBlank()) {
            canvas.drawText(shop.address, centerX, y, regularCenter)
            y += 11f
        }

        y += 4f
        canvas.drawLine(margin, y, pageWidth - margin, y, dashPaint)
        y += 13f

        canvas.drawText("${strings.invoiceNo}: ${bill.invoiceNumber}", margin, y, boldLeft)
        y += 12f
        canvas.drawText(formatDateTime(bill.createdAt), margin, y, regularLeft)
        y += 12f
        canvas.drawText("${strings.billTo}: ${bill.customerNameSnapshot}", margin, y, boldLeft)
        y += 11f
        canvas.drawText("Ph: ${bill.customerPhoneSnapshot}", margin, y, regularLeft)

        y += 8f
        canvas.drawLine(margin, y, pageWidth - margin, y, dashPaint)
        y += 13f

        canvas.drawText(strings.itemHeader, margin, y, boldLeft)
        canvas.drawText(strings.amountHeader, pageWidth - margin, y, boldRight)
        y += 10f
        canvas.drawLine(margin, y, pageWidth - margin, y, dashPaint)
        y += 13f

        for (item in billWithItems.items) {
            val label = "${item.serviceName} x${item.quantity}"
            val trimmed = if (label.length > 26) label.take(23) + "..." else label
            canvas.drawText(trimmed, margin, y, regularLeft)
            canvas.drawText(formatRupees(item.lineTotal), pageWidth - margin, y, boldRight)
            y += 15f
        }

        canvas.drawLine(margin, y - 4f, pageWidth - margin, y - 4f, dashPaint)
        y += 11f

        canvas.drawText(strings.totalAmount, margin, y, boldLeft)
        canvas.drawText(formatRupees(bill.totalAmount), pageWidth - margin, y, boldRight)
        y += 13f

        canvas.drawText(strings.amountPaidLabel, margin, y, regularLeft)
        canvas.drawText(formatRupees(bill.paidAmount), pageWidth - margin, y, boldRight)
        y += 13f

        if (bill.pendingAmount > 0.01) {
            canvas.drawText(strings.remainingUdhaar, margin, y, boldLeft)
            canvas.drawText(formatRupees(bill.pendingAmount), pageWidth - margin, y, boldRight)
            y += 14f
        }

        val mode = PaymentMode.entries.firstOrNull { it.name == bill.paymentMode } ?: PaymentMode.CASH
        val statusText = when {
            bill.pendingAmount <= 0.01 -> strings.paid
            bill.paidAmount <= 0.01 -> strings.udhaar
            else -> strings.partial
        }
        canvas.drawText("$statusText • ${mode.label(shop.language)}", centerX, y + 6f, boldCenter)

        val footerY = minOf((pageHeight - 16).toFloat(), y + 28f)
        canvas.drawText(strings.thankYouReceipt, centerX, footerY, regularCenter)
    }

    fun shareWhatsappTextReceipt(
        context: Context,
        billWithItems: BillWithItems,
        shop: ShopProfile
    ) {
        val strings = stringsFor(shop.language)
        val bill = billWithItems.bill
        val itemsText = billWithItems.items.joinToString("\n") {
            "• ${it.serviceName} x${it.quantity} = ${formatRupees(it.lineTotal)}"
        }
        val statusLine = when {
            bill.pendingAmount <= 0.01 -> "✅ ${strings.paid}"
            else -> "⚠️ ${strings.remainingUdhaar}: ${formatRupees(bill.pendingAmount)}"
        }
        val message = buildString {
            appendLine("*${shop.shopName}*")
            if (shop.phone.isNotBlank()) appendLine("Mob: ${shop.phone}")
            appendLine("--------------------")
            appendLine("${strings.invoiceNo}: ${bill.invoiceNumber}")
            appendLine("${strings.dateLabel}: ${formatDateTime(bill.createdAt)}")
            appendLine("${strings.billTo}: ${bill.customerNameSnapshot} (${bill.customerPhoneSnapshot})")
            appendLine("")
            appendLine(itemsText)
            appendLine("--------------------")
            appendLine("*${strings.totalAmount}: ${formatRupees(bill.totalAmount)}*")
            appendLine("${strings.amountPaidLabel}: ${formatRupees(bill.paidAmount)}")
            appendLine(statusLine)
            appendLine("")
            appendLine(strings.thankYouReceipt)
        }
        launchWhatsappOrShare(context, bill.customerPhoneSnapshot, message, strings.shareWhatsappText)
    }

    fun shareUdhaarReminder(
        context: Context,
        customerName: String,
        customerPhone: String,
        pendingAmount: Double,
        shop: ShopProfile
    ) {
        val message = when (shop.language) {
            AppLanguage.HINGLISH ->
                "Namaste $customerName ji,\n${shop.shopName} par aapka ${formatRupees(pendingAmount)} udhaar baaki hai. Kripya suvidha anusar jama kar dein.\nDhanyawad!"
            AppLanguage.HINDI ->
                "नमस्ते $customerName जी,\n${shop.shopName} पर आपका ${formatRupees(pendingAmount)} उधार बकाया है। कृपया अपनी सुविधानुसार जमा करा दें।\nधन्यवाद!"
            AppLanguage.ENGLISH ->
                "Hello $customerName,\nA friendly reminder from ${shop.shopName} regarding your pending balance of ${formatRupees(pendingAmount)}. Kindly settle at your convenience.\nThank you!"
        }
        launchWhatsappOrShare(context, customerPhone, message, stringsFor(shop.language).sendReminder)
    }

    fun shareFormReadyNotification(
        context: Context,
        app: FormApplicationEntity,
        shop: ShopProfile
    ) {
        val refPart = if (app.referenceNumber.isNotBlank()) " (Ref: ${app.referenceNumber})" else ""
        val message = when (shop.language) {
            AppLanguage.HINGLISH ->
                "Namaste ${app.customerName} ji,\nAapka ${app.serviceName}$refPart taiyar ho gaya hai. Kripya ${shop.shopName} se aa kar prapt kar lein."
            AppLanguage.HINDI ->
                "नमस्ते ${app.customerName} जी,\nआपका ${app.serviceName}$refPart तैयार हो गया है। कृपया ${shop.shopName} से आकर प्राप्त कर लें।"
            AppLanguage.ENGLISH ->
                "Hello ${app.customerName},\nYour ${app.serviceName}$refPart is ready for pickup at ${shop.shopName}."
        }
        launchWhatsappOrShare(context, app.customerPhone, message, stringsFor(shop.language).notifyReady)
    }

    private fun launchWhatsappOrShare(
        context: Context,
        rawPhone: String,
        message: String,
        chooserTitle: String
    ) {
        val digits = rawPhone.filter { it.isDigit() }
        val waPhone = when {
            digits.length == 10 -> "91$digits"
            digits.length > 10 -> digits
            else -> ""
        }
        if (waPhone.isNotEmpty()) {
            val waUrl = "https://wa.me/$waPhone?text=${Uri.encode(message)}"
            val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse(waUrl))
            if (waIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(waIntent)
                return
            }
        }
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        context.startActivity(Intent.createChooser(shareIntent, chooserTitle))
    }

    fun dialCustomer(context: Context, phone: String) {
        val cleanPhone = phone.trim()
        if (cleanPhone.isEmpty()) return
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanPhone"))
        context.startActivity(intent)
    }
}

private class BillPrintDocumentAdapter(
    private val context: Context,
    private val billWithItems: BillWithItems,
    private val shopProfile: ShopProfile,
    private val paperFormat: PrintPaperFormat
) : PrintDocumentAdapter() {

    private var printAttributes: PrintAttributes? = null

    override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback,
        extras: Bundle?
    ) {
        if (cancellationSignal?.isCanceled == true) {
            callback.onLayoutCancelled()
            return
        }
        printAttributes = newAttributes
        val info = PrintDocumentInfo.Builder("${billWithItems.bill.invoiceNumber}.pdf")
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
            .setPageCount(1)
            .build()
        callback.onLayoutFinished(info, true)
    }

    override fun onWrite(
        pages: Array<out PageRange>?,
        destination: ParcelFileDescriptor,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback
    ) {
        val attrs = printAttributes
        if (attrs == null) {
            callback.onWriteFailed("Missing print attributes")
            return
        }
        val pdfDocument = PrintedPdfDocument(context, attrs)
        try {
            val page = pdfDocument.startPage(0)
            if (cancellationSignal?.isCanceled == true) {
                callback.onWriteCancelled()
                pdfDocument.close()
                return
            }
            val info = page.info
            ReceiptShareHelper.drawReceiptOnCanvas(
                context = context,
                canvas = page.canvas,
                pageWidth = info.pageWidth,
                pageHeight = info.pageHeight,
                billWithItems = billWithItems,
                shop = shopProfile,
                paperFormat = paperFormat
            )
            pdfDocument.finishPage(page)

            FileOutputStream(destination.fileDescriptor).use { out ->
                pdfDocument.writeTo(out)
            }
            callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (e: IOException) {
            callback.onWriteFailed(e.message)
        } finally {
            pdfDocument.close()
        }
    }
}
