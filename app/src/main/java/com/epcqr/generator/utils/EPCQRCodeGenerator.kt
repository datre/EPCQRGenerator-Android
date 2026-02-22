package com.epcqr.generator.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import com.epcqr.generator.R
import com.epcqr.generator.data.PaymentDraft
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

object EPCQRCodeGenerator {

    // ── EPC string ──────────────────────────────────────────────────────────

    fun createEPCString(draft: PaymentDraft): String = buildString {
        appendLine(draft.serviceTag)
        appendLine(draft.version)
        appendLine(draft.characterSet)
        appendLine(draft.identification)
        appendLine(draft.bic)
        appendLine(draft.beneficiaryName.take(70))
        appendLine(draft.beneficiaryIBAN.replace(" ", ""))

        if (draft.amount.isNotBlank()) {
            val d = draft.amount.replace(',', '.').toDoubleOrNull() ?: 0.0
            appendLine("EUR%.2f".format(d).take(12))
        } else appendLine()

        appendLine(draft.purpose.take(4))
        appendLine(draft.structuredReference.take(35))
        appendLine(draft.unstructuredRemittance.take(140))
        append(draft.information.take(70))
    }

    fun validate(draft: PaymentDraft): List<String> = buildList {
        if (draft.beneficiaryName.isBlank()) add("Beneficiary name is required")
        if (draft.beneficiaryIBAN.isBlank()) add("IBAN is required")
        else if (!IBANValidator.validate(draft.beneficiaryIBAN)) add("IBAN is invalid")
        if (draft.amount.isNotBlank()) {
            val d = draft.amount.replace(',', '.').toDoubleOrNull()
            if (d == null) add("Amount is invalid")
            else if (d <= 0) add("Amount must be greater than zero")
            else if (d > 999_999_999.99) add("Amount is too large")
        }
        if (draft.beneficiaryName.length > 70) add("Beneficiary name is too long (max 70 characters)")
        if (draft.purpose.length > 4)          add("Purpose code is too long (max 4 characters)")
        if (draft.unstructuredRemittance.length > 140) add("Remittance info is too long (max 140 characters)")
        if (draft.information.length > 70) add("Beneficiary information is too long (max 70 characters)")
    }

    // ── Raw QR bitmap ────────────────────────────────────────────────────────

    fun generateQRBitmap(draft: PaymentDraft): Bitmap? = try {
        val epcString = createEPCString(draft)
        val hints = mapOf(EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H)
        val matrix = QRCodeWriter().encode(epcString, BarcodeFormat.QR_CODE, 512, 512, hints)
        val bmp = Bitmap.createBitmap(matrix.width, matrix.height, Bitmap.Config.ARGB_8888)
        for (x in 0 until matrix.width)
            for (y in 0 until matrix.height)
                bmp.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
        bmp
    } catch (_: Exception) { null }

    // ── Composite image (QR + payment details) ───────────────────────────────

