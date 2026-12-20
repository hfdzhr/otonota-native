package id.otonota.nativeapp.util

/**
 * Rupiah formatting for UI and receipts. Indonesian convention: dot as the
 * thousands separator and no decimals, e.g. 55000 -> "Rp 55.000".
 */
object Rupiah {

    /** Keeps ASCII digits from a typed rupiah amount, ignoring separators and other characters. */
    fun digitsOnly(raw: String): String = raw.filter { it in '0'..'9' }

    /** Groups a non-negative integer string with dot thousands separators, without the "Rp " prefix. */
    fun formatThousands(digitsRaw: String): String {
        val digits = digitsOnly(digitsRaw).trimStart('0').ifEmpty {
            if (digitsOnly(digitsRaw).isNotEmpty()) "0" else ""
        }
        if (digits.isEmpty()) return ""
        return buildString {
            digits.forEachIndexed { index, char ->
                if (index > 0 && (digits.length - index) % 3 == 0) append('.')
                append(char)
            }
        }
    }

    fun format(amount: Long): String {
        val sign = if (amount < 0) "-" else ""
        val digits = if (amount == Long.MIN_VALUE) {
            "9223372036854775808"
        } else {
            Math.abs(amount).toString()
        }
        val grouped = buildString {
            digits.forEachIndexed { index, char ->
                if (index > 0 && (digits.length - index) % 3 == 0) append('.')
                append(char)
            }
        }
        return "$sign" + "Rp " + grouped
    }
}
