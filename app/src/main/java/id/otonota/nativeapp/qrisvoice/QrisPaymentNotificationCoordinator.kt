package id.otonota.nativeapp.qrisvoice

import id.otonota.nativeapp.domain.QrisNotificationDiagnostic
import id.otonota.nativeapp.domain.QrisNotificationDiagnosticResult
import id.otonota.nativeapp.domain.QrisNotificationIgnoreReason
import id.otonota.nativeapp.domain.QrisVoiceAnnouncer
import id.otonota.nativeapp.store.QrisVoiceStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class IncomingNotificationEvent(
    val packageName: String,
    val title: String = "",
    val text: String = "",
    val bigText: String = "",
    val isOngoing: Boolean = false,
    val isGroupSummary: Boolean = false,
)

/**
 * Coordinates filtering, Rupiah parsing, deduplication, local diagnostics, and
 * queued speech announcement for incoming balé merchant BTN notifications.
 */
class QrisPaymentNotificationCoordinator(
    private val qrisVoiceStore: QrisVoiceStore,
    private val announcer: QrisVoiceAnnouncer,
    private val nowMillis: () -> Long = System::currentTimeMillis,
    private val dedupWindowMillis: Long = DEFAULT_DEDUP_WINDOW_MS,
) {
    private val dedupMutex = Mutex()
    private val recentFingerprints = LinkedHashMap<String, Long>()

    suspend fun onNotification(event: IncomingNotificationEvent) {
        if (event.packageName != BALE_MERCHANT_PACKAGE) return
        if (!qrisVoiceStore.settings.first().enabled) return

        val receivedAt = nowMillis()
        val result = evaluate(event, receivedAt)
        if (result is QrisNotificationDiagnosticResult.Spoken) {
            announcer.enqueueAmount(result.amount)
        }

        val rawText = joinDistinctNonBlank(event.bigText, event.text, separator = "\n")

        qrisVoiceStore.recordDiagnostic(
            QrisNotificationDiagnostic(
                receivedAtMillis = receivedAt,
                title = event.title.trim(),
                text = rawText,
                result = result,
            ),
        )
    }

    private suspend fun evaluate(
        event: IncomingNotificationEvent,
        receivedAt: Long,
    ): QrisNotificationDiagnosticResult {
        if (event.isOngoing) {
            return QrisNotificationDiagnosticResult.Ignored(QrisNotificationIgnoreReason.ONGOING)
        }
        if (event.isGroupSummary) {
            return QrisNotificationDiagnosticResult.Ignored(QrisNotificationIgnoreReason.GROUP_SUMMARY)
        }

        val combined = joinDistinctNonBlank(event.title, event.bigText, event.text, separator = " ")
            .replace(WHITESPACE_REGEX, " ")
        if (combined.isBlank()) {
            return QrisNotificationDiagnosticResult.Ignored(QrisNotificationIgnoreReason.EMPTY_TEXT)
        }

        val lower = combined.lowercase()
        if (EXCLUDED_PATTERN.containsMatchIn(lower)) {
            return QrisNotificationDiagnosticResult.Ignored(QrisNotificationIgnoreReason.EXCLUDED_KEYWORD)
        }
        if (!PAYMENT_CONTEXT_PATTERN.containsMatchIn(lower) ||
            !INCOMING_MARKER_PATTERN.containsMatchIn(lower)
        ) {
            return QrisNotificationDiagnosticResult.Ignored(QrisNotificationIgnoreReason.NOT_INCOMING_PAYMENT)
        }

        val amount = listOf(event.bigText, event.text, event.title)
            .firstNotNullOfOrNull { parseAmount(it) }
            ?: return QrisNotificationDiagnosticResult.Ignored(QrisNotificationIgnoreReason.AMOUNT_NOT_FOUND)

        val fingerprint = "${event.packageName}|${combined.lowercase()}|$amount"
        val isDuplicate = dedupMutex.withLock {
            recentFingerprints.entries.removeAll { (_, seenAt) -> receivedAt - seenAt >= dedupWindowMillis }
            if (recentFingerprints.containsKey(fingerprint)) {
                true
            } else {
                recentFingerprints[fingerprint] = receivedAt
                false
            }
        }
        if (isDuplicate) {
            return QrisNotificationDiagnosticResult.Ignored(QrisNotificationIgnoreReason.DUPLICATE)
        }

        return QrisNotificationDiagnosticResult.Spoken(amount)
    }

    private fun parseAmount(raw: String): Long? {
        for (match in CURRENCY_REGEX.findAll(raw)) {
            val candidate = match.groupValues[1]
            val integerPart = DECIMAL_SUFFIX_REGEX.replace(candidate, "")
            val isValidInteger = PLAIN_DIGITS_REGEX.matches(integerPart) ||
                DOT_GROUPED_REGEX.matches(integerPart) ||
                COMMA_GROUPED_REGEX.matches(integerPart)
            if (!isValidInteger) continue

            val amount = integerPart
                .replace(".", "")
                .replace(",", "")
                .toLongOrNull()
            if (amount != null && amount > 0L) {
                return amount
            }
        }
        return null
    }

    private fun joinDistinctNonBlank(vararg parts: String, separator: String): String =
        parts.asSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .joinToString(separator)

    companion object {
        const val BALE_MERCHANT_PACKAGE = "com.btnto.merchant"
        const val DEFAULT_DEDUP_WINDOW_MS = 10_000L

        private val WHITESPACE_REGEX = Regex("""\s+""")
        private val CURRENCY_REGEX = Regex("""\b(?:Rp\.?|IDR)\s*(\d+(?:[.,]\d+)*)""", RegexOption.IGNORE_CASE)
        private val DECIMAL_SUFFIX_REGEX = Regex("""[.,]\d{1,2}$""")
        private val PLAIN_DIGITS_REGEX = Regex("""\d+""")
        private val DOT_GROUPED_REGEX = Regex("""\d{1,3}(?:\.\d{3})+""")
        private val COMMA_GROUPED_REGEX = Regex("""\d{1,3}(?:,\d{3})+""")
        private val EXCLUDED_PATTERN = Regex(
            """\b(?:promo|promosi|diskon|cashback|voucher|hadiah|undian|bonus|penawaran|iklan|""" +
                """pencairan|dicairkan|cair|settlement|penarikan|tarik\s+dana|refund|pengembalian|""" +
                """gagal|batal|dibatalkan|kadaluarsa|kedaluwarsa|expired|pending|menunggu|""" +
                """belum\s+dibayar|limit|batas\s+transaksi|rekap|ringkasan)\b""",
        )
        private val PAYMENT_CONTEXT_PATTERN = Regex(
            """\b(?:pembayaran|transaksi|qris|dana|uang|nominal|payment)\b""",
        )
        private val INCOMING_MARKER_PATTERN = Regex(
            """\b(?:masuk|diterima|menerima|terima|berhasil|sukses|lunas|received|paid)\b""",
        )
    }
}