    fun generateCompositeImage(context: Context, qrBitmap: Bitmap, draft: PaymentDraft): Bitmap {
        val scale   = 2            // retina-style density
        val w       = 400 * scale
        val blue    = Color.rgb(0, 102, 204)
        val gray    = Color.rgb(242, 242, 247)
        val darkGray = Color.rgb(100, 100, 100)
        val lightGray = Color.rgb(180, 180, 180)

        // Build detail rows using localized labels
        val rows = mutableListOf<Pair<String, String>>()
        rows += context.getString(R.string.qr_label_recipient) to draft.beneficiaryName
        rows += context.getString(R.string.qr_label_iban) to IBANValidator.format(draft.beneficiaryIBAN)
        if (draft.hasAmount) rows += context.getString(R.string.qr_label_amount) to context.getString(R.string.qr_amount_format, draft.amount)
        if (draft.unstructuredRemittance.isNotBlank()) rows += context.getString(R.string.qr_label_reference) to draft.unstructuredRemittance
        if (draft.bic.isNotBlank()) rows += context.getString(R.string.qr_label_bic) to draft.bic

        val headerH  = 80  * scale
        val qrArea   = 300 * scale
        val rowH     = 52  * scale
        val footerH  = 36  * scale
        val totalH   = headerH + qrArea + rows.size * rowH + footerH

        val bmp    = Bitmap.createBitmap(w, totalH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint  = Paint(Paint.ANTI_ALIAS_FLAG)

        // ── Header ──────────────────────────────────────────────────────────
        paint.color = blue
        canvas.drawRect(0f, 0f, w.toFloat(), headerH.toFloat(), paint)

        paint.color = Color.WHITE
        paint.typeface = Typeface.DEFAULT_BOLD
        paint.textSize = 22f * scale
        canvas.drawText(context.getString(R.string.img_header_title), 24f * scale, 42f * scale, paint)

        paint.typeface = Typeface.DEFAULT
        paint.textSize = 13f * scale
        paint.alpha = 210
        canvas.drawText(context.getString(R.string.img_header_subtitle), 24f * scale, 64f * scale, paint)
        paint.alpha = 255

        // ── QR Code area ────────────────────────────────────────────────────
        paint.color = gray
        canvas.drawRect(0f, headerH.toFloat(), w.toFloat(), (headerH + qrArea).toFloat(), paint)

        val qrSize = 220 * scale
        val qrLeft = (w - qrSize) / 2f
        val qrTop  = headerH + (qrArea - qrSize - 16 * scale) / 2f
        // White background for QR
        paint.color = Color.WHITE
        val qrBg = RectF(qrLeft - 8 * scale, qrTop - 8 * scale,
                         qrLeft + qrSize + 8 * scale, qrTop + qrSize + 8 * scale)
        canvas.drawRoundRect(qrBg, 8f * scale, 8f * scale, paint)
        val scaled = Bitmap.createScaledBitmap(qrBitmap, qrSize, qrSize, false)
        canvas.drawBitmap(scaled, qrLeft, qrTop, null)

        // "Scan with your banking app"
        paint.color = darkGray
        paint.textSize = 12f * scale
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText(context.getString(R.string.qr_scan_hint),
            w / 2f, (headerH + qrArea - 10 * scale).toFloat(), paint)
        paint.textAlign = Paint.Align.LEFT

        // ── Detail rows ──────────────────────────────────────────────────────
        // White background so text is readable regardless of system dark/light theme
        paint.color = Color.WHITE
        canvas.drawRect(0f, (headerH + qrArea).toFloat(), w.toFloat(), (headerH + qrArea + rows.size * rowH).toFloat(), paint)

        var y = (headerH + qrArea).toFloat()
        rows.forEachIndexed { i, (label, value) ->
            // Divider (except first)
            if (i > 0) {
                paint.color = Color.rgb(220, 220, 220)
                paint.strokeWidth = 1f
                canvas.drawLine(20f * scale, y, w - 20f * scale.toFloat(), y, paint)
            }
            // Label
            paint.color = lightGray
            paint.typeface = Typeface.DEFAULT
            paint.textSize = 11f * scale
            canvas.drawText(label, 20f * scale, y + 18f * scale, paint)
            // Value
            paint.color = Color.rgb(25, 25, 25)
            paint.typeface = Typeface.DEFAULT_BOLD
            paint.textSize = 15f * scale
            canvas.drawText(value, 20f * scale, y + 38f * scale, paint)
            y += rowH
        }

        // ── Footer ───────────────────────────────────────────────────────────
        paint.color = Color.rgb(248, 248, 248)
        canvas.drawRect(0f, y, w.toFloat(), (y + footerH), paint)
        paint.color = lightGray
        paint.typeface = Typeface.DEFAULT
        paint.textSize = 10f * scale
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText(context.getString(R.string.img_footer),
            w / 2f, y + footerH / 2f + 4f * scale, paint)

        return bmp
    }

    // ── QR decoding ──────────────────────────────────────────────────────────

    fun decodeQRFromBitmap(bitmap: Bitmap): String? = try {
        val w = bitmap.width
        val h = bitmap.height
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
        val source = RGBLuminanceSource(w, h, pixels)
        val binary = BinaryBitmap(HybridBinarizer(source))
        MultiFormatReader().decode(binary).text
    } catch (_: Exception) { null }

    // ── EPC string parser ────────────────────────────────────────────────────

    fun parseEPCString(epcString: String): PaymentDraft? {
        val lines = epcString.split("\n").map { it.trimEnd('\r') }
        if (lines.size < 7) return null
        if (lines.getOrElse(0) { "" } != "BCD") return null
        if (lines.getOrElse(3) { "" } != "SCT") return null
        val rawAmount = lines.getOrElse(7) { "" }
        val amount = if (rawAmount.startsWith("EUR")) rawAmount.removePrefix("EUR").ifBlank { "" } else ""
        return PaymentDraft(
            bic                    = lines.getOrElse(4) { "" },
            beneficiaryName        = lines.getOrElse(5) { "" },
            beneficiaryIBAN        = lines.getOrElse(6) { "" },
            amount                 = amount,
            purpose                = lines.getOrElse(8) { "" },
            structuredReference    = lines.getOrElse(9) { "" },
            unstructuredRemittance = lines.getOrElse(10) { "" },
            information            = lines.getOrElse(11) { "" }
        )
    }
}