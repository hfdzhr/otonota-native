package id.otonota.nativeapp.ui.success

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.PaymentMethod
import id.otonota.nativeapp.domain.Receipt
import id.otonota.nativeapp.util.Rupiah
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Renders a banking-style digital receipt PNG card and handles MediaStore gallery
 * saving plus FileProvider sharing to WhatsApp or other apps.
 */
object ReceiptImageExporter {

    private val TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

    fun renderBitmap(
        context: Context,
        receipt: Receipt,
        shopName: String,
        shopAddress: String = "",
        reprintAt: LocalDateTime? = null,
    ): Bitmap {
        val uiRegular = loadFont(context, R.font.lexend_regular, Typeface.SANS_SERIF)
        val uiSemiBold = loadFont(context, R.font.lexend_semibold, Typeface.DEFAULT_BOLD)
        val uiBold = loadFont(context, R.font.lexend_bold, Typeface.DEFAULT_BOLD)
        val monoMedium = loadFont(context, R.font.jetbrains_mono_medium, Typeface.MONOSPACE)
        val monoBold = loadFont(context, R.font.jetbrains_mono_bold, Typeface.MONOSPACE)

        val width = 760
        val cardX = 32f
        val cardW = width - cardX * 2f
        val innerLeft = cardX + 36f
        val innerRight = cardX + cardW - 36f

        val infoRows = buildList {
            add("Waktu" to receipt.createdAt.format(TIME_FORMAT))
            receipt.plateNumber?.takeIf { it.isNotBlank() }?.let { add("No. Polisi" to it) }
            receipt.customerName?.takeIf { it.isNotBlank() }?.let { add("Pelanggan" to it) }
            receipt.vehicleModel?.takeIf { it.isNotBlank() }?.let { add("Jenis Motor" to it) }
            receipt.customerPhone?.takeIf { it.isNotBlank() }?.let { add("No. HP" to it) }
            add("Metode Bayar" to paymentMethodText(receipt))
        }

        val itemsHeight = receipt.items.size.coerceAtLeast(1) * 66f
        val payExtraHeight = if (receipt.paymentMethod == PaymentMethod.CASH && receipt.paidAmount != null) 92f else 46f
        val reprintExtra = if (reprintAt != null) 44f else 0f
        val cardH = 380f + infoRows.size * 42f + itemsHeight + payExtraHeight + reprintExtra + 110f
        val height = (cardH + 64f).toInt()

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Outer soft canvas
        paint.color = 0xFFF5F6F8.toInt()
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

        // White rounded card
        val cardRect = RectF(cardX, 32f, cardX + cardW, 32f + cardH)
        paint.color = 0xFFFFFFFF.toInt()
        canvas.drawRoundRect(cardRect, 32f, 32f, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = 0xFFE3E6EC.toInt()
        canvas.drawRoundRect(cardRect, 32f, 32f, paint)
        paint.style = Paint.Style.FILL

        // Orange top bar clipped to card top corners
        canvas.save()
        val clipPath = Path().apply { addRoundRect(cardRect, 32f, 32f, Path.Direction.CW) }
        canvas.clipPath(clipPath)
        paint.color = 0xFFF08131.toInt()
        canvas.drawRect(cardX, 32f, cardX + cardW, 44f, paint)
        canvas.restore()

        var y = 92f
        // ON Badge
        paint.color = 0xFF141518.toInt()
        canvas.drawRoundRect(RectF(innerLeft, y - 34f, innerLeft + 48f, y + 14f), 14f, 14f, paint)
        paint.color = 0xFFF08131.toInt()
        paint.typeface = uiBold
        paint.textSize = 20f
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("ON", innerLeft + 24f, y - 3f, paint)

        // Shop name & address
        paint.textAlign = Paint.Align.LEFT
        paint.color = 0xFF141518.toInt()
        paint.typeface = uiBold
        paint.textSize = 26f
        canvas.drawText(shopName.ifBlank { "OtoNota" }.take(28), innerLeft + 64f, y - 10f, paint)
        if (shopAddress.isNotBlank()) {
            paint.color = 0xFF525660.toInt()
            paint.typeface = uiRegular
            paint.textSize = 17f
            canvas.drawText(shopAddress.take(42), innerLeft + 64f, y + 16f, paint)
        }

        // Success badge
        y += 66f
        paint.color = 0xFFE7F6EC.toInt()
        canvas.drawRoundRect(RectF(width / 2f - 115f, y - 24f, width / 2f + 115f, y + 14f), 19f, 19f, paint)
        paint.color = 0xFF157A3D.toInt()
        paint.typeface = uiBold
        paint.textSize = 17f
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("Transaksi Berhasil", width / 2f, y + 1f, paint)

        y += 58f
        paint.color = 0xFF525660.toInt()
        paint.typeface = uiSemiBold
        paint.textSize = 17f
        canvas.drawText("TOTAL TAGIHAN", width / 2f, y, paint)

        y += 48f
        paint.color = 0xFF141518.toInt()
        paint.typeface = monoBold
        paint.textSize = 46f
        canvas.drawText(Rupiah.format(receipt.totalAmount), width / 2f, y, paint)

        y += 34f
        drawDashedDivider(canvas, innerLeft, y, innerRight)

        y += 42f
        infoRows.forEach { (label, value) ->
            paint.textAlign = Paint.Align.LEFT
            paint.color = 0xFF525660.toInt()
            paint.typeface = uiRegular
            paint.textSize = 19f
            canvas.drawText(label, innerLeft, y, paint)

            paint.textAlign = Paint.Align.RIGHT
            paint.color = 0xFF141518.toInt()
            paint.typeface = if (label == "No. Polisi") monoBold else uiBold
            paint.textSize = 19f
            canvas.drawText(value.take(28), innerRight, y, paint)
            y += 42f
        }

        y -= 10f
        drawDashedDivider(canvas, innerLeft, y, innerRight)

        y += 38f
        paint.textAlign = Paint.Align.LEFT
        paint.color = 0xFF525660.toInt()
        paint.typeface = uiBold
        paint.textSize = 16f
        canvas.drawText("RINCIAN LAYANAN", innerLeft, y, paint)

        y += 36f
        receipt.items.forEach { item ->
            paint.textAlign = Paint.Align.LEFT
            paint.color = 0xFF141518.toInt()
            paint.typeface = uiBold
            paint.textSize = 20f
            canvas.drawText(item.name.take(30), innerLeft, y, paint)

            paint.textAlign = Paint.Align.RIGHT
            paint.typeface = monoBold
            canvas.drawText(Rupiah.format(item.subtotal), innerRight, y, paint)

            paint.textAlign = Paint.Align.LEFT
            paint.color = 0xFF525660.toInt()
            paint.typeface = monoMedium
            paint.textSize = 17f
            canvas.drawText("${item.qty} x ${Rupiah.format(item.price)}", innerLeft, y + 26f, paint)
            y += 66f
        }

        y -= 12f
        drawDashedDivider(canvas, innerLeft, y, innerRight)

        y += 40f
        val paid = receipt.paidAmount
        if (receipt.paymentMethod == PaymentMethod.CASH && paid != null && paid > 0L) {
            paint.textAlign = Paint.Align.LEFT
            paint.color = 0xFF525660.toInt()
            paint.typeface = uiRegular
            paint.textSize = 19f
            canvas.drawText("Tunai Diterima", innerLeft, y, paint)

            paint.textAlign = Paint.Align.RIGHT
            paint.color = 0xFF141518.toInt()
            paint.typeface = monoBold
            paint.textSize = 20f
            canvas.drawText(Rupiah.format(paid), innerRight, y, paint)

            y += 40f
            val change = receipt.changeAmount ?: (paid - receipt.totalAmount).coerceAtLeast(0L)
            paint.textAlign = Paint.Align.LEFT
            paint.color = 0xFF157A3D.toInt()
            paint.typeface = uiBold
            paint.textSize = 20f
            canvas.drawText("Kembalian", innerLeft, y, paint)

            paint.textAlign = Paint.Align.RIGHT
            paint.typeface = monoBold
            paint.textSize = 22f
            canvas.drawText(Rupiah.format(change), innerRight, y, paint)
        } else {
            paint.textAlign = Paint.Align.LEFT
            paint.color = 0xFF157A3D.toInt()
            paint.typeface = uiBold
            paint.textSize = 20f
            canvas.drawText("Status Pembayaran", innerLeft, y, paint)

            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText("LUNAS", innerRight, y, paint)
        }

        if (reprintAt != null) {
            y += 40f
            paint.textAlign = Paint.Align.LEFT
            paint.color = 0xFF525660.toInt()
            paint.typeface = uiRegular
            paint.textSize = 16f
            canvas.drawText("Cetak Ulang", innerLeft, y, paint)

            paint.textAlign = Paint.Align.RIGHT
            paint.typeface = monoMedium
            canvas.drawText(reprintAt.format(TIME_FORMAT), innerRight, y, paint)
        }

        y += 54f
        paint.textAlign = Paint.Align.CENTER
        paint.color = 0xFF141518.toInt()
        paint.typeface = uiSemiBold
        paint.textSize = 19f
        canvas.drawText("Terima kasih, hati-hati di jalan.", width / 2f, y, paint)

        y += 30f
        paint.color = 0xFF8C919C.toInt()
        paint.typeface = uiRegular
        paint.textSize = 14f
        canvas.drawText("Struk digital · OtoNota", width / 2f, y, paint)

        return bitmap
    }

    fun saveToGallery(context: Context, bitmap: Bitmap, fileName: String): Uri? {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/OtoNota")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null
        return try {
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            uri
        } catch (_: Exception) {
            resolver.delete(uri, null, null)
            null
        }
    }

    fun shareImage(
        context: Context,
        bitmap: Bitmap,
        receipt: Receipt,
        shopName: String,
    ) {
        val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val safeName = "Struk-OtoNota-${receipt.createdAt.format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmm"))}.png"
        val file = File(dir, safeName)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val caption = buildString {
            append("*").append(shopName.ifBlank { "OtoNota" }).append("*\n")
            receipt.plateNumber?.takeIf { it.isNotBlank() }?.let { append("No. Polisi: $it\n") }
            append("Total: ${Rupiah.format(receipt.totalAmount)}")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(intent, context.getString(R.string.receipt_image_share_chooser)),
        )
    }

    private fun paymentMethodText(receipt: Receipt): String = when (receipt.paymentMethod) {
        PaymentMethod.CASH -> "Tunai"
        PaymentMethod.QRIS -> "QRIS"
        PaymentMethod.TRANSFER -> receipt.bankName?.takeIf { it.isNotBlank() }?.let { "Transfer $it" } ?: "Transfer"
    }

    private fun drawDashedDivider(canvas: Canvas, x1: Float, y: Float, x2: Float) {
        val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFD4D7DF.toInt()
            strokeWidth = 2f
            style = Paint.Style.STROKE
            pathEffect = DashPathEffect(floatArrayOf(8f, 8f), 0f)
        }
        canvas.drawLine(x1, y, x2, y, dashPaint)
    }

    private fun loadFont(context: Context, fontRes: Int, fallback: Typeface): Typeface =
        try {
            ResourcesCompat.getFont(context, fontRes) ?: fallback
        } catch (_: Exception) {
            fallback
        }
}
